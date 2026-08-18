package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.SleekOnSurface
import com.example.ui.theme.SleekOnSurfaceTertiary
import com.example.ui.theme.SleekOnSurfaceVariant
import com.example.ui.theme.SleekOutline
import com.example.ui.theme.SleekPrimary
import com.example.ui.theme.SleekPrimaryDark
import com.example.ui.theme.SleekSecondaryContainer
import com.example.ui.theme.SleekSurface
import com.example.ui.viewmodel.CategorySummary
import com.example.util.CurrencyFormatter
import kotlin.math.atan2

@Composable
fun CategoryDonutChart(
    categorySummaries: List<CategorySummary>,
    totalExpense: Double,
    modifier: Modifier = Modifier
) {
    if (categorySummaries.isEmpty() || totalExpense <= 0) {
        Card(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = SleekSurface),
            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(SleekOutline))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Belum ada pengeluaran di periode ini",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SleekOnSurfaceVariant
                )
            }
        }
        return
    }

    var selectedCategory by remember { mutableStateOf<CategorySummary?>(null) }
    val animationProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 700),
        label = "DonutChartAnim"
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = SleekSurface),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(SleekOutline)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Text(
                text = "Komposisi Pengeluaran",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = SleekOnSurface
            )
            Text(
                text = "Distribusi kategori belanja bulanan",
                style = MaterialTheme.typography.bodySmall,
                color = SleekOnSurfaceTertiary
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Donut Chart Canvas with Center Text
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(
                    modifier = Modifier
                        .size(180.dp)
                        .pointerInput(categorySummaries) {
                            detectTapGestures { offset ->
                                val center = Offset(size.width / 2f, size.height / 2f)
                                val dx = offset.x - center.x
                                val dy = offset.y - center.y
                                var angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                                if (angle < 0) angle += 360f

                                var cumulative = 0f
                                for (item in categorySummaries) {
                                    val sweep = (item.percentage / 100f) * 360f
                                    if (angle in cumulative..(cumulative + sweep)) {
                                        selectedCategory = item
                                        break
                                    }
                                    cumulative += sweep
                                }
                            }
                        }
                ) {
                    val strokeW = 26.dp.toPx()
                    val chartSize = size.minDimension - strokeW
                    val topLeft = Offset(
                        (size.width - chartSize) / 2f,
                        (size.height - chartSize) / 2f
                    )

                    var startAngle = -90f
                    categorySummaries.forEach { item ->
                        val sweepAngle = (item.percentage / 100f) * 360f * animationProgress
                        val isSelected = selectedCategory?.categoryItem?.id == item.categoryItem.id
                        val arcStroke = if (isSelected) strokeW + 4.dp.toPx() else strokeW

                        drawArc(
                            color = item.categoryItem.color,
                            startAngle = startAngle,
                            sweepAngle = sweepAngle.coerceAtLeast(1f),
                            useCenter = false,
                            topLeft = topLeft,
                            size = Size(chartSize, chartSize),
                            style = Stroke(width = arcStroke, cap = StrokeCap.Round)
                        )
                        startAngle += sweepAngle
                    }
                }

                // Center Info
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val active = selectedCategory ?: categorySummaries.firstOrNull()
                    if (active != null) {
                        Text(
                            text = active.categoryItem.name,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SleekOnSurfaceTertiary,
                            maxLines = 1
                        )
                        Text(
                            text = "${String.format("%.1f", active.percentage)}%",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = active.categoryItem.color
                        )
                        Text(
                            text = CurrencyFormatter.formatShortRupiah(active.totalAmount),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = SleekOnSurface
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Breakdown progress list
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                categorySummaries.take(4).forEach { item ->
                    val isSelected = selectedCategory?.categoryItem?.id == item.categoryItem.id

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) SleekSecondaryContainer else Color.Transparent
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .background(item.categoryItem.color, CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = item.categoryItem.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = SleekOnSurface
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "(${item.transactionCount}x)",
                                        fontSize = 10.sp,
                                        color = SleekOnSurfaceTertiary
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = CurrencyFormatter.formatRupiah(item.totalAmount),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = SleekOnSurface
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "${String.format("%.1f", item.percentage)}%",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = item.categoryItem.color
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            LinearProgressIndicator(
                                progress = { (item.percentage / 100f) * animationProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = item.categoryItem.color,
                                trackColor = SleekSecondaryContainer
                            )
                        }
                    }
                }
            }
        }
    }
}
