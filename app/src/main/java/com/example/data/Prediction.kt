package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "predictions")
data class Prediction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val matchId: Int,
    val predictedHomeScore: Int,
    val predictedAwayScore: Int,
    val earnedPoints: Int = 0
) {
    companion object {
        /**
         * Calculates earned points according to the rules:
         * - 3 points: Exact score match (e.g. prediction 2-1, actual 2-1)
         * - 1 point: Winner or draw outcome match (e.g. prediction 2-1, actual 1-0; or prediction 1-1, actual 2-2)
         * - 0 points: Incorrect prediction outcome
         */
        fun calculatePoints(
            predHome: Int, predAway: Int,
            realHome: Int?, realAway: Int?
        ): Int {
            if (realHome == null || realAway == null) return 0
            
            if (predHome == realHome && predAway == realAway) {
                return 3
            }
            
            val predDiff = predHome - predAway
            val realDiff = realHome - realAway
            
            val outcomeMatch = (predDiff > 0 && realDiff > 0) || // Home win
                               (predDiff < 0 && realDiff < 0) || // Away win
                               (predDiff == 0 && realDiff == 0)  // Draw
                               
            return if (outcomeMatch) 1 else 0
        }
    }
}
