package com.moneymate.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.moneymate.app.ui.theme.LocalSemanticColors
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.max

data class DonutSlice(
    val label: String,
    val value: Double,
    val formattedValue: String,
    val percent: Int,
    val color: Color
)

@Composable
fun InteractiveDonutChart(
    slices: List<DonutSlice>,
    defaultCenterLabel: String,
    defaultCenterValue: String,
    modifier: Modifier = Modifier
) {
    var selectedIndex by remember(slices) { mutableIntStateOf(-1) }
    val animProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 650),
        label = "donut"
    )
    val total = slices.sumOf { it.value }.coerceAtLeast(0.0001)
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val selected = slices.getOrNull(selectedIndex)

    Box(
        modifier = modifier.size(204.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .size(190.dp)
                .pointerInput(slices) {
                    detectTapGestures { offset ->
                        if (slices.isEmpty()) return@detectTapGestures
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val dx = offset.x - cx
                        val dy = offset.y - cy
                        val dist = hypot(dx, dy)
                        if (dist < size.width * 0.24f) {
                            selectedIndex = -1
                            return@detectTapGestures
                        }
                        var angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())) + 90.0
                        if (angle < 0) angle += 360.0
                        var acc = 0.0
                        slices.forEachIndexed { idx, s ->
                            val sweep = (s.value / total) * 360.0
                            if (angle in acc..(acc + sweep)) {
                                selectedIndex = if (selectedIndex == idx) -1 else idx
                                return@detectTapGestures
                            }
                            acc += sweep
                        }
                    }
                }
        ) {
            val baseStroke = 28.dp.toPx()
            val selectedStroke = 35.dp.toPx()
            val pad = selectedStroke / 2f
            val arcSize = Size(size.width - selectedStroke, size.height - selectedStroke)
            val topLeft = Offset(pad, pad)

            if (slices.isEmpty() || slices.sumOf { it.value } <= 0.0) {
                drawArc(
                    color = trackColor,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = baseStroke)
                )
            } else {
                var startAngle = -90f
                val gap = if (slices.size > 1) 2.5f else 0f
                slices.forEachIndexed { idx, slice ->
                    val sweep = (((slice.value / total) * 360.0).toFloat()) * animProgress
                    if (sweep > 0.5f) {
                        val isSel = idx == selectedIndex
                        drawArc(
                            color = if (selectedIndex == -1 || isSel) slice.color else slice.color.copy(alpha = 0.42f),
                            startAngle = startAngle + gap / 2f,
                            sweepAngle = (sweep - gap).coerceAtLeast(0.5f),
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(
                                width = if (isSel) selectedStroke else baseStroke,
                                cap = StrokeCap.Butt
                            )
                        )
                    }
                    startAngle += sweep
                }
            }
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(116.dp)
        ) {
            Text(
                text = selected?.label ?: defaultCenterLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Text(
                text = selected?.formattedValue ?: defaultCenterValue,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            if (selected != null) {
                Text(
                    text = "${selected.percent}% of total",
                    style = MaterialTheme.typography.labelSmall,
                    color = selected.color,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

data class BarPoint(
    val label: String,
    val income: Double,
    val expense: Double
)

@Composable
fun CashFlowBarChart(
    points: List<BarPoint>,
    modifier: Modifier = Modifier
) {
    val semantics = LocalSemanticColors.current
    val maxVal = max(1.0, points.maxOfOrNull { max(it.income, it.expense) } ?: 1.0)
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(155.dp)
        ) {
            val h = size.height
            listOf(0.25f, 0.5f, 0.75f).forEach { frac ->
                drawLine(
                    color = gridColor,
                    start = Offset(0f, h * frac),
                    end = Offset(size.width, h * frac),
                    strokeWidth = 1.dp.toPx()
                )
            }

            if (points.isNotEmpty()) {
                val groupW = size.width / points.size
                val barW = (groupW * 0.26f).coerceAtMost(16.dp.toPx())
                val gap = barW * 0.3f

                points.forEachIndexed { idx, pt ->
                    val cx = groupW * idx + groupW / 2f
                    val incH = ((pt.income / maxVal) * h).toFloat().coerceAtLeast(0f)
                    val expH = ((pt.expense / maxVal) * h).toFloat().coerceAtLeast(0f)

                    if (incH > 0f) {
                        drawRoundRect(
                            color = semantics.income,
                            topLeft = Offset(cx - barW - gap / 2f, h - incH),
                            size = Size(barW, incH),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                        )
                    }
                    if (expH > 0f) {
                        drawRoundRect(
                            color = semantics.expense,
                            topLeft = Offset(cx + gap / 2f, h - expH),
                            size = Size(barW, expH),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            points.forEach { pt ->
                Text(
                    text = pt.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendDot(color = semantics.income, label = "Income")
            Spacer(modifier = Modifier.width(16.dp))
            LegendDot(color = semantics.expense, label = "Expense")
        }
    }
}

@Composable
fun SpendingTrendLineChart(
    values: List<Double>,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    val maxVal = max(1.0, values.maxOrNull() ?: 1.0)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(110.dp)
    ) {
        val h = size.height
        val w = size.width
        listOf(0.33f, 0.66f).forEach { frac ->
            drawLine(
                color = gridColor,
                start = Offset(0f, h * frac),
                end = Offset(w, h * frac),
                strokeWidth = 1.dp.toPx()
            )
        }
        if (values.size < 2) return@Canvas

        val stepX = w / (values.size - 1).coerceAtLeast(1)
        val pts = values.mapIndexed { i, v ->
            val x = i * stepX
            val y = h - ((v / maxVal) * (h - 12.dp.toPx())).toFloat() - 4.dp.toPx()
            Offset(x, y)
        }
        val linePath = Path().apply {
            moveTo(pts.first().x, pts.first().y)
            for (i in 1 until pts.size) {
                val prev = pts[i - 1]
                val curr = pts[i]
                val midX = (prev.x + curr.x) / 2f
                cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
            }
        }
        val fillPath = Path().apply {
            addPath(linePath)
            lineTo(pts.last().x, h)
            lineTo(pts.first().x, h)
            close()
        }
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(lineColor.copy(alpha = 0.28f), lineColor.copy(alpha = 0.0f))
            )
        )
        drawPath(
            path = linePath,
            color = lineColor,
            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Canvas(modifier = Modifier.size(8.dp)) { drawCircle(color = color) }
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
