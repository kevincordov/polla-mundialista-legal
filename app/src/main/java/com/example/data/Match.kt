package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "matches")
data class Match(
    @PrimaryKey val id: Int, // 1 to 104 representing tournament schedule
    val homeTeamId: String,
    val awayTeamId: String,
    val homeScore: Int? = null, // Simulated/Actual score (null if not finished)
    val awayScore: Int? = null,
    val isFinished: Boolean = false,
    val phase: String, // "GROUP", "R32", "R16", "QF", "SF", "FINAL"
    val groupName: String = "", // "A" through "L", or empty for knockouts
    val matchNum: Int
)
