package com.masroufati.data.local

import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Atomically seeds the 6 default bilingual categories when the Room database is first created.
 */
class DatabaseSeederCallback : RoomDatabase.Callback() {
    override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)
        db.beginTransaction()
        try {
            for (cat in DefaultCategories.entries) {
                db.execSQL(
                    """
                    INSERT OR IGNORE INTO categories
                    (id, name_ar, name_en, icon_key, color_token_key, is_default)
                    VALUES (?, ?, ?, ?, ?, ?)
                    """.trimIndent(),
                    arrayOf<Any>(
                        cat.id,
                        cat.nameAr,
                        cat.nameEn,
                        cat.iconKey,
                        cat.colorTokenKey,
                        if (cat.isDefault) 1 else 0,
                    ),
                )
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }
}
