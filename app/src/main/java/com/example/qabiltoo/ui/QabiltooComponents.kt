package com.example.qabiltoo.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.qabiltoo.MemberProfile
import com.example.qabiltoo.VerificationTier
import com.example.ui.theme.QabiltooGold
import com.example.ui.theme.TierBlueBg
import com.example.ui.theme.TierBlueFg
import com.example.ui.theme.TierGoldBg
import com.example.ui.theme.TierGoldFg
import com.example.ui.theme.TierGreenBg
import com.example.ui.theme.TierGreenFg
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

/**
 * Official Qabiltoo wordmark matching https://qabiltoo.vercel.app/:
 * "Qabilt" in display serif followed by the two interlocking pink (bride) & blue (groom) diamond rings.
 */
@Composable
fun QabiltooBrandWordmark(
    dark: Boolean = false,
    fontSize: TextUnit = 26.sp,
    modifier: Modifier = Modifier,
) {
    val textColor = if (dark) Color.White else MaterialTheme.colorScheme.primary
    val ringsHeight = (fontSize.value * 1.08f).dp
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Qabilt",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontSize = fontSize,
                lineHeight = fontSize,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp,
            ),
            color = textColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
        Image(
            painter = painterResource(id = R.drawable.ic_qabiltoo_rings_mark),
            contentDescription = stringResource(R.string.cd_brand_mark),
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(ringsHeight)
                .padding(bottom = 1.dp),
        )
    }
}

@Composable
fun IslamicGeometricPattern(
    modifier: Modifier = Modifier,
    lineColor: Color = QabiltooGold.copy(alpha = 0.20f),
) {
    Canvas(modifier = modifier) {
        val step = 52.dp.toPx()
        val radius = step * 0.36f
        val cols = (size.width / step).toInt() + 2
        val rows = (size.height / step).toInt() + 2

        for (r in 0..rows) {
            for (c in 0..cols) {
                val cx = c * step + if (r % 2 == 1) step / 2f else 0f
                val cy = r * step
                val path = Path()
                for (i in 0 until 8) {
                    val angle = (i * 45.0) * PI / 180.0
                    val rad = if (i % 2 == 0) radius else radius * 0.55f
                    val x = cx + (rad * cos(angle)).toFloat()
                    val y = cy + (rad * sin(angle)).toFloat()
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                path.close()
                drawPath(path = path, color = lineColor, style = Stroke(width = 1.dp.toPx()))
                drawCircle(color = lineColor, radius = 1.5.dp.toPx(), center = Offset(cx, cy))
            }
        }
    }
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

@Composable
fun PrivacyAvatarCard(
    profile: MemberProfile,
    photoUnlocked: Boolean,
    size: Dp = 74.dp,
    modifier: Modifier = Modifier,
) {
    val drawableRes = com.example.qabiltoo.QabiltooSeedMembers.profileDrawableRes(profile.photoKey)
    val brush = if (photoUnlocked) {
        Brush.linearGradient(
            colors = listOf(profile.avatarAccent, profile.avatarSecondary),
        )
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
        if (drawableRes != null) {
            androidx.compose.foundation.Image(
                painter = androidx.compose.ui.res.painterResource(id = drawableRes),
                contentDescription = if (photoUnlocked) {
                    "Portrait of ${profile.displayName}"
                } else {
                    stringResource(R.string.cd_locked_photo)
                },
                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (photoUnlocked) Modifier else Modifier.blur(14.dp),
                    ),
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
                            contentDescription = "Photo unlocked after mutual match",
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
