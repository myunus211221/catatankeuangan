package com.example.data.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Work
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class CategoryItem(
    val id: String,
    val name: String,
    val type: TransactionType,
    val icon: ImageVector,
    val color: Color
)

object Categories {
    val expenseCategories = listOf(
        CategoryItem("food", "Makanan & Minuman", TransactionType.EXPENSE, Icons.Default.Fastfood, Color(0xFFF97316)), // Orange
        CategoryItem("shopping", "Belanja & Kebutuhan", TransactionType.EXPENSE, Icons.Default.ShoppingBag, Color(0xFFEC4899)), // Pink
        CategoryItem("transport", "Transportasi", TransactionType.EXPENSE, Icons.Default.DirectionsCar, Color(0xFF3B82F6)), // Blue
        CategoryItem("bills", "Tagihan & Utilitas", TransactionType.EXPENSE, Icons.Default.Receipt, Color(0xFFEF4444)), // Red
        CategoryItem("entertainment", "Hiburan & Hobi", TransactionType.EXPENSE, Icons.Default.Movie, Color(0xFF8B5CF6)), // Purple
        CategoryItem("housing", "Tempat Tinggal", TransactionType.EXPENSE, Icons.Default.Home, Color(0xFF14B8A6)), // Teal
        CategoryItem("health", "Kesehatan", TransactionType.EXPENSE, Icons.Default.LocalHospital, Color(0xFF10B981)), // Emerald
        CategoryItem("education", "Pendidikan", TransactionType.EXPENSE, Icons.Default.School, Color(0xFFF59E0B)), // Amber
        CategoryItem("other_expense", "Pengeluaran Lain", TransactionType.EXPENSE, Icons.Default.MoreHoriz, Color(0xFF64748B)) // Slate
    )

    val incomeCategories = listOf(
        CategoryItem("salary", "Gaji Pokok", TransactionType.INCOME, Icons.Default.Payments, Color(0xFF10B981)), // Green
        CategoryItem("business", "Bisnis & Usaha", TransactionType.INCOME, Icons.Default.Storefront, Color(0xFF06B6D4)), // Cyan
        CategoryItem("investment", "Investasi / Saham", TransactionType.INCOME, Icons.Default.TrendingUp, Color(0xFF8B5CF6)), // Purple
        CategoryItem("bonus", "Bonus / Freelance", TransactionType.INCOME, Icons.Default.Work, Color(0xFFF59E0B)), // Amber
        CategoryItem("gift", "Hadiah / Hibah", TransactionType.INCOME, Icons.Default.CardGiftcard, Color(0xFFEC4899)), // Pink
        CategoryItem("other_income", "Pemasukan Lain", TransactionType.INCOME, Icons.Default.MoreHoriz, Color(0xFF64748B)) // Slate
    )

    val allCategories = expenseCategories + incomeCategories

    fun getCategoryByName(name: String, type: TransactionType): CategoryItem {
        return allCategories.find { it.name.equals(name, ignoreCase = true) }
            ?: (if (type == TransactionType.EXPENSE) expenseCategories.last() else incomeCategories.last())
    }
}
