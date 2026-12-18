package com.example.qabiltoo

data class TrustPromiseItem(
    val title: String,
    val description: String,
)

data class ApproachPillar(
    val title: String,
    val body: String,
)

data class ApproachSectionData(
    val id: String,
    val arabic: String,
    val eyebrow: String,
    val title: String,
    val intro: String,
    val pillars: List<ApproachPillar>,
)

data class VerificationTierDetail(
    val tier: VerificationTier,
    val requirements: List<String>,
    val howToEarn: String,
)

data class TrustScoreExample(
    val value: Int,
    val label: String,
    val note: String,
)

data class TrustScoreFactor(
    val title: String,
    val detail: String,
)

data class EtiquetteGuideline(
    val title: String,
    val body: String,
)

data class FaqEntry(
    val question: String,
    val answer: String,
)

data class MembershipPlan(
    val id: String,
    val tier: String,
    val name: String,
    val shortName: String,
    val duration: String,
    val durationMonths: Int?,
    val priceInr: Int,
    val contactUnlocks: Int,
    val tagline: String,
    val features: List<String>,
    val popular: Boolean = false,
)

data class MembershipSection(
    val id: String,
    val title: String,
    val caption: String,
    val plans: List<MembershipPlan>,
)

data class TeamRoleInfo(
    val role: String,
    val initials: String,
    val note: String,
)

data class ContactCardInfo(
    val title: String,
    val primaryLine: String,
    val secondaryLine: String,
)

object QabiltooContentData {

    const val HERO_ARABIC = "نكاح"
    const val HERO_EYEBROW = "Assalamu Alaikum — Welcome to Qabiltoo"
    const val HERO_TITLE_PREFIX = "Begin Your Journey to a "
    const val HERO_TITLE_ACCENT = "Blessed Nikah"
    const val HERO_SUBTITLE =
        "A privacy-first, guardian-approved matrimony where every introduction is halal, every profile verified — and your family involved from the very first Salaam."

    val HERO_TRUST_PILLS = listOf(
        "ID-verified profiles",
        "Guardian-friendly",
        "Photos blurred until matched",
    )

    val ACTIVITY_TICKER_TEMPLATES = listOf(
        "Ahmed from Dubai just joined Qabiltoo",
        "Fatima from Hyderabad created her profile",
        "3 new proposals sent in the last hour",
        "Zaid & Ayesha accepted each other — MashaAllah",
        "Mariam from London is now verified",
        "A proposal was just sent to a bride in Mumbai",
        "2 families in Delhi started matchmaking today",
        "Bilal from Lucknow just joined",
        "A couple in Bengaluru just matched",
        "Ibrahim from Bengaluru just joined",
        "Two families in Kolkata agreed to a match",
        "Khadija from Chennai created her profile",
    )

    const val VERSE_ARABIC =
        "وَمِنْ آيَاتِهِ أَنْ خَلَقَ لَكُم مِّنْ أَنفُسِكُمْ أَزْوَاجًا لِّتَسْكُنُوا إِلَيْهَا وَجَعَلَ بَيْنَكُم مَّوَدَّةً وَرَحْمَةً"
    const val VERSE_TRANSLATION =
        "\"And of His signs is that He created for you spouses from among yourselves, that you may find tranquility in them; and He placed between you affection and mercy.\""
    const val VERSE_REFERENCE = "Surah Ar-Rum · 30:21"

    val COMMUNITY_STATS = listOf(
        "50,000+" to "Verified Profiles",
        "12,400+" to "Matches This Year",
        "28" to "Countries",
        "96%" to "Family Approved",
    )

