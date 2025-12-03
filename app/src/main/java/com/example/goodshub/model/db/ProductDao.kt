package com.example.goodshub.model.db

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.goodshub.model.data.Product
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllProducts(products: List<Product>)

    @Query("DELETE FROM GoodsHubTable")
    suspend fun deleteAllProducts()

    @Query("SELECT * FROM GoodsHubTable WHERE name LIKE '%' || :searchedText || '%'\n" +
            "       OR code LIKE '%' || :searchedText || '%'\n" +
            "    ORDER BY name ASC")
    fun getAllProducts(searchedText: String ? = ""): PagingSource<Int , Product>

}