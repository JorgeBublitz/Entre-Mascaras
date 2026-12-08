package com.jogodeducao.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [SavedPlayerEntity::class, MatchHistoryEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun savedPlayerDao(): SavedPlayerDao
    abstract fun matchHistoryDao(): MatchHistoryDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS match_history (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        playedAtMillis INTEGER NOT NULL,
                        winnerFaction TEXT NOT NULL,
                        winReason TEXT NOT NULL,
                        rounds INTEGER NOT NULL,
                        playerCount INTEGER NOT NULL,
                        winnerNamesCsv TEXT NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val DEFAULT_LIBRARY_NAMES: List<String> = listOf(
            "Jogador 1",
            "Jogador 2",
            "Jogador 3",
            "Jogador 4",
            "Jogador 5",
            "Jogador 6"
        )

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "jogo_deducao_db"
                ).addMigrations(MIGRATION_1_2).build().also { INSTANCE = it }
            }
        }
    }
}