    val TRUST_PROMISES = listOf(
        TrustPromiseItem(
            title = "Verified Profiles",
            description = "Every member passes manual ID review before appearing in search.",
        ),
        TrustPromiseItem(
            title = "Privacy Protected",
            description = "Photos blurred, names masked, data never sold — dignity safeguarded.",
        ),
        TrustPromiseItem(
            title = "Guardian Approved",
            description = "Wali-friendly tools keep families involved from first Salaam to nikah.",
        ),
        TrustPromiseItem(
            title = "Halal Matchmaking",
            description = "Purposeful introductions with sincere intent for nikah — never casual.",
        ),
    )

    val APPROACH_PREVIEW_VALUES = listOf(
        ApproachPillar(
            title = "Halal by design",
            body = "Every interaction is purposeful, respectful and intended for nikah.",
        ),
        ApproachPillar(
            title = "Privacy-first",
            body = "Photos blurred and names masked — you choose what the world sees.",
        ),
        ApproachPillar(
            title = "Family involvement",
            body = "Guardians can view, guide and approve every step of the journey.",
        ),
        ApproachPillar(
            title = "Verified trust",
            body = "Tiered ID verification keeps our community sincere and safe.",
        ),
    )

    val APPROACH_SECTIONS = listOf(
        ApproachSectionData(
            id = "halal",
            arabic = "حلال بالتصميم",
            eyebrow = "Halal by design",
            title = "Dignity written into every step",
            intro = "The adab of our tradition, translated into software.",
            pillars = listOf(
                ApproachPillar(
                    title = "Proposals, not swipes",
                    body = "There is no swipe, no like, no hot-or-not. You send a considered proposal with a respectful message; the person and their family consider it with equal seriousness. Deliberateness is the design.",
                ),
                ApproachPillar(
                    title = "Family-first architecture",
                    body = "Guardian dashboards, wali contact cards and family-visible verification mean a proposal can be reviewed the traditional way — together. Conversations open only after proposals are accepted, with both families aware.",
                ),
                ApproachPillar(
                    title = "No casual language, ever",
                    body = "You will never see flirty prompts, relationship statuses or casual dating vocabulary here. Our templates, reminders and even error messages are written with adab, because words shape intentions.",
                ),
            ),
        ),
        ApproachSectionData(
            id = "privacy",
            arabic = "خصوصية",
            eyebrow = "Privacy first",
            title = "Modesty is protected by default",
            intro = "A Muslim's data and dignity deserve the same protection as their photos. On Qabiltoo, privacy is not a paid add-on — it is the starting condition for everyone.",
            pillars = listOf(
                ApproachPillar(
                    title = "Photos stay blurred",
                    body = "Profile photos are frosted and locked from public view. They unblur only for the person you accepted — after a proposal is accepted, never before. Modesty should never cost you a match.",
                ),
                ApproachPillar(
                    title = "Guardian visibility",
                    body = "A parent or wali can be linked to your account to shortlist, review and coordinate — with permissions you control. You decide what they see; nothing is shared behind your back.",
                ),
                ApproachPillar(
                    title = "Data dignity",
                    body = "We do not sell, scrape or ad-target your data — your search for a spouse is nobody's business but your family's. Contact details stay masked until families choose to share them.",
                ),
            ),
        ),
        ApproachSectionData(
            id = "verified",
            arabic = "الأمانة",
            eyebrow = "Verified trust",
            title = "Trust you can see on every profile",
            intro = "Sincerity is invisible to an algorithm but visible to a human being. That is why every badge on Qabiltoo is earned through real review, never purchased.",
            pillars = listOf(
                ApproachPillar(
                    title = "Three tiers of verification",
                    body = "ID Verified, Verified & Active, and Unlimited Verified — each tier means a deeper level of scrutiny, shown openly on the profile so your family can weigh trust for itself.",
                ),
                ApproachPillar(
                    title = "Human review, not just software",
                    body = "Documents, references and activity are reviewed by trained moderators from our community. Software assists; people decide — because mercy and context are human qualities.",
                ),
                ApproachPillar(
                    title = "A trust score with integrity",
                    body = "Scores grow through verification, completeness and consistent sincere behaviour. They cannot be bought, boosted or gamed — which is exactly what makes them worth reading.",
                ),
            ),
        ),
        ApproachSectionData(
            id = "moderation",
            arabic = "المراقبة",
            eyebrow = "Our moderation philosophy",
            title = "Gentle reminders before penalties",
            intro = "Moderation in an Islamic community should feel like an elder's advice, not a bouncer at a door. We correct with mercy first, and reserve firmness for genuine harm.",
            pillars = listOf(
                ApproachPillar(
                    title = "Etiquette reminders first",
                    body = "A disrespectful message usually earns a gentle reminder about adab — most people respond to being reminded with sincerity. Penalties are a last resort, not a first reflex.",
                ),
                ApproachPillar(
                    title = "Reports handled within 24 hours",
                    body = "Every report is read by a human within a day. Safety concerns — especially from sisters — are prioritised above everything else in our queue, and we close the loop with the reporter personally.",
                ),
                ApproachPillar(
                    title = "Firm on harm, soft on mistakes",
                    body = "Fraud, harassment and fake profiles are removed permanently and without hesitation. But an awkward first message or an honest mistake is met with guidance, not a ban.",
                ),
            ),
        ),
    )

