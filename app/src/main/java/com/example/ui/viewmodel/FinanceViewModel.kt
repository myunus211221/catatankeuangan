package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.entity.BudgetEntity
import com.example.data.entity.TransactionEntity
import com.example.data.model.Categories
import com.example.data.model.CategoryItem
import com.example.data.model.TransactionType
import com.example.data.repository.FinanceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

data class CategorySummary(
    val categoryItem: CategoryItem,
    val totalAmount: Double,
    val percentage: Float,
    val transactionCount: Int
)

data class MonthComparisonData(
    val monthLabel: String,
    val year: Int,
    val month: Int,
    val totalIncome: Double,
    val totalExpense: Double,
    val netBalance: Double
)

data class DailySpendingData(
    val dayNumber: Int,
    val dayLabel: String,
    val amount: Double
)

data class BudgetStatus(
    val category: String,
    val categoryItem: CategoryItem,
    val limit: Double,
    val spent: Double,
    val percentage: Float, // 0.0 to 1.0+
    val remaining: Double,
    val isExceeded: Boolean,
    val isWarning: Boolean // > 80%
)

data class MonthlyFinanceUiState(
    val selectedCalendar: Calendar = Calendar.getInstance(),
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val netBalance: Double = 0.0,
    val savingsRate: Float = 0f, // percentage
    val currentMonthTransactions: List<TransactionEntity> = emptyList(),
    val categorySummaries: List<CategorySummary> = emptyList(),
    val monthlyComparisons: List<MonthComparisonData> = emptyList(),
    val dailySpendings: List<DailySpendingData> = emptyList(),
    val budgetStatuses: List<BudgetStatus> = emptyList(),
    val overallBudgetLimit: Double = 0.0,
    val overallBudgetSpent: Double = 0.0,
    val totalAllTimeBalance: Double = 0.0,
    val searchQuery: String = "",
    val filterType: TransactionType? = null,
    val filterCategory: String? = null
)

private data class FilterParams(
    val selectedCal: Calendar,
    val query: String,
    val typeFilter: TransactionType?,
    val catFilter: String?
)

class FinanceViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: FinanceRepository

    private val _selectedCalendar = MutableStateFlow(Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    })
    val selectedCalendar: StateFlow<Calendar> = _selectedCalendar

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _filterType = MutableStateFlow<TransactionType?>(null)
    val filterType: StateFlow<TransactionType?> = _filterType

    private val _filterCategory = MutableStateFlow<String?>(null)
    val filterCategory: StateFlow<String?> = _filterCategory

    init {
        val db = AppDatabase.getDatabase(application)
        repository = FinanceRepository(db.transactionDao(), db.budgetDao())
        viewModelScope.launch {
            repository.checkAndSeedInitialData()
        }
    }

    val uiState: StateFlow<MonthlyFinanceUiState> = combine(
        combine(repository.allTransactions, repository.allBudgets) { txs, bgts -> Pair(txs, bgts) },
        combine(_selectedCalendar, _searchQuery, _filterType, _filterCategory) { cal, q, type, cat ->
            FilterParams(cal, q, type, cat)
        }
    ) { (allTransactions, budgets), filterParams ->
        computeUiState(
            allTransactions = allTransactions,
            budgets = budgets,
            selectedCal = filterParams.selectedCal,
            query = filterParams.query,
            typeFilter = filterParams.typeFilter,
            catFilter = filterParams.catFilter
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MonthlyFinanceUiState()
    )

    private fun computeUiState(
        allTransactions: List<TransactionEntity>,
        budgets: List<BudgetEntity>,
        selectedCal: Calendar,
        query: String,
        typeFilter: TransactionType?,
        catFilter: String?
    ): MonthlyFinanceUiState {
        // Calculate All Time Net Balance
        var allTimeIncome = 0.0
        var allTimeExpense = 0.0
        for (tx in allTransactions) {
            if (tx.type == TransactionType.INCOME.name) {
                allTimeIncome += tx.amount
            } else {
                allTimeExpense += tx.amount
            }
        }
        val totalAllTimeBalance = allTimeIncome - allTimeExpense

        // Calculate start and end of selected month
        val startCal = (selectedCal.clone() as Calendar).apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val endCal = (selectedCal.clone() as Calendar).apply {
            set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }

        val startMillis = startCal.timeInMillis
        val endMillis = endCal.timeInMillis

        // Month transactions
        val monthTransactions = allTransactions.filter { it.timestamp in startMillis..endMillis }

        var monthIncome = 0.0
        var monthExpense = 0.0
        val expenseCategoryMap = mutableMapOf<String, Double>()
        val expenseCategoryCountMap = mutableMapOf<String, Int>()

        for (tx in monthTransactions) {
            if (tx.type == TransactionType.INCOME.name) {
                monthIncome += tx.amount
            } else {
                monthExpense += tx.amount
                expenseCategoryMap[tx.category] = (expenseCategoryMap[tx.category] ?: 0.0) + tx.amount
                expenseCategoryCountMap[tx.category] = (expenseCategoryCountMap[tx.category] ?: 0) + 1
            }
        }

        val netBalance = monthIncome - monthExpense
        val savingsRate: Float = if (monthIncome > 0) {
            (((monthIncome - monthExpense) / monthIncome) * 100.0).toFloat().coerceIn(-100f, 100f)
        } else 0f

        // Category Summaries for Expense Donut & List
        val categorySummaries = expenseCategoryMap.map { (catName, total) ->
            val catItem = Categories.getCategoryByName(catName, TransactionType.EXPENSE)
            val pct = if (monthExpense > 0) ((total / monthExpense) * 100).toFloat() else 0f
            CategorySummary(
                categoryItem = catItem,
                totalAmount = total,
                percentage = pct,
                transactionCount = expenseCategoryCountMap[catName] ?: 1
            )
        }.sortedByDescending { it.totalAmount }

        // Monthly Comparisons for Bar Chart (Last 6 Months)
        val monthlyComparisons = mutableListOf<MonthComparisonData>()
        val monthNames = arrayOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")
        
        for (i in 5 downTo 0) {
            val compCal = (selectedCal.clone() as Calendar).apply {
                add(Calendar.MONTH, -i)
                set(Calendar.DAY_OF_MONTH, 1)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val compEndCal = (compCal.clone() as Calendar).apply {
                set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
                set(Calendar.MILLISECOND, 999)
            }

            val cStart = compCal.timeInMillis
            val cEnd = compEndCal.timeInMillis

            val cTx = allTransactions.filter { it.timestamp in cStart..cEnd }
            var cInc = 0.0
            var cExp = 0.0
            for (t in cTx) {
                if (t.type == TransactionType.INCOME.name) cInc += t.amount else cExp += t.amount
            }

            val mIdx = compCal.get(Calendar.MONTH)
            monthlyComparisons.add(
                MonthComparisonData(
                    monthLabel = monthNames[mIdx],
                    year = compCal.get(Calendar.YEAR),
                    month = mIdx,
                    totalIncome = cInc,
                    totalExpense = cExp,
                    netBalance = cInc - cExp
                )
            )
        }

        // Daily Spendings for current month
        val daysInMonth = selectedCal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val dailyMap = mutableMapOf<Int, Double>()
        for (tx in monthTransactions) {
            if (tx.type == TransactionType.EXPENSE.name) {
                val tCal = Calendar.getInstance().apply { timeInMillis = tx.timestamp }
                val day = tCal.get(Calendar.DAY_OF_MONTH)
                dailyMap[day] = (dailyMap[day] ?: 0.0) + tx.amount
            }
        }
        val dailySpendings = (1..daysInMonth).map { day ->
            DailySpendingData(
                dayNumber = day,
                dayLabel = "$day",
                amount = dailyMap[day] ?: 0.0
            )
        }

        // Budget Statuses
        val budgetStatuses = budgets.map { b ->
            val spent = expenseCategoryMap[b.category] ?: 0.0
            val pct = if (b.monthlyLimit > 0) (spent / b.monthlyLimit).toFloat() else 0f
            val remaining = (b.monthlyLimit - spent).coerceAtLeast(0.0)
            BudgetStatus(
                category = b.category,
                categoryItem = Categories.getCategoryByName(b.category, TransactionType.EXPENSE),
                limit = b.monthlyLimit,
                spent = spent,
                percentage = pct,
                remaining = remaining,
                isExceeded = spent > b.monthlyLimit,
                isWarning = pct >= 0.8f && spent <= b.monthlyLimit
            )
        }.sortedByDescending { it.percentage }

        val totalBudgetLimit = budgets.sumOf { it.monthlyLimit }
        val totalBudgetSpent = budgets.sumOf { expenseCategoryMap[it.category] ?: 0.0 }

        // Filtered transactions for Transactions Tab
        val filteredTx = allTransactions.filter { tx ->
            val matchQuery = if (query.isBlank()) true else {
                tx.title.contains(query, ignoreCase = true) ||
                        tx.category.contains(query, ignoreCase = true) ||
                        tx.notes.contains(query, ignoreCase = true) ||
                        tx.account.contains(query, ignoreCase = true)
            }
            val matchType = if (typeFilter == null) true else tx.type == typeFilter.name
            val matchCategory = if (catFilter.isNullOrBlank()) true else tx.category == catFilter
            matchQuery && matchType && matchCategory
        }

        return MonthlyFinanceUiState(
            selectedCalendar = selectedCal,
            totalIncome = monthIncome,
            totalExpense = monthExpense,
            netBalance = netBalance,
            savingsRate = savingsRate,
            currentMonthTransactions = filteredTx,
            categorySummaries = categorySummaries,
            monthlyComparisons = monthlyComparisons,
            dailySpendings = dailySpendings,
            budgetStatuses = budgetStatuses,
            overallBudgetLimit = totalBudgetLimit,
            overallBudgetSpent = totalBudgetSpent,
            totalAllTimeBalance = totalAllTimeBalance,
            searchQuery = query,
            filterType = typeFilter,
            filterCategory = catFilter
        )
    }

    fun nextMonth() {
        val cal = (_selectedCalendar.value.clone() as Calendar).apply {
            add(Calendar.MONTH, 1)
        }
        _selectedCalendar.value = cal
    }

    fun previousMonth() {
        val cal = (_selectedCalendar.value.clone() as Calendar).apply {
            add(Calendar.MONTH, -1)
        }
        _selectedCalendar.value = cal
    }

    fun setMonthYear(year: Int, month: Int) {
        val cal = (_selectedCalendar.value.clone() as Calendar).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        _selectedCalendar.value = cal
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setFilterType(type: TransactionType?) {
        _filterType.value = type
    }

    fun setFilterCategory(category: String?) {
        _filterCategory.value = category
    }

    fun addTransaction(
        title: String,
        amount: Double,
        type: TransactionType,
        category: String,
        account: String,
        timestamp: Long,
        notes: String
    ) {
        viewModelScope.launch {
            val entity = TransactionEntity(
                title = title.trim(),
                amount = amount,
                type = type.name,
                category = category,
                account = account,
                timestamp = timestamp,
                notes = notes.trim()
            )
            repository.insertTransaction(entity)
        }
    }

    fun updateTransaction(
        id: Long,
        title: String,
        amount: Double,
        type: TransactionType,
        category: String,
        account: String,
        timestamp: Long,
        notes: String
    ) {
        viewModelScope.launch {
            val entity = TransactionEntity(
                id = id,
                title = title.trim(),
                amount = amount,
                type = type.name,
                category = category,
                account = account,
                timestamp = timestamp,
                notes = notes.trim()
            )
            repository.updateTransaction(entity)
        }
    }

    fun deleteTransaction(id: Long) {
        viewModelScope.launch {
            repository.deleteTransactionById(id)
        }
    }

    fun saveBudget(category: String, monthlyLimit: Double) {
        viewModelScope.launch {
            repository.insertOrUpdateBudget(BudgetEntity(category, monthlyLimit))
        }
    }

    fun deleteBudget(category: String) {
        viewModelScope.launch {
            repository.deleteBudgetByCategory(category)
        }
    }
}
