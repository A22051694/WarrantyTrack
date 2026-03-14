package com.DigitalConvenienceTool.warrantytrack.data

import kotlinx.coroutines.flow.Flow

class ProductRepository(private val dao: ProductDao) {
    fun getAll(): Flow<List<Product>> = dao.getAll()

    suspend fun getById(id: Long): Product? = dao.getById(id)

    suspend fun insert(product: Product): Long = dao.insert(product)

    suspend fun update(product: Product) = dao.update(product)

    suspend fun delete(product: Product) = dao.delete(product)
}
