package com.example.goodshub.model.repository


import android.content.SharedPreferences
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.example.goodshub.model.data.Product
import com.example.goodshub.model.db.ProductDao
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import androidx.core.content.edit

class ProductRepositoryImpl @Inject constructor(
    val productDao: ProductDao,
    val sharedPreferences: SharedPreferences
) : ProductRepository {

    override suspend fun insertAllProducts(products: List<Product>) {
        productDao.deleteAllProducts()
        productDao.insertAllProducts(products)
    }

    override suspend fun clearProductsTable() {
        productDao.deleteAllProducts()
    }

    override fun getAllProducts(searchedText: String?): Flow<PagingData<Product>> {
        return Pager (
            config = PagingConfig(
                pageSize = 40,                 // کوچیک‌تر = روان‌تر
                enablePlaceholders = false
            ), pagingSourceFactory = { productDao.getAllProducts(searchedText) }).flow
    }

    override fun getColumnsCount(): Int {
        val columnsCount = sharedPreferences.getInt("columnsCount", 5)
        return columnsCount
    }

    override fun setColumnsCount(columnsCount: Int) {
        sharedPreferences.edit { putInt("columnsCount", columnsCount) }
    }
}