package com.masroufati.data.repository

import com.masroufati.data.local.DefaultCategories
import com.masroufati.data.local.dao.CategoryDao
import com.masroufati.data.local.dao.ExpenseDao
import com.masroufati.data.local.entity.CategoryEntity
import com.masroufati.data.local.entity.ExpenseEntity
import com.masroufati.data.local.entity.ExpenseWithCategory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeCategoryDao(
    initial: List<CategoryEntity> = DefaultCategories.entries,
) : CategoryDao {
    private val state = MutableStateFlow(initial)
    private var nextId = (initial.maxOfOrNull { it.id } ?: 0L) + 1L
    var expenseCountByCategory: MutableMap<Long, Int> = mutableMapOf()

    override fun observeAll(): Flow<List<CategoryEntity>> = state

    override suspend fun getById(categoryId: Long): CategoryEntity? =
        state.value.firstOrNull { it.id == categoryId }

    override suspend fun insert(category: CategoryEntity): Long {
        val assignedId = if (category.id == 0L) nextId++ else category.id
        state.value = state.value + category.copy(id = assignedId)
        return assignedId
    }

    override suspend fun insertAll(categories: List<CategoryEntity>) {
        categories.forEach { insert(it) }
    }

    override suspend fun deleteCustomById(categoryId: Long): Int {
        val before = state.value.size
        state.value = state.value.filterNot { it.id == categoryId && !it.isDefault }
        return before - state.value.size
    }

    override suspend fun countExpensesUsingCategory(categoryId: Long): Int =
        expenseCountByCategory[categoryId] ?: 0
}

class FakeExpenseDao(
    private val categories: List<CategoryEntity> = DefaultCategories.entries,
) : ExpenseDao {
    private val state = MutableStateFlow<List<ExpenseEntity>>(emptyList())
    private var nextId = 1L

    override fun observeByDateRange(
        startEpochDay: Long,
        endEpochDay: Long,
    ): Flow<List<ExpenseWithCategory>> = state.map { list ->
        list
            .filter { it.dateEpochDay in startEpochDay..endEpochDay }
            .sortedWith(
                compareByDescending<ExpenseEntity> { it.dateEpochDay }
                    .thenByDescending { it.createdAtMillis },
            )
            .map { toJoin(it) }
    }

    override fun observeFiltered(
        startEpochDay: Long,
        endEpochDay: Long,
        categoryId: Long?,
        query: String,
    ): Flow<List<ExpenseWithCategory>> = observeByDateRange(startEpochDay, endEpochDay).map { list ->
        list.filter { item ->
            val catOk = categoryId == null || item.expense.categoryId == categoryId
            val qOk = query.isEmpty() ||
                (item.expense.note?.contains(query, ignoreCase = true) == true) ||
                item.category.nameAr.contains(query, ignoreCase = true) ||
                item.category.nameEn.contains(query, ignoreCase = true)
            catOk && qOk
        }
    }

    override suspend fun getById(expenseId: Long): ExpenseWithCategory? =
        state.value.firstOrNull { it.id == expenseId }?.let { toJoin(it) }

    override suspend fun upsert(expense: ExpenseEntity): Long {
        val assignedId = if (expense.id == 0L) nextId++ else expense.id
        val updated = expense.copy(id = assignedId)
        val withoutOld = state.value.filterNot { it.id == assignedId }
        state.value = withoutOld + updated
        return assignedId
    }

    override suspend fun deleteById(expenseId: Long): Int {
        val before = state.value.size
        state.value = state.value.filterNot { it.id == expenseId }
        return before - state.value.size
    }

    private fun toJoin(entity: ExpenseEntity): ExpenseWithCategory {
        val category = categories.first { it.id == entity.categoryId }
        return ExpenseWithCategory(expense = entity, category = category)
    }
}
