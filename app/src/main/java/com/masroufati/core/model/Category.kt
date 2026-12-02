package com.masroufati.core.model

import androidx.compose.runtime.Immutable

@Immutable
data class Category(
    val id: Long,
    val nameAr: String,
    val nameEn: String,
    val iconKey: String,
    val colorTokenKey: String,
    val isDefault: Boolean,
) {
    fun localizedName(isArabic: Boolean): String = if (isArabic) nameAr else nameEn
}