    val VERIFICATION_TIER_DETAILS = listOf(
        VerificationTierDetail(
            tier = VerificationTier.BLUE,
            requirements = listOf(
                "Government-issued photo ID (Aadhaar, passport or licence)",
                "Name and date of birth match your profile",
                "Document reviewed by a human moderator",
            ),
            howToEarn = "Upload any accepted ID document from your profile settings. Most reviews complete within 24 hours.",
        ),
        VerificationTierDetail(
            tier = VerificationTier.GREEN,
            requirements = listOf(
                "Everything in ID Verified",
                "Profile completeness above 80%",
                "Recent, respectful activity reviewed by our team",
                "No open reports against the profile",
            ),
            howToEarn = "Stay sincerely active — complete your profile, respond to proposals with dignity, and keep your record clean. Our team reviews accounts weekly.",
        ),
        VerificationTierDetail(
            tier = VerificationTier.GOLD,
            requirements = listOf(
                "Everything in Verified & Active",
                "Education or employment documents submitted",
                "Character references from family or community",
                "Guardian (wali) details confirmed",
            ),
            howToEarn = "Request Unlimited Verification from your profile. Our team will call your references and confirm your documents — families can then trust your profile completely.",
        ),
    )

    val TRUST_SCORE_EXAMPLES = listOf(
        TrustScoreExample(45, "Getting started", "Profile created, exploring the platform"),
        TrustScoreExample(78, "Growing trust", "ID verified, profile nearly complete"),
        TrustScoreExample(96, "Fully trusted", "Gold tier — everything vetted and confirmed"),
    )

    val TRUST_SCORE_FACTORS = listOf(
        TrustScoreFactor(
            title = "ID verification",
            detail = "Verifying your identity adds the largest single boost to your score.",
        ),
        TrustScoreFactor(
            title = "Profile completeness",
            detail = "Faith, family background and partner preferences — every completed section counts.",
        ),
        TrustScoreFactor(
            title = "Profile photo",
            detail = "A modest, respectful photo (blurred publicly anyway) signals sincerity.",
        ),
        TrustScoreFactor(
            title = "Wali / guardian details",
            detail = "Including your wali's contact shows family-first intentions.",
        ),
        TrustScoreFactor(
            title = "Consistent activity",
            detail = "Regular, respectful participation is reviewed and rewarded.",
        ),
    )

