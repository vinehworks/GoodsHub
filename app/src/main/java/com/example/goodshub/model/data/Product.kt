package com.example.goodshub.model.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity("GoodsHubTable")
data class Product(
    @PrimaryKey(autoGenerate = false)
    val id: String ,
    val name: String ,
    val code: String? ,
    val purchasePrice: String? ,
    val sellingPrice: String? ,
    val count: String?
)
