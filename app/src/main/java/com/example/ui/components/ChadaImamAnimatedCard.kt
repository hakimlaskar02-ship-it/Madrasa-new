package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.HindSiliguriFontFamily
import com.example.ui.theme.LuxuryBrightGold
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Animated 3D Green "চাঁদা দিন (QR)" Action Card featuring a respectful, friendly
 * cartoon Imam Saheb at 60fps who warmly nods, blinks, beckons, and drops a spinning
 * golden coin into a glowing donation box to encourage charity (Sadaqah/Chada).
 *
 * Zero-recomposition design: the animation float is read strictly inside Canvas draw
 * lambdas and graphicsLayer blocks so it stays silky smooth at 60fps.
 */
@Composable
fun ChadaImamAnimatedCard(
    title: String,
    subtitle: String,
    gradientColors: List<Color>,
    borderColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    val transition = rememberInfiniteTransition(label = "imam_chada_60fps")
    val progressState = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "imam_cycle_progress"
    )

    val sheenPath = remember { Path() }

    Box(
        modifier = modifier
            .shadow(
                elevation = 11.dp,
                shape = shape,
                clip = false,
                ambientColor = gradientColors.last().copy(alpha = 0.55f),
                spotColor = gradientColors.last().copy(alpha = 0.72f)
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        gradientColors.first(),
                        gradientColors.first().copy(alpha = 0.94f),
                        gradientColors.last()
                    )
                )
            )
            .border(
                width = 1.3.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.78f),
                        borderColor.copy(alpha = 0.90f),
                        gradientColors.last()
                    )
                ),
                shape = shape
            )
            .clickable(onClick = onClick)
    ) {
        // Card glossy sheen, subtle ambient glow & sweeping specular beam at 60fps
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            val t = progressState.value

            // Soft diagonal sheen on left half behind the Imam
            sheenPath.reset()
            sheenPath.moveTo(0f, 0f)
            sheenPath.lineTo(w * 0.50f, 0f)
            sheenPath.lineTo(w * 0.22f, h)
            sheenPath.lineTo(0f, h)
            sheenPath.close()
            drawPath(
                path = sheenPath,
                brush = Brush.linearGradient(
                    colors = listOf(Color.White.copy(alpha = 0.18f), Color.Transparent),
                    start = Offset(0f, 0f),
                    end = Offset(w * 0.45f, h)
                )
            )

            // Warm golden radial backlight behind the Imam Saheb
            val glowPulse = 0.20f + 0.10f * sin(t * 2f * PI.toFloat())
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        LuxuryBrightGold.copy(alpha = glowPulse),
                        Color(0xFF8CFFBB).copy(alpha = glowPulse * 0.45f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.20f, h * 0.52f),
                    radius = h * 0.78f
                ),
                radius = h * 0.78f,
                center = Offset(w * 0.20f, h * 0.52f)
            )

            // Periodic smooth specular light sweep across the whole card
            val sweepPhase = ((t - 0.15f) / 0.35f).coerceIn(0f, 1f)
            if (t in 0.15f..0.50f) {
                val beamX = -w * 0.35f + sweepPhase * (w * 1.7f)
                val beamW = w * 0.24f
                val beamPath = Path().apply {
                    moveTo(beamX, 0f)
                    lineTo(beamX + beamW, 0f)
                    lineTo(beamX + beamW - h * 0.45f, h)
                    lineTo(beamX - h * 0.45f, h)
                    close()
                }
                drawPath(
                    path = beamPath,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.22f),
                            Color.Transparent
                        ),
                        start = Offset(beamX - h * 0.2f, 0f),
                        end = Offset(beamX + beamW, h)
                    )
                )
            }

            // Crisp top inner specular rim
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.28f),
                        Color.White.copy(alpha = 0.85f),
                        Color.White.copy(alpha = 0.28f)
                    )
                ),
                start = Offset(12.dp.toPx(), 1.2.dp.toPx()),
                end = Offset(w - 12.dp.toPx(), 1.2.dp.toPx()),
                strokeWidth = 1.15.dp.toPx()
            )
            // Lower 3D bevel edge
            drawLine(
                color = Color.Black.copy(alpha = 0.24f),
                start = Offset(6.dp.toPx(), h - 1.5.dp.toPx()),
                end = Offset(w - 6.dp.toPx(), h - 1.5.dp.toPx()),
                strokeWidth = 2.5.dp.toPx()
            )
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 1.dp, end = 5.dp, top = 2.dp, bottom = 0.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 60fps Animated Cartoon Imam Saheb Mascot Stage
            ImamSahebCartoonCanvas(
                progressProvider = { progressState.value },
                modifier = Modifier
                    .width(60.dp)
                    .fillMaxHeight()
            )

            Spacer(modifier = Modifier.width(2.dp))

            // Right Side: Pulsing Golden Badge + Crisp 3D Title + Payment Subtitle + QR Cue
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 7.dp),
                verticalArrangement = Arrangement.Center
            ) {
                // Micro pulsing golden invite pill
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .graphicsLayer {
                            val t = progressState.value
                            val p = if (t in 0.68f..0.90f) {
                                1f + 0.09f * sin(((t - 0.68f) / 0.22f) * PI.toFloat())
                            } else {
                                1f
                            }
                            scaleX = p
                            scaleY = p
                        }
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xFFFFEC8E), Color(0xFFF3B728))
                            )
                        )
                        .border(0.7.dp, Color(0xFFFFF8D1), RoundedCornerShape(8.dp))
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.QrCode2,
                        contentDescription = null,
                        tint = Color(0xFF043026),
                        modifier = Modifier.size(9.5.dp)
                    )
                    Spacer(modifier = Modifier.width(2.5.dp))
                    Text(
                        text = "সদকা • QR স্ক্যান",
                        style = TextStyle(
                            fontFamily = HindSiliguriFontFamily,
                            color = Color(0xFF043026),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.ExtraBold,
                            lineHeight = 9.5.sp
                        ),
                        maxLines = 1
                    )
                }

                Spacer(modifier = Modifier.height(3.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Extruded3DText(
                        text = title,
                        style = TextStyle(
                            fontFamily = HindSiliguriFontFamily,
                            color = Color.White,
                            fontSize = 12.2.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        extrudeColor = gradientColors.last().copy(alpha = 0.95f),
                        highlightColor = Color.Transparent,
                        shadowColor = Color.Black.copy(alpha = 0.50f),
                        extrudeOffsetX = 0.75.dp,
                        extrudeOffsetY = 1.1.dp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.96f),
                        modifier = Modifier
                            .size(14.dp)
                            .graphicsLayer {
                                val t = progressState.value
                                translationX = sin(t * 4f * PI.toFloat()) * 1.8.dp.toPx()
                            }
                    )
                }

                Text(
                    text = subtitle,
                    style = TextStyle(
                        fontFamily = HindSiliguriFontFamily,
                        color = Color(0xFFEAFFF2),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.2).sp,
                        shadow = Shadow(
                            color = Color.Black.copy(alpha = 0.55f),
                            offset = Offset(0.7f, 1.1f),
                            blurRadius = 0.4f
                        )
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ImamSahebCartoonCanvas(
    progressProvider: () -> Float,
    modifier: Modifier = Modifier
) {
    val jubbahPath = remember { Path() }
    val shawlPath = remember { Path() }
    val beardPath = remember { Path() }
    val topiPath = remember { Path() }
    val sparklePath = remember { Path() }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        val t = progressProvider()
        val twoPi = (2.0 * PI).toFloat()

        // Smooth motion curves
        val breathY = sin(t * twoPi * 2f) * (h * 0.014f)

        // Friendly encouraging head nod during invite & after coin drops
        val headTilt = when {
            t < 0.25f -> sin(t / 0.25f * PI.toFloat()) * 5.5f
            t in 0.72f..0.95f -> sin((t - 0.72f) / 0.23f * PI.toFloat()) * -4.5f
            else -> sin(t * twoPi) * 1.5f
        }

        // Natural double-duration blink once per cycle
        val blinkClosed = when {
            t in 0.44f..0.48f -> sin((t - 0.44f) / 0.04f * PI.toFloat())
            else -> 0f
        }

        // Eyebrow lift during warm greeting & coin drop excitement
        val browLift = when {
            t < 0.30f -> sin(t / 0.30f * PI.toFloat()) * (h * 0.014f)
            t in 0.66f..0.88f -> sin((t - 0.66f) / 0.22f * PI.toFloat()) * (h * 0.016f)
            else -> 0f
        }

        // Inviting beckoning wave angle for Imam's raised arm (positive = swings outward left & up in Android Canvas)
        val armAngle = when {
            t < 0.32f -> 76f + sin(t / 0.32f * PI.toFloat()) * 32f // warmly beckoning outward & up
            t in 0.32f..0.68f -> 84f + sin((t - 0.32f) / 0.36f * PI.toFloat()) * 42f // lifting golden coin high toward box
            else -> 66f + sin((t - 0.68f) / 0.32f * PI.toFloat()) * 14f
        }

        // Coin arc lifecycle: 0.12..0.71 rises from hand & arcs into donation box slot
        val coinActive = t in 0.12f..0.71f
        val coinArcProgress = ((t - 0.30f) / 0.39f).coerceIn(0f, 1f)

        // Box happy bounce right when the coin enters the slot!
        val boxBounceT = ((t - 0.68f) / 0.18f).coerceIn(0f, 1f)
        val boxScaleX = if (boxBounceT > 0f && boxBounceT < 1f) {
            1f + sin(boxBounceT * PI.toFloat()) * 0.14f
        } else 1f
        val boxScaleY = if (boxBounceT > 0f && boxBounceT < 1f) {
            1f - sin(boxBounceT * PI.toFloat()) * 0.10f
        } else 1f

        val cx = w * 0.48f
        val headCenterY = h * 0.33f + breathY
        val headR = minOf(w * 0.21f, h * 0.17f)

        // 1. Rotating subtle golden sunburst halo behind Imam Saheb
        val haloCenter = Offset(cx, headCenterY + headR * 0.1f)
        val rayCount = 8
        rotate(degrees = t * 45f, pivot = haloCenter) {
            for (i in 0 until rayCount) {
                val a = (i * (360f / rayCount)) * (PI.toFloat() / 180f)
                val innerR = headR * 1.15f
                val outerR = headR * 1.92f
                drawLine(
                    color = LuxuryBrightGold.copy(alpha = 0.20f),
                    start = Offset(haloCenter.x + cos(a) * innerR, haloCenter.y + sin(a) * innerR),
                    end = Offset(haloCenter.x + cos(a) * outerR, haloCenter.y + sin(a) * outerR),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }

        // 2. White Jubbah / Panjabi torso & shoulders
        val bodyTopY = headCenterY + headR * 0.92f
        val shoulderHalfW = headR * 1.48f
        jubbahPath.reset()
        jubbahPath.moveTo(cx - shoulderHalfW * 1.05f, h + 4f)
        jubbahPath.cubicTo(
            cx - shoulderHalfW * 1.10f, bodyTopY + h * 0.10f,
            cx - shoulderHalfW * 0.80f, bodyTopY - 2f,
            cx - headR * 0.38f, bodyTopY
        )
        jubbahPath.lineTo(cx + headR * 0.38f, bodyTopY)
        jubbahPath.cubicTo(
            cx + shoulderHalfW * 0.80f, bodyTopY - 2f,
            cx + shoulderHalfW * 1.10f, bodyTopY + h * 0.10f,
            cx + shoulderHalfW * 1.05f, h + 4f
        )
        jubbahPath.close()

        drawPath(
            path = jubbahPath,
            brush = Brush.verticalGradient(
                colors = listOf(Color.White, Color(0xFFEAF4F8), Color(0xFFD5E6EE)),
                startY = bodyTopY,
                endY = h
            )
        )
        drawPath(
            path = jubbahPath,
            color = Color(0xFF0A4732).copy(alpha = 0.35f),
            style = Stroke(width = 1.dp.toPx(), join = StrokeJoin.Round)
        )

        // Traditional gold placket neckline on Jubbah
        drawLine(
            color = Color(0xFFE3B138),
            start = Offset(cx, bodyTopY + headR * 0.25f),
            end = Offset(cx, h * 0.88f),
            strokeWidth = 1.7.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawCircle(color = Color(0xFFD49617), radius = 1.4.dp.toPx(), center = Offset(cx, bodyTopY + headR * 0.56f))
        drawCircle(color = Color(0xFFD49617), radius = 1.4.dp.toPx(), center = Offset(cx, bodyTopY + headR * 0.88f))

        // Draped emerald & gold Imam shawl (Rumal) across shoulder
        shawlPath.reset()
        shawlPath.moveTo(cx - headR * 0.92f, bodyTopY + headR * 0.06f)
        shawlPath.quadraticTo(
            cx - headR * 0.12f, bodyTopY + headR * 0.55f,
            cx + headR * 0.88f, bodyTopY + headR * 0.04f
        )
        shawlPath.lineTo(cx + headR * 1.12f, bodyTopY + headR * 0.28f)
        shawlPath.quadraticTo(
            cx - headR * 0.08f, bodyTopY + headR * 0.90f,
            cx - headR * 1.10f, bodyTopY + headR * 0.34f
        )
        shawlPath.close()

        drawPath(
            path = shawlPath,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF0D7A52), Color(0xFF064E35)),
                start = Offset(cx - headR, bodyTopY),
                end = Offset(cx + headR, bodyTopY + headR * 0.8f)
            )
        )
        // Thin golden border stripe on shawl
        drawLine(
            color = LuxuryBrightGold,
            start = Offset(cx - headR * 0.90f, bodyTopY + headR * 0.32f),
            end = Offset(cx + headR * 0.92f, bodyTopY + headR * 0.28f),
            strokeWidth = 1.1.dp.toPx(),
            cap = StrokeCap.Round
        )

        // 3. Neck
        drawRoundRect(
            color = Color(0xFFE7AE82),
            topLeft = Offset(cx - headR * 0.28f, headCenterY + headR * 0.72f),
            size = Size(headR * 0.56f, headR * 0.42f),
            cornerRadius = CornerRadius(4f, 4f)
        )

        // 4. Expressive Head (nodding warmly)
        rotate(degrees = headTilt, pivot = Offset(cx, headCenterY + headR * 0.82f)) {
            // Soft ears
            drawCircle(
                color = Color(0xFFE6AD80),
                radius = headR * 0.21f,
                center = Offset(cx - headR * 0.94f, headCenterY + headR * 0.05f)
            )
            drawCircle(
                color = Color(0xFFE6AD80),
                radius = headR * 0.21f,
                center = Offset(cx + headR * 0.94f, headCenterY + headR * 0.05f)
            )

            // Face base with gentle 3D radial shading
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFBE0C3), Color(0xFFF2C298), Color(0xFFDD9F70)),
                    center = Offset(cx - headR * 0.25f, headCenterY - headR * 0.22f),
                    radius = headR * 1.4f
                ),
                radius = headR * 0.96f,
                center = Offset(cx, headCenterY)
            )

            // Subtle rosy warm cheeks
            drawOval(
                color = Color(0xFFEE897A).copy(alpha = 0.28f),
                topLeft = Offset(cx - headR * 0.72f, headCenterY + headR * 0.08f),
                size = Size(headR * 0.36f, headR * 0.20f)
            )
            drawOval(
                color = Color(0xFFEE897A).copy(alpha = 0.28f),
                topLeft = Offset(cx + headR * 0.36f, headCenterY + headR * 0.08f),
                size = Size(headR * 0.36f, headR * 0.20f)
            )

            // Kind rounded beard (clean dignified white/silver-grey)
            beardPath.reset()
            beardPath.moveTo(cx - headR * 0.88f, headCenterY + headR * 0.14f)
            beardPath.quadraticTo(
                cx - headR * 0.95f, headCenterY + headR * 0.92f,
                cx, headCenterY + headR * 1.24f
            )
            beardPath.quadraticTo(
                cx + headR * 0.95f, headCenterY + headR * 0.92f,
                cx + headR * 0.88f, headCenterY + headR * 0.14f
            )
            beardPath.quadraticTo(
                cx + headR * 0.56f, headCenterY + headR * 0.52f,
                cx, headCenterY + headR * 0.42f
            )
            beardPath.quadraticTo(
                cx - headR * 0.56f, headCenterY + headR * 0.52f,
                cx - headR * 0.88f, headCenterY + headR * 0.14f
            )
            beardPath.close()

            drawPath(
                path = beardPath,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFFFFF), Color(0xFFEBF1F5), Color(0xFFD5E0E6)),
                    startY = headCenterY + headR * 0.2f,
                    endY = headCenterY + headR * 1.25f
                )
            )
            drawPath(
                path = beardPath,
                color = Color(0xFF9EB0BA).copy(alpha = 0.55f),
                style = Stroke(width = 0.9.dp.toPx(), join = StrokeJoin.Round)
            )

            // Gentle eyebrows
            val browY = headCenterY - headR * 0.26f - browLift
            val browColor = Color(0xFF6B7780)
            drawLine(
                color = browColor,
                start = Offset(cx - headR * 0.52f, browY + headR * 0.04f),
                end = Offset(cx - headR * 0.18f, browY - headR * 0.03f),
                strokeWidth = 1.6.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = browColor,
                start = Offset(cx + headR * 0.18f, browY - headR * 0.03f),
                end = Offset(cx + headR * 0.52f, browY + headR * 0.04f),
                strokeWidth = 1.6.dp.toPx(),
                cap = StrokeCap.Round
            )

            // Blinking friendly eyes
            val eyeY = headCenterY - headR * 0.06f
            val eyeOpenScale = (1f - blinkClosed * 0.90f).coerceIn(0.10f, 1f)
            val eyeRx = headR * 0.13f
            val eyeRy = headR * 0.15f * eyeOpenScale
            drawOval(
                color = Color(0xFF1F2A33),
                topLeft = Offset(cx - headR * 0.36f - eyeRx, eyeY - eyeRy),
                size = Size(eyeRx * 2f, eyeRy * 2f)
            )
            drawOval(
                color = Color(0xFF1F2A33),
                topLeft = Offset(cx + headR * 0.36f - eyeRx, eyeY - eyeRy),
                size = Size(eyeRx * 2f, eyeRy * 2f)
            )
            if (eyeOpenScale > 0.4f) {
                drawCircle(
                    color = Color.White,
                    radius = eyeRx * 0.40f,
                    center = Offset(cx - headR * 0.39f, eyeY - eyeRy * 0.34f)
                )
                drawCircle(
                    color = Color.White,
                    radius = eyeRx * 0.40f,
                    center = Offset(cx + headR * 0.33f, eyeY - eyeRy * 0.34f)
                )
            }

            // Cute small nose
            drawCircle(
                color = Color(0xFFD99568),
                radius = headR * 0.09f,
                center = Offset(cx, headCenterY + headR * 0.11f)
            )

            // Warm cheerful smile inside the beard opening
            drawArc(
                color = Color(0xFF8C3932),
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(cx - headR * 0.24f, headCenterY + headR * 0.18f),
                size = Size(headR * 0.48f, headR * 0.24f),
                style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
            )

            // Crisp embroidered White Kufi / Topi Cap with Royal Gold Trim
            val topiBottomY = headCenterY - headR * 0.38f
            topiPath.reset()
            topiPath.moveTo(cx - headR * 0.96f, topiBottomY)
            topiPath.cubicTo(
                cx - headR * 0.98f, topiBottomY - headR * 0.98f,
                cx + headR * 0.98f, topiBottomY - headR * 0.98f,
                cx + headR * 0.96f, topiBottomY
            )
            topiPath.quadraticTo(cx, topiBottomY + headR * 0.14f, cx - headR * 0.96f, topiBottomY)
            topiPath.close()

            drawPath(
                path = topiPath,
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White, Color(0xFFF3F8FB), Color(0xFFDBE7EF)),
                    startY = topiBottomY - headR * 0.95f,
                    endY = topiBottomY + headR * 0.12f
                )
            )
            drawPath(
                path = topiPath,
                color = Color(0xFF0A4732).copy(alpha = 0.28f),
                style = Stroke(width = 0.9.dp.toPx(), join = StrokeJoin.Round)
            )

            // Gold embroidered rim band across Kufi
            val bandY = topiBottomY - headR * 0.14f
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFFC78E18), Color(0xFFFFEC94), Color(0xFFC78E18))
                ),
                start = Offset(cx - headR * 0.90f, bandY),
                end = Offset(cx + headR * 0.90f, bandY),
                strokeWidth = 2.6.dp.toPx(),
                cap = StrokeCap.Round
            )
            // Decorative embroidered gold diamond dots along cap band
            for (k in -2..2) {
                drawCircle(
                    color = Color(0xFF09593B),
                    radius = 1.0.dp.toPx(),
                    center = Offset(cx + k * headR * 0.30f, bandY)
                )
            }
        }

        // 5. Animated Inviting / Beckoning Arm (Left side of canvas = Imam's raised right arm)
        val shoulderLeft = Offset(cx - headR * 0.88f, bodyTopY + headR * 0.36f)
        val armReach = headR * 0.86f
        rotate(degrees = armAngle, pivot = shoulderLeft) {
            // Sleeve
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFDCE9F0))),
                topLeft = Offset(shoulderLeft.x - headR * 0.24f, shoulderLeft.y - headR * 0.12f),
                size = Size(headR * 0.44f, armReach + headR * 0.08f),
                cornerRadius = CornerRadius(10f, 10f)
            )
            // Warm open inviting hand
            drawCircle(
                color = Color(0xFFF3C69F),
                radius = headR * 0.24f,
                center = Offset(shoulderLeft.x - headR * 0.04f, shoulderLeft.y + armReach)
            )
        }
        // Compute exact animated hand tip position for coin launch
        val rad = (armAngle * PI / 180.0).toFloat()
        val localDx = -headR * 0.04f
        val localDy = armReach
        val handWorldX = shoulderLeft.x + localDx * cos(rad) - localDy * sin(rad)
        val handWorldY = shoulderLeft.y + localDx * sin(rad) + localDy * cos(rad)

        // Imam's supporting arm gently holding the donation box from the side
        val shoulderRight = Offset(cx + headR * 0.84f, bodyTopY + headR * 0.42f)
        rotate(degrees = -26f, pivot = shoulderRight) {
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFD5E4EC))),
                topLeft = Offset(shoulderRight.x - headR * 0.20f, shoulderRight.y - headR * 0.10f),
                size = Size(headR * 0.40f, headR * 0.92f),
                cornerRadius = CornerRadius(10f, 10f)
            )
        }

        // 6. Mini Glowing Charity / Donation Box (bottom right corner of mascot stage)
        val boxW = w * 0.35f
        val boxH = h * 0.28f
        val boxCenter = Offset(w * 0.79f, h * 0.81f + breathY * 0.35f)

        scale(scaleX = boxScaleX, scaleY = boxScaleY, pivot = boxCenter) {
            val boxLeft = boxCenter.x - boxW * 0.5f
            val boxTop = boxCenter.y - boxH * 0.5f

            // Soft drop shadow beneath donation box
            drawOval(
                color = Color.Black.copy(alpha = 0.28f),
                topLeft = Offset(boxLeft - 2f, boxTop + boxH - 4f),
                size = Size(boxW + 4f, 6f)
            )

            // Box body (rich royal emerald with golden rim)
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF0A6847), Color(0xFF043D29))
                ),
                topLeft = Offset(boxLeft, boxTop + boxH * 0.18f),
                size = Size(boxW, boxH * 0.82f),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
            )
            // Box lid (warm gleaming metallic gold)
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFF0A0), Color(0xFFEBAC1C), Color(0xFFBC7D08))
                ),
                topLeft = Offset(boxLeft - 2f, boxTop),
                size = Size(boxW + 4f, boxH * 0.28f),
                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
            )
            // Dark coin slot on top lid
            drawRoundRect(
                color = Color(0xFF281902),
                topLeft = Offset(boxCenter.x - boxW * 0.28f, boxTop + boxH * 0.08f),
                size = Size(boxW * 0.56f, 2.5.dp.toPx()),
                cornerRadius = CornerRadius(2f, 2f)
            )
            // Gold border around box
            drawRoundRect(
                color = LuxuryBrightGold,
                topLeft = Offset(boxLeft, boxTop + boxH * 0.18f),
                size = Size(boxW, boxH * 0.82f),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                style = Stroke(width = 1.dp.toPx())
            )
            // Tiny golden crescent dot emblem on box front
            drawCircle(
                color = LuxuryBrightGold,
                radius = boxW * 0.16f,
                center = Offset(boxCenter.x, boxTop + boxH * 0.62f)
            )
            drawCircle(
                color = Color(0xFF064C34),
                radius = boxW * 0.13f,
                center = Offset(boxCenter.x + boxW * 0.06f, boxTop + boxH * 0.59f)
            )
        }

        // 7. Spinning Golden ₹ Coin arcing gracefully from Imam's beckoning hand -> Donation Box!
        if (coinActive) {
            val startPos = Offset(handWorldX.coerceIn(w * 0.10f, w * 0.35f), handWorldY.coerceIn(h * 0.22f, h * 0.68f))
            val endPos = Offset(boxCenter.x, boxCenter.y - boxH * 0.42f)
            val ctrlPos = Offset(w * 0.56f, h * 0.04f)

            val u = coinArcProgress
            val invU = 1f - u
            val coinX = if (t < 0.30f) {
                startPos.x
            } else {
                invU * invU * startPos.x + 2f * invU * u * ctrlPos.x + u * u * endPos.x
            }
            val coinY = if (t < 0.30f) {
                startPos.y - abs(sin((t - 0.12f) / 0.18f * PI.toFloat())) * (h * 0.07f)
            } else {
                invU * invU * startPos.y + 2f * invU * u * ctrlPos.y + u * u * endPos.y
            }

            // 3D coin flip squash while arcing
            val spinWidthScale = (0.35f + 0.65f * abs(cos(u * PI.toFloat() * 3f))).coerceIn(0.35f, 1f)
            val coinR = headR * 0.44f
            val coinAlpha = if (t > 0.66f) ((0.71f - t) / 0.05f).coerceIn(0f, 1f) else 1f

            // Soft golden trail spark right behind the coin
            if (u in 0.05f..0.95f) {
                drawCircle(
                    color = LuxuryBrightGold.copy(alpha = 0.28f * coinAlpha),
                    radius = coinR * 1.45f,
                    center = Offset(coinX, coinY)
                )
            }

            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFF8C4), Color(0xFFFFCE3B), Color(0xFFC9870A)),
                    center = Offset(coinX - coinR * 0.2f, coinY - coinR * 0.2f),
                    radius = coinR * 1.2f
                ),
                topLeft = Offset(coinX - coinR * spinWidthScale, coinY - coinR),
                size = Size(coinR * 2f * spinWidthScale, coinR * 2f),
                alpha = coinAlpha
            )
            drawOval(
                color = Color(0xFF9C6602).copy(alpha = 0.85f * coinAlpha),
                topLeft = Offset(coinX - coinR * spinWidthScale, coinY - coinR),
                size = Size(coinR * 2f * spinWidthScale, coinR * 2f),
                style = Stroke(width = 1.dp.toPx())
            )
            // Inner gold coin shimmer line
            drawOval(
                color = Color(0xFFFFFBE0).copy(alpha = 0.72f * coinAlpha),
                topLeft = Offset(coinX - coinR * 0.65f * spinWidthScale, coinY - coinR * 0.65f),
                size = Size(coinR * 1.3f * spinWidthScale, coinR * 1.3f),
                style = Stroke(width = 0.8.dp.toPx())
            )
        }

        // 8. Celebratory golden burst ring + sparkles when coin drops into box!
        if (t in 0.67f..0.96f) {
            val burstT = ((t - 0.67f) / 0.29f).coerceIn(0f, 1f)
            val burstOrigin = Offset(boxCenter.x, boxCenter.y - boxH * 0.45f)
            val burstAlpha = (1f - burstT).coerceIn(0f, 1f)

            drawCircle(
                color = LuxuryBrightGold.copy(alpha = 0.65f * burstAlpha),
                radius = 4.dp.toPx() + burstT * 14.dp.toPx(),
                center = burstOrigin,
                style = Stroke(width = 1.5.dp.toPx())
            )

            drawSparkleStar(
                path = sparklePath,
                center = Offset(burstOrigin.x - 10.dp.toPx() * burstT, burstOrigin.y - 12.dp.toPx() * burstT),
                radius = (3.5.dp.toPx() * (1f - burstT * 0.45f)),
                color = Color(0xFFFFF5B0).copy(alpha = burstAlpha)
            )
            drawSparkleStar(
                path = sparklePath,
                center = Offset(burstOrigin.x + 9.dp.toPx() * burstT, burstOrigin.y - 9.dp.toPx() * burstT),
                radius = (3.0.dp.toPx() * (1f - burstT * 0.45f)),
                color = LuxuryBrightGold.copy(alpha = burstAlpha)
            )
            drawSparkleStar(
                path = sparklePath,
                center = Offset(burstOrigin.x, burstOrigin.y - 16.dp.toPx() * burstT),
                radius = (2.6.dp.toPx() * (1f - burstT * 0.45f)),
                color = Color.White.copy(alpha = burstAlpha)
            )
        }

        // Constant delicate twinkle near Imam's topi
        val twinkle = abs(sin(t * twoPi * 1.5f))
        drawSparkleStar(
            path = sparklePath,
            center = Offset(cx - headR * 1.05f, headCenterY - headR * 0.85f),
            radius = 2.6.dp.toPx() * (0.4f + 0.6f * twinkle),
            color = Color(0xFFFFF6BF).copy(alpha = 0.4f + 0.55f * twinkle)
        )
    }
}

private fun DrawScope.drawSparkleStar(
    path: Path,
    center: Offset,
    radius: Float,
    color: Color
) {
    if (radius <= 0.3f) return
    val inner = radius * 0.30f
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
