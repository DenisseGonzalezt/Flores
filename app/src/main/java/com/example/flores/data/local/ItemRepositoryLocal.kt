
package com.example.flores.data.local

import android.content.Context
import com.example.flores.data.ItemModel
import com.example.flores.data.ItemRepository
import com.example.flores.data.sync.SyncOperationManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map

class ItemRepositoryLocal(
    context: Context,
    private val itemDao: ItemDao
) : ItemRepository {

    // Administrador de operaciones pendientes de sincronización.
    private val syncManager = SyncOperationManager(
        context,
        AppDatabase.getDatabase(context).syncOperationDao()
    )

    override fun getItems(): Flow<List<ItemModel>> {
        return itemDao.getAllItems().map { entities ->
            entities.map { it.toModel() }
        }
    }

    override fun getItemById(id: Int): Flow<ItemModel?> {
        return itemDao.getItemById(id).map { entity ->
            entity?.toModel()
        }
    }

    // Guarda el artículo en Room y registra su envío a Firebase.
    override suspend fun insertItem(item: ItemModel) {

        val generatedId =
            itemDao.insertItem(item.toEntity()).toInt()

        val firebaseId = generatedId.toString()

        val savedEntity = item.toEntity().copy(
            id = generatedId,
            firebaseId = firebaseId
        )

        itemDao.updateItem(savedEntity)

        val savedItem = item.copy(id = generatedId)

        syncManager.saveOperation(
            collectionName = "items",
            documentId = firebaseId,
            operation = "INSERT",
            data = savedItem
        )
    }

    // Actualiza el artículo local y conserva su ID de Firebase.
    override suspend fun updateItem(item: ItemModel) {

        val localItem =
            itemDao.getItemById(item.id).firstOrNull()

        val updatedEntity = item.toEntity().copy(
            firebaseId = localItem?.firebaseId
        )

        itemDao.updateItem(updatedEntity)

        syncManager.saveOperation(
            collectionName = "items",
            documentId = localItem?.firebaseId ?: item.id.toString(),
            operation = "UPDATE",
            data = item
        )
    }

    // Registra la eliminación antes de borrar el artículo local.
    override suspend fun deleteItem(item: ItemModel) {

        val localItem =
            itemDao.getItemById(item.id).firstOrNull()

        syncManager.saveOperation(
            collectionName = "items",
            documentId = localItem?.firebaseId ?: item.id.toString(),
            operation = "DELETE"
        )

        itemDao.deleteItem(item.toEntity())
    }
}
