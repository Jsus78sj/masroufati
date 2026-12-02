package com.masroufati.data.repository

import com.masroufati.core.model.Category
import com.masroufati.core.model.DataErrorReason
import com.masroufati.core.model.DataResult
import com.masroufati.data.di.IoDispatcher
import com.masroufati.data.local.dao.CategoryDao
import com.masroufati.data.local.entity.CategoryEntity
import com.masroufati.data.local.entity.toDomain
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

@Singleton
class OfflineCategoryRepository @Inject constructor(
    private val categoryDao: CategoryDao,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : CategoryRepository {

    override fun observeCategories(): Flow<List<Category>> =
        categoryDao.observeAll()
            .map { list -> list.map { it.toDomain() } }
            .flowOn(ioDispatcher)

    override suspend fun addCustomCategory(
        nameAr: String,
        nameEn: String,
        iconKey: String,
    ): DataResult<Long> = withContext(ioDispatcher) {
        val cleanAr = nameAr.trim()
        val cleanEn = nameEn.trim().ifEmpty { cleanAr }
        if (cleanAr.isEmpty()) {
            return@withContext DataResult.Error(DataErrorReason.INVALID_INPUT)
        }
        try {
            val id = categoryDao.insert(
                CategoryEntity(
                    nameAr = cleanAr,
                    nameEn = cleanEn,
                    iconKey = iconKey,
                    colorTokenKey = "primary",
                    isDefault = false,
                ),
            )
            DataResult.Success(id)
        } catch (ce: CancellationException) {
            throw ce
        } catch (_: Exception) {
            DataResult.Error(DataErrorReason.STORAGE_WRITE)
        }
    }

    override suspend fun deleteCustomCategory(categoryId: Long): DataResult<Unit> =
        withContext(ioDispatcher) {
            try {
                if (categoryDao.countExpensesUsingCategory(categoryId) > 0) {
                    return@withContext DataResult.Error(DataErrorReason.INVALID_INPUT)
                }
                val deleted = categoryDao.deleteCustomById(categoryId)
                if (deleted > 0) {
                    DataResult.Success(Unit)
                } else {
                    DataResult.Error(DataErrorReason.NOT_FOUND)
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Exception) {
                DataResult.Error(DataErrorReason.STORAGE_WRITE)
            }
        }
}
