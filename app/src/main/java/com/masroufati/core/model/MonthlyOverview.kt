package com.masroufati.core.model

import androidx.compose.runtime.Immutable

@Immutable
data class CategorySummary(
    val category: Category,
    val totalMinorUnits: Long,
    val transactionCount: Int,
    val percentage: Int,
)

@Immutable
data class MonthlyOverview(
    val year: Int,
    val month: Int,
    val totalMinorUnits: Long,
    val transactionCount: Int,
    val categoryBreakdown: List<CategorySummary>,
)
