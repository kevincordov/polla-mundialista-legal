package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "teams")
data class Team(
    @PrimaryKey val id: String, // e.g. "USA", "MEX"
    val name: String,          // e.g. "Estados Unidos"
    val groupName: String,     // "A" through "L"
    val flagEmoji: String      // e.g. "🇺🇸"
)
