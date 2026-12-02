package com.masroufati.data.repository

import com.google.common.truth.Truth.assertThat
import com.masroufati.core.model.Category
import com.masroufati.core.model.Expense
import org.junit.Test

class ExpenseAggregatorTest {

    private val food = Category(1L, "طعام", "Food", "food", "primary", true)
    private val bills = Category(3L, "فواتير", "Bills", "bills", "tertiary", true)

    @Test
    fun buildMonthlyOverview_returnsZeroesWhenEmpty() {
        val overview = ExpenseAggregator.buildMonthlyOverview(2026, 12, emptyList())
        assertThat(overview.totalMinorUnits).isEqualTo(0L)
        assertThat(overview.transactionCount).isEqualTo(0)
        assertThat(overview.categoryBreakdown).isEmpty()
    }

    @Test
    fun buildMonthlyOverview_sortsCategoriesDescendingAndCalculatesPercentages() {
        val expenses = listOf(
            Expense(1L, 3000L, food, "Lunch", 20425L, 1L),
            Expense(2L, 7000L, bills, "Internet", 20425L, 2L),
            Expense(3L, 1000L, food, "Coffee", 20426L, 3L),
        )

        val overview = ExpenseAggregator.buildMonthlyOverview(2026, 12, expenses)

        assertThat(overview.totalMinorUnits).isEqualTo(11000L)
        assertThat(overview.transactionCount).isEqualTo(3)
        assertThat(overview.categoryBreakdown).hasSize(2)
        assertThat(overview.categoryBreakdown[0].category.id).isEqualTo(bills.id)
        assertThat(overview.categoryBreakdown[0].totalMinorUnits).isEqualTo(7000L)
        assertThat(overview.categoryBreakdown[0].percentage).isEqualTo(64)
        assertThat(overview.categoryBreakdown[1].category.id).isEqualTo(food.id)
        assertThat(overview.categoryBreakdown[1].totalMinorUnits).isEqualTo(4000L)
        assertThat(overview.categoryBreakdown[1].percentage).isEqualTo(36)
    }
}