    val ETIQUETTE_GUIDELINES = listOf(
        EtiquetteGuideline(
            title = "Begin with intention (niyyah)",
            body = "Before anything else, sit with your intention. You are here seeking a companion for the sake of Allah — not entertainment, not validation. When your niyyah is sincere, every step that follows becomes easier to keep halal.",
        ),
        EtiquetteGuideline(
            title = "Involve your family early",
            body = "The Prophet ﷺ taught that marriage blessed by families carries tranquillity. Share your search with your parents or wali from the start — their wisdom protects you, and their approval opens doors you cannot open alone.",
        ),
        EtiquetteGuideline(
            title = "Communicate with dignity",
            body = "Speak as you would in front of your elders. Keep conversations purposeful, modest and kind — there is no need for late-night chats or flirtation. When both sides communicate with adab, families can trust what is growing.",
        ),
        EtiquetteGuideline(
            title = "Be honest in your profile",
            body = "Write your age, deen, career and circumstances truthfully. A match built on accuracy is a mercy; one built on embellishment cracks at the first family meeting. Trust is the real currency here — guard yours.",
        ),
        EtiquetteGuideline(
            title = "Pray istikhara",
            body = "When a proposal feels promising, pray two rakah and ask Allah to place good in it — then look for the doors that open and close. Our elders made every big decision this way, and their marriages lasted a lifetime.",
        ),
        EtiquetteGuideline(
            title = "Be patient — sabr",
            body = "The right proposal may take weeks or months, and silence is not rejection. Allah's timing is perfect; use this season to grow in your deen and character. What is written for you will never miss you.",
        ),
    )

    val BUILTIN_SUCCESS_STORIES = listOf(
        SuccessStoryItem(
            id = "story_mariam_junaid",
            coupleNames = "Mariam & Junaid",
            title = "We found barakah in the most unexpected place",
            quote = "Ammi saw Mariam's profile first. Three months later, we were married — with both families' blessings.",
            story = "Junaid, a civil services aspirant from Mumbai, and Mariam, a schoolteacher, were matched by Qabiltoo's family-first approach in 2023. His mother initiated the proposal, the families met over chai and dates, and within three months the nikah was fixed. They credit the platform's guardian tools for making everything transparent and dignified from the very first step. Today they lead a young couples' halaqah together in their community.",
            city = "Mumbai",
            country = "India",
            marriedAt = "November 2023",
            featured = true,
        ),
        SuccessStoryItem(
            id = "story_sara_imran",
            coupleNames = "Sara & Imran",
            title = "Our families spoke first — and it changed everything",
            quote = "The wali contact card removed all the awkwardness. Our fathers spoke before we even saw each other's full photos.",
            story = "Sara, a physiotherapist from Hyderabad, and Imran, a banker, connected through Qabiltoo's guardian-approved proposals in early 2024. With the wali feature, both families were involved from day one — no secrecy, no misunderstandings. A respectful video call, a family meeting in Ramadan, and a beautiful nikah in March. They now mentor new couples on the platform and insist 'family-first' is the only way.",
            city = "Hyderabad",
            country = "India",
            marriedAt = "March 2024",
            featured = true,
        ),
        SuccessStoryItem(
            id = "story_zara_fahad",
            coupleNames = "Zara & Fahad",
            title = "From two cities, one dua",
            quote = "8,000 kilometres apart, one mutual acceptance — and an unboxing of barakah we never expected.",
            story = "Zara, an architect in Dubai, and Fahad, a fintech analyst in Bengaluru, matched across borders in late 2023. Qabiltoo's verified profiles and NRI filters made long-distance trust possible: ID-verified profiles, family-inclusive chats, and clear intentions from the start. After six months of family-supervised conversations and two visits, Fahad moved to Dubai. Their walima was exactly what dua looks like when it's answered.",
            city = "Dubai",
            country = "United Arab Emirates",
            marriedAt = "January 2025",
            featured = true,
        ),
        SuccessStoryItem(
            id = "story_aisha_rehan",
            coupleNames = "Aisha & Rehan",
            title = "The wali feature won my mother's heart",
            quote = "My mother said, 'Finally, an app where your brother can see everything.' That trust made all the difference.",
            story = "Aisha, a GP trainee in London, was wary of every matrimonial site — until her brother used Qabiltoo's guardian dashboard to shortlist Rehan, a cybersecurity consultant from Birmingham. Transparent verification badges, respectful communication and guardian-approved proposals later, their families met at a neutral family event in Leicester. Married in June 2024, they say the platform felt 'like a trusted family friend, not an app'.",
            city = "London",
            country = "United Kingdom",
            marriedAt = "June 2024",
            featured = false,
        ),
        SuccessStoryItem(
            id = "story_nikhat_adnan",
            coupleNames = "Nikhat & Adnan",
            title = "A modest photo, a genuine connection",
            quote = "He messaged about my volunteer work, not my photo. That told me everything about his intentions.",
            story = "Nikhat, a nutritionist from Delhi, and Adnan, a lawyer, matched in 2024 over a shared passion for community service — his first message asked about her Ramadan food-drive, not her appearance. With blurred-photo privacy settings, they conversed with dignity until families were ready. The nikah was held in Delhi with both communities present. They now run a monthly charity drive together — and still message through the app that introduced them.",
            city = "New Delhi",
            country = "India",
            marriedAt = "February 2025",
            featured = true,
        ),
    )

