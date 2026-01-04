package com.mejorocadadia.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.mejorocadadia.data.dao.ConfirmationLogDao
import com.mejorocadadia.data.dao.DailyRecordDao
import com.mejorocadadia.data.dao.GoalDao
import com.mejorocadadia.data.db.entities.ConfirmationLogEntity
import com.mejorocadadia.data.db.entities.DailyRecordEntity
import com.mejorocadadia.data.db.entities.GoalEntity

/**
 * Base de datos principal de la aplicación.
 * 
 * Versión 1: Esquema inicial con goals, daily_records y confirmation_logs.
 * 
 * Para migraciones futuras:
 * - Incrementar version
 * - Añadir Migration en DatabaseModule
 * - Documentar cambios en README
 */
@Database(
    entities = [
        GoalEntity::class,
        DailyRecordEntity::class,
        ConfirmationLogEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    
    abstract fun goalDao(): GoalDao
    abstract fun dailyRecordDao(): DailyRecordDao
    abstract fun confirmationLogDao(): ConfirmationLogDao

    companion object {
        const val DATABASE_NAME = "mejoro_cada_dia.db"
    }
}

