package com.example.optigame.di

import android.content.Context
import androidx.room.Room
import com.example.optigame.data.local.GameDao
import com.example.optigame.data.local.OptiGameDatabase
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
    fun provideOptiGameDatabase(@ApplicationContext context: Context): OptiGameDatabase {
        return Room.databaseBuilder(
            context.applicationContext,
            OptiGameDatabase::class.java,
            "optigame_database"
        ).build()
    }
    
    @Provides
    fun provideGameDao(database: OptiGameDatabase): GameDao {
        return database.gameDao()
    }
}