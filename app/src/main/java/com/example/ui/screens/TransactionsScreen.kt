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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.TransactionEntity
import com.example.data.model.Categories
import com.example.data.model.TransactionType
import com.example.ui.components.TransactionItemCard
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.IncomeGreen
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
import com.example.ui.viewmodel.MonthlyFinanceUiState
import com.example.util.CurrencyFormatter

@Composable
fun TransactionsScreen(
    uiState: MonthlyFinanceUiState,
    onSearchChange: (String) -> Unit,
    onFilterTypeChange: (TransactionType?) -> Unit,
    onFilterCategoryChange: (String?) -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    onDeleteTransaction: (TransactionEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    // Group transactions by date
    val groupedTransactions = remember(uiState.currentMonthTransactions) {
        uiState.currentMonthTransactions.groupBy { tx ->
            CurrencyFormatter.formatDate(tx.timestamp)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(SleekBg)
            .testTag("transactions_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Search Bar
        item {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_transactions_input"),
                placeholder = { Text("Cari transaksi, kategori, atau catatan...", color = SleekOnSurfaceTertiary) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Cari",
                        tint = SleekOnSurfaceTertiary
                    )
                },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Hapus Pencarian",
                                tint = SleekOnSurfaceTertiary
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SleekSurface,
                    unfocusedContainerColor = SleekSurface,
                    focusedBorderColor = SleekPrimary,
                    unfocusedBorderColor = SleekOutline,
                    cursorColor = SleekPrimary
                )
            )
        }

        // Filter Type Chips
        item {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = uiState.filterType == null && uiState.filterCategory == null,
                        onClick = {
                            onFilterTypeChange(null)
                            onFilterCategoryChange(null)
                        },
                        label = { Text("Semua") },
                        shape = RoundedCornerShape(14.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SleekPrimaryContainer,
                            selectedLabelColor = SleekPrimaryDark,
                            containerColor = SleekSurface,
                            labelColor = SleekOnSurfaceVariant
                        )
                    )
                }

                item {
                    FilterChip(
                        selected = uiState.filterType == TransactionType.EXPENSE,
                        onClick = {
                            onFilterTypeChange(if (uiState.filterType == TransactionType.EXPENSE) null else TransactionType.EXPENSE)
                        },
                        label = { Text("Pengeluaran") },
                        shape = RoundedCornerShape(14.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ExpenseRed.copy(alpha = 0.15f),
                            selectedLabelColor = ExpenseRed,
                            containerColor = SleekSurface,
                            labelColor = SleekOnSurfaceVariant
                        )
                    )
                }

                item {
                    FilterChip(
                        selected = uiState.filterType == TransactionType.INCOME,
                        onClick = {
                            onFilterTypeChange(if (uiState.filterType == TransactionType.INCOME) null else TransactionType.INCOME)
                        },
                        label = { Text("Pemasukan") },
                        shape = RoundedCornerShape(14.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = IncomeGreen.copy(alpha = 0.15f),
                            selectedLabelColor = IncomeGreen,
                            containerColor = SleekSurface,
                            labelColor = SleekOnSurfaceVariant
                        )
                    )
                }

                // Category chips
                val allCats = Categories.allCategories
                items(allCats) { cat ->
                    val isSelected = uiState.filterCategory == cat.name
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            onFilterCategoryChange(if (isSelected) null else cat.name)
                        },
                        label = { Text(cat.name, fontSize = 12.sp) },
                        shape = RoundedCornerShape(14.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = cat.color.copy(alpha = 0.15f),
                            selectedLabelColor = cat.color,
                            containerColor = SleekSurface,
                            labelColor = SleekOnSurfaceVariant
                        )
                    )
                }
            }
        }

        // Summary Info
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Ditemukan ${uiState.currentMonthTransactions.size} Transaksi",
                    style = MaterialTheme.typography.labelLarge,
                    color = SleekOnSurfaceTertiary,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Empty state
        if (groupedTransactions.isEmpty()) {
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
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .background(SleekSecondaryContainer, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.ReceiptLong,
                                contentDescription = null,
                                tint = SleekPrimary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Tidak Ada Transaksi",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = SleekOnSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Coba ubah kata kunci atau tambahkan transaksi baru",
                            style = MaterialTheme.typography.bodySmall,
                            color = SleekOnSurfaceTertiary
                        )
                    }
                }
            }
        } else {
            // Grouped lists
            groupedTransactions.forEach { (dateHeader, txList) ->
                item {
                    val dayExpense = txList.filter { it.type == TransactionType.EXPENSE.name }.sumOf { it.amount }
                    val dayIncome = txList.filter { it.type == TransactionType.INCOME.name }.sumOf { it.amount }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = dateHeader,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = SleekOnSurface
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (dayIncome > 0) {
                                Text(
                                    text = "+${CurrencyFormatter.formatShortRupiah(dayIncome)}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = IncomeGreen
                                )
                            }
                            if (dayExpense > 0) {
                                Text(
                                    text = "-${CurrencyFormatter.formatShortRupiah(dayExpense)}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ExpenseRed
                                )
                            }
                        }
                    }
                }

                items(txList, key = { it.id }) { tx ->
                    TransactionItemCard(
                        transaction = tx,
                        onEditClick = onEditTransaction,
                        onDeleteClick = onDeleteTransaction
                    )
                }
            }
        }
    }
}
