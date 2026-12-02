package com.masroufati.data.repository

import com.masroufati.core.model.Category
import com.masroufati.core.model.DataResult
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    fun observeCategories(): Flow<List<Category>>

    suspend fun addCustomCategory(
        nameAr: String,
        nameEn: String,
        iconKey: String,
    ): DataResult<Long>

    suspend fun deleteCustomCategory(categoryId: Long): DataResult<Unit>
}
