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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.model.AnomalyKind
import com.example.ui.theme.CrtBorder
import com.example.ui.theme.CrtVoidBlack
import com.example.ui.theme.PhosphorGreen
import com.example.ui.theme.SignalCrimson
import com.example.ui.theme.StaticWhite
import com.example.ui.theme.VhsAmber
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CrtMonitorFrame(
    modifier: Modifier = Modifier,
    scanlineAlpha: Float = 0.22f,
    staticIntensity: Float = 0.12f,
    trackingOffset: Float = 0f,
    isBlackout: Boolean = false,
    threatPulse: Float = 0f,
    content: @Composable BoxScope.() -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "crt_anim")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "noise_phase"
    )
    val rollBand by infiniteTransition.animateFloat(
        initialValue = -0.2f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "roll_band"
    )

    val bezelShape = RoundedCornerShape(14.dp)
    val borderColor = if (threatPulse > 0.25f) {
        SignalCrimson.copy(alpha = 0.55f + 0.45f * threatPulse)
    } else {
        CrtBorder
    }

    Box(
        modifier = modifier
            .clip(bezelShape)
            .background(CrtVoidBlack)
            .border(width = 2.dp, color = borderColor, shape = bezelShape)
    ) {
        if (!isBlackout) {
            content()
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(CrtVoidBlack),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "SEÑAL CORTADA // ESPERANDO...",
                    style = MaterialTheme.typography.headlineMedium,
                    color = PhosphorGreen.copy(alpha = 0.6f)
                )
            }
        }

        // Scanlines, VHS tracking tear, static specks, and CRT vignette
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            if (!isBlackout) {
                // Horizontal CRT scanlines
                val step = 5f
                var y = 0f
                while (y < h) {
                    drawLine(
                        color = Color.Black.copy(alpha = scanlineAlpha),
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 2f
                    )
                    y += step
                }

                // Moving faint CRT refresh bar
                val bandY = rollBand * h
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.06f),
                            Color.Transparent
                        ),
                        startY = bandY - 30f,
                        endY = bandY + 30f
                    ),
                    topLeft = Offset(0f, bandY - 30f),
                    size = Size(w, 60f)
                )

                // VHS Tracking tear lines when tracking is off or static spikes
                val totalNoise = (staticIntensity + kotlin.math.abs(trackingOffset)).coerceIn(0f, 1f)
                if (totalNoise > 0.08f) {
                    val tearCount = (totalNoise * 26).toInt().coerceAtLeast(3)
                    for (i in 0 until tearCount) {
                        val seed = phase * 3.17f + i * 73.13f
                        val ny = ((sin(seed) * 0.5f + 0.5f) * h)
                        val nw = ((cos(seed * 1.3f) * 0.5f + 0.5f) * w * 0.65f) + w * 0.15f
                        val nx = ((sin(seed * 2.1f) * 0.5f + 0.5f) * (w - nw)).coerceAtLeast(0f)
                        drawRect(
                            color = StaticWhite.copy(alpha = (totalNoise * 0.42f).coerceAtMost(0.55f)),
                            topLeft = Offset(nx, ny),
                            size = Size(nw, 2.5f + totalNoise * 4f)
                        )
                    }
                }

                // Bottom VHS head-switching noise band when tracking is misaligned
                if (kotlin.math.abs(trackingOffset) > 0.15f) {
                    val bandHeight = (kotlin.math.abs(trackingOffset) * 34f).coerceAtMost(44f)
                    drawRect(
                        color = Color.White.copy(alpha = 0.18f),
                        topLeft = Offset(0f, h - bandHeight),
                        size = Size(w, bandHeight)
                    )
                }
            }

            // Threat crimson edge vignette
            if (threatPulse > 0.05f) {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.Transparent,
                            SignalCrimson.copy(alpha = (threatPulse * 0.45f).coerceAtMost(0.6f))
                        ),
                        center = Offset(w / 2f, h / 2f),
                        radius = w * 0.72f
                    )
                )
            }

            // Classic curved CRT corner vignette
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.Black.copy(alpha = 0.62f)
                    ),
                    center = Offset(w / 2f, h / 2f),
                    radius = w * 0.76f
                )
            )
        }
    }
}

@Composable
fun RecStatusBadge(
    label: String,
    isAlert: Boolean = false,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "rec_blink")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "rec_alpha"
    )

    Row(
        modifier = modifier
            .background(Color.Black.copy(alpha = 0.72f), RoundedCornerShape(4.dp))
            .border(
                width = 1.dp,
                color = if (isAlert) SignalCrimson.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.18f),
                shape = RoundedCornerShape(4.dp)
            )
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background((if (isAlert) SignalCrimson else SignalCrimson).copy(alpha = alpha))
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (isAlert) SignalCrimson else StaticWhite
        )
    }
}

@Composable
fun AnomalyFeedOverlay(
    anomalyKind: AnomalyKind?,
    severity: Float,
    channelSeed: Int,
    modifier: Modifier = Modifier
) {
    if (anomalyKind == null) return

    val infiniteTransition = rememberInfiniteTransition(label = "anomaly_anim")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "anomaly_pulse"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        when (anomalyKind) {
            AnomalyKind.INTRUSO -> drawIntruderFigure(severity, pulse, channelSeed)
            AnomalyKind.DISTORSION -> drawSignalDistortion(severity, pulse)
            AnomalyKind.OBJETO_ALTERADO -> drawAlteredObject(severity, pulse, channelSeed)
            AnomalyKind.ENTIDAD_PANTALLA -> drawScreenEntity(severity, pulse)
        }
    }
}

