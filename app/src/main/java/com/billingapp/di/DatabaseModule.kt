package com.billingapp.di

import android.content.Context
import androidx.room.Room
import com.billingapp.data.local.AppDatabase
import com.billingapp.data.local.dao.GameProfileDao
import com.billingapp.data.local.dao.TelemetryEventDao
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
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "billing_app_database"
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideGameProfileDao(database: AppDatabase): GameProfileDao {
        return database.gameProfileDao()
    }

    @Provides
    fun provideTelemetryEventDao(database: AppDatabase): TelemetryEventDao {
        return database.telemetryEventDao()
    }
}
