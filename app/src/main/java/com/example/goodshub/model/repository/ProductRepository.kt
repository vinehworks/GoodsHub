package com.example.goodshub.model.repository

import androidx.paging.Pager
import androidx.paging.PagingData
import com.example.goodshub.model.data.Product
import kotlinx.coroutines.flow.Flow

interface ProductRepository {
    suspend fun insertAllProducts(products: List<Product>)
    suspend fun clearProductsTable()
    fun getAllProducts(searchedText: String?): Flow<PagingData<Product>>

    fun getColumnsCount():Int

    fun setColumnsCount(columnsCount:Int)
}