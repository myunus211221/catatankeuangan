package com.example.ui.components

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.SleekOnSurface
import com.example.ui.theme.SleekOnSurfaceTertiary
import com.example.ui.theme.SleekOnSurfaceVariant
import com.example.ui.theme.SleekOutline
import com.example.ui.theme.SleekPrimary
import com.example.ui.theme.SleekPrimaryDark
import com.example.ui.theme.SleekSecondaryContainer
import com.example.ui.theme.SleekSurface
import com.example.ui.viewmodel.DailySpendingData
import com.example.util.CurrencyFormatter

@Composable
fun DailySpendingChart(
    dailyData: List<DailySpendingData>,
    modifier: Modifier = Modifier
) {
    if (dailyData.isEmpty()) return

    var selectedDay by remember { mutableStateOf<DailySpendingData?>(null) }
    val animProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 600),
        label = "DailyChartAnim"
    )

    val maxDaily = remember(dailyData) {
        val maxVal = dailyData.maxOfOrNull { it.amount } ?: 1.0
        if (maxVal <= 0.0) 500000.0 else maxVal * 1.15
    }

    val totalMonthExpense = remember(dailyData) {
        dailyData.sumOf { it.amount }
    }

    val averageDaily = remember(dailyData) {
        if (dailyData.isNotEmpty()) totalMonthExpense / dailyData.size else 0.0
    }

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Pengeluaran Harian",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = SleekOnSurface
                    )
                    Text(
                        text = "Rata-rata: ${CurrencyFormatter.formatShortRupiah(averageDaily)} / hari",
                        style = MaterialTheme.typography.bodySmall,
                        color = SleekOnSurfaceTertiary
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SleekSecondaryContainer
                ) {
                    Text(
                        text = "${dailyData.size} Hari",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = SleekPrimaryDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Tooltip when tapped
            val activeDay = selectedDay
            if (activeDay != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = SleekSecondaryContainer
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Tanggal ${activeDay.dayNumber}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = SleekPrimaryDark
                        )
                        Text(
                            text = CurrencyFormatter.formatRupiah(activeDay.amount),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (activeDay.amount > 0) ExpenseRed else SleekOnSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            val gridColor = SleekOutline.copy(alpha = 0.5f)
            val barNormalColor = SleekSecondaryContainer
            val barSelectedColor = SleekPrimary
            val barPeakColor = ExpenseRed
            val labelColorArgb = SleekOnSurfaceTertiary.toArgb()

            val textPaint = remember(labelColorArgb) {
                android.graphics.Paint().apply {
                    color = labelColorArgb
                    textSize = 24f
                    isAntiAlias = true
                    textAlign = android.graphics.Paint.Align.CENTER
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .pointerInput(dailyData) {
                            detectTapGestures { offset ->
                                val barSlotWidth = size.width / dailyData.size
                                val clickedIdx = (offset.x / barSlotWidth).toInt().coerceIn(0, dailyData.lastIndex)
                                selectedDay = dailyData[clickedIdx]
                            }
                        }
                ) {
                    val width = size.width
                    val height = size.height
                    val bottomPadding = 24.dp.toPx()
                    val chartHeight = height - bottomPadding
                    val count = dailyData.size
                    val slotWidth = width / count
                    val barW = (slotWidth * 0.65f).coerceAtLeast(3.dp.toPx()).coerceAtMost(10.dp.toPx())

                    // Baseline
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, chartHeight),
                        end = Offset(width, chartHeight),
                        strokeWidth = 1.dp.toPx()
                    )

                    dailyData.forEachIndexed { idx, dayData ->
                        val centerX = slotWidth * idx + slotWidth / 2f
                        val barHeight = ((dayData.amount / maxDaily) * chartHeight * animProgress).toFloat()
                            .coerceAtLeast(if (dayData.amount > 0) 3.dp.toPx() else 0f)

                        val barTop = chartHeight - barHeight
                        val isSelected = selectedDay == dayData
                        val isPeak = dayData.amount > averageDaily * 1.7 && dayData.amount > 0

                        val barColor = when {
                            isSelected -> barSelectedColor
                            isPeak -> barPeakColor
                            dayData.amount > 0 -> SleekPrimary.copy(alpha = 0.5f)
                            else -> Color.Transparent
                        }

                        if (barHeight > 0) {
                            drawRoundRect(
                                color = barColor,
                                topLeft = Offset(centerX - barW / 2f, barTop),
                                size = Size(barW, barHeight),
                                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                            )
                        }

                        // Day label every 5 days
                        if (dayData.dayNumber == 1 || dayData.dayNumber % 5 == 0 || dayData.dayNumber == dailyData.size) {
                            drawContext.canvas.nativeCanvas.drawText(
                                dayData.dayLabel,
                                centerX,
                                chartHeight + 16.dp.toPx(),
                                textPaint
                            )
                        }
                    }
                }
            }
        }
    }
}
