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

internal val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `saved_applicants` (
                `id` TEXT NOT NULL,
                `dp_id` INTEGER NOT NULL,
                `dp_code` TEXT NOT NULL,
                `dp_name` TEXT NOT NULL,
                `name_ciphertext` BLOB NOT NULL,
                `name_iv` BLOB NOT NULL,
                `username_ciphertext` BLOB NOT NULL,
                `username_iv` BLOB NOT NULL,
                `password_ciphertext` BLOB NOT NULL,
                `password_iv` BLOB NOT NULL,
                `crn_ciphertext` BLOB NOT NULL,
                `crn_iv` BLOB NOT NULL,
                `mpin_ciphertext` BLOB NOT NULL,
                `mpin_iv` BLOB NOT NULL,
                `created_at_epoch_millis` INTEGER NOT NULL,
                `updated_at_epoch_millis` INTEGER NOT NULL,
                PRIMARY KEY(`id`)
            )
            """.trimIndent(),
        )
        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `depository_participants` (
                `id` INTEGER NOT NULL,
                `code` TEXT NOT NULL,
                `name` TEXT NOT NULL,
                PRIMARY KEY(`id`)
            )
            """.trimIndent(),
        )
        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `depository_participant_metadata` (
                `singletonId` INTEGER NOT NULL,
                `refreshed_at_epoch_millis` INTEGER NOT NULL,
                PRIMARY KEY(`singletonId`)
            )
            """.trimIndent(),
        )
    }
}
