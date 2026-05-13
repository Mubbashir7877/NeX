package com.pck.nex.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        DayEntity::class,
        TaskEntity::class,
        TemplateEntity::class,
        TemplateTaskEntity::class,
    ],
    version = 5,
    exportSchema = false
)
abstract class NeXDatabase : RoomDatabase() {
    abstract fun dayDao(): DayDao
    abstract fun templateDao(): TemplateDao

    companion object {
        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE days ADD COLUMN isArchived INTEGER NOT NULL DEFAULT 0")
                database.execSQL("ALTER TABLE days ADD COLUMN manuallyRestoredUntil INTEGER")
            }
        }
    }
}
