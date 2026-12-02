package com.masroufati.data.repository

import com.masroufati.core.model.CategorySummary
import com.masroufati.core.model.Expense
import com.masroufati.core.model.MonthlyOverview
import kotlin.math.roundToInt

/**
 * Pure Kotlin aggregation for monthly totals and descending category breakdown.
 */
object ExpenseAggregator {

    fun buildMonthlyOverview(
        year: Int,
        month: Int,
        expenses: List<Expense>,
    ): MonthlyOverview {
        val total = expenses.sumOf { it.amountMinorUnits }
        if (expenses.isEmpty() || total <= 0L) {
            return MonthlyOverview(
                year = year,
                month = month,
                totalMinorUnits = 0L,
                transactionCount = 0,
                categoryBreakdown = emptyList(),
            )
        }

        val breakdown = expenses
            .groupBy { it.category.id }
            .values
            .map { group ->
                val category = group.first().category
                val sum = group.sumOf { it.amountMinorUnits }
                val pct = ((sum * 100.0) / total.toDouble()).roundToInt().coerceIn(0, 100)
                CategorySummary(
                    category = category,
                    totalMinorUnits = sum,
                    transactionCount = group.size,
                    percentage = pct,
                )
            }
            .sortedWith(
                compareByDescending<CategorySummary> { it.totalMinorUnits }
                    .thenBy { it.category.id },
            )

        return MonthlyOverview(
            year = year,
            month = month,
            totalMinorUnits = total,
            transactionCount = expenses.size,
            categoryBreakdown = breakdown,
        )
    }
}
