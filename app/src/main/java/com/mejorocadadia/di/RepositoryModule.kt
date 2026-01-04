package com.mejorocadadia.di

import com.mejorocadadia.data.repository.ConfirmationRepositoryImpl
import com.mejorocadadia.data.repository.DailyRecordRepositoryImpl
import com.mejorocadadia.data.repository.GoalRepositoryImpl
import com.mejorocadadia.domain.repository.ConfirmationRepository
import com.mejorocadadia.domain.repository.DailyRecordRepository
import com.mejorocadadia.domain.repository.GoalRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Módulo Hilt para vincular interfaces de repositorios con sus implementaciones.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindGoalRepository(
        goalRepositoryImpl: GoalRepositoryImpl
    ): GoalRepository

    @Binds
    @Singleton
    abstract fun bindDailyRecordRepository(
        dailyRecordRepositoryImpl: DailyRecordRepositoryImpl
    ): DailyRecordRepository

    @Binds
    @Singleton
    abstract fun bindConfirmationRepository(
        confirmationRepositoryImpl: ConfirmationRepositoryImpl
    ): ConfirmationRepository
}

