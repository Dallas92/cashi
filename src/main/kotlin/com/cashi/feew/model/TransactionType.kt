package com.cashi.feew.model

import com.cashi.feew.exception.UnsupportedTransactionTypeException

enum class TransactionType(
    val displayName: String,
) {
    MOBILE_TOP_UP("Mobile Top Up"),
    ;

    companion object {
        fun fromDisplayName(name: String): TransactionType =
            entries.firstOrNull { it.displayName.equals(name.trim(), ignoreCase = true) }
                ?: throw UnsupportedTransactionTypeException(name)
    }
}
