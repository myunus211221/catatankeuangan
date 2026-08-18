package com.example.data.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.ui.graphics.vector.ImageVector

enum class AccountType(val displayName: String, val icon: ImageVector) {
    CASH("Tunai", Icons.Default.AccountBalanceWallet),
    BANK("Rekening Bank", Icons.Default.AccountBalance),
    E_WALLET("E-Wallet / Dompet Digital", Icons.Default.PhoneAndroid);

    companion object {
        fun fromDisplayName(name: String): AccountType {
            return entries.find { it.displayName.equals(name, ignoreCase = true) } ?: CASH
        }
    }
}
