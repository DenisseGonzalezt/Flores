package com.example.flores.data

import android.content.Context
import com.example.flores.data.local.AppDatabase
import com.example.flores.data.local.ProductRepositoryLocal
import com.example.flores.data.local.ProductEntity
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await

class ProductRepositoryOfflineFirst(
    context: Context
) : ProductRepository {

    private val database = AppDatabase.getDatabase(context)
    private val productDao = database.productDao()

    private val localRepository = ProductRepositoryLocal(
        context = context,
        productDao = productDao
    )

    private val firestore = FirebaseFirestore.getInstance()
    private val collection = firestore.collection("products")

    // Las pantallas siempre leen los productos desde Room.
    override fun getProducts(): Flow<List<ProductModel>> {
        return localRepository.getProducts()
    }

    override fun getProductById(id: Int): Flow<ProductModel?> {
        return localRepository.getProductById(id)
    }

    override fun getLowStockProducts(): Flow<List<ProductModel>> {
        return localRepository.getLowStockProducts()
    }

    // Actualiza el stock local y registra el cambio pendiente.
    override suspend fun updateStock(id: Int, newStock: Int) {
        localRepository.updateStock(id, newStock)
    }

    // Aumenta el stock local y registra el cambio pendiente.
    override suspend fun addStockBatch(id: Int, quantity: Int) {
        localRepository.addStockBatch(id, quantity)
    }

    // Guarda productos localmente.
    override suspend fun insertProduct(product: ProductModel) {
        localRepository.insertProduct(product)
    }

    // Actualiza productos localmente.
    override suspend fun updateProduct(product: ProductModel) {
        localRepository.updateProduct(product)
    }

    // Elimina productos localmente.
    override suspend fun deleteProduct(product: ProductModel) {
        localRepository.deleteProduct(product)
    }

    // Descarga productos de Firebase y los guarda en Room.
    suspend fun downloadProductsFromFirebase() {

        val snapshot = collection.get().await()

        val pendingIds = database.syncOperationDao()
            .getPendingDocumentIds("products")
            .toSet()

        for (document in snapshot.documents) {

            // No sobrescribimos productos con cambios pendientes.
            if (document.id in pendingIds) continue

            val firebaseProduct = ProductModel(
                id = 0,
                name = document.getString("name") ?: "",
                description = document.getString("description") ?: "",
                category = document.getString("category") ?: "Ramos",
                price = document.getDouble("price") ?: 0.0,
                stock = (document.getLong("stock") ?: 0).toInt(),
                minStock = (document.getLong("minStock") ?: 5).toInt()
            )

            val existingProduct =
                productDao.getProductByFirebaseId(document.id)

            if (existingProduct != null) {

                // Conservamos el ID local y actualizamos sus datos.
                productDao.updateProductFromFirebase(
                    firebaseId = document.id,
                    name = firebaseProduct.name,
                    description = firebaseProduct.description,
                    category = firebaseProduct.category,
                    price = firebaseProduct.price,
                    stock = firebaseProduct.stock,
                    minStock = firebaseProduct.minStock
                )

            } else {

                // Guardamos el producto remoto con su ID de Firebase.
                productDao.insertProduct(
                    ProductEntity(
                        firebaseId = document.id,
                        name = firebaseProduct.name,
                        description = firebaseProduct.description,
                        category = firebaseProduct.category,
                        price = firebaseProduct.price,
                        stock = firebaseProduct.stock,
                        minStock = firebaseProduct.minStock
                    )
                )
            }
        }
    }
}
