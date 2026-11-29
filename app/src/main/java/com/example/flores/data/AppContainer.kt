package com.example.flores.data

import android.content.Context
import com.example.flores.data.local.AppDatabase
import com.example.flores.data.local.ItemRepositoryLocal
import com.example.flores.data.local.ProductRepositoryLocal
import com.example.flores.data.local.CustomerRepositoryLocal
import com.example.flores.data.network.ApiService
import com.example.flores.data.network.ItemRepositoryNetwork
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import com.google.firebase.FirebaseApp

object AppContainer {

    // 1. Repositorios de Firebase Firestore (Remote Cloud).
    // Repositorio de artículos con funcionamiento offline-first.
    val itemRepository: ItemRepository by lazy {
        ItemRepositoryOfflineFirst(
            FirebaseApp.getInstance().applicationContext
        )
    }

    // Repositorio de productos con funcionamiento offline-first.
    val productRepository: ProductRepository by lazy {
        ProductRepositoryOfflineFirst(
            FirebaseApp.getInstance().applicationContext
        )
    }

    // Repositorio para registrar usuarios e iniciar sesión con Firebase.
    val authRepository: AuthRepository by lazy {
        AuthRepositoryFirebase()
    }

    // 2. Instancia del repositorio de Retrofit Web API (Network).
    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl("https://jsonplaceholder.typicode.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val apiService: ApiService by lazy {
        retrofit.create(ApiService::class.java)
    }

    val networkRepository: ItemRepository by lazy {
        ItemRepositoryNetwork(apiService)
    }

    fun getLocalRepository(context: Context): ItemRepository {
        val database = AppDatabase.getDatabase(context)

        return ItemRepositoryLocal(
            context = context,
            itemDao = database.itemDao()
        )
    }

    fun getLocalProductRepository(context: Context): ProductRepository {
        val database = AppDatabase.getDatabase(context)

        return ProductRepositoryLocal(
            context = context,
            productDao = database.productDao()
        )
    }

    // 4. Repositorio local para administrar los clientes.
    fun getLocalCustomerRepository(context: Context): CustomerRepository {
        val database = AppDatabase.getDatabase(context)
        return CustomerRepositoryLocal(database.customerDao())
    }
}