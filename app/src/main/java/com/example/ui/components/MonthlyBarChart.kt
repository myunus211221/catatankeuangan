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
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.SleekOnSurface
import com.example.ui.theme.SleekOnSurfaceTertiary
import com.example.ui.theme.SleekOnSurfaceVariant
import com.example.ui.theme.SleekOutline
import com.example.ui.theme.SleekPrimary
import com.example.ui.theme.SleekPrimaryContainer
import com.example.ui.theme.SleekPrimaryDark
import com.example.ui.theme.SleekSecondaryContainer
import com.example.ui.theme.SleekSurface
import com.example.ui.viewmodel.MonthComparisonData
import com.example.util.CurrencyFormatter
import kotlin.math.max

@Composable
fun MonthlyBarChart(
    data: List<MonthComparisonData>,
    modifier: Modifier = Modifier,
    onMonthSelected: ((MonthComparisonData) -> Unit)? = null
) {
    if (data.isEmpty()) {
        Card(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = SleekSurface),
            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(SleekOutline))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Belum ada data grafik bulanan",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SleekOnSurfaceVariant
                )
            }
        }
        return
    }

    var selectedIndex by remember { mutableStateOf<Int?>(data.lastIndex) }
    val animationProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 600),
        label = "BarChartAnim"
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
            // Header & Legend
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Arus Kas 6 Bulan",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = SleekOnSurface
                    )
                    Text(
                        text = "Pemasukan vs Pengeluaran",
                        style = MaterialTheme.typography.bodySmall,
                        color = SleekOnSurfaceTertiary
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(IncomeGreen, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Masuk", fontSize = 11.sp, color = SleekOnSurfaceVariant, fontWeight = FontWeight.Medium)
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(ExpenseRed, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Keluar", fontSize = 11.sp, color = SleekOnSurfaceVariant, fontWeight = FontWeight.Medium)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Tooltip for selected month
            val activeItem = selectedIndex?.let { if (it in data.indices) data[it] else null }
            if (activeItem != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = SleekSecondaryContainer
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Bulan ${activeItem.monthLabel} ${activeItem.year}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = SleekPrimaryDark
                            )
                            val net = activeItem.netBalance
                            val netPrefix = if (net >= 0) "+ " else "- "
                            val netColor = if (net >= 0) IncomeGreen else ExpenseRed
                            Text(
                                text = "Selisih: $netPrefix${CurrencyFormatter.formatRupiah(kotlin.math.abs(net))}",
                                fontSize = 11.sp,
                                color = netColor,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Masuk", fontSize = 10.sp, color = SleekOnSurfaceTertiary)
                                Text(
                                    CurrencyFormatter.formatShortRupiah(activeItem.totalIncome),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = IncomeGreen
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Keluar", fontSize = 10.sp, color = SleekOnSurfaceTertiary)
                                Text(
                                    CurrencyFormatter.formatShortRupiah(activeItem.totalExpense),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ExpenseRed
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Canvas Bar Chart
            val maxVal = remember(data) {
                val maxNumber = data.maxOfOrNull { max(it.totalIncome, it.totalExpense) } ?: 1.0
                if (maxNumber <= 0.0) 1000000.0 else maxNumber * 1.15
            }

            val gridColor = SleekOutline.copy(alpha = 0.5f)
            val textColorArgb = SleekOnSurfaceTertiary.toArgb()
            val textPaint = remember(textColorArgb) {
                android.graphics.Paint().apply {
                    color = textColorArgb
                    textSize = 28f
                    isAntiAlias = true
                    textAlign = android.graphics.Paint.Align.CENTER
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .pointerInput(data) {
                            detectTapGestures { offset ->
                                val groupWidth = size.width / data.size
                                val clickedIdx = (offset.x / groupWidth).toInt().coerceIn(0, data.lastIndex)
                                selectedIndex = clickedIdx
                                onMonthSelected?.invoke(data[clickedIdx])
                            }
                        }
                ) {
                    val width = size.width
                    val height = size.height
                    val bottomPadding = 28.dp.toPx()
                    val chartHeight = height - bottomPadding
                    val groupCount = data.size
                    val groupWidth = width / groupCount
                    val barWidth = (groupWidth * 0.26f).coerceAtMost(20.dp.toPx())
                    val barSpacing = 4.dp.toPx()

                    // Grid lines
                    for (g in 1..2) {
                        val y = chartHeight * (1f - (g / 3f))
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, y),
                            end = Offset(width, y),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    // Baseline
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, chartHeight),
                        end = Offset(width, chartHeight),
                        strokeWidth = 1.dp.toPx()
                    )

                    // Draw Bars
                    data.forEachIndexed { index, item ->
                        val groupCenterX = groupWidth * index + groupWidth / 2f
                        val isSelected = selectedIndex == index

                        // Income Bar
                        val incomeHeight = ((item.totalIncome / maxVal) * chartHeight * animationProgress).toFloat()
                            .coerceAtLeast(0f)
                        val incomeLeft = groupCenterX - barWidth - (barSpacing / 2f)
                        val incomeTop = chartHeight - incomeHeight

                        val incomeColor = if (isSelected) IncomeGreen else SleekSecondaryContainer
                        drawRoundRect(
                            color = incomeColor,
                            topLeft = Offset(incomeLeft, incomeTop),
                            size = Size(barWidth, incomeHeight),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        )

                        // Expense Bar
                        val expenseHeight = ((item.totalExpense / maxVal) * chartHeight * animationProgress).toFloat()
                            .coerceAtLeast(0f)
                        val expenseLeft = groupCenterX + (barSpacing / 2f)
                        val expenseTop = chartHeight - expenseHeight

                        val expenseColor = if (isSelected) SleekPrimary else SleekSecondaryContainer
                        drawRoundRect(
                            color = expenseColor,
                            topLeft = Offset(expenseLeft, expenseTop),
                            size = Size(barWidth, expenseHeight),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        )

                        // Month label
                        drawContext.canvas.nativeCanvas.drawText(
                            item.monthLabel,
                            groupCenterX,
                            chartHeight + 18.dp.toPx(),
                            textPaint
                        )
                    }
                }
            }
        }
    }
}
