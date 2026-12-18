package com.example.qabiltoo.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Diversity3
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.qabiltoo.CountryLocation
import com.example.qabiltoo.MemberProfile
import com.example.qabiltoo.ProfileCreatedBy
import com.example.qabiltoo.VerificationTier
import com.example.qabiltoo.WorldLocationData
import com.example.qabiltoo.data.PhotoEncodingHelper
import com.example.ui.theme.QabiltooEmerald
import com.example.ui.theme.QabiltooEmeraldDeep
import com.example.ui.theme.QabiltooGold
import com.example.ui.theme.TierBlueBg
import com.example.ui.theme.TierBlueFg
import com.example.ui.theme.TierGoldBg
import com.example.ui.theme.TierGoldFg
import com.example.ui.theme.TierGreenBg
import com.example.ui.theme.TierGreenFg
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Official Qabiltoo wordmark:
 * Full unclipped "Qabiltoo" wordmark in display serif paired with the interlocking bride & groom rings mark
 * with safe vertical/horizontal padding so the top diamond never clips at any size.
 */
@Composable
fun QabiltooBrandWordmark(
    dark: Boolean = false,
    fontSize: TextUnit = 26.sp,
    modifier: Modifier = Modifier,
) {
    val textColor = if (dark) Color.White else MaterialTheme.colorScheme.primary
    val ringsHeight = (fontSize.value * 1.24f).dp.coerceAtLeast(24.dp)
    val safeLineHeight = fontSize * 1.25f
    Row(
        modifier = modifier.padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Text(
            text = "Qabiltoo",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontSize = fontSize,
                lineHeight = safeLineHeight,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.4).sp,
            ),
            color = textColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Visible,
        )
        Image(
            painter = painterResource(id = R.drawable.ic_qabiltoo_rings_mark),
            contentDescription = stringResource(R.string.cd_brand_mark),
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(ringsHeight)
                .padding(2.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileManagementBadge(
    createdBy: ProfileCreatedBy,
    darkSurface: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val tooltipState = rememberTooltipState(isPersistent = false)
    val isFamily = createdBy.isFamilyManaged
    val icon = if (isFamily) Icons.Filled.Diversity3 else Icons.Filled.Person
    val bg = when {
        darkSurface && isFamily -> QabiltooGold.copy(alpha = 0.24f)
        darkSurface -> Color.White.copy(alpha = 0.16f)
        isFamily -> QabiltooGold.copy(alpha = 0.16f)
        else -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f)
    }
    val fg = when {
        darkSurface -> Color.White
        isFamily -> TierGoldFg
        else -> MaterialTheme.colorScheme.onSecondaryContainer
    }
    val borderCol = when {
        darkSurface && isFamily -> QabiltooGold.copy(alpha = 0.65f)
        darkSurface -> Color.White.copy(alpha = 0.28f)
        isFamily -> QabiltooGold.copy(alpha = 0.45f)
        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
    }

    TooltipBox(
        positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
        tooltip = {
            PlainTooltip {
                Text(createdBy.tooltipText)
            }
        },
        state = tooltipState,
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(999.dp))
                .clickable(
                    onClickLabel = createdBy.tooltipText,
                    onClick = { scope.launch { tooltipState.show() } },
                )
                .testTag("profile_management_badge_${createdBy.name.lowercase()}"),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                color = bg,
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.dp, borderCol),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = createdBy.tooltipText,
                        tint = if (darkSurface && isFamily) QabiltooGold else fg,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = createdBy.badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = fg,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/**
 * Optimized Islamic geometric pattern using drawWithCache so star paths and center dots
 * are built once per container size instead of allocating dozens of Path objects every frame.
 */
@Composable
fun IslamicGeometricPattern(
    modifier: Modifier = Modifier,
    lineColor: Color = QabiltooGold.copy(alpha = 0.20f),
) {
    Box(
        modifier = modifier.drawWithCache {
            val step = 56.dp.toPx()
            val radius = step * 0.35f
            val strokeWidth = 1.dp.toPx()
            val dotRadius = 1.4.dp.toPx()
            val cols = (size.width / step).toInt() + 1
            val rows = (size.height / step).toInt() + 1

            val combinedPath = Path()
            val centers = ArrayList<Offset>((rows + 1) * (cols + 1))

            for (r in 0..rows) {
                for (c in 0..cols) {
                    val cx = c * step + if (r % 2 == 1) step / 2f else 0f
                    val cy = r * step
                    centers.add(Offset(cx, cy))
                    for (i in 0 until 8) {
                        val angle = (i * 45.0) * PI / 180.0
                        val rad = if (i % 2 == 0) radius else radius * 0.55f
                        val x = cx + (rad * cos(angle)).toFloat()
                        val y = cy + (rad * sin(angle)).toFloat()
                        if (i == 0) combinedPath.moveTo(x, y) else combinedPath.lineTo(x, y)
                    }
                    combinedPath.close()
                }
            }
            val stroke = Stroke(width = strokeWidth)

            onDrawBehind {
                drawPath(path = combinedPath, color = lineColor, style = stroke)
                centers.forEach { pt ->
                    drawCircle(color = lineColor, radius = dotRadius, center = pt)
                }
            }
        },
    )
}

@Composable
fun VerificationBadgeChip(
    tier: VerificationTier,
    modifier: Modifier = Modifier,
) {
    val (bg, fg, icon) = when (tier) {
        VerificationTier.BLUE -> Triple(TierBlueBg, TierBlueFg, Icons.Filled.Verified)
        VerificationTier.GREEN -> Triple(TierGreenBg, TierGreenFg, Icons.Filled.Shield)
        VerificationTier.GOLD -> Triple(TierGoldBg, TierGoldFg, Icons.Filled.WorkspacePremium)
    }
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, fg.copy(alpha = 0.22f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = stringResource(R.string.cd_verified_badge),
                tint = fg,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = tier.label,
                style = MaterialTheme.typography.labelSmall,
                color = fg,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun TrustScorePill(
    score: Int,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
        shape = RoundedCornerShape(999.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(13.dp),
            )
            Text(
                text = "Trust $score",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Renders any member photo source — base64 data URI, content URI, HTTPS URL, or bundled drawable —
 * asynchronously off the main thread via Coil with a remembered ImageRequest and stable RAM cache key.
 */
@Composable
fun MemberPhotoImage(
    photoSource: String?,
    fallbackDrawableRes: Int? = null,
    contentDescription: String,
    blurred: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val isDataUri = remember(photoSource) { photoSource?.startsWith("data:image/") == true }
    val decodedBytes by produceState<ByteArray?>(
        initialValue = PhotoEncodingHelper.peekCachedBytes(photoSource),
        key1 = photoSource,
    ) {
        value = if (photoSource != null && isDataUri) {
            PhotoEncodingHelper.peekCachedBytes(photoSource)
                ?: PhotoEncodingHelper.decodeDataUriAsync(photoSource)
        } else {
            null
        }
    }
    val imageModel: Any? = when {
        decodedBytes != null -> decodedBytes
        !photoSource.isNullOrBlank() && !isDataUri -> photoSource
        fallbackDrawableRes != null -> fallbackDrawableRes
        else -> null
    }
    val cacheKey: String? = remember(photoSource, fallbackDrawableRes) {
        when {
            !photoSource.isNullOrBlank() && photoSource.startsWith("data:image/") ->
                PhotoEncodingHelper.cacheKeyForDataUri(photoSource)
            !photoSource.isNullOrBlank() -> photoSource
            fallbackDrawableRes != null -> "drawable_$fallbackDrawableRes"
            else -> null
        }
    }
    if (imageModel != null) {
        val request = remember(context, imageModel, cacheKey) {
            ImageRequest.Builder(context)
                .data(imageModel)
                .apply {
                    if (cacheKey != null) memoryCacheKey(cacheKey)
                    if (decodedBytes == null && fallbackDrawableRes == null) {
                        crossfade(120)
                    } else {
                        crossfade(false)
                    }
                }
                .build()
        }
        AsyncImage(
            model = request,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier.then(if (blurred) Modifier.blur(16.dp) else Modifier),
        )
    }
}

/**
 * Decodes large bundled drawable artwork (e.g. hero banners and couple photos) asynchronously off
 * the main thread via Coil with exact-size downsampling and RAM caching so startup frames never stall.
 */
@Composable
fun AsyncDrawableImage(
    drawableRes: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val context = LocalContext.current
    val request = remember(context, drawableRes) {
        ImageRequest.Builder(context)
            .data(drawableRes)
            .memoryCacheKey("drawable_$drawableRes")
            .crossfade(false)
            .build()
    }
    AsyncImage(
        model = request,
        contentDescription = contentDescription,
        contentScale = contentScale,
        modifier = modifier,
    )
}

@Composable
fun PrivacyAvatarCard(
    profile: MemberProfile,
    photoUnlocked: Boolean,
    size: Dp = 74.dp,
    modifier: Modifier = Modifier,
) {
    val primaryUploaded = profile.photoGallery.firstOrNull()
    val drawableRes = com.example.qabiltoo.QabiltooSeedMembers.profileDrawableRes(profile.photoKey)
    val hasVisual = !primaryUploaded.isNullOrBlank() || drawableRes != null

    val brush = if (photoUnlocked) {
        Brush.linearGradient(colors = listOf(profile.avatarAccent, profile.avatarSecondary))
    } else {
        Brush.linearGradient(
            colors = listOf(
                profile.avatarAccent.copy(alpha = 0.85f),
                profile.avatarAccent.copy(alpha = 0.62f),
            ),
        )
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(18.dp))
            .background(brush)
            .border(
                width = 1.5.dp,
                color = if (photoUnlocked) QabiltooGold else QabiltooGold.copy(alpha = 0.45f),
                shape = RoundedCornerShape(18.dp),
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (hasVisual) {
            MemberPhotoImage(
                photoSource = primaryUploaded,
                fallbackDrawableRes = drawableRes,
                contentDescription = if (photoUnlocked) {
                    "Portrait of ${profile.displayName}"
                } else {
                    stringResource(R.string.cd_locked_photo)
                },
                blurred = !photoUnlocked,
                modifier = Modifier.fillMaxSize(),
            )
            if (!photoUnlocked) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF072B24).copy(alpha = 0.48f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        color = QabiltooGold.copy(alpha = 0.28f),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, QabiltooGold.copy(alpha = 0.75f)),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = stringResource(R.string.cd_locked_photo),
                            tint = QabiltooGold,
                            modifier = Modifier
                                .padding(7.dp)
                                .size(16.dp),
                        )
                    }
                }
            } else {
                Surface(
                    color = Color.Black.copy(alpha = 0.36f),
                    shape = CircleShape,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.LockOpen,
                        contentDescription = "Photo unlocked",
                        tint = QabiltooGold,
                        modifier = Modifier
                            .padding(4.dp)
                            .size(12.dp),
                    )
                }
            }
        } else {
            IslamicGeometricPattern(
                modifier = Modifier.fillMaxSize(),
                lineColor = Color.White.copy(alpha = if (photoUnlocked) 0.18f else 0.12f),
            )
            if (photoUnlocked) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = profile.initials,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Surface(
                        color = Color.White.copy(alpha = 0.22f),
                        shape = CircleShape,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LockOpen,
                            contentDescription = "Photo unlocked",
                            tint = Color.White,
                            modifier = Modifier
                                .padding(3.dp)
                                .size(12.dp),
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF072B24).copy(alpha = 0.42f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            color = QabiltooGold.copy(alpha = 0.24f),
                            shape = CircleShape,
                            border = BorderStroke(1.dp, QabiltooGold.copy(alpha = 0.65f)),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = stringResource(R.string.cd_locked_photo),
                                tint = QabiltooGold,
                                modifier = Modifier
                                    .padding(7.dp)
                                    .size(18.dp),
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = profile.initials,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.9f),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Reusable "Call for Guidance" card giving members instant one-tap access
 * to Qabiltoo support (6398199363) via Android's zero-permission ACTION_DIAL intent.
 */
@Composable
fun CallForGuidanceCard(
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val context = LocalContext.current
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = QabiltooEmeraldDeep),
        border = BorderStroke(1.dp, QabiltooGold.copy(alpha = 0.45f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = if (compact) 12.dp else 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                color = QabiltooGold.copy(alpha = 0.22f),
                shape = CircleShape,
                border = BorderStroke(1.dp, QabiltooGold.copy(alpha = 0.6f)),
            ) {
                Icon(
                    imageVector = Icons.Filled.SupportAgent,
                    contentDescription = "Call for Guidance",
                    tint = QabiltooGold,
                    modifier = Modifier
                        .padding(10.dp)
                        .size(22.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = "Call for Guidance",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
                Text(
                    text = "Qabiltoo Support • ${WorldLocationData.GUIDANCE_PHONE_DISPLAY}",
                    style = MaterialTheme.typography.bodySmall,
                    color = QabiltooGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!compact) {
                    Text(
                        text = "Need help with profile creation, Rishta guidance, or Unlimited plans?",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.85f),
                    )
                }
            }
            Button(
                onClick = { WorldLocationData.openDialer(context, WorldLocationData.GUIDANCE_PHONE_E164) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = QabiltooGold,
                    contentColor = Color(0xFF1A1404),
                ),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("call_for_guidance_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Call,
                    contentDescription = "Call Qabiltoo Guidance",
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Call",
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}

/**
 * Searchable Country Calling Code Picker button (+91, +971, +966, etc.)
 */
@Composable
fun CountryCodePickerButton(
    selectedDialCode: String,
    onSelectCountry: (CountryLocation) -> Unit,
    modifier: Modifier = Modifier,
    testTagName: String = "country_code_picker",
) {
    var showDialog by remember { mutableStateOf(false) }
    val current = remember(selectedDialCode) { WorldLocationData.countryForDialCode(selectedDialCode) }

    OutlinedButton(
        onClick = { showDialog = true },
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
        modifier = modifier
            .heightIn(min = 56.dp)
            .testTag(testTagName),
    ) {
        Text(
            text = current.shortCallingLabel,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false,
        )
        Icon(
            imageVector = Icons.Filled.KeyboardArrowDown,
            contentDescription = "Select country code",
            modifier = Modifier.size(18.dp),
        )
    }

    if (showDialog) {
        var search by remember { mutableStateOf("") }
        val filtered = remember(search) { WorldLocationData.searchCountries(search) }
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Select Country Code") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        placeholder = { Text("Search country or code (+971, UAE...)") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 320.dp),
                    ) {
                        items(filtered, key = { "${it.isoCode}_${it.dialCode}" }) { country ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onSelectCountry(country)
                                        showDialog = false
                                    }
                                    .padding(horizontal = 6.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "${country.flag}  ${country.name}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = country.dialCode,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = QabiltooEmerald,
                                )
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDialog = false }) { Text("Close") }
            },
        )
    }
}

/**
 * Searchable Picker Field for Countries, States/Regions, and Cities.
 */
@Composable
fun SearchableLocationField(
    label: String,
    value: String,
    options: List<String>,
    placeholder: String = "Tap to select",
    allowCustomEntry: Boolean = true,
    onSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    testTagName: String = "searchable_location_field",
) {
    var open by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { open = true }
            .testTag(testTagName),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = value.ifBlank { placeholder },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (value.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = Icons.Filled.KeyboardArrowDown,
                contentDescription = "Choose $label",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }

    if (open) {
        var query by remember { mutableStateOf("") }
        val filtered = remember(query, options) {
            if (query.isBlank()) options
            else options.filter { it.contains(query.trim(), ignoreCase = true) }
        }
        AlertDialog(
            onDismissRequest = { open = false },
            title = { Text("Select $label") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("Search $label...") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 320.dp),
                    ) {
                        items(filtered, key = { it }) { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onSelected(item)
                                        open = false
                                    }
                                    .padding(horizontal = 6.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = item,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (item.equals(value, ignoreCase = true)) FontWeight.Bold else FontWeight.Normal,
                                    color = if (item.equals(value, ignoreCase = true)) QabiltooEmerald else MaterialTheme.colorScheme.onSurface,
                                )
                                if (item.equals(value, ignoreCase = true)) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = "Selected",
                                        tint = QabiltooEmerald,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        }
                        if (allowCustomEntry && query.trim().length >= 2 && filtered.none { it.equals(query.trim(), ignoreCase = true) }) {
                            item {
                                TextButton(
                                    onClick = {
                                        onSelected(query.trim())
                                        open = false
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text("Use \"${query.trim()}\"")
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { open = false }) { Text("Close") }
            },
        )
    }
}

/**
 * Multi-photo uploader (2-3 photos) using zero-permission Android Photo Picker
 * with live thumbnails, removal, and Photo Privacy controls.
 */
@Composable
fun MultiPhotoGalleryManager(
    photos: List<String>,
    photoPrivacy: String,
    onPhotosChange: (List<String>) -> Unit,
    onPrivacyChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isProcessing by remember { mutableStateOf(false) }

    val multiPhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 3),
    ) { uris ->
        if (uris.isEmpty()) return@rememberLauncherForActivityResult
        scope.launch {
            isProcessing = true
            try {
                val encoded = coroutineScope {
                    uris.take(3).map { uri ->
                        async(Dispatchers.IO) {
                            PhotoEncodingHelper.encodeUriToDataUri(context, uri)
                        }
                    }.awaitAll().filterNotNull()
                }
                val merged = (photos + encoded).take(3)
                onPhotosChange(merged)
            } finally {
                isProcessing = false
            }
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Profile Photos (${photos.size}/3)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Upload 2–3 clear, modest photos. Your privacy setting controls who sees them.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (isProcessing) {
                CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            for (slot in 0 until 3) {
                val photoData = photos.getOrNull(slot)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(0.85f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                        .border(
                            width = 1.dp,
                            color = if (photoData != null) QabiltooEmerald else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(14.dp),
                        )
                        .clickable {
                            multiPhotoLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                            )
                        }
                        .testTag("photo_slot_$slot"),
                    contentAlignment = Alignment.Center,
                ) {
                    if (photoData != null) {
                        MemberPhotoImage(
                            photoSource = photoData,
                            contentDescription = "Uploaded profile photo ${slot + 1}",
                            modifier = Modifier.fillMaxSize(),
                        )
                        IconButton(
                            onClick = {
                                onPhotosChange(photos.filterIndexed { index, _ -> index != slot })
                            },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .testTag("remove_photo_$slot"),
                        ) {
                            Surface(
                                color = Color.Black.copy(alpha = 0.6f),
                                shape = CircleShape,
                                modifier = Modifier.size(28.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Remove photo ${slot + 1}",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }
                        if (slot == 0) {
                            Surface(
                                color = QabiltooEmerald.copy(alpha = 0.88f),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(6.dp),
                            ) {
                                Text(
                                    text = "Main",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                        }
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AddAPhoto,
                                contentDescription = "Add photo ${slot + 1}",
                                tint = QabiltooEmerald,
                                modifier = Modifier.size(24.dp),
                            )
                            Text(
                                text = "Photo ${slot + 1}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        OutlinedButton(
            onClick = {
                multiPhotoLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                )
            },
            enabled = !isProcessing,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("upload_multiple_photos_button"),
        ) {
            Icon(Icons.Filled.AddAPhoto, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(if (photos.isEmpty()) "Select 2–3 Profile Photos" else "Add / Replace Photos (${photos.size}/3)")
        }

        Text(
            text = "Photo Privacy Control",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
        )
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            WorldLocationData.PHOTO_PRIVACY_OPTIONS.forEach { (code, label) ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (photoPrivacy == code) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else Color.Transparent,
                    border = BorderStroke(
                        1.dp,
                        if (photoPrivacy == code) QabiltooEmerald else MaterialTheme.colorScheme.outlineVariant,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onPrivacyChange(code) }
                        .testTag("photo_privacy_$code"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = photoPrivacy == code,
                            onClick = { onPrivacyChange(code) },
                        )
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SampleDataBanner(
    text: String = "Interactive Android preview • Sample profiles & metrics shown for demonstration",
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