    val LANDING_FAQS = listOf(
        FaqEntry(
            question = "Is Qabiltoo free to use?",
            answer = "Yes. Creating a profile, browsing matches and sending proposals are completely free — we believe finding your qabil should never be behind a paywall. Optional Unlimited tiers offer extras like highlighted profiles and unlocked profile views, but the core journey stays free.",
        ),
        FaqEntry(
            question = "How do you protect my privacy?",
            answer = "Your full name is masked on cards (e.g. 'Ayesha S.'), photos are blurred until you choose to reveal them, and we never sell your data. You control who sees your details — proposals are only delivered when you approve them.",
        ),
        FaqEntry(
            question = "How are profiles verified?",
            answer = "Every profile passes manual review by our moderation team, with tiered verification: ID check (blue), ID plus activity review (green), and full document and reference vetting (gold). Look for the badge before your family proceeds.",
        ),
        FaqEntry(
            question = "Can my parents or wali be involved?",
            answer = "Absolutely — that is the Qabiltoo way. Profiles can be created on behalf of a family member, guardians can review proposals together, and every conversation is designed to be dignified and transparent.",
        ),
        FaqEntry(
            question = "Can I filter by sect and religious commitment?",
            answer = "Yes. Filter by Sunni, Shia or Just Muslim, and by religious level — from very practicing to exploring. Namaz commitment and Quran level are shown on profiles so families can match on the same deen journey.",
        ),
        FaqEntry(
            question = "What happens after I send a proposal?",
            answer = "The member — and their family, if they choose — reviews your profile and message. If they accept, both sides are notified and can move forward respectfully, family to family. If it is not the right match, you will be informed gently.",
        ),
    )

