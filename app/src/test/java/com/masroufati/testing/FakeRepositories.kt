package com.masroufati.testing

import com.masroufati.core.common.MonthDateHelper
import com.masroufati.core.model.AppLanguage
import com.masroufati.core.model.Category
import com.masroufati.core.model.DataErrorReason
import com.masroufati.core.model.DataResult
import com.masroufati.core.model.Expense
import com.masroufati.core.model.MonthlyOverview
import com.masroufati.core.model.ThemeMode
import com.masroufati.core.model.UserPreferences
import com.masroufati.data.local.DefaultCategories
import com.masroufati.data.local.entity.toDomain
import com.masroufati.data.repository.CategoryRepository
import com.masroufati.data.repository.ExpenseAggregator
import com.masroufati.data.repository.ExpenseRepository
import com.masroufati.data.repository.PreferencesRepository
import java.time.YearMonth
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

class FakeCategoryRepository(
    initial: List<Category> = DefaultCategories.entries.map { it.toDomain() },
) : CategoryRepository {

    val categoriesFlow = MutableStateFlow(initial)
    private var nextId = (initial.maxOfOrNull { it.id } ?: 0L) + 1L
    var inUseCategoryIds: Set<Long> = emptySet()

    override fun observeCategories(): Flow<List<Category>> = categoriesFlow

    override suspend fun addCustomCategory(
        nameAr: String,
        nameEn: String,
        iconKey: String,
    ): DataResult<Long> {
        if (nameAr.isBlank()) return DataResult.Error(DataErrorReason.INVALID_INPUT)
        val id = nextId++
        categoriesFlow.value = categoriesFlow.value + Category(
            id = id,
            nameAr = nameAr.trim(),
            nameEn = nameEn.trim().ifEmpty { nameAr.trim() },
            iconKey = iconKey,
            colorTokenKey = "primary",
            isDefault = false,
        )
        return DataResult.Success(id)
    }

    override suspend fun deleteCustomCategory(categoryId: Long): DataResult<Unit> {
        if (categoryId in inUseCategoryIds) {
            return DataResult.Error(DataErrorReason.INVALID_INPUT)
        }
        val before = categoriesFlow.value.size
        categoriesFlow.value = categoriesFlow.value.filterNot { it.id == categoryId && !it.isDefault }
        return if (categoriesFlow.value.size < before) {
            DataResult.Success(Unit)
        } else {
            DataResult.Error(DataErrorReason.NOT_FOUND)
        }
    }
}

class FakeExpenseRepository(
    private val categoryRepository: FakeCategoryRepository = FakeCategoryRepository(),
) : ExpenseRepository {

    val expensesFlow = MutableStateFlow<List<Expense>>(emptyList())
    private var nextId = 1L
    var shouldFailObserve: Boolean = false
    var shouldFailWrite: Boolean = false

    override fun observeExpenses(
        yearMonth: YearMonth,
        categoryId: Long?,
        query: String,
    ): Flow<List<Expense>> {
        if (shouldFailObserve) {
            return flow { throw IllegalStateException("Simulated read failure") }
        }
        val range = MonthDateHelper.monthRange(yearMonth)
        return expensesFlow.map { list ->
            list
                .filter { it.dateEpochDay in range.startEpochDay..range.endEpochDayInclusive }
                .filter { categoryId == null || it.category.id == categoryId }
                .filter {
                    val q = query.trim()
                    q.isEmpty() ||
                        (it.note?.contains(q, ignoreCase = true) == true) ||
                        it.category.nameAr.contains(q, ignoreCase = true) ||
                        it.category.nameEn.contains(q, ignoreCase = true)
                }
                .sortedWith(
                    compareByDescending<Expense> { it.dateEpochDay }
                        .thenByDescending { it.createdAtMillis },
                )
        }
    }

    override fun observeMonthlyOverview(yearMonth: YearMonth): Flow<MonthlyOverview> {
        if (shouldFailObserve) {
            return flow { throw IllegalStateException("Simulated read failure") }
        }
        val range = MonthDateHelper.monthRange(yearMonth)
        return expensesFlow.map { list ->
            val inMonth = list.filter { it.dateEpochDay in range.startEpochDay..range.endEpochDayInclusive }
            ExpenseAggregator.buildMonthlyOverview(yearMonth.year, yearMonth.monthValue, inMonth)
        }
    }

    override suspend fun getExpenseById(expenseId: Long): DataResult<Expense> {
        val found = expensesFlow.value.firstOrNull { it.id == expenseId }
        return if (found != null) {
            DataResult.Success(found)
        } else {
            DataResult.Error(DataErrorReason.NOT_FOUND)
        }
    }

    override suspend fun saveExpense(
        id: Long,
        amountMinorUnits: Long,
        categoryId: Long,
        note: String?,
        dateEpochDay: Long,
        createdAtMillis: Long,
    ): DataResult<Long> {
        if (shouldFailWrite) return DataResult.Error(DataErrorReason.STORAGE_WRITE)
        if (amountMinorUnits <= 0L) return DataResult.Error(DataErrorReason.INVALID_INPUT)
        val category = categoryRepository.categoriesFlow.value.firstOrNull { it.id == categoryId }
            ?: return DataResult.Error(DataErrorReason.NOT_FOUND)
        val assignedId = if (id == 0L) nextId++ else id
        val item = Expense(
            id = assignedId,
            amountMinorUnits = amountMinorUnits,
            category = category,
            note = note?.trim()?.takeIf { it.isNotEmpty() },
            dateEpochDay = dateEpochDay,
            createdAtMillis = createdAtMillis,
        )
        expensesFlow.value = expensesFlow.value.filterNot { it.id == assignedId } + item
        return DataResult.Success(assignedId)
    }

    override suspend fun deleteExpense(expenseId: Long): DataResult<Unit> {
        if (shouldFailWrite) return DataResult.Error(DataErrorReason.STORAGE_WRITE)
        val before = expensesFlow.value.size
        expensesFlow.value = expensesFlow.value.filterNot { it.id == expenseId }
        return if (expensesFlow.value.size < before) {
            DataResult.Success(Unit)
        } else {
            DataResult.Error(DataErrorReason.NOT_FOUND)
        }
    }
}

class FakePreferencesRepository(
    initial: UserPreferences = UserPreferences(),
) : PreferencesRepository {

    private val state = MutableStateFlow(initial)
    override val userPreferences: Flow<UserPreferences> = state

    override suspend fun setCurrencyCode(code: String) {
        state.value = state.value.copy(currencyCode = code)
    }

    override suspend fun setThemeMode(mode: ThemeMode) {
        state.value = state.value.copy(themeMode = mode)
    }

    override suspend fun setAppLanguage(language: AppLanguage) {
        state.value = state.value.copy(appLanguage = language)
    }
}
