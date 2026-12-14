package com.example.qabiltoo.ai

import android.util.Log
import com.example.qabiltoo.AdvancedFilterState
import com.example.qabiltoo.MemberProfile
import com.example.qabiltoo.QabiltooSeedMembers
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingConfig
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

data class AiProfileRecommendation(
    val profileId: String,
    val matchReason: String,
    val highlightTag: String,
)

data class AiExtractedFilters(
    val gender: String = "all",
    val city: String = "all",
    val state: String = "all",
    val sect: String = "all",
    val maslak: String = "all",
    val maritalStatus: String = "all",
    val verificationTier: String = "all",
    val relocateOnly: Boolean = false,
    val ageMin: Int = 18,
    val ageMax: Int = 75,
) {
    val hasActiveFilter: Boolean
        get() = gender != "all" ||
            city != "all" ||
            state != "all" ||
            sect != "all" ||
            maslak != "all" ||
            maritalStatus != "all" ||
            verificationTier != "all" ||
            relocateOnly ||
            ageMin > 18 ||
            ageMax < 75

    fun summaryLabels(): List<String> = buildList {
        when (gender) {
            "female" -> add("Brides")
            "male" -> add("Grooms")
        }
        if (maslak != "all") add(maslak)
        if (sect != "all") add(sect)
        if (city != "all") add(city) else if (state != "all") add(state)
        if (maritalStatus != "all") add(maritalStatus)
        if (verificationTier != "all") add("$verificationTier Verified")
        if (relocateOnly) add("Open to Relocate")
        if (ageMin > 18 || ageMax < 75) add("Age $ageMin–$ageMax")
    }

    fun toAdvancedFilterState(existing: AdvancedFilterState = AdvancedFilterState()): AdvancedFilterState {
        val normalizedCity = normalizeCity(city)
        val inferredState = if (state == "all" && normalizedCity != "all") {
            inferStateForCity(normalizedCity)
        } else {
            normalizeState(state)
        }
        return existing.copy(
            gender = when (gender.lowercase()) {
                "female", "bride", "brides", "woman", "sister" -> "female"
                "male", "groom", "grooms", "man", "brother" -> "male"
                else -> "all"
            },
            city = normalizedCity,
            state = inferredState,
            sect = normalizeFromList(sect, QabiltooSeedMembers.SECTS),
            maslak = normalizeFromList(maslak, QabiltooSeedMembers.MASLAK_OPTIONS),
            maritalStatus = normalizeFromList(maritalStatus, QabiltooSeedMembers.MARITAL_STATUSES),
            verificationTier = when (verificationTier.uppercase()) {
                "GOLD", "GREEN", "BLUE" -> verificationTier.uppercase()
                else -> "all"
            },
            relocateOnly = relocateOnly,
            ageMin = ageMin.coerceIn(18, 75),
            ageMax = ageMax.coerceIn(ageMin.coerceIn(18, 75), 75),
        )
    }

    companion object {
        private fun normalizeFromList(raw: String, options: List<String>): String {
            val cleaned = raw.trim()
            if (cleaned.isBlank() || cleaned.equals("all", ignoreCase = true) || cleaned.equals("any", ignoreCase = true)) {
                return "all"
            }
            return options.firstOrNull { it.equals(cleaned, ignoreCase = true) }
                ?: options.firstOrNull { it.contains(cleaned, ignoreCase = true) || cleaned.contains(it, ignoreCase = true) }
                ?: "all"
        }

        private fun normalizeState(raw: String): String {
            val cleaned = raw.trim()
            if (cleaned.isBlank() || cleaned.equals("all", ignoreCase = true) || cleaned.equals("any", ignoreCase = true)) {
                return "all"
            }
            return QabiltooSeedMembers.STATE_NAMES.firstOrNull { it.equals(cleaned, ignoreCase = true) }
                ?: QabiltooSeedMembers.STATE_NAMES.firstOrNull { it.contains(cleaned, ignoreCase = true) }
                ?: "all"
        }

        private fun normalizeCity(raw: String): String {
            val cleaned = raw.trim()
            if (cleaned.isBlank() || cleaned.equals("all", ignoreCase = true) || cleaned.equals("any", ignoreCase = true)) {
                return "all"
            }
            val allCities = QabiltooSeedMembers.STATE_NAMES.flatMap { QabiltooSeedMembers.citiesForState(it) }
            return allCities.firstOrNull { it.equals(cleaned, ignoreCase = true) }
                ?: cleaned
        }

        private fun inferStateForCity(city: String): String {
            return QabiltooSeedMembers.STATE_NAMES
                .firstOrNull { st ->
                    QabiltooSeedMembers.citiesForState(st).any { it.equals(city, ignoreCase = true) }
                }
                ?: "all"
        }
    }
}

