package com.example.data.repository

import com.example.data.dao.BudgetDao
import com.example.data.dao.TransactionDao
import com.example.data.entity.BudgetEntity
import com.example.data.entity.TransactionEntity
import com.example.data.model.AccountType
import com.example.data.model.Categories
import com.example.data.model.TransactionType
import kotlinx.coroutines.flow.Flow
import java.util.Calendar

class FinanceRepository(
    private val transactionDao: TransactionDao,
    private val budgetDao: BudgetDao
) {
    val allTransactions: Flow<List<TransactionEntity>> = transactionDao.getAllTransactions()
    val allBudgets: Flow<List<BudgetEntity>> = budgetDao.getAllBudgets()

    fun getTransactionsBetween(startTime: Long, endTime: Long): Flow<List<TransactionEntity>> {
        return transactionDao.getTransactionsBetween(startTime, endTime)
    }

    suspend fun insertTransaction(transaction: TransactionEntity): Long {
        return transactionDao.insertTransaction(transaction)
    }

    suspend fun updateTransaction(transaction: TransactionEntity) {
        transactionDao.updateTransaction(transaction)
    }

    suspend fun deleteTransaction(transaction: TransactionEntity) {
        transactionDao.deleteTransaction(transaction)
    }

    suspend fun deleteTransactionById(id: Long) {
        transactionDao.deleteTransactionById(id)
    }

    suspend fun insertOrUpdateBudget(budget: BudgetEntity) {
        budgetDao.insertOrUpdateBudget(budget)
    }

    suspend fun deleteBudgetByCategory(category: String) {
        budgetDao.deleteBudgetByCategory(category)
    }

    suspend fun checkAndSeedInitialData() {
        if (transactionDao.getTransactionCount() == 0) {
            seedSampleData()
        }
    }

    private suspend fun seedSampleData() {
        val transactions = mutableListOf<TransactionEntity>()
        val cal = Calendar.getInstance()

        // Seed data for the last 4 months (including current month)
        // Month offsets: 0 (current), -1 (last month), -2, -3
        for (monthOffset in 0 downTo -3) {
            val mCal = Calendar.getInstance()
            mCal.add(Calendar.MONTH, monthOffset)
            val year = mCal.get(Calendar.YEAR)
            val month = mCal.get(Calendar.MONTH)

            // Monthly Salary (Gaji) on day 1 or 25
            val salaryCal = Calendar.getInstance().apply {
                set(year, month, 1, 9, 0, 0)
            }
            transactions.add(
                TransactionEntity(
                    title = "Gaji Bulanan",
                    amount = 8500000.0,
                    type = TransactionType.INCOME.name,
                    category = "Gaji Pokok",
                    account = AccountType.BANK.displayName,
                    timestamp = salaryCal.timeInMillis,
                    notes = "Transfer gaji bulanan kantor"
                )
            )

            // Freelance / Bonus
            val freelanceCal = Calendar.getInstance().apply {
                set(year, month, 15, 14, 30, 0)
            }
            transactions.add(
                TransactionEntity(
                    title = "Proyek Desain Freelance",
                    amount = 2500000.0 + (monthOffset * 300000),
                    type = TransactionType.INCOME.name,
                    category = "Bonus / Freelance",
                    account = AccountType.E_WALLET.displayName,
                    timestamp = freelanceCal.timeInMillis,
                    notes = "Honor pembuatan UI aplikasi"
                )
            )

            // Housing / Kos / Listrik (Bills)
            val billCal = Calendar.getInstance().apply {
                set(year, month, 5, 10, 0, 0)
            }
            transactions.add(
                TransactionEntity(
                    title = "Sewa Tempat Tinggal & IPL",
                    amount = 1800000.0,
                    type = TransactionType.EXPENSE.name,
                    category = "Tempat Tinggal",
                    account = AccountType.BANK.displayName,
                    timestamp = billCal.timeInMillis,
                    notes = "Biaya sewa bulanan"
                )
            )

            val utilCal = Calendar.getInstance().apply {
                set(year, month, 8, 11, 20, 0)
            }
            transactions.add(
                TransactionEntity(
                    title = "Token Listrik & WiFi Rumah",
                    amount = 450000.0,
                    type = TransactionType.EXPENSE.name,
                    category = "Tagihan & Utilitas",
                    account = AccountType.E_WALLET.displayName,
                    timestamp = utilCal.timeInMillis,
                    notes = "Listrik PLN dan Indihome"
                )
            )

            // Groceries (Belanja)
            val shopCal1 = Calendar.getInstance().apply {
                set(year, month, 3, 16, 0, 0)
            }
            transactions.add(
                TransactionEntity(
                    title = "Belanja Bulanan Supermarket",
                    amount = 850000.0,
                    type = TransactionType.EXPENSE.name,
                    category = "Belanja & Kebutuhan",
                    account = AccountType.BANK.displayName,
                    timestamp = shopCal1.timeInMillis,
                    notes = "Bahan makanan pokok, sabun, dll"
                )
            )

            val shopCal2 = Calendar.getInstance().apply {
                set(year, month, 18, 19, 15, 0)
            }
            transactions.add(
                TransactionEntity(
                    title = "Belanja Mingguan & Buah",
                    amount = 420000.0,
                    type = TransactionType.EXPENSE.name,
                    category = "Belanja & Kebutuhan",
                    account = AccountType.CASH.displayName,
                    timestamp = shopCal2.timeInMillis,
                    notes = "Pasar segar"
                )
            )

            // Food & Drinks (Makanan)
            val daysForFood = listOf(2, 6, 9, 12, 14, 17, 20, 22, 26)
            for (d in daysForFood) {
                val foodCal = Calendar.getInstance().apply {
                    set(year, month, d, 12, 30, 0)
                }
                val foodAmount = (35000 + (d * 3000)).toDouble()
                transactions.add(
                    TransactionEntity(
                        title = if (d % 2 == 0) "Makan Siang Resto" else "Kopi & Snack Sore",
                        amount = foodAmount,
                        type = TransactionType.EXPENSE.name,
                        category = "Makanan & Minuman",
                        account = if (d % 2 == 0) AccountType.E_WALLET.displayName else AccountType.CASH.displayName,
                        timestamp = foodCal.timeInMillis,
                        notes = "Kuliner"
                    )
                )
            }

            // Transport (Bensin / Ojek Online)
            val transportCal = Calendar.getInstance().apply {
                set(year, month, 10, 8, 30, 0)
            }
            transactions.add(
                TransactionEntity(
                    title = "Isi Bensin Pertamax & Tol",
                    amount = 350000.0,
                    type = TransactionType.EXPENSE.name,
                    category = "Transportasi",
                    account = AccountType.E_WALLET.displayName,
                    timestamp = transportCal.timeInMillis,
                    notes = "Bensin motor & mobil"
                )
            )

            // Entertainment (Hiburan)
            val entCal = Calendar.getInstance().apply {
                set(year, month, 21, 20, 0, 0)
            }
            transactions.add(
                TransactionEntity(
                    title = "Nonton Bioskop & Langganan Streaming",
                    amount = 230000.0,
                    type = TransactionType.EXPENSE.name,
                    category = "Hiburan & Hobi",
                    account = AccountType.E_WALLET.displayName,
                    timestamp = entCal.timeInMillis,
                    notes = "Netflix & Cinema XXI"
                )
            )

            // Investment (Investasi)
            val invCal = Calendar.getInstance().apply {
                set(year, month, 25, 10, 0, 0)
            }
            transactions.add(
                TransactionEntity(
                    title = "Dividen Reksadana / Saham",
                    amount = 450000.0,
                    type = TransactionType.INCOME.name,
                    category = "Investasi / Saham",
                    account = AccountType.BANK.displayName,
                    timestamp = invCal.timeInMillis,
                    notes = "Hasil investasi bulanan"
                )
            )
        }

        transactionDao.insertAll(transactions)

        // Seed default budgets
        val budgets = listOf(
            BudgetEntity("Makanan & Minuman", 1500000.0),
            BudgetEntity("Belanja & Kebutuhan", 2000000.0),
            BudgetEntity("Transportasi", 800000.0),
            BudgetEntity("Tagihan & Utilitas", 1000000.0),
            BudgetEntity("Hiburan & Hobi", 500000.0)
        )
        budgetDao.insertAll(budgets)
    }
}
