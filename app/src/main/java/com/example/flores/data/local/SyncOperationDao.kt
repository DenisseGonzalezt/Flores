package com.example.flores.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface SyncOperationDao {

    // Guarda una operación pendiente de sincronizar.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOperation(operation: SyncOperationEntity)

    // Obtiene todas las operaciones pendientes.
    @Query("SELECT * FROM sync_operations ORDER BY createdAt ASC")
    suspend fun getPendingOperations(): List<SyncOperationEntity>

    // Elimina una operación cuando ya se sincronizó.
    @Query("DELETE FROM sync_operations WHERE id = :operationId")
    suspend fun deleteOperation(operationId: Int)

    // Consulta cuántas operaciones siguen pendientes.
    @Query("SELECT COUNT(*) FROM sync_operations")
    suspend fun getPendingCount(): Int

    // Elimina todas las operaciones pendientes.
    @Query("DELETE FROM sync_operations")
    suspend fun deleteAllOperations()

    // Obtiene los documentos que tienen cambios pendientes.
    @Query("SELECT documentId FROM sync_operations WHERE collectionName = :collectionName")
    suspend fun getPendingDocumentIds(collectionName: String): List<String>
}