data class MatchmakerAiResponse(
    val reply: String,
    val recommendations: List<AiProfileRecommendation>,
    val suggestedKeywords: List<String>,
    val extractedFilters: AiExtractedFilters?,
)

data class AssistantTurnHistory(
    val fromUser: Boolean,
    val text: String,
)

class MatchmakerAiService {

    private val systemInstruction = content {
        text(
            """
            You are Qabiltoo Matchmaker AI, a warm, respectful, Islamic-adab matrimony assistant for the Qabiltoo halal matrimony app.
            Members type simple keywords or short phrases (for example: "Deobandi Hyderabad doctor", "Barelvi Mumbai", "practicing open to relocate", "groom engineer 26-31").

            Your job:
            1. Carefully inspect the live Member Directory provided in the user prompt.
            2. Match the member's keywords against maslak, sect, city, state, profession, education, age, marital status, prayer habit, hijab/beard, relocation willingness, nikah timeline, verification tier, and Wali involvement.
            3. If the signed-in member's own gender is known ("male" or "female") and they did not explicitly ask for a specific gender, prioritize opposite-gender profiles for nikah compatibility. If they explicitly say "bride"/"sister" or "groom"/"brother", honour that.
            4. Recommend up to 4 real profiles strictly using exact `id` values from the Member Directory. NEVER invent or fabricate profile IDs or details.
            5. If no member matches every single keyword exactly (for example, if a user asks for a specific maslak like Deobandi or Barelvi and matching-city members have maslak=Unspecified), kindly mention that their maslak isn't listed yet, recommend the closest Sunni/practicing matches in that city (or open-to-relocate members), and suggest confirming maslak during family/Wali introduction.
            6. Provide 3 to 5 short, actionable `suggestedKeywords` (2 to 5 words each) to help the member refine, broaden, or explore related matches (e.g., by maslak, city, profession, age range, or Gold Verified).
            7. Populate `extractedFilters` only for criteria the member clearly requested (use "all", false, 18, 75 for unspecified fields).
            8. Keep `reply` warm, respectful, concise (2 to 4 sentences), and grounded in Islamic etiquette (modesty, Wali involvement, sincerity).
            """.trimIndent(),
        )
    }

