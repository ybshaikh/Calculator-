package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.DimensionUnit
import com.example.domain.MaterialShape
import com.example.ui.theme.BlueprintGridDark
import com.example.ui.theme.BlueprintGridLight
import com.example.ui.theme.SteelFillEndDark
import com.example.ui.theme.SteelFillEndLight
import com.example.ui.theme.SteelFillStartDark
import com.example.ui.theme.SteelFillStartLight
import kotlin.math.min

@Composable
fun ShapeThumbnailIcon(
    shape: MaterialShape,
    tint: Color,
    modifier: Modifier = Modifier.size(22.dp)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.13f, cap = StrokeCap.Round, join = StrokeJoin.Round)

        when (shape) {
            MaterialShape.SQUARE -> {
                val pad = w * 0.16f
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(pad, pad),
                    size = Size(w - pad * 2, h - pad * 2),
                    cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
                    style = stroke
                )
                drawRect(
                    color = tint.copy(alpha = 0.25f),
                    topLeft = Offset(pad, pad),
                    size = Size(w - pad * 2, h - pad * 2)
                )
            }

            MaterialShape.ROUND -> {
                val radius = min(w, h) * 0.34f
                drawCircle(color = tint.copy(alpha = 0.25f), radius = radius)
                drawCircle(color = tint, radius = radius, style = stroke)
            }

            MaterialShape.FLAT_BAR -> {
                val barW = w * 0.78f
                val barH = h * 0.34f
                val left = (w - barW) / 2f
                val top = (h - barH) / 2f
                drawRoundRect(
                    color = tint.copy(alpha = 0.25f),
                    topLeft = Offset(left, top),
                    size = Size(barW, barH),
                    cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
                )
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(left, top),
                    size = Size(barW, barH),
                    cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
                    style = stroke
                )
            }

            MaterialShape.PIPE -> {
                val outerR = min(w, h) * 0.38f
                val innerR = min(w, h) * 0.20f
                drawCircle(color = tint, radius = outerR, style = stroke)
                drawCircle(color = tint, radius = innerR, style = stroke)
            }

            MaterialShape.SQUARE_PIPE -> {
                val outerPad = w * 0.14f
                val innerPad = w * 0.30f
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(outerPad, outerPad),
                    size = Size(w - outerPad * 2, h - outerPad * 2),
                    cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
                    style = stroke
                )
                drawRect(
                    color = tint,
                    topLeft = Offset(innerPad, innerPad),
                    size = Size(w - innerPad * 2, h - innerPad * 2),
                    style = stroke
                )
            }

            MaterialShape.ANGLE -> {
                val pad = w * 0.16f
                val t = w * 0.20f
                val path = Path().apply {
                    moveTo(pad, pad)
                    lineTo(pad + t, pad)
                    lineTo(pad + t, h - pad - t)
                    lineTo(w - pad, h - pad - t)
                    lineTo(w - pad, h - pad)
                    lineTo(pad, h - pad)
                    close()
                }
                drawPath(path = path, color = tint.copy(alpha = 0.25f))
                drawPath(path = path, color = tint, style = stroke)
            }
        }
    }
}

