package com.example.flores.data.sync

import android.content.Context
import com.example.flores.data.local.SyncOperationDao
import com.example.flores.data.local.SyncOperationEntity
import com.google.gson.Gson

class SyncOperationManager(
    context: Context,
    private val syncDao: SyncOperationDao
) {

    // Conservamos el contexto de la aplicación.
    private val appContext = context.applicationContext

    // Convierte los objetos a JSON para guardarlos en Room.
    private val gson = Gson()

    // Guarda una operación pendiente y programa su sincronización.
    suspend fun saveOperation(
        collectionName: String,
        documentId: String,
        operation: String,
        data: Any? = null
    ) {

        // Convertimos los datos a JSON.
        val jsonData = gson.toJson(data ?: emptyMap<String, Any>())

        // Guardamos la operación en Room.
        val pendingOperation = SyncOperationEntity(
            collectionName = collectionName,
            documentId = documentId,
            operation = operation,
            payload = jsonData
        )

        syncDao.insertOperation(pendingOperation)

        // Solicitamos la sincronización cuando haya internet.
        SyncScheduler.scheduleSync(appContext)
    }
}