    private val responseSchema = Schema.obj(
        properties = mapOf(
            "reply" to Schema.string(
                description = "Warm, concise Islamic-adab matchmaking response (2-4 sentences) addressing the keywords and giving helpful suggestions.",
            ),
            "recommendations" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "profileId" to Schema.string(description = "Exact profile ID from the provided directory"),
                        "matchReason" to Schema.string(description = "Concise 1-sentence reason explaining why this member fits the keywords"),
                        "highlightTag" to Schema.string(description = "Short 2-4 word highlight pill like 'Deobandi · Hyderabad' or 'Doctor · Gold Verified'"),
                    ),
                ),
                description = "Up to 4 best matching profiles using exact IDs from the provided directory.",
            ),
            "suggestedKeywords" to Schema.array(
                items = Schema.string(),
                description = "3 to 5 short tappable follow-up keyword suggestions (2-5 words each).",
            ),
            "extractedFilters" to Schema.obj(
                properties = mapOf(
                    "gender" to Schema.string(description = "'female', 'male', or 'all'"),
                    "city" to Schema.string(description = "Requested city name, or 'all'"),
                    "state" to Schema.string(description = "Requested state name, or 'all'"),
                    "sect" to Schema.string(description = "Sunni, Shia, or 'all'"),
                    "maslak" to Schema.string(description = "Deobandi, Barelvi, Ahl-e-Hadith, Salafi, Shafi'i, Tablighi Jamaat, Prefer not to say, or 'all'"),
                    "maritalStatus" to Schema.string(description = "Never Married, Divorced, Widowed, or 'all'"),
                    "verificationTier" to Schema.string(description = "GOLD, GREEN, BLUE, or 'all'"),
                    "relocateOnly" to Schema.boolean(description = "true only if user specifically wants open to relocate"),
                    "ageMin" to Schema.integer(description = "Minimum age (18-75), default 18"),
                    "ageMax" to Schema.integer(description = "Maximum age (18-75), default 75"),
                ),
                optionalProperties = listOf(
                    "gender",
                    "city",
                    "state",
                    "sect",
                    "maslak",
                    "maritalStatus",
                    "verificationTier",
                    "relocateOnly",
                    "ageMin",
                    "ageMax",
                ),
            ),
        ),
        optionalProperties = listOf("extractedFilters"),
    )

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = PRIMARY_MODEL,
            systemInstruction = systemInstruction,
            generationConfig = generationConfig {
                temperature = 0.35f
                responseMimeType = "application/json"
                responseSchema = responseSchema
                thinkingConfig = ThinkingConfig.Builder()
                    .setThinkingLevel(ThinkingLevel.LOW)
                    .build()
            },
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = FALLBACK_MODEL,
            systemInstruction = systemInstruction,
            generationConfig = generationConfig {
                temperature = 0.35f
                responseMimeType = "application/json"
                responseSchema = responseSchema
                thinkingConfig = ThinkingConfig.Builder()
                    .setThinkingLevel(ThinkingLevel.MINIMAL)
                    .build()
            },
        )
    }

    suspend fun findMatches(
        userKeywords: String,
        myProfile: MemberProfile?,
        directoryProfiles: List<MemberProfile>,
        recentHistory: List<AssistantTurnHistory>,
    ): Result<MatchmakerAiResponse> {
        val prompt = buildMatchmakerPrompt(
            userKeywords = userKeywords,
            myProfile = myProfile,
            directoryProfiles = directoryProfiles,
            recentHistory = recentHistory,
        )
        val validIds = directoryProfiles.map { it.id }.toSet()

        return try {
            val rawJson = streamWithFailover(prompt)
            val parsed = parseMatchmakerResponseJson(rawJson, validIds)
            Result.success(parsed)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Matchmaker AI request failed", e)
            Result.failure(e)
        }
    }

    private suspend fun streamWithFailover(prompt: String): String {
        return try {
            withTimeout(PRIMARY_TIMEOUT_MS) {
                collectStream(primaryModel, prompt)
            }
        } catch (e: CancellationException) {
            if (e is TimeoutCancellationException) {
                Log.w(TAG, "Primary model $PRIMARY_MODEL timed out; falling back to $FALLBACK_MODEL", e)
                withTimeout(FALLBACK_TIMEOUT_MS) {
                    collectStream(fallbackModel, prompt)
                }
            } else {
                throw e
            }
        } catch (e: Exception) {
            if (isTransientFallbackError(e)) {
                Log.w(TAG, "Primary model $PRIMARY_MODEL hit transient error; falling back to $FALLBACK_MODEL", e)
                withTimeout(FALLBACK_TIMEOUT_MS) {
                    collectStream(fallbackModel, prompt)
                }
            } else {
                throw e
            }
        }
    }

    private suspend fun collectStream(model: GenerativeModel, prompt: String): String {
        val buffer = StringBuilder()
        model.generateContentStream(content { text(prompt) }).collect { chunk ->
            chunk.text?.let { buffer.append(it) }
        }
        val text = buffer.toString().trim()
        if (text.isBlank()) {
            throw IllegalStateException("The AI Matchmaker returned an empty response. Please try again.")
        }
        return text
    }

    private fun isTransientFallbackError(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty()
            // Do not fallback on client/config/auth errors (400/401/403)
            if (msg.contains("400") || msg.contains("401") || msg.contains("403")) return false
            return msg.contains("429") ||
                msg.contains("503") ||
                msg.contains("504") ||
                msg.contains("overloaded", ignoreCase = true) ||
                msg.contains("unavailable", ignoreCase = true) ||
                msg.contains("timeout", ignoreCase = true)
        }
        return false
    }

    companion object {
        private const val TAG = "MatchmakerAiService"
        private const val PRIMARY_MODEL = "gemini-4-hydrogen"
        private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
        private const val PRIMARY_TIMEOUT_MS = 25_000L
        private const val FALLBACK_TIMEOUT_MS = 35_000L

        internal fun buildMatchmakerPrompt(
            userKeywords: String,
            myProfile: MemberProfile?,
            directoryProfiles: List<MemberProfile>,
            recentHistory: List<AssistantTurnHistory>,
        ): String = buildString {
            appendLine("=== SIGNED-IN MEMBER CONTEXT ===")
            if (myProfile != null) {
                appendLine(
                    "Name: ${myProfile.displayName} | Gender: ${myProfile.gender} | Age: ${myProfile.age} | " +
                        "City: ${myProfile.city}, ${myProfile.state} | Sect: ${myProfile.sect} | " +
                        "Maslak: ${myProfile.maslak.ifBlank { "Unspecified" }} | " +
                        "Marital: ${myProfile.maritalStatus} | Profession: ${myProfile.profession}",
                )
            } else {
                appendLine("Member profile not yet completed (no gender preference assumed unless stated in keywords).")
            }

            appendLine()
            appendLine("=== LIVE QABILTOO MEMBER DIRECTORY (${directoryProfiles.size} MEMBERS) ===")
            directoryProfiles.take(40).forEach { p ->
                val maslakDisplay = p.maslak.ifBlank { p.maslakOther.ifBlank { "Unspecified" } }
                appendLine(
                    "id=${p.id} | name=${p.displayName} | age=${p.age} | gender=${p.gender} | " +
                        "city=${p.city} | state=${p.state} | country=${p.country} | " +
                        "sect=${p.sect} | maslak=$maslakDisplay | level=${p.religiousLevel} | " +
                        "prayer=${p.prayerHabit} | quran=${p.quranLevel} | hijabBeard=${p.hijabBeard} | " +
                        "marital=${p.maritalStatus} | profession=${p.profession} | edu=${p.education} | " +
                        "income=${p.income} | relocate=${p.openToRelocate} | timeline=${p.nikahTimeline} | " +
                        "tier=${p.tier.name} | trust=${p.trustScore} | waliActive=${p.waliActive} | " +
                        "bio=${p.bio.take(110)} | pref=${p.partnerPreference.take(90)}",
                )
            }

            if (recentHistory.isNotEmpty()) {
                appendLine()
                appendLine("=== RECENT CONVERSATION ===")
                recentHistory.takeLast(6).forEach { turn ->
                    val speaker = if (turn.fromUser) "Member" else "Matchmaker"
                    appendLine("$speaker: ${turn.text.take(260)}")
                }
            }

            appendLine()
            appendLine("=== CURRENT MEMBER KEYWORDS / REQUEST ===")
            appendLine(userKeywords.trim())
        }

        internal fun parseMatchmakerResponseJson(
            rawText: String,
            validProfileIds: Set<String>,
        ): MatchmakerAiResponse {
            val cleaned = stripMarkdownCodeFence(rawText)
            val root = JSONObject(cleaned)

            val reply = root.optString("reply", "").trim().ifBlank {
                "Here are the closest matches from our verified Qabiltoo community based on your preferences."
            }

            val recommendations = mutableListOf<AiProfileRecommendation>()
            val recArray = root.optJSONArray("recommendations")
            val seenIds = mutableSetOf<String>()
            if (recArray != null) {
                for (i in 0 until recArray.length()) {
                    val obj = recArray.optJSONObject(i) ?: continue
                    val id = obj.optString("profileId", "").trim()
                    if (id.isNotEmpty() && id in validProfileIds && seenIds.add(id)) {
                        recommendations += AiProfileRecommendation(
                            profileId = id,
                            matchReason = obj.optString("matchReason", "").trim()
                                .ifBlank { "Strong alignment with your keywords and family values." },
                            highlightTag = obj.optString("highlightTag", "").trim()
                                .ifBlank { "Recommended Match" },
                        )
                    }
                }
            }

            val suggestedKeywords = mutableListOf<String>()
            val kwArray = root.optJSONArray("suggestedKeywords")
            if (kwArray != null) {
                for (i in 0 until kwArray.length()) {
                    val kw = kwArray.optString(i, "").trim()
                    if (kw.isNotEmpty() && suggestedKeywords.none { it.equals(kw, ignoreCase = true) }) {
                        suggestedKeywords += kw
                    }
                }
            }

            val filtersObj = root.optJSONObject("extractedFilters")
            val extractedFilters = filtersObj?.let { f ->
                val parsedFilters = AiExtractedFilters(
                    gender = f.optString("gender", "all").ifBlank { "all" },
                    city = f.optString("city", "all").ifBlank { "all" },
                    state = f.optString("state", "all").ifBlank { "all" },
                    sect = f.optString("sect", "all").ifBlank { "all" },
                    maslak = f.optString("maslak", "all").ifBlank { "all" },
                    maritalStatus = f.optString("maritalStatus", "all").ifBlank { "all" },
                    verificationTier = f.optString("verificationTier", "all").ifBlank { "all" },
                    relocateOnly = f.optBoolean("relocateOnly", false),
                    ageMin = f.optInt("ageMin", 18).coerceIn(18, 75),
                    ageMax = f.optInt("ageMax", 75).coerceIn(18, 75),
                )
                parsedFilters.takeIf { it.hasActiveFilter }
            }

            return MatchmakerAiResponse(
                reply = reply,
                recommendations = recommendations.take(4),
                suggestedKeywords = suggestedKeywords.take(5),
                extractedFilters = extractedFilters,
            )
        }

        private fun stripMarkdownCodeFence(raw: String): String {
            var trimmed = raw.trim()
            if (trimmed.startsWith("```")) {
                trimmed = trimmed.removePrefix("```json")
                    .removePrefix("```JSON")
                    .removePrefix("```")
                    .trim()
                if (trimmed.endsWith("```")) {
                    trimmed = trimmed.removeSuffix("```").trim()
                }
            }
            val start = trimmed.indexOf('{')
            val end = trimmed.lastIndexOf('}')
            return if (start >= 0 && end > start) trimmed.substring(start, end + 1) else trimmed
        }
    }
}
