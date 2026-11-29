package com.example.flores.data.local

import android.content.Context
import com.example.flores.data.ProductModel
import com.example.flores.data.ProductRepository
import com.example.flores.data.sync.SyncOperationManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.firstOrNull


class ProductRepositoryLocal(
    context: Context,
    private val productDao: ProductDao
) : ProductRepository {

    // Administrador de cambios pendientes.
    private val syncManager = SyncOperationManager(
        context,
        AppDatabase.getDatabase(context).syncOperationDao()
    )

    // Consultar todos los productos desde Room.
    override fun getProducts(): Flow<List<ProductModel>> {
        return productDao.getAllProducts().map { list ->
            list.map { it.toModel() }
        }
    }

    // Consultar un producto por su identificador.
    override fun getProductById(id: Int): Flow<ProductModel?> {
        return productDao.getProductById(id).map {
            it?.toModel()
        }
    }

    // Consultar productos con poco inventario.
    override fun getLowStockProducts(): Flow<List<ProductModel>> {
        return productDao.getLowStockProducts().map { list ->
            list.map { it.toModel() }
        }
    }


    override suspend fun updateStock(id: Int, newStock: Int) {
        productDao.updateStock(id, newStock.coerceAtLeast(0))

        val product = productDao.getProductById(id).firstOrNull()

        if (product != null) {
            syncManager.saveOperation(
                collectionName = "products",
                documentId = product.firebaseId ?: id.toString(),
                operation = "UPDATE",
                data = product.toModel()
            )
        }
    }

    override suspend fun addStockBatch(id: Int, quantity: Int) {
        if (quantity > 0) {
            productDao.addStockBatch(id, quantity)

            val product = productDao.getProductById(id).firstOrNull()

            if (product != null) {
                syncManager.saveOperation(
                    collectionName = "products",
                    documentId = product.firebaseId ?: id.toString(),
                    operation = "UPDATE",
                    data = product.toModel()
                )
            }
        }
    }



    override suspend fun insertProduct(product: ProductModel) {

        // Guardamos primero el producto en Room.
        val generatedId =
            productDao.insertProduct(product.toEntity()).toInt()

        // Utilizamos el ID generado como identificador de Firebase.
        val firebaseId = generatedId.toString()

        // Conservamos el identificador remoto en Room.
        val savedEntity = product.toEntity().copy(
            id = generatedId,
            firebaseId = firebaseId
        )

        productDao.updateProduct(savedEntity)

        // Preparamos el producto para enviarlo a Firebase.
        val savedProduct = product.copy(id = generatedId)

        // Registramos la operación pendiente.
        syncManager.saveOperation(
            collectionName = "products",
            documentId = firebaseId,
            operation = "INSERT",
            data = savedProduct
        )
    }



    override suspend fun updateProduct(product: ProductModel) {

        // Recuperamos el registro actual para conservar su ID de Firebase.
        val localProduct =
            productDao.getProductById(product.id).firstOrNull()

        // Conservamos el identificador remoto al actualizar los datos.
        val updatedEntity = product.toEntity().copy(
            firebaseId = localProduct?.firebaseId
        )

        productDao.updateProduct(updatedEntity)

        // Registramos la actualización para sincronizarla después.
        syncManager.saveOperation(
            collectionName = "products",
            documentId = localProduct?.firebaseId ?: product.id.toString(),
            operation = "UPDATE",
            data = product
        )
    }


    override suspend fun deleteProduct(product: ProductModel) {
        val localProduct =
            productDao.getProductById(product.id).firstOrNull()

        syncManager.saveOperation(
            collectionName = "products",
            documentId = localProduct?.firebaseId ?: product.id.toString(),
            operation = "DELETE"
        )

        productDao.deleteProduct(product.toEntity())
    }
}