    val HELP_CENTRE_FAQS = listOf(
        FaqEntry(
            question = "How does the verification process work?",
            answer = "Every profile can upload a government ID (Aadhaar, passport or driving licence) which a human moderator reviews within 24 hours — that earns the blue ID Verified badge. Continued sincere activity earns the green Verified & Active badge, and documents plus family references earn the gold Unlimited Verified badge. Verification is always free; badges are earned, never sold.",
        ),
        FaqEntry(
            question = "Why are photos blurred, and when do they unblur?",
            answer = "Photos are frosted by default to protect everyone's modesty — even unverified visitors cannot browse portraits freely. A photo unblurs only for a specific person after a proposal between them is mutually accepted, never before. Screenshots are discouraged, and our community guidelines treat any misuse of photos as a serious violation.",
        ),
        FaqEntry(
            question = "How is my wali or a family member involved?",
            answer = "Families are at the heart of every nikah, so Qabiltoo is built family-first: proposals open respectful conversations between families, guardian (wali) details are part of every profile, and our Assisted plans add a dedicated relationship manager with weekly hand-picked matches and family coordination calls. You always choose what your family sees.",
        ),
        FaqEntry(
            question = "What is the difference between a proposal and a chat?",
            answer = "A proposal is a formal, considered expression of interest delivered to the person and their family — it uses one slot of your monthly quota. Chatting opens only after a proposal is mutually accepted, and conversations are expected to remain purposeful and dignified. Declined or unanswered proposals are returned to your quota each month.",
        ),
        FaqEntry(
            question = "What is the refund policy?",
            answer = "If a technical fault stopped you from using a paid membership, contact us within 7 days of payment for a full refund. After that, memberships can be paused instead of refunded — your remaining days are preserved until you resume. Verification badges and the free tier are always without charge.",
        ),
        FaqEntry(
            question = "Is Qabiltoo really free to use?",
            answer = "Yes — browsing, discovering profiles, sending proposals and earning verification badges are all free, forever. Paid memberships (Platinum, Diamond, Assisted and Unlimited) add chat, contact-detail unlocks, advanced filters, viewer visibility and matchmaking services. We never gate a profile's dignity behind a payment.",
        ),
        FaqEntry(
            question = "Which countries do you support?",
            answer = "Qabiltoo is built for the Indian Muslim community at home and abroad — India, the UAE, Saudi Arabia, the UK, the USA, Canada, Singapore and more. Families search by city and country, and NRI filters make cross-border matches practical. Support is available in English and Hindi, with Urdu on the way.",
        ),
        FaqEntry(
            question = "How do reports and moderation work?",
            answer = "Every profile has a discreet report option. Reports are reviewed by a human moderator within 24 hours; safety concerns are prioritised first. Our philosophy is gentle reminders before penalties — but fraud, harassment and fake profiles are removed permanently and immediately.",
        ),
        FaqEntry(
            question = "How is my data and privacy handled?",
            answer = "We do not sell, share or ad-target your personal data. Contact details stay masked until families choose to exchange them, photos are blurred until a mutual acceptance, and you can export or delete your entire profile at any time from settings. Your search is treated as an amanah — a trust.",
        ),
        FaqEntry(
            question = "How can we submit our success story?",
            answer = "Alhamdulillah — we love these. Once you are married, write to us through the contact form (choose 'Success story') with a modest photo and your nikah date. Our team verifies the basics with you, then publishes it with your permission. Stories encourage other families more than any feature we could build.",
        ),
    )

    private fun platinumFeatures(contacts: Int) = listOf(
        "Chat with Unlimited Members",
        "Unlock $contacts Contact Details",
        "Hide Unwanted Profiles",
        "Standard Search Filters",
    )

    private fun diamondFeatures(contacts: Int) = listOf(
        "Chat with Unlimited Members",
        "Unlock $contacts Contact Details",
        "Hide Unwanted Profiles",
        "All Advanced Search Filters",
        "See Who Viewed Your Profile",
        "Priority Placement in Search Results",
        "Profile Highlight Badge",
    )

    private fun assistedFeatures(contacts: Int) = diamondFeatures(contacts) + listOf(
        "Dedicated Relationship Manager",
        "Weekly Hand-Picked Match Suggestions",
        "Family Coordination and Call Support",
    )

    private val unlimitedFeatures = listOf(
        "Chat with Unlimited Members",
        "Unlock 200 Contact Details",
        "Hide Unwanted Profiles",
        "All Advanced Search Filters",
        "See Who Viewed Your Profile",
        "Top Priority Profile Visibility",
        "Verified Profile Badge",
        "3 Months Assisted Service Free (Relationship Manager, Weekly Matches, Family Coordination)",
    )

