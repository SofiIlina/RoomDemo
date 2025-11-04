package com.example.roomdemo

import android.app.Application
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

// ViewModel класс для управления UI-данными и взаимодействия с репозиторием
class MainViewModel(application: Application) : ViewModel() {

    // LiveData для наблюдения за всеми продуктами (только чтение)
    val allProducts: LiveData<List<Product>>

    // Приватная ссылка на репозиторий для доступа к данным
    private val repository: ProductRepository

    // MutableLiveData для результатов поиска (можно изменять)
    val searchResults: MutableLiveData<List<Product>>

    // Блок инициализации - выполняется при создании ViewModel
    init {
        // Получаем экземпляр базы данных Room
        val productDb = ProductRoomDatabase.getInstance(application)
        // Получаем DAO (Data Access Object) для работы с таблицей продуктов
        val productDao = productDb.productDao()
        // Создаем репозиторий, передавая ему DAO
        repository = ProductRepository(productDao)
        // Инициализируем LiveData из репозитория
        allProducts = repository.allProducts
        searchResults = repository.searchResults
    }

    // Функция для добавления продукта - делегирует вызов репозиторию
    fun insertProduct(product: Product) {
        repository.insertProduct(product)
    }

    // Функция для поиска продукта по имени - делегирует вызов репозиторию
    fun findProduct(name: String) {
        repository.findProduct(name)
    }

    // Функция для удаления продукта по имени - делегирует вызов репозиторию
    fun deleteProduct(name: String) {
        repository.deleteProduct(name)
    }
}