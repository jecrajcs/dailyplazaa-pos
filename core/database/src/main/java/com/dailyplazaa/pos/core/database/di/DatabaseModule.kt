package com.dailyplazaa.pos.core.database.di

import android.content.Context
import android.util.Log
import androidx.room.Room
import androidx.room.RoomDatabase
import com.dailyplazaa.pos.core.database.BuildConfig
import com.dailyplazaa.pos.core.database.DailyPlazaPosDatabase
import com.dailyplazaa.pos.core.database.RoomPosRepositoryAdapter
import com.dailyplazaa.pos.core.domain.ports.PosRepositoryPort
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.util.concurrent.Executors
import javax.inject.Singleton

private const val SQL_LOG_TAG = "RoomSQL"
private const val ROOM_INTERNAL_TRACKER_PREFIX = "room_table_modification_"
private val WHITESPACE_REGEX = Regex("\\s+")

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
            )
            .apply {
                if (BuildConfig.DEBUG) {
                    fallbackToDestructiveMigration(dropAllTables = true)
                    setQueryCallback(
                        RoomDatabase.QueryCallback { sqlQuery, bindArgs ->
                            if (!sqlQuery.contains(ROOM_INTERNAL_TRACKER_PREFIX, ignoreCase = true)) {
                                val cleanSql = sqlQuery.trim().replace(WHITESPACE_REGEX, " ")
                                if (bindArgs.isEmpty()) {
                                    Log.d(SQL_LOG_TAG, "SQL: $cleanSql")
                                } else {
                                    Log.d(SQL_LOG_TAG, "SQL: $cleanSql | args=$bindArgs")
                                }
                            }
                        },
                        Executors.newSingleThreadExecutor { runnable ->
                            Thread(runnable, "RoomSQL-Logger").apply { isDaemon = true }
                        },
                    )
                }
            }
            .build()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryBindingsModule {
    @Binds
    @Singleton
    abstract fun bindPosRepository(impl: RoomPosRepositoryAdapter): PosRepositoryPort
}
