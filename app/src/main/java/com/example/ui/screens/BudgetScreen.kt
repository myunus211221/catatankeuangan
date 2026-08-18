package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.SleekBg
import com.example.ui.theme.SleekFab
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
import com.example.ui.viewmodel.BudgetStatus
import com.example.ui.viewmodel.MonthlyFinanceUiState
import com.example.util.CurrencyFormatter

@Composable
fun BudgetScreen(
    uiState: MonthlyFinanceUiState,
    onAddBudgetClick: () -> Unit,
    onEditBudgetClick: (category: String, limit: Double) -> Unit,
    onDeleteBudgetClick: (category: String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(SleekBg)
            .testTag("budget_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Overall Budget Health Summary Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = SleekSurface),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(SleekOutline)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Total Anggaran ${CurrencyFormatter.formatMonthYear(uiState.selectedCalendar)}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = SleekOnSurface
                            )
                            Text(
                                text = "Kelola batas maksimal belanja bulanan",
                                style = MaterialTheme.typography.bodySmall,
                                color = SleekOnSurfaceTertiary
                            )
                        }

                        Button(
                            onClick = onAddBudgetClick,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SleekPrimaryContainer,
                                contentColor = SleekPrimaryDark
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Atur", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    val overallRatio = if (uiState.overallBudgetLimit > 0) {
                        (uiState.overallBudgetSpent / uiState.overallBudgetLimit).toFloat().coerceIn(0f, 1f)
                    } else 0f

                    val isOverallExceeded = uiState.overallBudgetSpent > uiState.overallBudgetLimit && uiState.overallBudgetLimit > 0
                    val isOverallWarning = overallRatio >= 0.8f && !isOverallExceeded

                    LinearProgressIndicator(
                        progress = { overallRatio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = if (isOverallExceeded) ExpenseRed else if (isOverallWarning) WarningAmber else SleekPrimary,
                        trackColor = SleekSecondaryContainer
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Terpakai", fontSize = 10.sp, color = SleekOnSurfaceTertiary)
                            Text(
                                text = CurrencyFormatter.formatRupiah(uiState.overallBudgetSpent),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isOverallExceeded) ExpenseRed else SleekOnSurface
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text("Batas Total", fontSize = 10.sp, color = SleekOnSurfaceTertiary)
                            Text(
                                text = CurrencyFormatter.formatRupiah(uiState.overallBudgetLimit),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = SleekOnSurface
                            )
                        }
                    }
                }
            }
        }

        // Section Title
        item {
            Text(
                text = "Daftar Anggaran Kategori",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = SleekOnSurface
            )
        }

        // Category Budget Items
        if (uiState.budgetStatuses.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = SleekSurface),
                    border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(SleekOutline))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Belum Ada Anggaran Disetel",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = SleekOnSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tekan tombol Atur di atas untuk membuat target anggaran belanja",
                            style = MaterialTheme.typography.bodySmall,
                            color = SleekOnSurfaceTertiary
                        )
                    }
                }
            }
        } else {
            items(uiState.budgetStatuses, key = { it.category }) { budget ->
                BudgetItemCard(
                    budget = budget,
                    onEdit = { onEditBudgetClick(budget.category, budget.limit) },
                    onDelete = { onDeleteBudgetClick(budget.category) }
                )
            }
        }
    }
}

@Composable
fun BudgetItemCard(
    budget: BudgetStatus,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("budget_item_${budget.category}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SleekSurface),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(SleekOutline)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(SleekSecondaryContainer, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = budget.categoryItem.icon,
                            contentDescription = budget.category,
                            tint = budget.categoryItem.color,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = budget.category,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            color = SleekOnSurface
                        )

                        val statusText = when {
                            budget.isExceeded -> "⚠️ Melebihi Anggaran"
                            budget.isWarning -> "⚠️ Mendekati Batas (${(budget.percentage * 100).toInt()}%)"
                            else -> "✅ Aman (${(budget.percentage * 100).toInt()}%)"
                        }
                        val statusColor = when {
                            budget.isExceeded -> ExpenseRed
                            budget.isWarning -> WarningAmber
                            else -> IncomeGreen
                        }

                        Text(
                            text = statusText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = statusColor
                        )
                    }
                }

                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = SleekOnSurfaceTertiary, modifier = Modifier.size(16.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = ExpenseRed.copy(alpha = 0.8f), modifier = Modifier.size(16.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            val clampedProgress = budget.percentage.coerceIn(0f, 1f)
            val barColor = when {
                budget.isExceeded -> ExpenseRed
                budget.isWarning -> WarningAmber
                else -> budget.categoryItem.color
            }

            LinearProgressIndicator(
                progress = { clampedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = barColor,
                trackColor = SleekSecondaryContainer
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Terpakai: ${CurrencyFormatter.formatRupiah(budget.spent)}",
                    fontSize = 11.sp,
                    color = SleekOnSurfaceVariant
                )

                Text(
                    text = "Batas: ${CurrencyFormatter.formatRupiah(budget.limit)}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SleekOnSurface
                )
            }
        }
    }
}
