package com.jogodeducao.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [SavedPlayerEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun savedPlayerDao(): SavedPlayerDao

    companion object {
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
                ).build().also { INSTANCE = it }
            }
        }
    }
}
