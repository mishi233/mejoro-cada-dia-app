package com.mejorocadadia.di

import android.content.Context
import com.mejorocadadia.data.dao.ConfirmationLogDao
import com.mejorocadadia.data.dao.DailyRecordDao
import com.mejorocadadia.data.dao.GoalDao
import com.mejorocadadia.data.db.AppDatabase
import com.mejorocadadia.data.db.DatabaseProvider
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Módulo Hilt para proveer la base de datos Room y sus DAOs.
 * 
 * IMPORTANTE: Usa DatabaseProvider para garantizar una única instancia
 * de la BD compartida entre la app (Hilt) y el widget.
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        // Usar DatabaseProvider para garantizar singleton compartido con widget
        return DatabaseProvider.getDatabase(context)
    }

    @Provides
    @Singleton
    fun provideGoalDao(database: AppDatabase): GoalDao {
        return database.goalDao()
    }

    @Provides
    @Singleton
    fun provideDailyRecordDao(database: AppDatabase): DailyRecordDao {
        return database.dailyRecordDao()
    }

    @Provides
    @Singleton
    fun provideConfirmationLogDao(database: AppDatabase): ConfirmationLogDao {
        return database.confirmationLogDao()
    }
}

/**
 * Ejemplo de migración para futuras versiones:
 * 
 * val MIGRATION_1_2 = object : Migration(1, 2) {
 *     override fun migrate(database: SupportSQLiteDatabase) {
 *         database.execSQL("ALTER TABLE goals ADD COLUMN newColumn TEXT")
 *     }
 * }
 */