    val MEMBERSHIP_SECTIONS = listOf(
        MembershipSection(
            id = "3-months",
            title = "3 Months",
            caption = "A focused season of searching — ideal for getting started.",
            plans = listOf(
                MembershipPlan(
                    id = "silver-3m",
                    tier = "Silver",
                    name = "Platinum Plan (3 Months)",
                    shortName = "Platinum",
                    duration = "3 Months",
                    durationMonths = 3,
                    priceInr = 1299,
                    contactUnlocks = 30,
                    tagline = "The essentials for a sincere, modest search.",
                    features = platinumFeatures(30),
                ),
                MembershipPlan(
                    id = "gold-3m",
                    tier = "Gold",
                    name = "Diamond Plan (3 Months)",
                    shortName = "Diamond",
                    duration = "3 Months",
                    durationMonths = 3,
                    priceInr = 2499,
                    contactUnlocks = 50,
                    tagline = "Our most-loved path — full filters and full visibility.",
                    features = diamondFeatures(50),
                    popular = true,
                ),
                MembershipPlan(
                    id = "assisted-3m",
                    tier = "Assisted",
                    name = "Assisted Plan (3 Months)",
                    shortName = "Assisted",
                    duration = "3 Months",
                    durationMonths = 3,
                    priceInr = 6999,
                    contactUnlocks = 100,
                    tagline = "A dedicated relationship manager walks with your family.",
                    features = assistedFeatures(100),
                ),
            ),
        ),
        MembershipSection(
            id = "6-months",
            title = "6 Months",
            caption = "More time, a kinder monthly cost — for an unhurried search.",
            plans = listOf(
                MembershipPlan(
                    id = "silver-6m",
                    tier = "Silver",
                    name = "Platinum Plan (6 Months)",
                    shortName = "Platinum",
                    duration = "6 Months",
                    durationMonths = 6,
                    priceInr = 1999,
                    contactUnlocks = 60,
                    tagline = "Six months of essentials at a gentler price.",
                    features = platinumFeatures(60),
                ),
                MembershipPlan(
                    id = "gold-6m",
                    tier = "Gold",
                    name = "Diamond Plan (6 Months)",
                    shortName = "Diamond",
                    duration = "6 Months",
                    durationMonths = 6,
                    priceInr = 3799,
                    contactUnlocks = 120,
                    tagline = "Half a year with every Unlimited advantage.",
                    features = diamondFeatures(120),
                    popular = true,
                ),
                MembershipPlan(
                    id = "assisted-6m",
                    tier = "Assisted",
                    name = "Assisted Plan (6 Months)",
                    shortName = "Assisted",
                    duration = "6 Months",
                    durationMonths = 6,
                    priceInr = 11999,
                    contactUnlocks = 180,
                    tagline = "Six months of guided, family-coordinated matchmaking.",
                    features = assistedFeatures(180),
                ),
            ),
        ),
        MembershipSection(
            id = "unlimited",
            title = "Unlimited",
            caption = "One payment — valid until you find your match, insha'Allah.",
            plans = listOf(
                MembershipPlan(
                    id = "unlimited",
                    tier = "Unlimited",
                    name = "Unlimited Plan",
                    shortName = "Unlimited",
                    duration = "Valid Until You Find Your Match",
                    durationMonths = null,
                    priceInr = 9999,
                    contactUnlocks = 200,
                    tagline = "No expiry, no renewals — every Unlimited feature, plus 3 months of Assisted service free.",
                    features = unlimitedFeatures,
                    popular = true,
                ),
            ),
        ),
    )