@Composable
fun BlueprintCrossSectionCard(
    shape: MaterialShape,
    shapeTitle: String,
    dim1: String,
    dim2: String,
    dim3: String,
    unit: DimensionUnit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val gridColor = if (isDark) BlueprintGridDark else BlueprintGridLight
    val steelBrush = Brush.linearGradient(
        colors = if (isDark) {
            listOf(SteelFillStartDark, SteelFillEndDark)
        } else {
            listOf(SteelFillStartLight, SteelFillEndLight)
        }
    )
    val outlineColor = MaterialTheme.colorScheme.secondary
    val accentColor = MaterialTheme.colorScheme.primary
    val surfaceColor = MaterialTheme.colorScheme.surfaceContainer

    val unitStr = unit.shortLabel
    val specChips = when (shape) {
        MaterialShape.SQUARE -> listOf("a = ${dim1.ifBlank { "?" }} $unitStr", "Formula: a² × L × 7.85")
        MaterialShape.ROUND -> listOf("D = ${dim1.ifBlank { "?" }} $unitStr", "Formula: (πD²/4) × L × 7.85")
        MaterialShape.FLAT_BAR -> listOf(
            "W = ${dim1.ifBlank { "?" }} $unitStr",
            "T = ${dim2.ifBlank { "?" }} $unitStr"
        )
        MaterialShape.PIPE -> listOf(
            "OD = ${dim1.ifBlank { "?" }} $unitStr",
            "t = ${dim2.ifBlank { "?" }} $unitStr"
        )
        MaterialShape.SQUARE_PIPE -> listOf(
            "a = ${dim1.ifBlank { "?" }} $unitStr",
            "t = ${dim2.ifBlank { "?" }} $unitStr"
        )
        MaterialShape.ANGLE -> listOf(
            "A = ${dim1.ifBlank { "?" }} $unitStr",
            "B = ${dim2.ifBlank { "?" }} $unitStr",
            "t = ${dim3.ifBlank { "?" }} $unitStr"
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(surfaceColor)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(20.dp)
            )
            .drawBehind {
                val step = 18.dp.toPx()
                var x = 0f
                while (x <= size.width) {
                    drawLine(
                        color = gridColor,
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = 1.dp.toPx()
                    )
                    x += step
                }
                var y = 0f
                while (y <= size.height) {
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.dp.toPx()
                    )
                    y += step
                }
            }
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier.size(104.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val cx = w / 2f
                    val cy = h / 2f
                    val borderStroke = Stroke(
                        width = 2.5.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                    val dimStrokeWidth = 1.5.dp.toPx()
                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)

                    when (shape) {
                        MaterialShape.SQUARE -> {
                            val side = min(w, h) * 0.56f
                            val left = cx - side / 2f
                            val top = cy - side / 2f
                            drawRoundRect(
                                brush = steelBrush,
                                topLeft = Offset(left, top),
                                size = Size(side, side),
                                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                            )
                            drawRoundRect(
                                color = outlineColor,
                                topLeft = Offset(left, top),
                                size = Size(side, side),
                                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                                style = borderStroke
                            )
                            // Bottom dimension callout line
                            val lineY = top + side + 11.dp.toPx()
                            drawLine(
                                color = accentColor,
                                start = Offset(left, lineY),
                                end = Offset(left + side, lineY),
                                strokeWidth = dimStrokeWidth
                            )
                            drawLine(
                                color = accentColor,
                                start = Offset(left, lineY - 4.dp.toPx()),
                                end = Offset(left, lineY + 4.dp.toPx()),
                                strokeWidth = dimStrokeWidth
                            )
                            drawLine(
                                color = accentColor,
                                start = Offset(left + side, lineY - 4.dp.toPx()),
                                end = Offset(left + side, lineY + 4.dp.toPx()),
                                strokeWidth = dimStrokeWidth
                            )
                        }

                        MaterialShape.ROUND -> {
                            val radius = min(w, h) * 0.31f
                            drawCircle(brush = steelBrush, radius = radius, center = Offset(cx, cy))
                            drawCircle(
                                color = outlineColor,
                                radius = radius,
                                center = Offset(cx, cy),
                                style = borderStroke
                            )
                            // Diameter line across circle
                            drawLine(
                                color = accentColor,
                                start = Offset(cx - radius, cy),
                                end = Offset(cx + radius, cy),
                                strokeWidth = dimStrokeWidth,
                                pathEffect = dashEffect
                            )
                            drawCircle(color = accentColor, radius = 3.dp.toPx(), center = Offset(cx - radius, cy))
                            drawCircle(color = accentColor, radius = 3.dp.toPx(), center = Offset(cx + radius, cy))
                        }

                        MaterialShape.FLAT_BAR -> {
                            val barW = w * 0.76f
                            val barH = h * 0.30f
                            val left = cx - barW / 2f
                            val top = cy - barH / 2f
                            drawRoundRect(
                                brush = steelBrush,
                                topLeft = Offset(left, top),
                                size = Size(barW, barH),
                                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                            )
                            drawRoundRect(
                                color = outlineColor,
                                topLeft = Offset(left, top),
                                size = Size(barW, barH),
                                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                                style = borderStroke
                            )
                            // Width callout below
                            val lineY = top + barH + 12.dp.toPx()
                            drawLine(accentColor, Offset(left, lineY), Offset(left + barW, lineY), dimStrokeWidth)
                            drawLine(accentColor, Offset(left, lineY - 4.dp.toPx()), Offset(left, lineY + 4.dp.toPx()), dimStrokeWidth)
                            drawLine(accentColor, Offset(left + barW, lineY - 4.dp.toPx()), Offset(left + barW, lineY + 4.dp.toPx()), dimStrokeWidth)
                            // Thickness callout on right
                            val lineX = left + barW + 9.dp.toPx()
                            drawLine(accentColor, Offset(lineX, top), Offset(lineX, top + barH), dimStrokeWidth)
                        }

                        MaterialShape.PIPE -> {
                            val outerR = min(w, h) * 0.36f
                            val innerR = min(w, h) * 0.21f
                            val ringThickness = outerR - innerR
                            val midR = (outerR + innerR) / 2f
                            drawCircle(
                                brush = steelBrush,
                                radius = midR,
                                center = Offset(cx, cy),
                                style = Stroke(width = ringThickness)
                            )
                            drawCircle(color = outlineColor, radius = outerR, center = Offset(cx, cy), style = borderStroke)
                            drawCircle(color = outlineColor, radius = innerR, center = Offset(cx, cy), style = borderStroke)
                            // Wall thickness highlight
                            drawLine(
                                color = accentColor,
                                start = Offset(cx + innerR, cy),
                                end = Offset(cx + outerR, cy),
                                strokeWidth = 2.5.dp.toPx()
                            )
                            // Outer diameter guide below
                            val lineY = cy + outerR + 10.dp.toPx()
                            drawLine(accentColor, Offset(cx - outerR, lineY), Offset(cx + outerR, lineY), dimStrokeWidth)
                        }

                        MaterialShape.SQUARE_PIPE -> {
                            val outerSide = min(w, h) * 0.60f
                            val innerSide = outerSide * 0.56f
                            val wall = (outerSide - innerSide) / 2f
                            val outerLeft = cx - outerSide / 2f
                            val outerTop = cy - outerSide / 2f
                            val innerLeft = cx - innerSide / 2f
                            val innerTop = cy - innerSide / 2f
                            val hollowPath = Path().apply {
                                addRect(androidx.compose.ui.geometry.Rect(outerLeft, outerTop, outerLeft + outerSide, outerTop + outerSide))
                                addRect(androidx.compose.ui.geometry.Rect(innerLeft, innerTop, innerLeft + innerSide, innerTop + innerSide))
                                fillType = androidx.compose.ui.graphics.PathFillType.EvenOdd
                            }
                            drawPath(path = hollowPath, brush = steelBrush)
                            drawRoundRect(
                                color = outlineColor,
                                topLeft = Offset(outerLeft, outerTop),
                                size = Size(outerSide, outerSide),
                                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                                style = borderStroke
                            )
                            drawRect(
                                color = outlineColor,
                                topLeft = Offset(innerLeft, innerTop),
                                size = Size(innerSide, innerSide),
                                style = borderStroke
                            )
                            // Wall thickness highlight
                            drawLine(
                                color = accentColor,
                                start = Offset(innerLeft + innerSide, cy),
                                end = Offset(outerLeft + outerSide, cy),
                                strokeWidth = 2.5.dp.toPx()
                            )
                            // Outer side dimension line below
                            val lineY = outerTop + outerSide + 10.dp.toPx()
                            drawLine(accentColor, Offset(outerLeft, lineY), Offset(outerLeft + outerSide, lineY), dimStrokeWidth)
                            drawLine(accentColor, Offset(outerLeft, lineY - 4.dp.toPx()), Offset(outerLeft, lineY + 4.dp.toPx()), dimStrokeWidth)
                            drawLine(accentColor, Offset(outerLeft + outerSide, lineY - 4.dp.toPx()), Offset(outerLeft + outerSide, lineY + 4.dp.toPx()), dimStrokeWidth)
                        }

                        MaterialShape.ANGLE -> {
                            val pad = w * 0.16f
                            val legT = w * 0.17f
                            val right = w - pad
                            val bottom = h - pad
                            val anglePath = Path().apply {
                                moveTo(pad, pad)
                                lineTo(pad + legT, pad)
                                lineTo(pad + legT, bottom - legT)
                                lineTo(right, bottom - legT)
                                lineTo(right, bottom)
                                lineTo(pad, bottom)
                                close()
                            }
                            drawPath(path = anglePath, brush = steelBrush)
                            drawPath(path = anglePath, color = outlineColor, style = borderStroke)
                            // Leg A vertical callout
                            val lx = pad - 8.dp.toPx()
                            drawLine(accentColor, Offset(lx, pad), Offset(lx, bottom), dimStrokeWidth)
                            // Leg B horizontal callout
                            val by = bottom + 8.dp.toPx()
                            drawLine(accentColor, Offset(pad, by), Offset(right, by), dimStrokeWidth)
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = shapeTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    specChips.forEach { chip ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Text(
                                text = chip,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
