package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val isMe: Boolean = false,
    val email: String = "",
    val avatar: String = "⚽",
    val provider: String = "Email"
)