    val BILLING_FAQS = listOf(
        FaqEntry(
            question = "Can I cancel my membership anytime?",
            answer = "Yes — absolutely. Cancel in two taps and your plan simply does not renew. You keep every feature until the end of the period you paid for, and your profile remains active on the free tier with its verification badges and trust score intact.",
        ),
        FaqEntry(
            question = "What is your refund policy?",
            answer = "If a technical issue prevented you from using your membership, contact us within 7 days of payment and we will refund it in full, no questions asked. We do not refund unused periods after 7 days, because profiles can pause instead — pause your membership and the remaining days are preserved.",
        ),
        FaqEntry(
            question = "What does 'Unlock Contact Details' mean?",
            answer = "Contact details (phone and family contact) stay private by default. Each unlock lets you reveal the contact details of one member you are genuinely interested in — the count depends on your plan (30 on Platinum 3 Months, up to 200 on the Unlimited Plan). Unlocks are only spent when you choose to reveal, and misuse is covered by our moderation policy.",
        ),
        FaqEntry(
            question = "Which plan should I choose?",
            answer = "Platinum covers the essentials — chat, contact unlocks and standard filters. Diamond is our most popular path: advanced filters, viewer visibility and a highlighted profile with priority placement. Assisted adds a dedicated relationship manager with weekly hand-picked matches and family coordination calls. And if you prefer to pay once and search without a deadline, the Unlimited plan is valid until you find your match, insha'Allah.",
        ),
        FaqEntry(
            question = "How is my family involved on paid plans?",
            answer = "Families are at the heart of Qabiltoo on every plan — proposals open respectful family-to-family conversations and guardian (wali) details are part of each profile. On the Assisted plans (and the 3 free Assisted months included with Unlimited), a dedicated relationship manager coordinates directly with your family through weekly calls.",
        ),
        FaqEntry(
            question = "Does the Unlimited plan have an expiry?",
            answer = "No. One payment of ₹9,999 and your membership stays active until you find your match — there is no expiry date and no renewal. It includes 200 contact unlocks plus 3 months of our Assisted service (relationship manager, weekly matches, family coordination) at no extra cost.",
        ),
    )

    val ABOUT_VALUES = listOf(
        ApproachPillar(
            title = "Family first",
            body = "Marriage joins two families, not two apps. Every feature — proposals, guardian dashboards, wali cards — is designed for families to decide together.",
        ),
        ApproachPillar(
            title = "Trust before growth",
            body = "We would rather verify a thousand profiles by hand than grow faster with fakes. Badges are earned through human review, never purchased.",
        ),
        ApproachPillar(
            title = "Halal by design",
            body = "No swipes, no casual prompts, no privacy traps. The product's mechanics themselves keep the search dignified — manners written into software.",
        ),
        ApproachPillar(
            title = "Dignity for every profile",
            body = "Divorced, widowed, late-married, reserved, or simply private — every seeker is treated with the same respect, modesty and warmth.",
        ),
    )

    val ABOUT_TEAM = listOf(
        TeamRoleInfo("Founder", "F", "Mumbai · product & vision"),
        TeamRoleInfo("CTO", "C", "Engineering & privacy"),
        TeamRoleInfo("Head of Trust", "T", "Verification & moderation"),
        TeamRoleInfo("Community Lead", "L", "Families & success stories"),
    )

    val CONTACT_TOPICS = listOf(
        "General question",
        "Verification",
        "Billing & membership",
        "Safety concern",
        "Success story",
    )

    val CONTACT_CARDS = listOf(
        ContactCardInfo("Email us", "care@qabiltoo.in", "For families & members alike"),
        ContactCardInfo("Mumbai office", "Bandra West, Mumbai 400050", "Visits by appointment"),
        ContactCardInfo("Response time", "Within 24 hours, insha'Allah", "Safety matters: within hours"),
    )

    val CHAT_ICEBREAKERS = listOf(
        "Assalamu Alaikum! How can our families arrange a brief introductory call?",
        "What does deen and family life look like for you day to day?",
        "Would your wali prefer a phone introduction this weekend?",
    )

    val REPORT_REASONS = listOf(
        "Disrespectful or un-Islamic language",
        "Suspected fake profile or impersonation",
        "Inappropriate photo or content",
        "Financial request or scam attempt",
        "Other safety concern",
    )
}
