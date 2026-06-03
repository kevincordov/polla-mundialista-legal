package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TournamentDao {
    @Query("SELECT * FROM teams")
    fun getAllTeamsFlow(): Flow<List<Team>>

    @Query("SELECT * FROM teams")
    suspend fun getAllTeams(): List<Team>

    @Query("SELECT * FROM matches ORDER BY matchNum ASC")
    fun getAllMatchesFlow(): Flow<List<Match>>

    @Query("SELECT * FROM matches ORDER BY matchNum ASC")
    suspend fun getAllMatches(): List<Match>

    @Query("SELECT * FROM users")
    fun getAllUsersFlow(): Flow<List<User>>

    @Query("SELECT * FROM users")
    suspend fun getAllUsers(): List<User>

    @Query("SELECT * FROM predictions WHERE userId = :userId")
    fun getPredictionsByUserFlow(userId: Int): Flow<List<Prediction>>

    @Query("SELECT * FROM predictions WHERE userId = :userId")
    suspend fun getPredictionsByUser(userId: Int): List<Prediction>

    @Query("SELECT * FROM predictions")
    fun getAllPredictionsFlow(): Flow<List<Prediction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTeams(teams: List<Team>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatches(matches: List<Match>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsers(users: List<User>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrediction(prediction: Prediction)

    @Update
    suspend fun updateMatch(match: Match)

    @Update
    suspend fun updatePrediction(prediction: Prediction)

    @Query("DELETE FROM predictions")
    suspend fun clearPredictions()

    @Query("DELETE FROM matches")
    suspend fun clearMatches()

    @Query("DELETE FROM teams")
    suspend fun clearTeams()
}
