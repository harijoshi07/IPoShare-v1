package com.example.iposhare_v1.data.local.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

internal val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `portfolio_holdings` (
                `account_id` TEXT NOT NULL,
                `normalized_script` TEXT NOT NULL,
                `symbol` TEXT NOT NULL,
                `company_name` TEXT NOT NULL,
                `isin` TEXT,
                `current_units` INTEGER NOT NULL,
                `free_units` INTEGER,
                `frozen_units` INTEGER,
                `pledged_units` INTEGER,
                `demat_pending_units` INTEGER,
                `locked_units` INTEGER,
                `previous_closing_price_minor` INTEGER,
                `last_transaction_price_minor` INTEGER,
                `previous_close_value_minor` INTEGER,
                `last_transaction_value_minor` INTEGER,
                `remarks` TEXT,
                `captured_at_epoch_millis` INTEGER NOT NULL,
                PRIMARY KEY(`account_id`, `normalized_script`),
                FOREIGN KEY(`account_id`) REFERENCES `saved_applicants`(`id`)
                    ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent(),
        )
        database.execSQL(
            """
            CREATE INDEX IF NOT EXISTS `index_portfolio_holdings_account_id`
            ON `portfolio_holdings` (`account_id`)
            """.trimIndent(),
        )

        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `portfolio_transactions` (
                `account_id` TEXT NOT NULL,
                `transaction_key` TEXT NOT NULL,
                `symbol` TEXT NOT NULL,
                `company_name` TEXT NOT NULL,
                `occurred_at_epoch_millis` INTEGER NOT NULL,
                `code` TEXT NOT NULL,
                `description` TEXT NOT NULL,
                `transaction_units` INTEGER NOT NULL,
                `credit_units` INTEGER NOT NULL,
                `debit_units` INTEGER NOT NULL,
                `balance_after_units` INTEGER NOT NULL,
                PRIMARY KEY(`account_id`, `transaction_key`),
                FOREIGN KEY(`account_id`) REFERENCES `saved_applicants`(`id`)
                    ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent(),
        )
        database.execSQL(
            """
            CREATE INDEX IF NOT EXISTS
                `index_portfolio_transactions_account_id_occurred_at_epoch_millis`
            ON `portfolio_transactions` (`account_id`, `occurred_at_epoch_millis`)
            """.trimIndent(),
        )

        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `portfolio_applications` (
                `account_id` TEXT NOT NULL,
                `source` TEXT NOT NULL,
                `remote_id` INTEGER NOT NULL,
                `company_share_id` INTEGER,
                `company_name` TEXT NOT NULL,
                `symbol` TEXT NOT NULL,
                `share_group_name` TEXT,
                `share_type_name` TEXT,
                `sub_group_name` TEXT,
                `status_name` TEXT NOT NULL,
                `outcome` TEXT NOT NULL,
                PRIMARY KEY(`account_id`, `source`, `remote_id`),
                FOREIGN KEY(`account_id`) REFERENCES `saved_applicants`(`id`)
                    ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent(),
        )
        database.execSQL(
            """
            CREATE INDEX IF NOT EXISTS `index_portfolio_applications_account_id_source`
            ON `portfolio_applications` (`account_id`, `source`)
            """.trimIndent(),
        )

        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `portfolio_application_details` (
                `account_id` TEXT NOT NULL,
                `source` TEXT NOT NULL,
                `remote_id` INTEGER NOT NULL,
                `applied_at_epoch_millis` INTEGER NOT NULL,
                `issue_closed_at_epoch_millis` INTEGER,
                `applied_units` INTEGER NOT NULL,
                `received_units` INTEGER,
                `amount_minor` INTEGER NOT NULL,
                `account_type_name` TEXT,
                `registered_branch_name` TEXT,
                `action` TEXT,
                `stage_name` TEXT,
                `status_name` TEXT NOT NULL,
                `status_description` TEXT,
                `remarks` TEXT,
                `reason` TEXT,
                `outcome` TEXT NOT NULL,
                `cached_at_epoch_millis` INTEGER NOT NULL,
                PRIMARY KEY(`account_id`, `source`, `remote_id`),
                FOREIGN KEY(`account_id`, `source`, `remote_id`)
                    REFERENCES `portfolio_applications`(`account_id`, `source`, `remote_id`)
                    ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent(),
        )

        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `portfolio_account_sync` (
                `account_id` TEXT NOT NULL,
                `last_attempt_at_epoch_millis` INTEGER,
                `last_successful_full_sync_at_epoch_millis` INTEGER,
                PRIMARY KEY(`account_id`),
                FOREIGN KEY(`account_id`) REFERENCES `saved_applicants`(`id`)
                    ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent(),
        )

        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `portfolio_dataset_sync` (
                `account_id` TEXT NOT NULL,
                `dataset` TEXT NOT NULL,
                `last_successful_sync_at_epoch_millis` INTEGER,
                `failure` TEXT,
                PRIMARY KEY(`account_id`, `dataset`),
                FOREIGN KEY(`account_id`) REFERENCES `saved_applicants`(`id`)
                    ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent(),
        )
        database.execSQL(
            """
            CREATE INDEX IF NOT EXISTS `index_portfolio_dataset_sync_account_id`
            ON `portfolio_dataset_sync` (`account_id`)
            """.trimIndent(),
        )

        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `portfolio_valuation_snapshots` (
                `account_id` TEXT NOT NULL,
                `nepal_date` TEXT NOT NULL,
                `recorded_at_epoch_millis` INTEGER NOT NULL,
                `previous_close_value_minor` INTEGER NOT NULL,
                `last_transaction_value_minor` INTEGER NOT NULL,
                PRIMARY KEY(`account_id`, `nepal_date`),
                FOREIGN KEY(`account_id`) REFERENCES `saved_applicants`(`id`)
                    ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent(),
        )
        database.execSQL(
            """
            CREATE INDEX IF NOT EXISTS
                `index_portfolio_valuation_snapshots_account_id_recorded_at_epoch_millis`
            ON `portfolio_valuation_snapshots` (`account_id`, `recorded_at_epoch_millis`)
            """.trimIndent(),
        )
    }
}

internal val MIGRATION_5_6 = object : Migration(5, 6) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL(
            """
            ALTER TABLE `portfolio_application_details`
            ADD COLUMN `summary_status_at_fetch` TEXT NOT NULL DEFAULT ''
            """.trimIndent(),
        )
    }
}
