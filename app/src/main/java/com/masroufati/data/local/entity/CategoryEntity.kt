package com.masroufati.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.masroufati.core.model.Category

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    @ColumnInfo(name = "name_ar")
    val nameAr: String,
    @ColumnInfo(name = "name_en")
    val nameEn: String,
    @ColumnInfo(name = "icon_key")
    val iconKey: String,
    @ColumnInfo(name = "color_token_key")
    val colorTokenKey: String,
    @ColumnInfo(name = "is_default")
    val isDefault: Boolean = false,
)

fun CategoryEntity.toDomain(): Category = Category(
    id = id,
    nameAr = nameAr,
    nameEn = nameEn,
    iconKey = iconKey,
    colorTokenKey = colorTokenKey,
    isDefault = isDefault,
)
