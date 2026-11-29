package com.example.flores.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.flores.data.ProductModel

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    // Identificador original del documento en Firebase.
    val firebaseId: String? = null,

    val name: String,
    val description: String,
    val category: String,
    val price: Double,
    val stock: Int,
    val minStock: Int
)

// Convierte un registro de Room al modelo utilizado por la aplicación.
fun ProductEntity.toModel(): ProductModel {
    return ProductModel(
        id = id,
        name = name,
        description = description,
        category = category,
        price = price,
        stock = stock,
        minStock = minStock
    )
}

// Convierte un producto al registro que se guarda en Room.
fun ProductModel.toEntity(): ProductEntity {
    return ProductEntity(
        id = id,
        name = name,
        description = description,
        category = category,
        price = price,
        stock = stock,
        minStock = minStock
    )
}
