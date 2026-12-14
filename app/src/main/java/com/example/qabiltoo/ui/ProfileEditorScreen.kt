package com.example.qabiltoo.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.qabiltoo.QabiltooSeedMembers
import com.example.qabiltoo.QabiltooUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileEditorOverlay(
    uiState: QabiltooUiState,
    onClose: () -> Unit,
    onSave: (
        displayName: String,
        fullName: String,
        age: Int,
        gender: String,
        height: String,
        maritalStatus: String,
        onBehalfOf: String,
        city: String,
        state: String,
        profession: String,
        education: String,
        income: String,
        sect: String,
        religiousLevel: String,
        maslak: String,
        maslakOther: String,
        sectAndPractice: String,
        prayerHabit: String,
        quranLevel: String,
        hijabBeard: String,
        nikahTimeline: String,
        openToRelocate: Boolean,
        waliRelation: String,
        bio: String,
        partnerPreference: String,
        familySummary: String,
        phone: String,
        waliName: String,
        waliPhone: String,
        contactVisibility: String,
        includeWaliFromStart: Boolean,
    ) -> Unit,
    onDeleteAccount: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onClose)

    val existing = uiState.myProfile
    val contact = uiState.myPrivateContact
    val profileKey = existing?.id ?: "new_profile"
    val contactKey = contact?.updatedAt?.seconds ?: contact?.userId ?: "new_contact"
    val genderLocked = existing != null

    var fullName by rememberSaveable(profileKey) { mutableStateOf(existing?.fullName ?: existing?.displayName ?: "") }
    var ageText by rememberSaveable(profileKey) { mutableStateOf((existing?.age ?: 26).toString()) }
    var gender by rememberSaveable(profileKey) { mutableStateOf(existing?.gender ?: "female") }
    var height by rememberSaveable(profileKey) { mutableStateOf(existing?.height ?: "5 ft 6 in") }
    var maritalStatus by rememberSaveable(profileKey) { mutableStateOf(existing?.maritalStatus ?: "Never Married") }
    var onBehalfOf by rememberSaveable(profileKey) { mutableStateOf(existing?.onBehalfOf ?: "self") }

    val initialState = remember(profileKey) {
        val raw = existing?.state.orEmpty()
        when {
            raw.equals("Delhi", ignoreCase = true) -> "Delhi (NCT)"
            raw.isNotBlank() && raw in QabiltooSeedMembers.STATE_NAMES -> raw
            else -> "Telangana"
        }
    }
    var state by rememberSaveable(profileKey) { mutableStateOf(initialState) }
    var city by rememberSaveable(profileKey) { mutableStateOf(existing?.city?.ifBlank { "Hyderabad" } ?: "Hyderabad") }
    var profession by rememberSaveable(profileKey) { mutableStateOf(existing?.profession ?: "") }
    var education by rememberSaveable(profileKey) { mutableStateOf(existing?.education ?: "Bachelor") }
    var income by rememberSaveable(profileKey) { mutableStateOf(existing?.income ?: "₹10–15 LPA") }

    var sect by rememberSaveable(profileKey) { mutableStateOf(existing?.sect?.ifBlank { "Sunni" } ?: "Sunni") }
    var religiousLevel by rememberSaveable(profileKey) { mutableStateOf(existing?.religiousLevel?.ifBlank { "Practicing" } ?: "Practicing") }
    var maslak by rememberSaveable(profileKey) { mutableStateOf(existing?.maslak ?: "Deobandi") }
    var maslakOther by rememberSaveable(profileKey) { mutableStateOf(existing?.maslakOther ?: "") }
    var prayerHabit by rememberSaveable(profileKey) { mutableStateOf(existing?.prayerHabit ?: "5 times daily") }
    var quranLevel by rememberSaveable(profileKey) { mutableStateOf(existing?.quranLevel ?: "Reads regularly") }
    var hijabBeard by rememberSaveable(profileKey) { mutableStateOf(existing?.hijabBeard ?: "Yes, always") }
    var nikahTimeline by rememberSaveable(profileKey) { mutableStateOf(existing?.nikahTimeline ?: "Within 6–12 months") }
    var openToRelocate by rememberSaveable(profileKey) { mutableStateOf(existing?.openToRelocate ?: true) }
    var waliRelation by rememberSaveable(profileKey) { mutableStateOf(existing?.waliRelation ?: "Father") }
    var bio by rememberSaveable(profileKey) { mutableStateOf(existing?.bio ?: "") }
    var partnerPreference by rememberSaveable(profileKey) { mutableStateOf(existing?.partnerPreference ?: "") }
    var familySummary by rememberSaveable(profileKey) { mutableStateOf(existing?.familySummary ?: "") }

    var phone by rememberSaveable(contactKey) { mutableStateOf(contact?.phone ?: "") }
    var waliName by rememberSaveable(contactKey) { mutableStateOf(contact?.waliName ?: "") }
    var waliPhone by rememberSaveable(contactKey) { mutableStateOf(contact?.waliPhone ?: "") }
    var contactVisibility by rememberSaveable(contactKey) {
        mutableStateOf(contact?.contactVisibility ?: existing?.contactVisibility ?: "after_accept")
    }
    var includeWali by rememberSaveable(contactKey) { mutableStateOf(contact?.includeWaliFromStart ?: true) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val availableCities = remember(state) { QabiltooSeedMembers.citiesForState(state) }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Qabiltoo Account?") },
            text = {
                Text(
                    "This permanently removes your public directory card, private contact details, and signs you out. You can rejoin anytime.",
                    style = MaterialTheme.typography.bodySmall,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteAccount()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_delete_account_button"),
                ) {
                    Text("Delete Account")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            },
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Filled.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(
                    text = if (existing == null) "Create Your Profile" else "Edit Profile & Privacy",
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(
                onClick = onClose,
                modifier = Modifier.testTag("profile_editor_close"),
            ) {
                Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.cd_close))
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Section 1: Basic Information
            EditorSectionHeader("1. Basic Information")

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FilterChip(
                    selected = onBehalfOf == "self",
                    onClick = { onBehalfOf = "self" },
                    label = { Text("For Myself") },
                )
                FilterChip(
                    selected = onBehalfOf == "family",
                    onClick = { onBehalfOf = "family" },
                    label = { Text("On Behalf of Family") },
                )
            }

            if (genderLocked) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Profile Role: ${if (gender == "female") "Bride (Female)" else "Groom (Male)"} — locked after registration for community integrity.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    FilterChip(
                        selected = gender == "female",
                        onClick = { gender = "female" },
                        label = { Text("Bride (Female)") },
                    )
                    FilterChip(
                        selected = gender == "male",
                        onClick = { gender = "male" },
                        label = { Text("Groom (Male)") },
                    )
                }
            }

            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = { Text("Full Name (masked publicly as ${QabiltooSeedMembers.maskDisplayName(fullName.ifBlank { "Ayesha Siddiqui" })})") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("editor_name_input"),
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = ageText,
                    onValueChange = { ageText = it.filter { c -> c.isDigit() }.take(2) },
                    label = { Text("Age (18–75)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(0.75f),
                )
                OutlinedTextField(
                    value = height,
                    onValueChange = { height = it },
                    label = { Text("Height") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1.25f),
                )
            }

            Text(text = "Quick Height", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(QabiltooSeedMembers.HEIGHTS) { h ->
                    FilterChip(
                        selected = height == h,
                        onClick = { height = h },
                        label = { Text(h) },
                    )
                }
            }

            Text(text = "Marital Status", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(QabiltooSeedMembers.MARITAL_STATUSES) { status ->
                    FilterChip(
                        selected = maritalStatus == status,
                        onClick = { maritalStatus = status },
                        label = { Text(status) },
                    )
                }
            }

            Text(text = "State / Region (India & NRI)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(QabiltooSeedMembers.STATE_NAMES) { st ->
                    FilterChip(
                        selected = state == st,
                        onClick = {
                            state = st
                            val cities = QabiltooSeedMembers.citiesForState(st)
                            if (cities.isNotEmpty() && city !in cities) {
                                city = cities.first()
                            }
                        },
                        label = { Text(st) },
                    )
                }
            }

            if (availableCities.isNotEmpty()) {
                Text(text = "City in $state", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(availableCities) { c ->
                        FilterChip(
                            selected = city.equals(c, ignoreCase = true),
                            onClick = { city = c },
                            label = { Text(c) },
                        )
                    }
                }
            }

            OutlinedTextField(
                value = city,
                onValueChange = { city = it },
                label = { Text("City / Town") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            // Section 2: Religious & Deen Profile
            EditorSectionHeader("2. Faith, Maslak & Practice")

            Text(text = "Sect", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(QabiltooSeedMembers.SECTS) { opt ->
                    FilterChip(
                        selected = sect == opt,
                        onClick = { sect = opt },
                        label = { Text(opt) },
                    )
                }
            }

            Text(text = "Religious Level", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(QabiltooSeedMembers.RELIGIOUS_LEVELS) { lvl ->
                    FilterChip(
                        selected = religiousLevel == lvl,
                        onClick = { religiousLevel = lvl },
                        label = { Text(lvl) },
                    )
                }
            }

            Text(text = "Maslak / School of Thought", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(QabiltooSeedMembers.MASLAK_OPTIONS) { m ->
                    FilterChip(
                        selected = maslak == m,
                        onClick = { maslak = m },
                        label = { Text(m) },
                    )
                }
            }
            if (maslak == "Other") {
                OutlinedTextField(
                    value = maslakOther,
                    onValueChange = { maslakOther = it.take(80) },
                    label = { Text("Specify Maslak / Tradition") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Text(text = "Namaz Commitment", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(QabiltooSeedMembers.NAMAZ_OPTIONS) { n ->
                    FilterChip(
                        selected = prayerHabit.contains(n, ignoreCase = true) || prayerHabit == n,
                        onClick = { prayerHabit = n },
                        label = { Text(n) },
                    )
                }
            }

            Text(text = "Quran Level", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(QabiltooSeedMembers.QURAN_LEVELS) { q ->
                    FilterChip(
                        selected = quranLevel == q,
                        onClick = { quranLevel = q },
                        label = { Text(q) },
                    )
                }
            }

            if (gender == "female") {
                Text(text = "Hijab / Modesty", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(QabiltooSeedMembers.HIJAB_OPTIONS) { h ->
                        FilterChip(
                            selected = hijabBeard == h,
                            onClick = { hijabBeard = h },
                            label = { Text(h) },
                        )
                    }
                }
            }

            // Section 3: Education, Career & Family
            EditorSectionHeader("3. Education, Career & Family")

            Text(text = "Education Level", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(QabiltooSeedMembers.EDUCATION_LEVELS) { edu ->
                    FilterChip(
                        selected = education == edu,
                        onClick = { education = edu },
                        label = { Text(edu) },
                    )
                }
            }
            OutlinedTextField(
                value = education,
                onValueChange = { education = it },
                label = { Text("Education / Degree Details") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = profession,
                onValueChange = { profession = it },
                label = { Text("Profession / Occupation") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            Text(text = "Annual Income Bracket", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(QabiltooSeedMembers.INCOME_BRACKETS) { inc ->
                    FilterChip(
                        selected = income == inc,
                        onClick = { income = inc },
                        label = { Text(inc) },
                    )
                }
            }

            Text(text = "Nikah Timeline", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(QabiltooSeedMembers.NIKAH_TIMELINES) { tl ->
                    FilterChip(
                        selected = nikahTimeline == tl,
                        onClick = { nikahTimeline = tl },
                        label = { Text(tl) },
                    )
                }
            }

            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it },
                label = { Text("About You (help families know you)") },
                minLines = 3,
                maxLines = 4,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = partnerPreference,
                onValueChange = { partnerPreference = it },
                label = { Text("What I'm Looking For (Partner Preference)") },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = familySummary,
                onValueChange = { familySummary = it },
                label = { Text("Family Background") },
                minLines = 2,
                maxLines = 3,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Open to relocate",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                Switch(checked = openToRelocate, onCheckedChange = { openToRelocate = it })
            }

            // Section 4: Wali & Contact Privacy
            EditorSectionHeader("4. Wali Guardian & Contact Privacy")

            Text(text = "Wali / Guardian Relation", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(QabiltooSeedMembers.WALI_RELATIONS) { rel ->
                    FilterChip(
                        selected = waliRelation == rel,
                        onClick = { waliRelation = rel },
                        label = { Text(rel) },
                    )
                }
            }

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Private Mobile Number") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = waliName,
                onValueChange = { waliName = it },
                label = { Text("Wali / Guardian Name") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = waliPhone,
                onValueChange = { waliPhone = it },
                label = { Text("Wali / Guardian Phone (Masked on Profile)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            Text(
                text = "Who can see your contact details?",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 4.dp),
            )
            QabiltooSeedMembers.CONTACT_VISIBILITY_OPTIONS.forEach { opt ->
                val selected = contactVisibility == opt.value
                Surface(
                    color = if (selected) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
                    border = BorderStroke(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { contactVisibility = opt.value },
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        RadioButton(selected = selected, onClick = { contactVisibility = opt.value })
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = opt.label, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = opt.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Include Wali from initial intro",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                Switch(checked = includeWali, onCheckedChange = { includeWali = it })
            }

            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = { showDeleteConfirm = true },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("editor_delete_account_button"),
            ) {
                Icon(Icons.Filled.DeleteOutline, contentDescription = null)
                Spacer(modifier = Modifier.padding(4.dp))
                Text("Delete My Account")
            }
        }

        Button(
            onClick = {
                val cleanFull = fullName.trim().ifBlank { "Member" }
                val masked = QabiltooSeedMembers.maskDisplayName(cleanFull)
                val normalizedState = if (state == "Delhi (NCT)") "Delhi" else state
                val combinedSect = "$sect • $religiousLevel"
                onSave(
                    masked,
                    cleanFull,
                    ageText.toIntOrNull()?.coerceIn(18, 75) ?: 26,
                    gender,
                    height.ifBlank { "5 ft 6 in" },
                    maritalStatus,
                    onBehalfOf,
                    city.trim().ifBlank { "Hyderabad" },
                    normalizedState,
                    profession.trim().ifBlank { "Professional" },
                    education.trim().ifBlank { "Bachelor" },
                    income,
                    sect,
                    religiousLevel,
                    maslak,
                    if (maslak == "Other") maslakOther.trim() else "",
                    combinedSect,
                    prayerHabit.ifBlank { "5 times daily" },
                    quranLevel.ifBlank { "Reads regularly" },
                    if (gender == "female") hijabBeard else "",
                    nikahTimeline.ifBlank { "Within 6–12 months" },
                    openToRelocate,
                    waliRelation.ifBlank { "Father" },
                    bio.trim().ifBlank { "Seeking a sincere, family-oriented nikah rooted in faith." },
                    partnerPreference.trim(),
                    familySummary.trim().ifBlank { "Respectful Muslim family welcoming serious introductions." },
                    phone.trim(),
                    waliName.trim(),
                    waliPhone.trim(),
                    contactVisibility,
                    includeWali,
                )
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("editor_save_button"),
        ) {
            Text("Save to Cloud Firestore")
        }
    }
}

@Composable
private fun EditorSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 4.dp),
    )
}
