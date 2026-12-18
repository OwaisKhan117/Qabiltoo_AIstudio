package com.example.qabiltoo.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.ui.theme.QabiltooEmerald
import com.example.ui.theme.QabiltooEmeraldDeep
import com.example.ui.theme.QabiltooGold
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class Particle3D(
    val vx: Float,
    val vy: Float,
    val vz: Float,
    val baseRadius: Float,
    val isGold: Boolean,
    val phaseOffset: Float,
)

private val CELEBRATION_PARTICLES_3D: List<Particle3D> = List(28) { idx ->
    val azimuth = (idx * 137.508) * PI / 180.0
    val elevation = ((idx % 7) - 3) * 0.24
    val speed = 0.58f + (idx % 5) * 0.14f
    Particle3D(
        vx = (cos(azimuth) * cos(elevation) * speed).toFloat(),
        vy = (sin(azimuth) * cos(elevation) * speed).toFloat(),
        vz = (sin(elevation) * speed).toFloat(),
        baseRadius = 3.2f + (idx % 4) * 1.4f,
        isGold = idx % 3 != 0,
        phaseOffset = (idx % 6) * 0.08f,
    )
}

/**
 * Interactive GPU-accelerated 3D Home showcase displaying Qabiltoo's sculpted 3D nikah rings
 * artwork with real-time 3D perspective tilt (touch drag + gentle ambient float),
 * 3D-projected orbital golden halos, specular glass glint, and layered depth parallax.
 * All animation states are read strictly inside graphicsLayer and Canvas draw lambdas so
 * Compose performs zero recompositions per animation frame.
 */
