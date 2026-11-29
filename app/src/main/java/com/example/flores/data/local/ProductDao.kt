package com.example.flores.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {

    // Guarda varios productos descargados de Firebase en Room.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducts(products: List<ProductEntity>)

    // Busca un producto usando su identificador de Firebase.
    @Query("SELECT * FROM products WHERE firebaseId = :firebaseId LIMIT 1")
    suspend fun getProductByFirebaseId(firebaseId: String): ProductEntity?

    // Actualiza los productos descargados sin cambiar su ID local.
    @Query("""
    UPDATE products
    SET name = :name,
        description = :description,
        category = :category,
        price = :price,
        stock = :stock,
        minStock = :minStock
    WHERE firebaseId = :firebaseId
""")
    suspend fun updateProductFromFirebase(
        firebaseId: String,
        name: String,
        description: String,
        category: String,
        price: Double,
        stock: Int,
        minStock: Int
    )



    @Query("SELECT * FROM products ORDER BY name ASC")
    fun getAllProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE id = :id")
    fun getProductById(id: Int): Flow<ProductEntity?>

    @Query("SELECT * FROM products WHERE stock <= minStock ORDER BY stock ASC")
    fun getLowStockProducts(): Flow<List<ProductEntity>>

    @Query("UPDATE products SET stock = :newStock WHERE id = :id")
    suspend fun updateStock(id: Int, newStock: Int)

    @Query("UPDATE products SET stock = stock + :quantity WHERE id = :id")
    suspend fun addStockBatch(id: Int, quantity: Int)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ProductEntity): Long

    @Update
    suspend fun updateProduct(product: ProductEntity)

    @Delete
    suspend fun deleteProduct(product: ProductEntity)
}