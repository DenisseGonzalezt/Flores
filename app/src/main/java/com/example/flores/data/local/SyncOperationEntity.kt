package com.example.flores.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

// Guarda los cambios que todavía deben enviarse a Firebase.
@Entity(
    tableName = "sync_operations",
    indices = [
        Index(value = ["collectionName", "documentId"])
    ]
)
data class SyncOperationEntity(

    // Identificador único de cada operación pendiente.
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    // Colección de Firebase: products, items, etc.
    val collectionName: String,

    // Identificador del documento que se modificó.
    val documentId: String,

    // Acción pendiente: INSERT, UPDATE o DELETE.
    val operation: String,

    // Datos del registro guardados como texto JSON.
    val payload: String,

    // Fecha en que se guardó el cambio.
    val createdAt: Long = System.currentTimeMillis()
)
