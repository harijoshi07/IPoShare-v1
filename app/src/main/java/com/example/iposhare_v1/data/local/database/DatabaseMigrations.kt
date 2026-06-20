package com.example.iposhare_v1.data.local.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

internal val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `saved_boids` (
                `id` TEXT NOT NULL,
                `ciphertext` BLOB NOT NULL,
                `iv` BLOB NOT NULL,
                `created_at_epoch_millis` INTEGER NOT NULL,
                PRIMARY KEY(`id`)
            )
            """.trimIndent(),
        )
    }
}

internal val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL(
            "ALTER TABLE `saved_boids` ADD COLUMN `label_ciphertext` BLOB DEFAULT NULL",
        )
        database.execSQL(
            "ALTER TABLE `saved_boids` ADD COLUMN `label_iv` BLOB DEFAULT NULL",
        )
    }
}
