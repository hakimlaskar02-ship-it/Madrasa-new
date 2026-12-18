package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.HindSiliguriFontFamily
import com.example.ui.theme.LuxuryBrightGold
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private const val HELICOPTER_DURATION_MS = 6000

/**
 * Full-screen 6-second 60fps VFX intro overlay:
 * A sleek Royal Emerald & Gold helicopter flies slowly upward along the exact
 * bottom-right -> mid-left -> top-center S-curve over the entire app, carrying a
 * fluttering Royal Navy & Gold silk banner displaying "আসসালামু আলাইকুম".
 *
 * Non-blocking (does not consume touches) and stops its animation completely
 * after 6 seconds.
 */
@Composable
fun HelicopterSalamOverlay(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = HELICOPTER_DURATION_MS,
                easing = LinearEasing
            )
        )
        onFinished()
    }

    val density = LocalDensity.current

    // Pre-allocated particle descriptors (stable across all frames, zero allocations)
    val sparkles = remember {
        List(18) { i ->
            val angle = (i / 18f) * 2f * PI.toFloat()
            val radiusFactor = 0.55f + (i % 4) * 0.22f
            val speed = 0.7f + (i % 3) * 0.35f
            val sizeDp = 2.4f + (i % 3) * 1.4f
            SparkleParticle(angle, radiusFactor, speed, sizeDp, i * 0.41f)
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }

        val bannerWidthDp = (maxWidth * 0.70f).coerceIn(220.dp, 310.dp)
        val bannerHeightDp = 58.dp
        val bannerWidthPx = with(density) { bannerWidthDp.toPx() }
        val bannerHeightPx = with(density) { bannerHeightDp.toPx() }
        val ropeDropPx = with(density) { 46.dp.toPx() }

        val fuselagePath = remember { Path() }
        val tailBoomPath = remember { Path() }
        val windowPath = remember { Path() }
        val spotlightPath = remember { Path() }
        val sparklePath = remember { Path() }
        val trailPath = remember { Path() }

        // Background ambient cinematic scrim, flight trail, VFX particles, spotlight, ropes & helicopter
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas

            val t = progress.value
            val masterAlpha = computeMasterAlpha(t)
            if (masterAlpha <= 0.005f) return@Canvas

            val flightU = computeFlightProgress(t)
            val hoverLiftPx = if (t >= 0.64f) {
                sin((t - 0.64f) * 22f) * 5.dp.toPx() - computeExitLift(t) * 34.dp.toPx()
            } else {
                0f
            }

            // Very soft dim vignette so the helicopter, spotlight & golden banner pop vividly
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF041433).copy(alpha = 0.24f * masterAlpha),
                        Color(0xFF020B1F).copy(alpha = 0.48f * masterAlpha)
                    ),
                    center = Offset(w * 0.5f, h * 0.34f),
                    radius = maxOf(w, h) * 0.85f
                )
            )

            // Current helicopter world position along the exact red S-curve
            val heliBase = evaluateSCurve(flightU, w, h)
            val heliPos = Offset(heliBase.x, heliBase.y + hoverLiftPx)

            // Estimate tangent for natural banking pitch/tilt during flight
            val prevPos = evaluateSCurve((flightU - 0.015f).coerceAtLeast(0f), w, h)
            val nextPos = evaluateSCurve((flightU + 0.015f).coerceAtMost(1f), w, h)
            val dx = nextPos.x - prevPos.x
            val dy = nextPos.y - prevPos.y
            val rawTilt = (atan2(dy, abs(dx).coerceAtLeast(18f)) * (180f / PI.toFloat())).coerceIn(-16f, 16f)
            val settleFactor = smoothStep(0.56f, 0.70f, t)
            val heliTilt = (rawTilt * 0.55f * (1f - settleFactor)) + sin(t * 18f) * 1.6f * settleFactor
            // Smooth 3D yaw turn when helicopter banks from heading left -> hovering facing right
            val yawScale = when {
                t < 0.44f -> 1f
                t <= 0.56f -> cos(((t - 0.44f) / 0.12f) * PI.toFloat())
                else -> -1f
            }
            val facingLeft = yawScale >= 0f

            // 1. Glowing golden-cyan flight ribbon trail following the S-curve behind the helicopter
            if (flightU > 0.02f) {
                val trailStart = (flightU - 0.36f).coerceAtLeast(0f)
                val samples = 28
                trailPath.reset()
                for (i in 0..samples) {
                    val u = trailStart + (flightU - trailStart) * (i / samples.toFloat())
                    val pt = evaluateSCurve(u, w, h)
                    if (i == 0) trailPath.moveTo(pt.x, pt.y) else trailPath.lineTo(pt.x, pt.y)
                }
                val trailAlpha = masterAlpha * (1f - smoothStep(0.76f, 0.96f, t) * 0.65f)
                drawPath(
                    path = trailPath,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0xFF38BDF8).copy(alpha = 0.28f * trailAlpha),
                            LuxuryBrightGold.copy(alpha = 0.58f * trailAlpha)
                        ),
                        start = evaluateSCurve(trailStart, w, h),
                        end = heliPos
                    ),
                    style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                drawPath(
                    path = trailPath,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.62f * trailAlpha)
                        ),
                        start = evaluateSCurve(trailStart, w, h),
                        end = heliPos
                    ),
                    style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }

            // 2. Trailing golden stardust & air-puff particles along the flight path
            for (i in 0..11) {
                val lag = (i + 1) * 0.026f
                val u = flightU - lag
                if (u in 0.01f..1f) {
                    val pt = evaluateSCurve(u, w, h)
                    val fade = (1f - i / 12f) * masterAlpha
                    val driftX = sin(t * 20f + i * 1.4f) * 8.dp.toPx()
                    val driftY = (i * 1.6f).dp.toPx()
                    val pColor = if (i % 2 == 0) LuxuryBrightGold else Color(0xFFBAE6FD)
                    drawCircle(
                        color = pColor.copy(alpha = 0.45f * fade),
                        radius = (2.6f - i * 0.14f).coerceAtLeast(0.8f).dp.toPx(),
                        center = Offset(pt.x + driftX, pt.y + driftY)
                    )
                }
            }

            // 3. Soft pulsing golden aura halo around the hero banner center during hover reveal
            val revealFactor = smoothStep(0.58f, 0.72f, t)
            if (revealFactor > 0.01f) {
                val auraCenter = Offset(heliPos.x, heliPos.y + ropeDropPx + bannerHeightPx * 0.48f)
                val pulse = 1f + sin(t * 20f) * 0.07f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            LuxuryBrightGold.copy(alpha = 0.40f * revealFactor * masterAlpha),
                            Color(0xFF2B7DE9).copy(alpha = 0.24f * revealFactor * masterAlpha),
                            Color.Transparent
                        ),
                        center = auraCenter,
                        radius = bannerWidthPx * 0.72f * pulse
                    ),
                    radius = bannerWidthPx * 0.72f * pulse,
                    center = auraCenter
                )
            }

            // 4. Dramatic golden searchlight / spotlight cone shining down from helicopter nose onto the banner
            val spotDirX = if (facingLeft) -28.dp.toPx() else 28.dp.toPx()
            val spotOrigin = Offset(heliPos.x + spotDirX * 0.72f, heliPos.y + 8.dp.toPx())
            val coneSpread = (58.dp.toPx() + revealFactor * 52.dp.toPx())
            val coneBottomY = heliPos.y + ropeDropPx + bannerHeightPx + 18.dp.toPx()
            spotlightPath.reset()
            spotlightPath.moveTo(spotOrigin.x, spotOrigin.y)
            spotlightPath.lineTo(heliPos.x - coneSpread, coneBottomY)
            spotlightPath.lineTo(heliPos.x + coneSpread, coneBottomY)
            spotlightPath.close()
            drawPath(
                path = spotlightPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFF6BF).copy(alpha = (0.34f + revealFactor * 0.14f) * masterAlpha),
                        LuxuryBrightGold.copy(alpha = 0.14f * masterAlpha),
                        Color.Transparent
                    ),
                    startY = spotOrigin.y,
                    endY = coneBottomY
                )
            )

            // 5. Taut shimmering golden suspension cables from helicopter skids to the banner corners
            val bannerCenter = computeBannerCenter(heliPos, ropeDropPx, bannerHeightPx, t)
            val bannerUnfold = computeBannerScale(t)
            val halfW = (bannerWidthPx * bannerUnfold) * 0.42f
            val cableTopLeft = Offset(heliPos.x - 16.dp.toPx(), heliPos.y + 16.dp.toPx())
            val cableTopRight = Offset(heliPos.x + 16.dp.toPx(), heliPos.y + 16.dp.toPx())
            val cableBotLeft = Offset(bannerCenter.x - halfW, bannerCenter.y - bannerHeightPx * 0.46f)
            val cableBotRight = Offset(bannerCenter.x + halfW, bannerCenter.y - bannerHeightPx * 0.46f)

            drawLine(
                color = LuxuryBrightGold.copy(alpha = 0.90f * masterAlpha),
                start = cableTopLeft,
                end = cableBotLeft,
                strokeWidth = 1.6.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = LuxuryBrightGold.copy(alpha = 0.90f * masterAlpha),
                start = cableTopRight,
                end = cableBotRight,
                strokeWidth = 1.6.dp.toPx(),
                cap = StrokeCap.Round
            )
            // Small gold anchor rings at top of banner
            drawCircle(
                color = Color(0xFFFFF5B8).copy(alpha = masterAlpha),
                radius = 3.dp.toPx(),
                center = cableBotLeft
            )
            drawCircle(
                color = Color(0xFFFFF5B8).copy(alpha = masterAlpha),
                radius = 3.dp.toPx(),
                center = cableBotRight
            )

            // 6. Rotor downwash air-ripple arcs beneath the skids
            val downwashPhase = (t * 8f) % 1f
            for (ring in 0..1) {
                val rP = (downwashPhase + ring * 0.5f) % 1f
                val ry = heliPos.y + 20.dp.toPx() + rP * 24.dp.toPx()
                val rw = (36.dp.toPx() + rP * 54.dp.toPx())
                drawOval(
                    color = Color.White.copy(alpha = (1f - rP) * 0.30f * masterAlpha),
                    topLeft = Offset(heliPos.x - rw * 0.5f, ry - 4.dp.toPx()),
                    size = Size(rw, 8.dp.toPx()),
                    style = Stroke(width = 1.3.dp.toPx())
                )
            }

            // 7. Celebratory golden sparkle stars bursting around banner during grand reveal
            if (revealFactor > 0.05f) {
                val burstCenter = Offset(bannerCenter.x, bannerCenter.y)
                sparkles.forEach { sp ->
                    val drift = (revealFactor * sp.radiusFactor)
                    val px = burstCenter.x + cos(sp.angle + t * sp.speed) * (bannerWidthPx * 0.56f * drift)
                    val py = burstCenter.y + sin(sp.angle + t * sp.speed) * (bannerHeightPx * 1.45f * drift)
                    val twinkle = 0.45f + 0.55f * abs(sin(t * 28f + sp.phaseOffset))
                    val starColor = when {
                        sp.phaseOffset % 1.2f < 0.4f -> Color.White
                        sp.phaseOffset % 1.2f < 0.8f -> LuxuryBrightGold
                        else -> Color(0xFF7DD3FC)
                    }
                    drawSparkleBurst(
                        path = sparklePath,
                        center = Offset(px, py),
                        radius = sp.sizeDp.dp.toPx() * twinkle * revealFactor,
                        color = starColor.copy(alpha = 0.90f * twinkle * revealFactor * masterAlpha)
                    )
                }
            }

            // 8. Draw the 3D-shaded Royal Emerald & Gold Helicopter
            drawVfxHelicopter(
                center = heliPos,
                tiltDegrees = heliTilt,
                facingLeft = facingLeft,
                yawMagnitude = abs(yawScale).coerceAtLeast(0.18f),
                spinPhase = t * 52f,
                strobeOn = ((t * 16f).toInt() % 2 == 0),
                masterAlpha = masterAlpha,
                fuselagePath = fuselagePath,
                tailBoomPath = tailBoomPath,
                windowPath = windowPath
            )
        }

        // Crisp HD Silk Banner displaying "আসসালামু আলাইকুম" suspended beneath the helicopter
        Box(
            modifier = Modifier
                .size(width = bannerWidthDp, height = bannerHeightDp)
                .offset {
                    val t = progress.value
                    val flightU = computeFlightProgress(t)
                    val hoverLiftPx = if (t >= 0.64f) {
                        sin((t - 0.64f) * 22f) * 5.dp.toPx() - computeExitLift(t) * 34.dp.toPx()
                    } else {
                        0f
                    }
                    val heliBase = evaluateSCurve(flightU, widthPx, heightPx)
                    val heliPos = Offset(heliBase.x, heliBase.y + hoverLiftPx)
                    val bannerCenter = computeBannerCenter(heliPos, ropeDropPx, bannerHeightPx, t)
                    IntOffset(
                        x = (bannerCenter.x - bannerWidthPx * 0.5f).roundToInt(),
                        y = (bannerCenter.y - bannerHeightPx * 0.5f).roundToInt()
                    )
                }
                .graphicsLayer {
                    val t = progress.value
                    val masterAlpha = computeMasterAlpha(t)
                    val unfold = computeBannerScale(t)
                    val swayDeg = if (t < 0.64f) {
                        sin(t * 24f) * 6.5f
                    } else {
                        sin((t - 0.64f) * 16f) * 2.2f
                    }
                    alpha = masterAlpha
                    scaleX = unfold
                    scaleY = 0.88f + 0.12f * unfold
                    rotationZ = swayDeg
                    // Slight 3D silk flutter perspective
                    rotationY = sin(t * 20f) * 5.5f
                    cameraDistance = 12f * density.density
                }
                .shadow(
                    elevation = 16.dp,
                    shape = RoundedCornerShape(16.dp),
                    clip = false,
                    ambientColor = LuxuryBrightGold.copy(alpha = 0.65f),
                    spotColor = Color(0xFF020B1F).copy(alpha = 0.85f)
                )
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF082353),
                            Color(0xFF0E3E8C),
                            Color(0xFF07204D)
                        )
                    )
                )
                .border(
                    width = 2.dp,
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFFC98F14),
                            Color(0xFFFFF4B8),
                            LuxuryBrightGold,
                            Color(0xFFFFF4B8),
                            Color(0xFFC98F14)
                        )
                    ),
                    shape = RoundedCornerShape(16.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            // Sweeping golden silk sheen across the banner
            Canvas(modifier = Modifier.fillMaxSize()) {
                val t = progress.value
                val w = size.width
                val h = size.height
                val sweep = ((t * 2.6f) % 1.4f) - 0.2f
                val beamX = sweep * w
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.24f),
                            Color.Transparent
                        ),
                        start = Offset(beamX - w * 0.22f, 0f),
                        end = Offset(beamX + w * 0.22f, h)
                    )
                )
                // Inner delicate gold trim border
                drawRoundRect(
                    color = LuxuryBrightGold.copy(alpha = 0.45f),
                    topLeft = Offset(3.dp.toPx(), 3.dp.toPx()),
                    size = Size(w - 6.dp.toPx(), h - 6.dp.toPx()),
                    cornerRadius = CornerRadius(13.dp.toPx(), 13.dp.toPx()),
                    style = Stroke(width = 0.9.dp.toPx())
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 12.dp)
            ) {
                Text(
                    text = "✦",
                    fontSize = 15.sp,
                    color = LuxuryBrightGold,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "আসসালামু আলাইকুম",
                    style = TextStyle(
                        fontFamily = HindSiliguriFontFamily,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFFFF3B0),
                        shadow = Shadow(
                            color = Color(0xFF020C21),
                            offset = Offset(1.5f, 2.2f),
                            blurRadius = 2.0f
                        )
                    ),
                    maxLines = 1
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "✦",
                    fontSize = 15.sp,
                    color = LuxuryBrightGold,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

private data class SparkleParticle(
    val angle: Float,
    val radiusFactor: Float,
    val speed: Float,
    val sizeDp: Float,
    val phaseOffset: Float
)

/**
 * Exact 2-segment cubic S-curve matching the user's red path:
 * Bottom-right -> sweeps left across mid-screen -> rises gracefully to top-center hero.
 */
private fun evaluateSCurve(u: Float, w: Float, h: Float): Offset {
    val clamped = u.coerceIn(0f, 1f)
    return if (clamped <= 0.52f) {
        val s = (clamped / 0.52f).coerceIn(0f, 1f)
        cubicBezier(
            p0 = Offset(w * 0.87f, h * 0.89f),
            p1 = Offset(w * 0.86f, h * 0.65f),
            p2 = Offset(w * 0.36f, h * 0.66f),
            p3 = Offset(w * 0.16f, h * 0.49f),
            t = s
        )
    } else {
        val s = ((clamped - 0.52f) / 0.48f).coerceIn(0f, 1f)
        cubicBezier(
            p0 = Offset(w * 0.16f, h * 0.49f),
            p1 = Offset(w * 0.05f, h * 0.34f),
            p2 = Offset(w * 0.28f, h * 0.25f),
            p3 = Offset(w * 0.50f, h * 0.28f),
            t = s
        )
    }
}

private fun cubicBezier(p0: Offset, p1: Offset, p2: Offset, p3: Offset, t: Float): Offset {
    val inv = 1f - t
    val inv2 = inv * inv
    val inv3 = inv2 * inv
    val t2 = t * t
    val t3 = t2 * t
    return Offset(
        x = inv3 * p0.x + 3f * inv2 * t * p1.x + 3f * inv * t2 * p2.x + t3 * p3.x,
        y = inv3 * p0.y + 3f * inv2 * t * p1.y + 3f * inv * t2 * p2.y + t3 * p3.y
    )
}

/** Flight completes smoothly around 3.85s (t = 0.64), then hovers heroically for reveal. */
private fun computeFlightProgress(t: Float): Float {
    val raw = (t / 0.64f).coerceIn(0f, 1f)
    // Smooth ease-in-out cubic so takeoff & arrival feel weighty and cinematic
    return if (raw < 0.5f) {
        4f * raw * raw * raw
    } else {
        1f - ((-2f * raw + 2f).let { it * it * it }) / 2f
    }
}

private fun computeBannerScale(t: Float): Float {
    // Starts moderately folded behind the chopper, then unfurls dramatically to full width on hover
    val flightOpen = 0.64f + 0.20f * smoothStep(0.08f, 0.46f, t)
    val hoverUnfurl = 0.16f * smoothStep(0.56f, 0.72f, t)
    return (flightOpen + hoverUnfurl).coerceIn(0.60f, 1.0f)
}

private fun computeBannerCenter(
    heliPos: Offset,
    ropeDropPx: Float,
    bannerHeightPx: Float,
    t: Float
): Offset {
    val windLagX = if (t < 0.64f) {
        sin(t * 16f) * 8f + (1f - smoothStep(0.52f, 0.68f, t)) * 12f
    } else {
        sin((t - 0.64f) * 14f) * 3.5f
    }
    return Offset(
        x = heliPos.x + windLagX,
        y = heliPos.y + ropeDropPx + bannerHeightPx * 0.5f
    )
}

private fun computeMasterAlpha(t: Float): Float {
    val fadeIn = smoothStep(0.0f, 0.05f, t)
    val fadeOut = 1f - smoothStep(0.88f, 1.0f, t)
    return (fadeIn * fadeOut).coerceIn(0f, 1f)
}

private fun computeExitLift(t: Float): Float = smoothStep(0.86f, 1.0f, t)

private fun smoothStep(edge0: Float, edge1: Float, x: Float): Float {
    val t = ((x - edge0) / (edge1 - edge0)).coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

private fun DrawScope.drawVfxHelicopter(
    center: Offset,
    tiltDegrees: Float,
    facingLeft: Boolean,
    yawMagnitude: Float,
    spinPhase: Float,
    strobeOn: Boolean,
    masterAlpha: Float,
    fuselagePath: Path,
    tailBoomPath: Path,
    windowPath: Path
) {
    val dir = (if (facingLeft) 1f else -1f) * yawMagnitude
    val s = 1.08.dp.toPx()

    rotate(degrees = tiltDegrees, pivot = center) {
        val cx = center.x
        val cy = center.y

        // Landing skids
        val skidY = cy + 16f * s
        drawLine(
            color = Color(0xFFFFE28A).copy(alpha = masterAlpha),
            start = Offset(cx - 22f * s, skidY),
            end = Offset(cx + 22f * s, skidY),
            strokeWidth = 2.6f * s,
            cap = StrokeCap.Round
        )
        // Curved front skid toe
        drawLine(
            color = Color(0xFFFFE28A).copy(alpha = masterAlpha),
            start = Offset(cx - 22f * s * dir, skidY),
            end = Offset(cx - 27f * s * dir, skidY - 5f * s),
            strokeWidth = 2.4f * s,
            cap = StrokeCap.Round
        )
        // Skid struts
        drawLine(
            color = Color(0xFF94A3B8).copy(alpha = masterAlpha),
            start = Offset(cx - 12f * s, cy + 7f * s),
            end = Offset(cx - 14f * s, skidY),
            strokeWidth = 2.1f * s
        )
        drawLine(
            color = Color(0xFF94A3B8).copy(alpha = masterAlpha),
            start = Offset(cx + 12f * s, cy + 7f * s),
            end = Offset(cx + 14f * s, skidY),
            strokeWidth = 2.1f * s
        )

        // Tail boom extending backward
        val tailTipX = cx + 52f * s * dir
        tailBoomPath.reset()
        tailBoomPath.moveTo(cx + 16f * s * dir, cy - 5f * s)
        tailBoomPath.lineTo(tailTipX, cy - 11f * s)
        tailBoomPath.lineTo(tailTipX + 4f * s * dir, cy - 23f * s) // vertical tail fin
        tailBoomPath.lineTo(tailTipX - 3f * s * dir, cy - 22f * s)
        tailBoomPath.lineTo(tailTipX - 6f * s * dir, cy - 10f * s)
        tailBoomPath.lineTo(cx + 14f * s * dir, cy + 4f * s)
        tailBoomPath.close()

        drawPath(
            path = tailBoomPath,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF10B981), Color(0xFF047857), Color(0xFF023E2D))
            ),
            alpha = masterAlpha
        )
        drawPath(
            path = tailBoomPath,
            color = LuxuryBrightGold.copy(alpha = 0.85f * masterAlpha),
            style = Stroke(width = 1.1f * s, join = StrokeJoin.Round)
        )

        // Blinking aviation strobe light on tail fin
        if (strobeOn) {
            drawCircle(
                color = Color(0xFFFF4D4D).copy(alpha = 0.55f * masterAlpha),
                radius = 6f * s,
                center = Offset(tailTipX + 1f * s * dir, cy - 22f * s)
            )
        }
        drawCircle(
            color = if (strobeOn) Color.White else Color(0xFFEF4444).copy(alpha = masterAlpha),
            radius = 2.3f * s,
            center = Offset(tailTipX + 1f * s * dir, cy - 22f * s)
        )

        // Spinning tail rotor
        val tailRotorCenter = Offset(tailTipX + 2f * s * dir, cy - 12f * s)
        drawCircle(
            color = Color.White.copy(alpha = 0.30f * masterAlpha),
            radius = 9f * s,
            center = tailRotorCenter
        )
        rotate(degrees = spinPhase * 28f, pivot = tailRotorCenter) {
            drawLine(
                color = Color(0xFFFFF8D0).copy(alpha = 0.90f * masterAlpha),
                start = Offset(tailRotorCenter.x, tailRotorCenter.y - 8.5f * s),
                end = Offset(tailRotorCenter.x, tailRotorCenter.y + 8.5f * s),
                strokeWidth = 2f * s,
                cap = StrokeCap.Round
            )
        }

        // Sleek 3D helicopter cabin fuselage (Emerald + Royal Gold stripe)
        fuselagePath.reset()
        fuselagePath.moveTo(cx - 32f * s * dir, cy + 1f * s) // nose tip
        fuselagePath.cubicTo(
            cx - 30f * s * dir, cy - 16f * s,
            cx + 4f * s * dir, cy - 18f * s,
            cx + 22f * s * dir, cy - 8f * s
        )
        fuselagePath.cubicTo(
            cx + 25f * s * dir, cy + 4f * s,
            cx + 18f * s * dir, cy + 12f * s,
            cx - 10f * s * dir, cy + 12f * s
        )
        fuselagePath.cubicTo(
            cx - 26f * s * dir, cy + 12f * s,
            cx - 33f * s * dir, cy + 7f * s,
            cx - 32f * s * dir, cy + 1f * s
        )
        fuselagePath.close()

        drawPath(
            path = fuselagePath,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF34D399), Color(0xFF059669), Color(0xFF064E3B)),
                startY = cy - 18f * s,
                endY = cy + 13f * s
            ),
            alpha = masterAlpha
        )
        drawPath(
            path = fuselagePath,
            color = LuxuryBrightGold.copy(alpha = 0.92f * masterAlpha),
            style = Stroke(width = 1.4f * s, join = StrokeJoin.Round)
        )

        // Gold racing stripe across fuselage side
        drawLine(
            color = LuxuryBrightGold.copy(alpha = 0.95f * masterAlpha),
            start = Offset(cx - 24f * s * dir, cy + 5f * s),
            end = Offset(cx + 18f * s * dir, cy + 2f * s),
            strokeWidth = 2.4f * s,
            cap = StrokeCap.Round
        )

        // Tinted glossy cockpit canopy glass
        windowPath.reset()
        windowPath.moveTo(cx - 29f * s * dir, cy - 1f * s)
        windowPath.cubicTo(
            cx - 26f * s * dir, cy - 12f * s,
            cx - 8f * s * dir, cy - 13f * s,
            cx - 4f * s * dir, cy - 10f * s
        )
        windowPath.lineTo(cx - 4f * s * dir, cy + 1f * s)
        windowPath.lineTo(cx - 29f * s * dir, cy + 1f * s)
        windowPath.close()

        drawPath(
            path = windowPath,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFBAE6FD), Color(0xFF0284C7), Color(0xFF0C4A6E)),
                start = Offset(cx - 28f * s * dir, cy - 12f * s),
                end = Offset(cx - 4f * s * dir, cy + 2f * s)
            ),
            alpha = masterAlpha
        )
        // Specular cockpit reflection dot
        drawLine(
            color = Color.White.copy(alpha = 0.72f * masterAlpha),
            start = Offset(cx - 22f * s * dir, cy - 6f * s),
            end = Offset(cx - 12f * s * dir, cy - 9f * s),
            strokeWidth = 1.6f * s,
            cap = StrokeCap.Round
        )

        // Nose bright headlight lens
        drawCircle(
            color = Color(0xFFFFFBE0).copy(alpha = masterAlpha),
            radius = 3.2f * s,
            center = Offset(cx - 29f * s * dir, cy + 5.5f * s)
        )

        // Rotor mast
        drawLine(
            color = Color(0xFFE2E8F0).copy(alpha = masterAlpha),
            start = Offset(cx - 1f * s, cy - 13f * s),
            end = Offset(cx - 1f * s, cy - 22f * s),
            strokeWidth = 3.2f * s
        )

        // High-speed main rotor motion-blur disc + glinting sweeping blades
        val rotorCenter = Offset(cx - 1f * s, cy - 22f * s)
        val bladeHalfW = 54f * s
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.34f * masterAlpha),
                    Color(0xFFFFF4B8).copy(alpha = 0.18f * masterAlpha),
                    Color.Transparent
                ),
                center = rotorCenter,
                radius = bladeHalfW
            ),
            topLeft = Offset(rotorCenter.x - bladeHalfW, rotorCenter.y - 6.5f * s),
            size = Size(bladeHalfW * 2f, 13f * s)
        )

        val bladeWidth = (bladeHalfW * (0.28f + 0.72f * abs(cos(spinPhase))))
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    Color(0xFFFFF7CC).copy(alpha = 0.95f * masterAlpha),
                    Color.White.copy(alpha = masterAlpha),
                    Color(0xFFFFF7CC).copy(alpha = 0.95f * masterAlpha),
                    Color.Transparent
                ),
                startX = rotorCenter.x - bladeWidth,
                endX = rotorCenter.x + bladeWidth
            ),
            start = Offset(rotorCenter.x - bladeWidth, rotorCenter.y),
            end = Offset(rotorCenter.x + bladeWidth, rotorCenter.y),
            strokeWidth = 3.2f * s,
            cap = StrokeCap.Round
        )
        // Rotor hub cap
        drawCircle(
            color = LuxuryBrightGold.copy(alpha = masterAlpha),
            radius = 3.4f * s,
            center = rotorCenter
        )
    }
}

private fun DrawScope.drawSparkleBurst(
    path: Path,
    center: Offset,
    radius: Float,
    color: Color
) {
    if (radius <= 0.4f) return
    val inner = radius * 0.28f
    path.reset()
    path.moveTo(center.x, center.y - radius)
    path.lineTo(center.x + inner, center.y - inner)
    path.lineTo(center.x + radius, center.y)
    path.lineTo(center.x + inner, center.y + inner)
    path.lineTo(center.x, center.y + radius)
    path.lineTo(center.x - inner, center.y + inner)
    path.lineTo(center.x - radius, center.y)
    path.lineTo(center.x - inner, center.y - inner)
    path.close()
    drawPath(path = path, color = color)
}
