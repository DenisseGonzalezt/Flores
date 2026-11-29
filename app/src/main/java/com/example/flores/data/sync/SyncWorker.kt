package com.example.flores.data.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.flores.data.local.AppDatabase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.tasks.await
import com.example.flores.data.ProductRepositoryOfflineFirst
import com.example.flores.data.ItemRepositoryOfflineFirst

class SyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {

        try {
            // Obtenemos la base de datos local.
            val database = AppDatabase.getDatabase(applicationContext)

            // Consultamos los cambios pendientes.
            val operations =
                database.syncOperationDao().getPendingOperations()

            // Conectamos con Firebase.
            val firestore = FirebaseFirestore.getInstance()

            // Preparamos la conversión de JSON a datos.
            val gson = Gson()
            val type = object :
                TypeToken<Map<String, Any>>() {}.type

            // Procesamos cada operación pendiente.
            for (operation in operations) {

                val document = firestore
                    .collection(operation.collectionName)
                    .document(operation.documentId)

                when (operation.operation) {

                    "INSERT" -> {
                        val data: Map<String, Any> =
                            gson.fromJson(operation.payload, type)

                        document.set(data).await()
                    }

                    "UPDATE" -> {
                        val data: Map<String, Any> =
                            gson.fromJson(operation.payload, type)

                        document.set(data, SetOptions.merge()).await()
                    }

                    "DELETE" -> {
                        document.delete().await()
                    }

                    else -> {
                        return Result.failure()
                    }
                }

                // Quitamos la operación de la cola
                // únicamente después de confirmar el envío.
                database.syncOperationDao()
                    .deleteOperation(operation.id)
            }

            // Descargamos los productos de Firebase y actualizamos Room.
            val productRepository =
                ProductRepositoryOfflineFirst(applicationContext)

            productRepository.downloadProductsFromFirebase()

            // Descargamos los artículos de Firebase y actualizamos Room.
            val itemRepository =
                ItemRepositoryOfflineFirst(applicationContext)

            itemRepository.downloadItemsFromFirebase()

            return Result.success()

        } catch (e: Exception) {

            // Si ocurre un error, WorkManager podrá reintentarlo.
            return Result.retry()
        }
    }
}
