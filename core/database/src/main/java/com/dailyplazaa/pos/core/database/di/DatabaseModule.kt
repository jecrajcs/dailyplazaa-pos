package com.dailyplazaa.pos.core.database.di

import android.content.Context
import androidx.room.Room
import com.dailyplazaa.pos.core.database.DailyPlazaPosDatabase
import com.dailyplazaa.pos.core.database.RoomPosRepositoryAdapter
import com.dailyplazaa.pos.core.domain.ports.PosRepositoryPort
import dagger.Binds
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
    fun provideDatabase(@ApplicationContext context: Context): DailyPlazaPosDatabase =
        Room.databaseBuilder(
            context,
            DailyPlazaPosDatabase::class.java,
            DailyPlazaPosDatabase.DB_NAME,
        )
            .addMigrations(
                DailyPlazaPosDatabase.MIGRATION_1_2,
                DailyPlazaPosDatabase.MIGRATION_2_3,
                DailyPlazaPosDatabase.MIGRATION_3_4,
                DailyPlazaPosDatabase.MIGRATION_4_5,
            )
            .build()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryBindingsModule {
    @Binds
    @Singleton
    abstract fun bindPosRepository(impl: RoomPosRepositoryAdapter): PosRepositoryPort
}
