package com.example.flores.data.sync

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager

object SyncScheduler {

    // Programa la sincronización cuando exista conexión a internet.
    fun scheduleSync(context: Context) {

        // Establece que se necesita conexión a internet.
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        // Crea la tarea que ejecutará SyncWorker.
        val syncRequest =
            OneTimeWorkRequestBuilder<SyncWorker>()
                .setConstraints(constraints)
                .build()

        // Evita programar varias sincronizaciones iguales.
        WorkManager.getInstance(context)
            .enqueueUniqueWork(
                "sincronizacion_flores",
                ExistingWorkPolicy.APPEND_OR_REPLACE,
                syncRequest
            )
    }
}
