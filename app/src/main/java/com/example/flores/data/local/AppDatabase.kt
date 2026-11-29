package com.example.flores.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

// Incluye pedidos, productos, clientes y cambios pendientes.
@Database(
    entities = [
        ItemEntity::class,
        ProductEntity::class,
        CustomerEntity::class,
        SyncOperationEntity::class
    ],
    version = 6,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    // Acceso a los pedidos.
    abstract fun itemDao(): ItemDao

    // Acceso a los productos.
    abstract fun productDao(): ProductDao

    // Acceso a los clientes.
    abstract fun customerDao(): CustomerDao

    // Acceso a los cambios pendientes de sincronización.
    abstract fun syncOperationDao(): SyncOperationDao

    companion object {

        @Volatile
        private var Instance: AppDatabase? = null

        // Agrega la tabla de clientes sin eliminar las anteriores.
        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS customers (
                        customerId TEXT NOT NULL,
                        userId TEXT NOT NULL,
                        name TEXT NOT NULL,
                        email TEXT NOT NULL,
                        phone TEXT NOT NULL,
                        address TEXT NOT NULL,
                        PRIMARY KEY(customerId)
                    )
                    """.trimIndent()
                )
            }
        }

        // Agrega la tabla de operaciones pendientes.
        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS sync_operations (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        collectionName TEXT NOT NULL,
                        documentId TEXT NOT NULL,
                        operation TEXT NOT NULL,
                        payload TEXT NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )

                // Índice para buscar cambios por colección y documento.
                db.execSQL(
                    """
                    CREATE INDEX IF NOT EXISTS
                    index_sync_operations_collectionName_documentId
                    ON sync_operations (collectionName, documentId)
                    """.trimIndent()
                )
            }
        }

        // Obtiene una única instancia de la base de datos.
        fun getDatabase(context: Context): AppDatabase {
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "flores_database"
                )
                    .addMigrations(
                        MIGRATION_3_4,
                        MIGRATION_4_5,
                        MIGRATION_5_6
                    )
                    .build()
                    .also { Instance = it }
            }
        }

        // Agrega el identificador de Firebase a los productos.
        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE products ADD COLUMN firebaseId TEXT"
                )
            }
        }
    }

}