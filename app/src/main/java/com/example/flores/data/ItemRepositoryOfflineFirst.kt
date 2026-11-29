package com.example.flores.data

import android.content.Context
import com.example.flores.data.local.AppDatabase
import com.example.flores.data.local.ItemEntity
import com.example.flores.data.local.ItemRepositoryLocal
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await

class ItemRepositoryOfflineFirst(
    context: Context
) : ItemRepository {

    private val database = AppDatabase.getDatabase(context)
    private val itemDao = database.itemDao()

    private val localRepository = ItemRepositoryLocal(
        context = context,
        itemDao = itemDao
    )

    private val firestore = FirebaseFirestore.getInstance()
    private val collection = firestore.collection("items")

    // Las pantallas consultan los artículos desde Room.
    override fun getItems(): Flow<List<ItemModel>> {
        return localRepository.getItems()
    }

    override fun getItemById(id: Int): Flow<ItemModel?> {
        return localRepository.getItemById(id)
    }

    // Guarda los artículos localmente y registra su sincronización.
    override suspend fun insertItem(item: ItemModel) {
        localRepository.insertItem(item)
    }

    override suspend fun updateItem(item: ItemModel) {
        localRepository.updateItem(item)
    }

    override suspend fun deleteItem(item: ItemModel) {
        localRepository.deleteItem(item)
    }

    // Descarga los artículos de Firebase y actualiza Room.
    suspend fun downloadItemsFromFirebase() {

        val snapshot = collection.get().await()

        val pendingIds = database.syncOperationDao()
            .getPendingDocumentIds("items")
            .toSet()

        for (document in snapshot.documents) {

            // Evitamos sobrescribir artículos con cambios pendientes.
            if (document.id in pendingIds) continue

            val existingItem =
                itemDao.getItemByFirebaseId(document.id)

            if (existingItem != null) {

                itemDao.updateItemFromFirebase(
                    firebaseId = document.id,
                    title = document.getString("title") ?: "",
                    description = document.getString("description") ?: "",
                    isUrgent = document.getBoolean("isUrgent") ?: false,
                    category = document.getString("category") ?: "",
                    time = document.getString("time") ?: ""
                )

            } else {

                itemDao.insertItem(
                    ItemEntity(
                        firebaseId = document.id,
                        title = document.getString("title") ?: "",
                        description = document.getString("description") ?: "",
                        isUrgent = document.getBoolean("isUrgent") ?: false,
                        category = document.getString("category") ?: "",
                        time = document.getString("time") ?: ""
                    )
                )
            }
        }
    }
}
