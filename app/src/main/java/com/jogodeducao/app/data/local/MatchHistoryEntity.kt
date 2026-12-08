package com.jogodeducao.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "match_history")
data class MatchHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val playedAtMillis: Long,
    val winnerFaction: String,
    val winReason: String,
    val rounds: Int,
    val playerCount: Int,
    val winnerNamesCsv: String
)
