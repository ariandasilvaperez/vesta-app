package com.vesta.app.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.vesta.app.data.dao.InvoiceDao
import com.vesta.app.data.dao.InvoiceProductDao
import com.vesta.app.data.dao.SettingsDao
import com.vesta.app.data.entity.Invoice
import com.vesta.app.data.entity.InvoiceProduct
import com.vesta.app.data.entity.Settings

@Database(
    entities = [Invoice::class, InvoiceProduct::class, Settings::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun invoiceDao(): InvoiceDao
    abstract fun invoiceProductDao(): InvoiceProductDao
    abstract fun settingsDao(): SettingsDao

    companion object {
        private const val DB_NAME = "vesta.db"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        // Singleton clásico de Room
        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context).also { INSTANCE = it }
            }
        }

        // v1→v2: tabla de líneas de producto con FK a invoices
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `invoice_products` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `invoiceId` INTEGER NOT NULL,
                        `name` TEXT NOT NULL,
                        `quantity` REAL NOT NULL,
                        `unitPrice` REAL NOT NULL,
                        `sortOrder` INTEGER NOT NULL,
                        FOREIGN KEY(`invoiceId`) REFERENCES `invoices`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_invoice_products_invoiceId` " +
                        "ON `invoice_products` (`invoiceId`)"
                )
            }
        }

        /*
         * v2→v3: quitamos el campo type y nos quedamos solo con gastos (expense).
         * Recreamos tabla porque SQLite no deja DROP COLUMN fácil en versiones viejas.
         */
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `invoices_new` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `amount` REAL NOT NULL,
                        `clientName` TEXT NOT NULL,
                        `dueDate` TEXT NOT NULL,
                        `description` TEXT,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO `invoices_new` (`id`, `amount`, `clientName`, `dueDate`, `description`, `createdAt`)
                    SELECT `id`, `amount`, `clientName`, `dueDate`, `description`, `createdAt`
                    FROM `invoices`
                    WHERE `type` = 'expense'
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE `invoices`")
                db.execSQL("ALTER TABLE `invoices_new` RENAME TO `invoices`")
            }
        }

        private fun buildDatabase(context: Context): AppDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                DB_NAME
            )
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        // objetivo mensual por defecto al instalar
                        db.execSQL("INSERT OR IGNORE INTO settings (key, value) VALUES ('monthly_goal', '3000')")
                    }
                })
                .build()
        }
    }
}
