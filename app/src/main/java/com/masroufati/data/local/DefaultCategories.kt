package com.masroufati.data.local

import com.masroufati.core.designsystem.component.CategoryIconMapper
import com.masroufati.data.local.entity.CategoryEntity

object DefaultCategories {
    val entries: List<CategoryEntity> = listOf(
        CategoryEntity(
            id = 1L,
            nameAr = "طعام",
            nameEn = "Food",
            iconKey = CategoryIconMapper.KEY_FOOD,
            colorTokenKey = "primary",
            isDefault = true,
        ),
        CategoryEntity(
            id = 2L,
            nameAr = "مواصلات",
            nameEn = "Transport",
            iconKey = CategoryIconMapper.KEY_TRANSPORT,
            colorTokenKey = "primary",
            isDefault = true,
        ),
        CategoryEntity(
            id = 3L,
            nameAr = "فواتير",
            nameEn = "Bills",
            iconKey = CategoryIconMapper.KEY_BILLS,
            colorTokenKey = "tertiary",
            isDefault = true,
        ),
        CategoryEntity(
            id = 4L,
            nameAr = "تسوق",
            nameEn = "Shopping",
            iconKey = CategoryIconMapper.KEY_SHOPPING,
            colorTokenKey = "primary",
            isDefault = true,
        ),
        CategoryEntity(
            id = 5L,
            nameAr = "صحة",
            nameEn = "Health",
            iconKey = CategoryIconMapper.KEY_HEALTH,
            colorTokenKey = "primary",
            isDefault = true,
        ),
        CategoryEntity(
            id = 6L,
            nameAr = "أخرى",
            nameEn = "Other",
            iconKey = CategoryIconMapper.KEY_OTHER,
            colorTokenKey = "secondary",
            isDefault = true,
        ),
    )
}
