package com.mobilesat.fieldinventory.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.mobilesat.fieldinventory.data.local.dao.ConsumptionDao
import com.mobilesat.fieldinventory.data.local.dao.PartDao
import com.mobilesat.fieldinventory.data.local.entity.ConsumptionEntity
import com.mobilesat.fieldinventory.data.local.entity.PartEntity

@Database(
    entities = [PartEntity::class, ConsumptionEntity::class],
    version = 3,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun partDao(): PartDao
    abstract fun consumptionDao(): ConsumptionDao

    companion object {
        const val DATABASE_NAME = "field_inventory_db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE parts ADD COLUMN updatedAt INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS consumptions (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        partId INTEGER NOT NULL,
                        quantityUsed INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL,
                        syncStatus TEXT NOT NULL,
                        remoteId TEXT,
                        FOREIGN KEY(partId) REFERENCES parts(id) ON DELETE CASCADE
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS index_consumptions_syncStatus ON consumptions(syncStatus)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_consumptions_createdAt ON consumptions(createdAt)")
            }
        }
    }
}
