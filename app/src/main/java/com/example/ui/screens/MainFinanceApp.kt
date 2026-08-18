package com.example.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.entity.TransactionEntity
import com.example.ui.components.AddTransactionDialog
import com.example.ui.components.BudgetDialog
import com.example.ui.theme.Emerald700
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate500
import com.example.ui.viewmodel.FinanceViewModel
import com.example.util.CurrencyFormatter

import androidx.compose.foundation.shape.RoundedCornerShape
import com.example.ui.theme.SleekBg
import com.example.ui.theme.SleekFab
import com.example.ui.theme.SleekOnSurface
import com.example.ui.theme.SleekOnSurfaceVariant
import com.example.ui.theme.SleekPrimary
import com.example.ui.theme.SleekPrimaryContainer
import com.example.ui.theme.SleekPrimaryDark
import com.example.ui.theme.SleekSurfaceVariant

enum class AppTab(val title: String) {
    DASHBOARD("Ringkasan"),
    ANALYTICS("Grafik"),
    TRANSACTIONS("Riwayat"),
    BUDGET("Anggaran")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainFinanceApp(
    viewModel: FinanceViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedTab by remember { mutableStateOf(AppTab.DASHBOARD) }

    // Dialog states
    var showAddTransactionDialog by remember { mutableStateOf(false) }
    var editingTransaction by remember { mutableStateOf<TransactionEntity?>(null) }
    var transactionToDelete by remember { mutableStateOf<TransactionEntity?>(null) }

    var showAddBudgetDialog by remember { mutableStateOf(false) }
    var editingBudgetCategory by remember { mutableStateOf<String?>(null) }
    var editingBudgetLimit by remember { mutableStateOf<Double?>(null) }
    var budgetToDelete by remember { mutableStateOf<String?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = SleekBg,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = when (selectedTab) {
                            AppTab.DASHBOARD -> "Catatan Keuangan"
                            AppTab.ANALYTICS -> "Grafik & Analisis Bulanan"
                            AppTab.TRANSACTIONS -> "Riwayat Transaksi"
                            AppTab.BUDGET -> "Anggaran Bulanan"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = SleekOnSurface
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = SleekBg,
                    titleContentColor = SleekOnSurface
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = SleekSurfaceVariant,
                tonalElevation = 4.dp,
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                // Tab 1: Dashboard
                NavigationBarItem(
                    selected = selectedTab == AppTab.DASHBOARD,
                    onClick = { selectedTab = AppTab.DASHBOARD },
                    icon = {
                        Icon(
                            imageVector = if (selectedTab == AppTab.DASHBOARD) Icons.Filled.Dashboard else Icons.Outlined.Dashboard,
                            contentDescription = "Ringkasan"
                        )
                    },
                    label = {
                        Text(
                            "Ringkasan",
                            fontSize = 11.sp,
                            fontWeight = if (selectedTab == AppTab.DASHBOARD) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = SleekPrimaryDark,
                        selectedTextColor = SleekPrimaryDark,
                        unselectedIconColor = SleekOnSurfaceVariant,
                        unselectedTextColor = SleekOnSurfaceVariant,
                        indicatorColor = SleekPrimaryContainer
                    ),
                    modifier = Modifier.testTag("nav_tab_dashboard")
                )

                // Tab 2: Analytics & Charts
                NavigationBarItem(
                    selected = selectedTab == AppTab.ANALYTICS,
                    onClick = { selectedTab = AppTab.ANALYTICS },
                    icon = {
                        Icon(
                            imageVector = if (selectedTab == AppTab.ANALYTICS) Icons.Filled.BarChart else Icons.Outlined.BarChart,
                            contentDescription = "Grafik"
                        )
                    },
                    label = {
                        Text(
                            "Grafik",
                            fontSize = 11.sp,
                            fontWeight = if (selectedTab == AppTab.ANALYTICS) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = SleekPrimaryDark,
                        selectedTextColor = SleekPrimaryDark,
                        unselectedIconColor = SleekOnSurfaceVariant,
                        unselectedTextColor = SleekOnSurfaceVariant,
                        indicatorColor = SleekPrimaryContainer
                    ),
                    modifier = Modifier.testTag("nav_tab_analytics")
                )

                // Tab 3: Transactions History
                NavigationBarItem(
                    selected = selectedTab == AppTab.TRANSACTIONS,
                    onClick = { selectedTab = AppTab.TRANSACTIONS },
                    icon = {
                        Icon(
                            imageVector = if (selectedTab == AppTab.TRANSACTIONS) Icons.Filled.ReceiptLong else Icons.Outlined.ReceiptLong,
                            contentDescription = "Riwayat"
                        )
                    },
                    label = {
                        Text(
                            "Riwayat",
                            fontSize = 11.sp,
                            fontWeight = if (selectedTab == AppTab.TRANSACTIONS) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = SleekPrimaryDark,
                        selectedTextColor = SleekPrimaryDark,
                        unselectedIconColor = SleekOnSurfaceVariant,
                        unselectedTextColor = SleekOnSurfaceVariant,
                        indicatorColor = SleekPrimaryContainer
                    ),
                    modifier = Modifier.testTag("nav_tab_transactions")
                )

                // Tab 4: Budget Planner
                NavigationBarItem(
                    selected = selectedTab == AppTab.BUDGET,
                    onClick = { selectedTab = AppTab.BUDGET },
                    icon = {
                        Icon(
                            imageVector = if (selectedTab == AppTab.BUDGET) Icons.Filled.TrackChanges else Icons.Outlined.TrackChanges,
                            contentDescription = "Anggaran"
                        )
                    },
                    label = {
                        Text(
                            "Anggaran",
                            fontSize = 11.sp,
                            fontWeight = if (selectedTab == AppTab.BUDGET) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = SleekPrimaryDark,
                        selectedTextColor = SleekPrimaryDark,
                        unselectedIconColor = SleekOnSurfaceVariant,
                        unselectedTextColor = SleekOnSurfaceVariant,
                        indicatorColor = SleekPrimaryContainer
                    ),
                    modifier = Modifier.testTag("nav_tab_budget")
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingTransaction = null
                    showAddTransactionDialog = true
                },
                shape = RoundedCornerShape(18.dp),
                containerColor = SleekFab,
                contentColor = SleekPrimaryDark,
                elevation = androidx.compose.material3.FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
                modifier = Modifier.testTag("fab_add_transaction")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Tambah Catatan Transaksi",
                    tint = SleekPrimaryDark,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                AppTab.DASHBOARD -> DashboardScreen(
                    uiState = uiState,
                    onPreviousMonth = { viewModel.previousMonth() },
                    onNextMonth = { viewModel.nextMonth() },
                    onEditTransaction = { tx ->
                        editingTransaction = tx
                        showAddTransactionDialog = true
                    },
                    onDeleteTransaction = { tx ->
                        transactionToDelete = tx
                    },
                    onNavigateToAnalytics = { selectedTab = AppTab.ANALYTICS },
                    onNavigateToTransactions = { selectedTab = AppTab.TRANSACTIONS },
                    onNavigateToBudgets = { selectedTab = AppTab.BUDGET }
                )

                AppTab.ANALYTICS -> MonthlyAnalyticsScreen(
                    uiState = uiState,
                    onPreviousMonth = { viewModel.previousMonth() },
                    onNextMonth = { viewModel.nextMonth() }
                )

                AppTab.TRANSACTIONS -> TransactionsScreen(
                    uiState = uiState,
                    onSearchChange = { viewModel.setSearchQuery(it) },
                    onFilterTypeChange = { viewModel.setFilterType(it) },
                    onFilterCategoryChange = { viewModel.setFilterCategory(it) },
                    onEditTransaction = { tx ->
                        editingTransaction = tx
                        showAddTransactionDialog = true
                    },
                    onDeleteTransaction = { tx ->
                        transactionToDelete = tx
                    }
                )

                AppTab.BUDGET -> BudgetScreen(
                    uiState = uiState,
                    onAddBudgetClick = {
                        editingBudgetCategory = null
                        editingBudgetLimit = null
                        showAddBudgetDialog = true
                    },
                    onEditBudgetClick = { cat, limit ->
                        editingBudgetCategory = cat
                        editingBudgetLimit = limit
                        showAddBudgetDialog = true
                    },
                    onDeleteBudgetClick = { cat ->
                        budgetToDelete = cat
                    }
                )
            }
        }
    }

    // Add / Edit Transaction Dialog
    if (showAddTransactionDialog) {
        AddTransactionDialog(
            initialTransaction = editingTransaction,
            onDismiss = {
                showAddTransactionDialog = false
                editingTransaction = null
            },
            onSave = { title, amount, type, category, account, timestamp, notes ->
                if (editingTransaction == null) {
                    viewModel.addTransaction(title, amount, type, category, account, timestamp, notes)
                } else {
                    viewModel.updateTransaction(
                        editingTransaction!!.id,
                        title,
                        amount,
                        type,
                        category,
                        account,
                        timestamp,
                        notes
                    )
                }
                showAddTransactionDialog = false
                editingTransaction = null
            }
        )
    }

    // Add / Edit Budget Dialog
    if (showAddBudgetDialog) {
        BudgetDialog(
            initialCategory = editingBudgetCategory,
            initialLimit = editingBudgetLimit,
            onDismiss = {
                showAddBudgetDialog = false
                editingBudgetCategory = null
                editingBudgetLimit = null
            },
            onSave = { category, limit ->
                viewModel.saveBudget(category, limit)
                showAddBudgetDialog = false
                editingBudgetCategory = null
                editingBudgetLimit = null
            }
        )
    }

    // Delete Transaction Confirmation Dialog
    val toDeleteTx = transactionToDelete
    if (toDeleteTx != null) {
        AlertDialog(
            onDismissRequest = { transactionToDelete = null },
            title = { Text("Hapus Transaksi?") },
            text = {
                Text("Apakah Anda yakin ingin menghapus catatan \"${toDeleteTx.title}\" senilai ${CurrencyFormatter.formatRupiah(toDeleteTx.amount)}?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteTransaction(toDeleteTx.id)
                        transactionToDelete = null
                    }
                ) {
                    Text("Hapus", color = ExpenseRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { transactionToDelete = null }) {
                    Text("Batal")
                }
            }
        )
    }

    // Delete Budget Confirmation Dialog
    val toDeleteBudget = budgetToDelete
    if (toDeleteBudget != null) {
        AlertDialog(
            onDismissRequest = { budgetToDelete = null },
            title = { Text("Hapus Anggaran?") },
            text = {
                Text("Apakah Anda yakin ingin menghapus target anggaran untuk kategori \"$toDeleteBudget\"?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteBudget(toDeleteBudget)
                        budgetToDelete = null
                    }
                ) {
                    Text("Hapus", color = ExpenseRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { budgetToDelete = null }) {
                    Text("Batal")
                }
            }
        )
    }
}