@Composable
fun Home3DShowcaseCard(
    onExploreClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current.density
    val infiniteTransition = rememberInfiniteTransition(label = "home_3d_stage")

    val ambientPhaseState = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "ambient_phase",
    )
    val shimmerSweepState = infiniteTransition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shimmer_sweep",
    )

    var targetTiltX by remember { mutableFloatStateOf(0f) }
    var targetTiltY by remember { mutableFloatStateOf(0f) }

    val smoothTiltXState = animateFloatAsState(
        targetValue = targetTiltX,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow,
        ),
        label = "tilt_x",
    )
    val smoothTiltYState = animateFloatAsState(
        targetValue = targetTiltY,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow,
        ),
        label = "tilt_y",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(164.dp)
            .testTag("home_3d_showcase_card")
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        targetTiltX = 0f
                        targetTiltY = 0f
                    },
                    onDragCancel = {
                        targetTiltX = 0f
                        targetTiltY = 0f
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        targetTiltY = (targetTiltY + dragAmount.x * 0.14f).coerceIn(-14f, 14f)
                        targetTiltX = (targetTiltX - dragAmount.y * 0.14f).coerceIn(-12f, 12f)
                    },
                )
            }
            .graphicsLayer {
                val phase = ambientPhaseState.value
                rotationX = (smoothTiltXState.value + sin(phase) * 3.2f).coerceIn(-16f, 16f)
                rotationY = (smoothTiltYState.value + cos(phase) * 4.5f).coerceIn(-18f, 18f)
                cameraDistance = 12f * density
                shadowElevation = 18f
                shape = RoundedCornerShape(24.dp)
                clip = true
            }
            .background(QabiltooEmeraldDeep)
            .clickable(onClick = onExploreClick),
    ) {
        // Layer 1 (Backplate): Async-decoded 3D luxury rings render with subtle depth parallax
        AsyncDrawableImage(
            drawableRes = R.drawable.img_home_3d_rings_1797352370616,
            contentDescription = "3D Nikah Rings Showcase",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val phase = ambientPhaseState.value
                    val rotX = (smoothTiltXState.value + sin(phase) * 3.2f).coerceIn(-16f, 16f)
                    val rotY = (smoothTiltYState.value + cos(phase) * 4.5f).coerceIn(-18f, 18f)
                    scaleX = 1.12f
                    scaleY = 1.12f
                    translationX = -rotY * 1.4f
                    translationY = rotX * 1.1f
                },
        )

        // Atmospheric readability vignette
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0.0f to QabiltooEmeraldDeep.copy(alpha = 0.84f),
                        0.52f to QabiltooEmeraldDeep.copy(alpha = 0.34f),
                        1.0f to QabiltooEmeraldDeep.copy(alpha = 0.22f),
                    ),
                ),
        )

        // Layer 2 (Mid-depth GPU 3D Canvas): Tilted 3D golden orbit halo + glass specular glint
        Canvas(modifier = Modifier.fillMaxSize()) {
            val phase = ambientPhaseState.value
            val rotX = (smoothTiltXState.value + sin(phase) * 3.2f).coerceIn(-16f, 16f)
            val rotY = (smoothTiltYState.value + cos(phase) * 4.5f).coerceIn(-18f, 18f)

            draw3DOrbitalHalo(
                center = Offset(size.width * 0.72f + rotY * 1.8f, size.height * 0.50f + rotX * 1.2f),
                radiusX = size.height * 0.46f,
                radiusY = size.height * 0.20f,
                tiltRadians = -0.32f + rotX * 0.015f,
                orbitPhase = phase,
                ringColor = QabiltooGold.copy(alpha = 0.55f),
                sparkColor = Color(0xFFFFF3C4),
            )
            // Specular light sheen gliding diagonally across the 3D card surface
            val sweepX = size.width * (shimmerSweepState.value + rotY * 0.012f)
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = 0.14f),
                        QabiltooGold.copy(alpha = 0.12f),
                        Color.Transparent,
                    ),
                    start = Offset(sweepX - size.width * 0.28f, 0f),
                    end = Offset(sweepX + size.width * 0.12f, size.height),
                ),
            )
        }

        // Layer 3 (Foreground Parallax UI): Crisp luxury typography & interactive cue
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .graphicsLayer {
                    val phase = ambientPhaseState.value
                    val rotX = (smoothTiltXState.value + sin(phase) * 3.2f).coerceIn(-16f, 16f)
                    val rotY = (smoothTiltYState.value + cos(phase) * 4.5f).coerceIn(-18f, 18f)
                    translationX = rotY * 0.8f
                    translationY = -rotX * 0.6f
                },
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Surface(
                color = QabiltooEmeraldDeep.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, QabiltooGold.copy(alpha = 0.75f)),
                shape = RoundedCornerShape(999.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = QabiltooGold,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = "3D SUNNAH NIKAH",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFFFF3C4),
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Blessed Unions,\nBuilt on Trust",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 20.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Drag to tilt in 3D · Verified Rishtas",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.86f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Surface(
                        color = QabiltooGold,
                        shape = RoundedCornerShape(999.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "Explore",
                                style = MaterialTheme.typography.labelSmall,
                                color = QabiltooEmeraldDeep,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = QabiltooEmeraldDeep,
                                modifier = Modifier.size(13.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Animated 3D wax-seal proposal emblem header displayed inside SendProposalDialog
 * whenever a member clicks "Send Proposal" / "Interest".
 * Performs a dramatic 3D flip-in entrance when opened and supports interactive drag-to-tilt
 * with zero per-frame recompositions.
 */
@Composable
fun Proposal3DEmblemHeader(
    memberDisplayName: String,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current.density
    val entranceScale = remember(memberDisplayName) { Animatable(0.68f) }
    val entranceRotY = remember(memberDisplayName) { Animatable(-180f) }
    val orbitAngle = remember(memberDisplayName) { Animatable(0f) }

    var dragTiltX by remember { mutableFloatStateOf(0f) }
    var dragTiltY by remember { mutableFloatStateOf(0f) }

    val smoothTiltXState = animateFloatAsState(
        targetValue = dragTiltX,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "dialog_tilt_x",
    )
    val smoothTiltYState = animateFloatAsState(
        targetValue = dragTiltY,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "dialog_tilt_y",
    )

    LaunchedEffect(memberDisplayName) {
        launch {
            entranceScale.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
            )
        }
        launch {
            entranceRotY.animateTo(
                targetValue = -10f,
                animationSpec = tween(durationMillis = 720, easing = FastOutSlowInEasing),
            )
        }
        launch {
            orbitAngle.animateTo(
                targetValue = (2.0 * PI).toFloat() + 0.65f,
                animationSpec = tween(durationMillis = 960, easing = FastOutSlowInEasing),
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(138.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        QabiltooEmerald,
                        QabiltooEmeraldDeep,
                    ),
                ),
            )
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        dragTiltX = 0f
                        dragTiltY = 0f
                    },
                    onDragCancel = {
                        dragTiltX = 0f
                        dragTiltY = 0f
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        dragTiltY = (dragTiltY + dragAmount.x * 0.22f).coerceIn(-22f, 22f)
                        dragTiltX = (dragTiltX - dragAmount.y * 0.22f).coerceIn(-18f, 18f)
                    },
                )
            }
            .testTag("proposal_3d_emblem_header"),
        contentAlignment = Alignment.Center,
    ) {
        // 3D golden orbital halo around the floating wax-seal envelope
        Canvas(modifier = Modifier.matchParentSize()) {
            val tiltX = smoothTiltXState.value
            val tiltY = smoothTiltYState.value
            val phase = orbitAngle.value + tiltY * 0.08f
            draw3DOrbitalHalo(
                center = Offset(size.width * 0.5f, size.height * 0.46f),
                radiusX = size.height * 0.58f,
                radiusY = size.height * 0.24f,
                tiltRadians = -0.22f + tiltX * 0.01f,
                orbitPhase = phase,
                ringColor = QabiltooGold.copy(alpha = 0.65f),
                sparkColor = Color(0xFFFFF3C4),
            )
            draw3DOrbitalHalo(
                center = Offset(size.width * 0.5f, size.height * 0.46f),
                radiusX = size.height * 0.50f,
                radiusY = size.height * 0.20f,
                tiltRadians = 0.28f - tiltX * 0.01f,
                orbitPhase = -phase * 1.2f,
                ringColor = Color.White.copy(alpha = 0.30f),
                sparkColor = QabiltooGold,
            )
        }

        // 3D-tilted emerald velvet & 24k gold wax-seal emblem (flips in + drag to inspect in 3D)
        Box(
            modifier = Modifier
                .size(96.dp)
                .graphicsLayer {
                    scaleX = entranceScale.value
                    scaleY = entranceScale.value
                    rotationY = entranceRotY.value + smoothTiltYState.value
                    rotationX = 6f + smoothTiltXState.value
                    cameraDistance = 14f * density
                    shadowElevation = 22f
                    shape = RoundedCornerShape(22.dp)
                    clip = true
                },
        ) {
            AsyncDrawableImage(
                drawableRes = R.drawable.img_proposal_3d_seal_1797352371496,
                contentDescription = "3D Golden Wax-Seal Proposal Envelope for $memberDisplayName",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }

        // Subtle glass badge along bottom edge
        Surface(
            color = QabiltooEmeraldDeep.copy(alpha = 0.80f),
            border = BorderStroke(1.dp, QabiltooGold.copy(alpha = 0.65f)),
            shape = RoundedCornerShape(999.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = QabiltooGold,
                    modifier = Modifier.size(12.dp),
                )
                Text(
                    text = "Sealed With Respect & Adab",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFFFF3C4),
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}

/**
 * Full-screen 3D celebration overlay triggered immediately when a member sends a proposal.
 * Features a 360-degree 3D wax-seal envelope launch, dual 3D golden orbital rings,
 * and a 3D-projected starlight & gold facet burst with zero per-frame allocations or recompositions.
 */
@Composable
fun ProposalSent3DCelebrationOverlay(
    memberDisplayName: String,
    onDismiss: () -> Unit,
    autoDismissMillis: Long = 4000L,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current.density
    val entranceScale = remember(memberDisplayName) { Animatable(0.32f) }
    val spinDegrees = remember(memberDisplayName) { Animatable(-360f) }
    val burstProgress = remember(memberDisplayName) { Animatable(0f) }
    val orbitPhase = remember(memberDisplayName) { Animatable(0f) }

    LaunchedEffect(memberDisplayName) {
        launch {
            entranceScale.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing),
            )
        }
        launch {
            spinDegrees.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            )
        }
        launch {
            burstProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
            )
        }
        launch {
            val orbitDuration = if (autoDismissMillis > 0L) autoDismissMillis.toInt() else 1200
            orbitPhase.animateTo(
                targetValue = (4.0 * PI).toFloat(),
                animationSpec = tween(durationMillis = orbitDuration, easing = LinearEasing),
            )
        }
        if (autoDismissMillis > 0L) {
            delay(autoDismissMillis)
            onDismiss()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .zIndex(50f)
            .background(QabiltooEmeraldDeep.copy(alpha = 0.86f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            )
            .testTag("proposal_sent_3d_overlay"),
        contentAlignment = Alignment.Center,
    ) {
        // Full-screen 3D projected golden particle burst + twin orbital rings
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width * 0.5f, size.height * 0.38f)
            val maxSpread = size.minDimension * 0.44f
            val t = burstProgress.value
            val scale = entranceScale.value
            val phase = orbitPhase.value

            draw3DOrbitalHalo(
                center = center,
                radiusX = size.minDimension * 0.34f * scale,
                radiusY = size.minDimension * 0.14f * scale,
                tiltRadians = -0.30f,
                orbitPhase = phase,
                ringColor = QabiltooGold.copy(alpha = 0.72f),
                sparkColor = Color(0xFFFFF8DB),
            )
            draw3DOrbitalHalo(
                center = center,
                radiusX = size.minDimension * 0.30f * scale,
                radiusY = size.minDimension * 0.12f * scale,
                tiltRadians = 0.34f,
                orbitPhase = -phase * 1.3f,
                ringColor = Color(0xFF80CBC4).copy(alpha = 0.50f),
                sparkColor = QabiltooGold,
            )

            // 3D perspective projection of golden starlight particles
            val focalLength = 2.2f
            val alphaCurve = (1f - (t * 0.75f)).coerceIn(0f, 1f)
            CELEBRATION_PARTICLES_3D.forEach { p ->
                val travel = (t + p.phaseOffset).coerceIn(0f, 1.15f)
                val px = p.vx * travel
                val py = p.vy * travel + 0.16f * travel * travel
                val pz = p.vz * travel
                val perspective = focalLength / (focalLength + pz + 0.6f)
                val screenX = center.x + px * maxSpread * perspective
                val screenY = center.y + py * maxSpread * perspective
                val radius = (p.baseRadius * perspective * (1.25f - travel * 0.45f)).coerceAtLeast(1.2f)
                val particleColor = if (p.isGold) {
                    QabiltooGold.copy(alpha = alphaCurve)
                } else {
                    Color(0xFFFFF8DB).copy(alpha = alphaCurve * 0.9f)
                }
                drawCircle(
                    color = particleColor,
                    radius = radius.dp.toPx(),
                    center = Offset(screenX, screenY),
                )
            }
        }

        Column(
            modifier = Modifier
                .padding(24.dp)
                .widthIn(max = 360.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Hero 3D Spinning Wax-Seal Envelope
            Box(
                modifier = Modifier
                    .size(182.dp)
                    .graphicsLayer {
                        val phase = orbitPhase.value
                        scaleX = entranceScale.value
                        scaleY = entranceScale.value
                        rotationY = spinDegrees.value + sin(phase) * 10f
                        rotationX = cos(phase) * 6f
                        cameraDistance = 14f * density
                        shadowElevation = 36f
                        shape = RoundedCornerShape(32.dp)
                        clip = true
                    },
            ) {
                AsyncDrawableImage(
                    drawableRes = R.drawable.img_proposal_3d_seal_1797352371496,
                    contentDescription = "3D Sealed Proposal Sent to $memberDisplayName",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            // Luxury Confirmation Card
            Surface(
                color = QabiltooEmeraldDeep.copy(alpha = 0.94f),
                border = BorderStroke(1.2.dp, QabiltooGold.copy(alpha = 0.78f)),
                shape = RoundedCornerShape(24.dp),
                shadowElevation = 12.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        color = QabiltooGold.copy(alpha = 0.20f),
                        shape = CircleShape,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = QabiltooGold,
                            modifier = Modifier
                                .padding(8.dp)
                                .size(24.dp),
                        )
                    }
                    Text(
                        text = "Bismillah! Proposal Sent",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "Your respectful nikah proposal has been sealed and delivered to $memberDisplayName. We pray for barakah and goodness.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.88f),
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = QabiltooGold,
                            contentColor = QabiltooEmeraldDeep,
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("proposal_3d_celebration_dismiss"),
                    ) {
                        Text(
                            text = "Continue",
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Draws a 3D-tilted elliptical orbital ring with two gleaming golden pearls
 * orbiting along its perspective path (zero per-frame Path allocations).
 */
private fun DrawScope.draw3DOrbitalHalo(
    center: Offset,
    radiusX: Float,
    radiusY: Float,
    tiltRadians: Float,
    orbitPhase: Float,
    ringColor: Color,
    sparkColor: Color,
) {
    val tiltDegrees = (tiltRadians * 180.0 / PI).toFloat()
    rotate(degrees = tiltDegrees, pivot = center) {
        drawOval(
            color = ringColor,
            topLeft = Offset(center.x - radiusX, center.y - radiusY),
            size = Size(radiusX * 2f, radiusY * 2f),
            style = Stroke(width = 1.6.dp.toPx()),
        )
    }

    val cosTilt = cos(tiltRadians)
    val sinTilt = sin(tiltRadians)
    for (offsetAngle in floatArrayOf(0f, PI.toFloat())) {
        val angle = orbitPhase + offsetAngle
        val lx = cos(angle) * radiusX
        val ly = sin(angle) * radiusY
        val px = center.x + lx * cosTilt - ly * sinTilt
        val py = center.y + lx * sinTilt + ly * cosTilt
        val depthScale = 0.72f + (sin(angle) + 1f) * 0.28f
        drawCircle(
            color = sparkColor.copy(alpha = 0.28f * depthScale),
            radius = 8.dp.toPx() * depthScale,
            center = Offset(px, py),
        )
        drawCircle(
            color = sparkColor,
            radius = 3.2.dp.toPx() * depthScale,
            center = Offset(px, py),
        )
    }
}
