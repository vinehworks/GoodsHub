package com.example.goodshub.di

import android.content.Context
import android.content.SharedPreferences
import androidx.room.Room
import com.example.goodshub.model.db.AppDatabase
import com.example.goodshub.model.db.ProductDao
import com.example.goodshub.model.repository.ProductRepository
import com.example.goodshub.model.repository.ProductRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import jakarta.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Singleton
    @Provides
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(context, AppDatabase::class.java, "appDatabase.db").build()
    }

    @Provides
    @Singleton
    fun provideSharedPref(@ApplicationContext context: Context): SharedPreferences{
        return context.getSharedPreferences("setting" , Context.MODE_PRIVATE)

    }

    @Singleton
    @Provides
    fun provideProductDao(appDatabase: AppDatabase): ProductDao = appDatabase.productDao()

    @Provides
    @Singleton
    fun provideProductRepository(productDao: ProductDao , sharedPreferences: SharedPreferences): ProductRepository = ProductRepositoryImpl(productDao , sharedPreferences)


}