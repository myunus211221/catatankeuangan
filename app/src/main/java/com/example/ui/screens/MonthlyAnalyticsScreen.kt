package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.CategoryDonutChart
import com.example.ui.components.DailySpendingChart
import com.example.ui.components.MonthlyBarChart
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.SleekBg
import com.example.ui.theme.SleekOnSurface
import com.example.ui.theme.SleekOnSurfaceTertiary
import com.example.ui.theme.SleekOnSurfaceVariant
import com.example.ui.theme.SleekOutline
import com.example.ui.theme.SleekPrimary
import com.example.ui.theme.SleekPrimaryContainer
import com.example.ui.theme.SleekPrimaryDark
import com.example.ui.theme.SleekSecondaryContainer
import com.example.ui.theme.SleekSurface
import com.example.ui.theme.WarningAmber
import com.example.ui.viewmodel.MonthlyFinanceUiState
import com.example.util.CurrencyFormatter

@Composable
fun MonthlyAnalyticsScreen(
    uiState: MonthlyFinanceUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(SleekBg)
            .testTag("analytics_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Month Switcher Header
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SleekSurface),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(SleekOutline)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onPreviousMonth,
                        modifier = Modifier
                            .size(36.dp)
                            .background(SleekSecondaryContainer, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Bulan Lalu",
                            tint = SleekPrimaryDark,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = SleekPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = CurrencyFormatter.formatMonthYear(uiState.selectedCalendar),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = SleekOnSurface
                        )
                    }

                    IconButton(
                        onClick = onNextMonth,
                        modifier = Modifier
                            .size(36.dp)
                            .background(SleekSecondaryContainer, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Bulan Depan",
                            tint = SleekPrimaryDark,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // Financial Ratio & Summary Cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Savings Rate Card
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = SleekSurface),
                    border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(SleekOutline)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Rasio Tabungan", fontSize = 11.sp, color = SleekOnSurfaceTertiary, fontWeight = FontWeight.Medium)
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .background(SleekSecondaryContainer, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Savings,
                                    contentDescription = null,
                                    tint = SleekPrimary,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        val rateColor = if (uiState.savingsRate >= 20f) IncomeGreen else if (uiState.savingsRate > 0) WarningAmber else ExpenseRed
                        Text(
                            text = "${String.format("%.1f", uiState.savingsRate)}%",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = rateColor
                        )

                        Text(
                            text = if (uiState.savingsRate >= 20f) "Kondisi Sehat" else if (uiState.savingsRate > 0) "Cukup Baik" else "Defisit",
                            fontSize = 10.sp,
                            color = SleekOnSurfaceTertiary
                        )
                    }
                }

                // Daily Average Expense Card
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = SleekSurface),
                    border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(SleekOutline)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Rata-rata Harian", fontSize = 11.sp, color = SleekOnSurfaceTertiary, fontWeight = FontWeight.Medium)
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .background(Color(0xFFD3E3FD), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ShowChart,
                                    contentDescription = null,
                                    tint = Color(0xFF0B57D0),
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        val daysCount = uiState.dailySpendings.size.coerceAtLeast(1)
                        val avg = uiState.totalExpense / daysCount
                        Text(
                            text = CurrencyFormatter.formatShortRupiah(avg),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = SleekOnSurface
                        )

                        Text(
                            text = "per hari",
                            fontSize = 10.sp,
                            color = SleekOnSurfaceTertiary
                        )
                    }
                }
            }
        }

        // CHART 1: Monthly Cashflow Bar Chart (6 Months)
        item {
            MonthlyBarChart(data = uiState.monthlyComparisons)
        }

        // CHART 2: Category Donut Chart Breakdown
        item {
            CategoryDonutChart(
                categorySummaries = uiState.categorySummaries,
                totalExpense = uiState.totalExpense
            )
        }

        // CHART 3: Daily Spending Trend
        item {
            DailySpendingChart(dailyData = uiState.dailySpendings)
        }

        // Financial Insights Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = SleekPrimaryContainer.copy(alpha = 0.5f)),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(SleekOutline))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = SleekPrimaryDark,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Wawasan & Evaluasi Finansial",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = SleekPrimaryDark
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val topCategory = uiState.categorySummaries.firstOrNull()
                    if (topCategory != null) {
                        Text(
                            text = "• Pengeluaran Terbesar: Kategori ${topCategory.categoryItem.name} menyumbang ${String.format("%.1f", topCategory.percentage)}% (${CurrencyFormatter.formatRupiah(topCategory.totalAmount)}) dari total belanja bulan ini.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SleekOnSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                    }

                    val peakDay = uiState.dailySpendings.maxByOrNull { it.amount }
                    if (peakDay != null && peakDay.amount > 0) {
                        Text(
                            text = "• Hari Pengeluaran Tertinggi: Tanggal ${peakDay.dayNumber} dengan total ${CurrencyFormatter.formatRupiah(peakDay.amount)}.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SleekOnSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                    }

                    val advice = when {
                        uiState.savingsRate >= 30f -> "Luar biasa! Rasio tabungan Anda di atas 30%. Pertahankan atau alokasikan sebagian ke instrumen investasi jangka panjang."
                        uiState.savingsRate in 10f..29.9f -> "Kondisi keuangan cukup stabil. Anda bisa mengoptimalkan anggaran pengeluaran sekunder untuk memperbesar dana darurat."
                        uiState.totalIncome <= 0 -> "Tambahkan catatan pemasukan bulan ini untuk melihat rasio tabungan dan arus kas yang akurat."
                        else -> "Pengeluaran bulan ini melebihi atau mendekati pemasukan. Evaluasi pos-pos pengeluaran terbesar untuk menjaga kesehatan arus kas."
                    }

                    Text(
                        text = "• Saran: $advice",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = SleekOnSurface
                    )
                }
            }
        }
    }
}
