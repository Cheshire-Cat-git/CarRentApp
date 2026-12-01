package com.example.carrentapp.di

import android.content.Context
import androidx.room.Room
import com.example.carrentapp.data.local.AppDatabase
import com.example.carrentapp.data.local.TripDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "car_share.db").build()

    @Provides
    fun provideTripDao(db: AppDatabase): TripDao = db.tripDao()
}
