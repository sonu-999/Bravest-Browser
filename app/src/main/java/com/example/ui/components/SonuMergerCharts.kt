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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.example.downloads.util.ByteFormatter
import com.example.ui.theme.AetherInk
import com.example.ui.theme.AetherType

/**
 * AETHER AMOLED Speed Merger Canvas:
 * Dual-network converging animated flow lines (Wi-Fi + Cellular -> Merged Total).
 */
@Composable
fun AetherSpeedMergerCanvas(
    wifiSpeedMBps: Float,
    cellularSpeedMBps: Float,
    wifiStreams: Int,
    cellularStreams: Int,
    isWifiConnected: Boolean,
    isCellularConnected: Boolean,
    isWifiActive: Boolean,
    isCellularActive: Boolean,
    isPaused: Boolean,
    unitMode: String,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "merger_flow")
    val phase by infiniteTransition.animateFloat(
        initialValue = 28f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "dash_phase"
    )

    val textMeasurer = rememberTextMeasurer()
    val wifiActive = isWifiConnected && isWifiActive
    val cellActive = isCellularConnected && isCellularActive
    val wifiSpeedText = ByteFormatter.formatSpeedText(wifiSpeedMBps, unitMode)
    val cellSpeedText = ByteFormatter.formatSpeedText(cellularSpeedMBps, unitMode)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(92.dp)
    ) {
        val w = size.width
        val h = size.height
        val leftMargin = 4.dp.toPx()
        val convY = h * 0.5f

        if (wifiActive && cellActive) {
            val wifiY = h * 0.25f
            val cellY = h * 0.75f

            val wifiLbl = textMeasurer.measure("WI-FI", AetherType.MonoMeta.copy(color = AetherInk.Grey))
            val wifiVal = textMeasurer.measure(wifiSpeedText, AetherType.MonoValue.copy(color = AetherInk.BraveFlame))
            val cellLbl = textMeasurer.measure("CELL", AetherType.MonoMeta.copy(color = AetherInk.Grey))
            val cellVal = textMeasurer.measure(cellSpeedText, AetherType.MonoValue.copy(color = AetherInk.OffWhite))

            val maxTextW = maxOf(
                wifiLbl.size.width, wifiVal.size.width,
                cellLbl.size.width, cellVal.size.width
            ).toFloat()
            val nodeX = (leftMargin + maxTextW + 12.dp.toPx()).coerceAtMost(w - 60.dp.toPx())
            val convX = (w - 22.dp.toPx()).coerceAtLeast(nodeX + 36.dp.toPx())

            drawText(wifiLbl, topLeft = Offset(leftMargin, wifiY - 16.dp.toPx()))
            drawText(wifiVal, topLeft = Offset(leftMargin, wifiY - 1.dp.toPx()))
            drawText(cellLbl, topLeft = Offset(leftMargin, cellY - 16.dp.toPx()))
            drawText(cellVal, topLeft = Offset(leftMargin, cellY - 1.dp.toPx()))

            // Wi-Fi node + curved flow
            drawCircle(AetherInk.BraveFlame.copy(alpha = 0.25f), 7.dp.toPx(), Offset(nodeX, wifiY))
            drawCircle(AetherInk.BraveFlame, 4.dp.toPx(), Offset(nodeX, wifiY))
            val wifiPath = Path().apply {
                moveTo(nodeX + 4.dp.toPx(), wifiY)
                cubicTo((nodeX + convX) / 2f, wifiY, (nodeX + convX) / 2f, convY, convX, convY)
            }
            drawPath(
                path = wifiPath,
                color = AetherInk.BraveFlame,
                style = Stroke(
                    width = 2.2.dp.toPx(),
                    cap = StrokeCap.Round,
                    pathEffect = if (!isPaused) PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 7.dp.toPx()), phase * density) else null
                )
            )

            // Cellular node + curved flow
            drawCircle(AetherInk.White.copy(alpha = 0.22f), 7.dp.toPx(), Offset(nodeX, cellY))
            drawCircle(AetherInk.White, 4.dp.toPx(), Offset(nodeX, cellY))
            val cellPath = Path().apply {
                moveTo(nodeX + 4.dp.toPx(), cellY)
                cubicTo((nodeX + convX) / 2f, cellY, (nodeX + convX) / 2f, convY, convX, convY)
            }
            drawPath(
                path = cellPath,
                color = AetherInk.OffWhite,
                style = Stroke(
                    width = 2.2.dp.toPx(),
                    cap = StrokeCap.Round,
                    pathEffect = if (!isPaused) PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 7.dp.toPx()), phase * density) else null
                )
            )

            drawConvergenceNode(convX, convY, w)
        } else if (wifiActive || cellActive) {
            val isWifi = wifiActive
            val color = if (isWifi) AetherInk.BraveFlame else AetherInk.OffWhite
            val label = if (isWifi) "WI-FI" else "CELLULAR"
            val speedText = if (isWifi) wifiSpeedText else cellSpeedText

            val lbl = textMeasurer.measure(label, AetherType.MonoMeta.copy(color = AetherInk.Grey))
            val spd = textMeasurer.measure(speedText, AetherType.MonoValue.copy(color = color))
            val maxTextW = maxOf(lbl.size.width, spd.size.width).toFloat()
            val nodeX = (leftMargin + maxTextW + 12.dp.toPx()).coerceAtMost(w - 54.dp.toPx())
            val convX = (w - 22.dp.toPx()).coerceAtLeast(nodeX + 32.dp.toPx())

            drawText(lbl, topLeft = Offset(leftMargin, convY - 16.dp.toPx()))
            drawText(spd, topLeft = Offset(leftMargin, convY - 1.dp.toPx()))
            drawCircle(color.copy(alpha = 0.25f), 7.dp.toPx(), Offset(nodeX, convY))
            drawCircle(color, 4.dp.toPx(), Offset(nodeX, convY))

            drawLine(
                color = color,
                start = Offset(nodeX + 4.dp.toPx(), convY),
                end = Offset(convX, convY),
                strokeWidth = 2.2.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = if (!isPaused) PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 7.dp.toPx()), phase * density) else null
            )

            drawConvergenceNode(convX, convY, w)
        } else {
            val off = textMeasurer.measure("OFFLINE", AetherType.MonoMeta.copy(color = AetherInk.Dim))
            drawText(off, topLeft = Offset(leftMargin, convY - 8.dp.toPx()))
            drawCircle(AetherInk.Dim, 4.dp.toPx(), Offset(leftMargin + off.size.width + 12.dp.toPx(), convY))
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawConvergenceNode(
    convX: Float,
    convY: Float,
    w: Float
) {
    drawCircle(AetherInk.Edge, 7.dp.toPx(), Offset(convX, convY), style = Stroke(1.5.dp.toPx()))
    drawCircle(AetherInk.White, 3.2.dp.toPx(), Offset(convX, convY))
    val arrowEndX = (w - 2.dp.toPx()).coerceAtLeast(convX + 16.dp.toPx())
    drawLine(
        color = AetherInk.White,
        start = Offset(convX + 7.dp.toPx(), convY),
        end = Offset(arrowEndX - 6.dp.toPx(), convY),
        strokeWidth = 2.5.dp.toPx(),
        cap = StrokeCap.Round
    )
    val arrowHead = Path().apply {
        moveTo(arrowEndX, convY)
        lineTo(arrowEndX - 7.dp.toPx(), convY - 4.5.dp.toPx())
        lineTo(arrowEndX - 7.dp.toPx(), convY + 4.5.dp.toPx())
        close()
    }
    drawPath(arrowHead, color = AetherInk.White)
}

/**
 * AETHER AMOLED 60s Dual-Series Throughput Waveform.
 */
@Composable
fun AetherThroughputChartCanvas(
    history: List<Float>,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(106.dp)
            .clip(AetherCorners.Small)
            .background(AetherInk.Deep)
            .border(1.dp, AetherInk.Hairline, AetherCorners.Small)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            drawLine(AetherInk.Hairline, Offset(0f, h * 0.33f), Offset(w, h * 0.33f), 1.dp.toPx())
            drawLine(AetherInk.Hairline, Offset(0f, h * 0.66f), Offset(w, h * 0.66f), 1.dp.toPx())

            if (history.size < 2) return@Canvas
            val dataPeak = history.maxOrNull() ?: 1f
            val ceiling = maxOf(dataPeak * 1.25f, 0.2f)
            val count = history.size

            val totalPoints = ArrayList<Offset>(count)
            val wifiPoints = ArrayList<Offset>(count)
            for (i in 0 until count) {
                val spd = history[i]
                val ratio = if (spd > 0.05f) (spd / ceiling).coerceIn(0.02f, 0.94f) else 0f
                val wifiNorm = if (spd > 0.05f) ratio * 0.7f else 0f
                val x = (i.toFloat() / (count - 1)) * w
                totalPoints.add(Offset(x, h - (ratio * h * 0.88f)))
                wifiPoints.add(Offset(x, h - (wifiNorm * h * 0.88f)))
            }

            val wifiArea = Path().apply {
                moveTo(wifiPoints.first().x, h)
                lineTo(wifiPoints.first().x, wifiPoints.first().y)
                for (i in 1 until wifiPoints.size) {
                    val p = wifiPoints[i - 1]
                    val c = wifiPoints[i]
                    cubicTo((p.x + c.x) / 2f, p.y, (p.x + c.x) / 2f, c.y, c.x, c.y)
                }
                lineTo(wifiPoints.last().x, h)
                close()
            }
            drawPath(wifiArea, color = AetherInk.BraveFlame.copy(alpha = 0.55f))

            val cellArea = Path().apply {
                moveTo(totalPoints.first().x, totalPoints.first().y)
                for (i in 1 until totalPoints.size) {
                    val p = totalPoints[i - 1]
                    val c = totalPoints[i]
                    cubicTo((p.x + c.x) / 2f, p.y, (p.x + c.x) / 2f, c.y, c.x, c.y)
                }
                lineTo(wifiPoints.last().x, wifiPoints.last().y)
                for (i in (wifiPoints.size - 1) downTo 1) {
                    val c = wifiPoints[i]
                    val p = wifiPoints[i - 1]
                    cubicTo((c.x + p.x) / 2f, c.y, (c.x + p.x) / 2f, p.y, p.x, p.y)
                }
                close()
            }
            drawPath(cellArea, color = AetherInk.OffWhite.copy(alpha = 0.35f))

            val contour = Path().apply {
                moveTo(totalPoints.first().x, totalPoints.first().y)
                for (i in 1 until totalPoints.size) {
                    val p = totalPoints[i - 1]
                    val c = totalPoints[i]
                    cubicTo((p.x + c.x) / 2f, p.y, (p.x + c.x) / 2f, c.y, c.x, c.y)
                }
            }
            drawPath(
                path = contour,
                color = AetherInk.White,
                style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}

/**
 * AETHER AMOLED 200-Cell Chunk Matrix Canvas.
 */
@Composable
fun AetherChunkMatrixCanvas(
    completedChunks: Int,
    cellularActive: Boolean,
    isPaused: Boolean,
    totalChunks: Int = 48,
    cols: Int = 12,
    modifier: Modifier = Modifier
) {
    val rows = ((totalChunks + cols - 1) / cols).coerceAtLeast(1)
    val cellHeightDp = 12.dp
    val spacingDp = 4.dp
    val totalHeight = (cellHeightDp * rows) + (spacingDp * (rows - 1))

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(totalHeight)
    ) {
        val gap = spacingDp.toPx()
        val cellW = (size.width - gap * (cols - 1)) / cols
        val cellH = cellHeightDp.toPx()
        val radius = 3.dp.toPx()

        for (i in 0 until totalChunks) {
            val r = i / cols
            val c = i % cols
            val x = c * (cellW + gap)
            val y = r * (cellH + gap)

            val color = when {
                i < completedChunks -> {
                    if (cellularActive && i % 3 == 0) AetherInk.Amber else AetherInk.Teal
                }
                i == completedChunks && !isPaused -> AetherInk.White
                else -> AetherInk.Track
            }

            drawRoundRect(
                color = color,
                topLeft = Offset(x, y),
                size = Size(cellW, cellH),
                cornerRadius = CornerRadius(radius, radius)
            )
        }
    }
}
