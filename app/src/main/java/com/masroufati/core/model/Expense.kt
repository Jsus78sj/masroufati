package com.masroufati.core.model

import androidx.compose.runtime.Immutable

@Immutable
data class Expense(
    val id: Long,
    val amountMinorUnits: Long,
    val category: Category,
    val note: String?,
    val dateEpochDay: Long,
    val createdAtMillis: Long,
)