private fun DrawScope.drawIntruderFigure(severity: Float, pulse: Float, seed: Int) {
    val w = size.width
    val h = size.height
    val xShift = when (seed % 3) {
        0 -> 0.50f
        1 -> 0.34f
        else -> 0.66f
    }
    val cx = w * xShift
    val scale = 0.72f + severity * 0.45f
    val headY = h * (0.48f - severity * 0.08f) + sin(pulse * PI).toFloat() * 3f
    val torsoH = h * 0.36f * scale
    val headR = w * 0.042f * scale

    // Elongated black silhouette
    drawOval(
        color = Color.Black.copy(alpha = 0.94f),
        topLeft = Offset(cx - headR * 1.45f, headY + headR * 0.7f),
        size = Size(headR * 2.9f, torsoH)
    )
    drawCircle(
        color = Color.Black.copy(alpha = 0.96f),
        radius = headR,
        center = Offset(cx, headY)
    )
    // Pale pinprick staring eyes
    val eyeAlpha = (0.55f + 0.45f * pulse) * severity.coerceAtLeast(0.55f)
    val eyeSpread = headR * 0.36f
    drawCircle(
        color = StaticWhite.copy(alpha = eyeAlpha),
        radius = (headR * 0.14f).coerceAtLeast(2.5f),
        center = Offset(cx - eyeSpread, headY - headR * 0.05f)
    )
    drawCircle(
        color = StaticWhite.copy(alpha = eyeAlpha),
        radius = (headR * 0.14f).coerceAtLeast(2.5f),
        center = Offset(cx + eyeSpread, headY - headR * 0.05f)
    )
}

private fun DrawScope.drawSignalDistortion(severity: Float, pulse: Float) {
    val w = size.width
    val h = size.height
    // Anomalous concentric broadcast sigil + chromatic tear stripes
    val center = Offset(w * 0.5f, h * 0.46f)
    val baseRadius = w * (0.14f + 0.03f * pulse)
    for (ring in 1..3) {
        drawCircle(
            color = SignalCrimson.copy(alpha = (0.28f + 0.25f * pulse) / ring),
            radius = baseRadius * ring * 0.6f,
            center = center,
            style = Stroke(width = 2.5f)
        )
    }
    // Broken diagonal signal tear
    val tearY = h * (0.25f + 0.45f * pulse)
    drawRect(
        color = PhosphorGreen.copy(alpha = 0.22f * severity),
        topLeft = Offset(0f, tearY),
        size = Size(w, 10f)
    )
    drawRect(
        color = SignalCrimson.copy(alpha = 0.28f * severity),
        topLeft = Offset(0f, tearY + 8f),
        size = Size(w, 6f)
    )
}

private fun DrawScope.drawAlteredObject(severity: Float, pulse: Float, seed: Int) {
    val w = size.width
    val h = size.height
    val pos = Offset(
        x = w * if (seed % 2 == 0) 0.28f else 0.72f,
        y = h * 0.60f
    )
    // Unsettling floating crimson glyph / manifested hatch mark
    val s = w * 0.08f
    val path = Path().apply {
        moveTo(pos.x - s, pos.y - s)
        lineTo(pos.x + s, pos.y + s)
        moveTo(pos.x + s, pos.y - s)
        lineTo(pos.x - s, pos.y + s)
    }
    drawPath(
        path = path,
        color = SignalCrimson.copy(alpha = 0.45f + 0.4f * pulse),
        style = Stroke(width = 4f)
    )
    drawCircle(
        color = VhsAmber.copy(alpha = 0.25f + 0.35f * severity),
        radius = s * (1.25f + 0.1f * pulse),
        center = pos,
        style = Stroke(width = 2.5f)
    )
}

private fun DrawScope.drawScreenEntity(severity: Float, pulse: Float) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.46f
    val scale = 0.85f + severity * 0.85f
    val faceR = w * 0.14f * scale

    // Looming shadowed face right against the glass
    drawOval(
        color = Color.Black.copy(alpha = 0.92f),
        topLeft = Offset(cx - faceR * 0.82f, cy - faceR * 1.1f),
        size = Size(faceR * 1.64f, faceR * 2.3f)
    )
    // Wide unblinking hollow eyes + faint crimson pupils
    val eyeR = faceR * 0.22f
    val eyeY = cy - faceR * 0.18f
    val eyeOffset = faceR * 0.36f
    drawCircle(
        color = StaticWhite.copy(alpha = 0.88f),
        radius = eyeR,
        center = Offset(cx - eyeOffset, eyeY)
    )
    drawCircle(
        color = StaticWhite.copy(alpha = 0.88f),
        radius = eyeR,
        center = Offset(cx + eyeOffset, eyeY)
    )
    drawCircle(
        color = SignalCrimson.copy(alpha = 0.75f + 0.25f * pulse),
        radius = eyeR * 0.35f,
        center = Offset(cx - eyeOffset + pulse * 2f, eyeY)
    )
    drawCircle(
        color = SignalCrimson.copy(alpha = 0.75f + 0.25f * pulse),
        radius = eyeR * 0.35f,
        center = Offset(cx + eyeOffset + pulse * 2f, eyeY)
    )
    // Distorted open mouth void
    drawOval(
        color = Color.Black,
        topLeft = Offset(cx - faceR * 0.26f, cy + faceR * 0.22f),
        size = Size(faceR * 0.52f, faceR * (0.45f + 0.12f * pulse))
    )
    drawOval(
        color = SignalCrimson.copy(alpha = 0.5f),
        topLeft = Offset(cx - faceR * 0.26f, cy + faceR * 0.22f),
        size = Size(faceR * 0.52f, faceR * (0.45f + 0.12f * pulse)),
        style = Stroke(width = 2f)
    )
}
