package com.example.flores.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ItemDao {

    @Query("SELECT * FROM items ORDER BY id DESC")
    fun getAllItems(): Flow<List<ItemEntity>>

    @Query("SELECT * FROM items WHERE id = :id")
    fun getItemById(id: Int): Flow<ItemEntity?>

    // Busca un artículo por su identificador de Firebase.
    @Query("SELECT * FROM items WHERE firebaseId = :firebaseId LIMIT 1")
    suspend fun getItemByFirebaseId(firebaseId: String): ItemEntity?

    // Actualiza un artículo descargado sin cambiar su ID local.
    @Query("""
        UPDATE items
        SET title = :title,
            description = :description,
            isUrgent = :isUrgent,
            category = :category,
            time = :time
        WHERE firebaseId = :firebaseId
    """)
    suspend fun updateItemFromFirebase(
        firebaseId: String,
        title: String,
        description: String,
        isUrgent: Boolean,
        category: String,
        time: String
    )

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: ItemEntity): Long

    @Update
    suspend fun updateItem(item: ItemEntity)

    @Delete
    suspend fun deleteItem(item: ItemEntity)
}
