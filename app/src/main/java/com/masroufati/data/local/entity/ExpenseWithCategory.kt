package com.masroufati.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation
import com.masroufati.core.model.Expense

data class ExpenseWithCategory(
    @Embedded
    val expense: ExpenseEntity,
    @Relation(
        parentColumn = "category_id",
        entityColumn = "id",
    )
    val category: CategoryEntity,
)

fun ExpenseWithCategory.toDomain(): Expense = Expense(
    id = expense.id,
    amountMinorUnits = expense.amountMinorUnits,
    category = category.toDomain(),
    note = expense.note,
    dateEpochDay = expense.dateEpochDay,
    createdAtMillis = expense.createdAtMillis,
)
