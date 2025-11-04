package com.example.roomdemo

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

class ProductRepository(private val productDao: ProductDao) {

    // LiveData для наблюдения за всеми продуктами в реальном времени
    val allProducts: LiveData<List<Product>> = productDao.getAllProducts()

    // MutableLiveData для хранения результатов поиска (можно изменять)
    val searchResults = MutableLiveData<List<Product>>()

    // Создаем CoroutineScope для управления корутинами с главным диспетчером
    private val coroutineScope = CoroutineScope(Dispatchers.Main)

    // Функция для добавления нового продукта в базу данных
    fun insertProduct(newproduct: Product) {
        // Запускаем корутину в IO потоке для операций с базой данных
        coroutineScope.launch(Dispatchers.IO) {
            productDao.insertProduct(newproduct) // Вызываем DAO для вставки
        }
    }

    // Функция для удаления продукта по имени
    fun deleteProduct(name: String) {
        // Запускаем корутину в IO потоке для операции удаления
        coroutineScope.launch(Dispatchers.IO) {
            productDao.deleteProduct(name) // Вызываем DAO для удаления
        }
    }

    // Функция для поиска продукта по имени
    fun findProduct(name: String) {
        // Запускаем корутину в главном потоке для обновления UI
        coroutineScope.launch(Dispatchers.Main) {
            // Ожидаем результат асинхронного поиска и обновляем LiveData
            searchResults.value = asyncFind(name).await()
        }
    }

    // Приватная функция для асинхронного поиска продукта
    private fun asyncFind(name: String): Deferred<List<Product>?> =
        // Создаем асинхронную задачу (Deferred) в IO потоке
        coroutineScope.async(Dispatchers.IO) {
            return@async productDao.findProduct(name) // Вызываем DAO для поиска
        }
}