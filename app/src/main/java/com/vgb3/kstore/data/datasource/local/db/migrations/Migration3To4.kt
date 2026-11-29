package com.vgb3.kstore.data.datasource.local.db.migrations

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `vault_secure_note_table_new` (" +
                    "`vaultItemId` INTEGER NOT NULL, " +
                    "`note` TEXT NOT NULL, " +
                    "PRIMARY KEY(`vaultItemId`)," +
                    "FOREIGN KEY(`vaultItemId`) REFERENCES `vault_table`(`id`) ON DELETE CASCADE" +
                    ");"
        )

        db.execSQL(
            "INSERT INTO vault_secure_note_table_new (" +
                    "`vaultItemId`, " +
                    "`note`) " +
                    "SELECT " +
                    "`vaultItemId`, " +
                    "`note` " +
                    " FROM vault_secure_note_table"
        )

        db.execSQL("DROP TABLE `vault_secure_note_table`")
        db.execSQL("ALTER TABLE `vault_secure_note_table_new` RENAME TO `vault_secure_note_table`")
    }
}