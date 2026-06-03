package com.example.data

import android.util.Log
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlin.random.Random

class TournamentRepository(private val dao: TournamentDao) {

    val allTeams: Flow<List<Team>> = dao.getAllTeamsFlow()
    val allMatches: Flow<List<Match>> = dao.getAllMatchesFlow()
    val allUsers: Flow<List<User>> = dao.getAllUsersFlow()
    val allPredictions: Flow<List<Prediction>> = dao.getAllPredictionsFlow()

    fun getPredictionsByUser(userId: Int): Flow<List<Prediction>> = dao.getPredictionsByUserFlow(userId)

    suspend fun savePrediction(prediction: Prediction) {
        dao.insertPrediction(prediction)
    }

    suspend fun updateMatch(match: Match) {
        dao.updateMatch(match)
        
        // When actual match is updated, recalculate prediction points for all users for this match
        val allPreds = dao.getAllPredictionsFlow().first()
        val matchPreds = allPreds.filter { it.matchId == match.id }
        for (pred in matchPreds) {
            val pts = Prediction.calculatePoints(
                pred.predictedHomeScore, pred.predictedAwayScore,
                match.homeScore, match.awayScore
            )
            if (pred.earnedPoints != pts) {
                dao.updatePrediction(pred.copy(earnedPoints = pts))
            }
        }
    }

    suspend fun seedDatabaseIfNeeded() {
        val teamsCount = dao.getAllTeams().size
        if (teamsCount == 0) {
            Log.d("TournamentRepository", "Seeding database...")
            seedTeams()
            seedUsers()
            seedMatches()
            seedDefaultPredictions()
        }
    }

    private suspend fun seedTeams() {
        val teams = listOf(
            // Group A
            Team("USA", "Estados Unidos", "A", "🇺🇸"),
            Team("COL", "Colombia", "A", "🇨🇴"),
            Team("KOR", "Corea del Sur", "A", "🇰🇷"),
            Team("CMR", "Camerún", "A", "🇨🇲"),
            
            // Group B
            Team("MEX", "México", "B", "🇲🇽"),
            Team("ITA", "Italia", "B", "🇮🇹"),
            Team("MAR", "Marruecos", "B", "🇲🇦"),
            Team("NZL", "Nueva Zelanda", "B", "🇳🇿"),
            
            // Group C
            Team("CAN", "Canadá", "C", "🇨🇦"),
            Team("BEL", "Bélgica", "C", "🇧🇪"),
            Team("EGY", "Egipto", "C", "🇪🇬"),
            Team("CRC", "Costa Rica", "C", "🇨🇷"),
            
            // Group D
            Team("ARG", "Argentina", "D", "🇦🇷"),
            Team("DEN", "Dinamarca", "D", "🇩🇰"),
            Team("NGA", "Nigeria", "D", "🇳🇬"),
            Team("PAN", "Panamá", "D", "🇵🇦"),
            
            // Group E
            Team("BRA", "Brasil", "E", "🇧🇷"),
            Team("SUI", "Suiza", "E", "🇨🇭"),
            Team("JPN", "Japón", "E", "🇯🇵"),
            Team("CIV", "Costa de Marfil", "E", "🇨🇮"),
            
            // Group F
            Team("FRA", "Francia", "F", "🇫🇷"),
            Team("SWE", "Suecia", "F", "🇸🇪"),
            Team("IRN", "Irán", "F", "🇮🇷"),
            Team("JAM", "Jamaica", "F", "🇯🇲"),
            
            // Group G
            Team("ENG", "Inglaterra", "G", "🏴󠁧󠁢󠁥󠁮󠁧󠁿"),
            Team("NED", "Países Bajos", "G", "🇳🇱"),
            Team("CHI", "Chile", "G", "🇨🇱"),
            Team("GHA", "Ghana", "G", "🇬🇭"),
            
            // Group H
            Team("ESP", "España", "H", "🇪🇸"),
            Team("CRO", "Croacia", "H", "🇭🇷"),
            Team("ALG", "Argelia", "H", "🇩🇿"),
            Team("AUS", "Australia", "H", "🇦🇺"),
            
            // Group I
            Team("POR", "Portugal", "I", "🇵🇹"),
            Team("AUT", "Austria", "I", "🇦🇹"),
            Team("TUN", "Túnez", "I", "🇹🇳"),
            Team("WAL", "Gales", "I", "🏴󠁧󠁢󠁷󠁬󠁳󠁿"),
            
            // Group J
            Team("GER", "Alemania", "J", "🇩🇪"),
            Team("TUR", "Turquía", "J", "🇹🇷"),
            Team("SEN", "Senegal", "J", "🇸🇳"),
            Team("KSA", "Arabia Saudita", "J", "🇸🇦"),
            
            // Group K
            Team("URU", "Uruguay", "K", "🇺🇾"),
            Team("POL", "Polonia", "K", "🇵🇱"),
            Team("UKR", "Ucrania", "K", "🇺🇦"),
            Team("PER", "Perú", "K", "🇵🇪"),
            
            // Group L
            Team("ECU", "Ecuador", "L", "🇪🇨"),
            Team("VEN", "Venezuela", "L", "🇻🇪"),
            Team("PAR", "Paraguay", "L", "🇵🇾"),
            Team("BOL", "Bolivia", "L", "🇧🇴")
        )
        dao.insertTeams(teams)
    }

    private suspend fun seedUsers() {
        val users = listOf(
            User(id = 1, name = "Kevin (Tú)", isMe = true),
            User(id = 2, name = "Laura", isMe = false),
            User(id = 3, name = "Don Carlos", isMe = false),
            User(id = 4, name = "Majo", isMe = false)
        )
        dao.insertUsers(users)
    }

    private suspend fun seedMatches() {
        val teams = dao.getAllTeams()
        val matches = mutableListOf<Match>()
        var matchId = 1

        val groups = listOf("A", "B", "C", "D", "E", "F", "G", "H", "I", "J", "K", "L")
        for (g in groups) {
            val gTeams = teams.filter { it.groupName == g }
            if (gTeams.size == 4) {
                // Generate round-robin match pairings (6 matches per group)
                // Match 1: T1 vs T2
                matches.add(Match(matchId++, gTeams[0].id, gTeams[1].id, phase = "GROUP", groupName = g, matchNum = matchId))
                // Match 2: T3 vs T4
                matches.add(Match(matchId++, gTeams[2].id, gTeams[3].id, phase = "GROUP", groupName = g, matchNum = matchId))
                // Match 3: T1 vs T3
                matches.add(Match(matchId++, gTeams[0].id, gTeams[2].id, phase = "GROUP", groupName = g, matchNum = matchId))
                // Match 4: T2 vs T4
                matches.add(Match(matchId++, gTeams[1].id, gTeams[3].id, phase = "GROUP", groupName = g, matchNum = matchId))
                // Match 5: T1 vs T4
                matches.add(Match(matchId++, gTeams[0].id, gTeams[3].id, phase = "GROUP", groupName = g, matchNum = matchId))
                // Match 6: T2 vs T3
                matches.add(Match(matchId++, gTeams[1].id, gTeams[2].id, phase = "GROUP", groupName = g, matchNum = matchId))
            }
        }

        // Add 16 empty Matches for Round of 32 (Dieciseisavos: id 73 to 88)
        for (i in 1..16) {
            matches.add(Match(matchId++, "TBD_${i}_L", "TBD_${i}_R", phase = "R32", matchNum = matchId))
        }

        // Add 8 empty Matches for Round of 16 (Octavos: id 89 to 96)
        for (i in 1..8) {
            matches.add(Match(matchId++, "TBD_R16_${i}_L", "TBD_R16_${i}_R", phase = "R16", matchNum = matchId))
        }

        // Add 4 empty Matches for Quarterfinals (Cuartos: id 97 to 100)
        for (i in 1..4) {
            matches.add(Match(matchId++, "TBD_QF_${i}_L", "TBD_QF_${i}_R", phase = "QF", matchNum = matchId))
        }

        // Add 2 empty Matches for Semifinals (Semifinal: id 101 to 102)
        for (i in 1..2) {
            matches.add(Match(matchId++, "TBD_SF_${i}_L", "TBD_SF_${i}_R", phase = "SF", matchNum = matchId))
        }

        // Add 1 Final Match (Final: id 103)
        matches.add(Match(matchId++, "TBD_FIN_L", "TBD_FIN_R", phase = "FINAL", matchNum = matchId))

        dao.insertMatches(matches)
    }

    private suspend fun seedDefaultPredictions() {
        val matches = dao.getAllMatches()
        val predictions = mutableListOf<Prediction>()
        val rand = Random(101)

        val groupMatches = matches.filter { it.phase == "GROUP" }
        // Pre-create initial predictions for Kevin, Laura, Don Carlos, Majo on all group stage matches
        for (u in 1..4) {
            for (m in groupMatches) {
                // Kevin does not have initial exact scores, let's prefill with realistic null or empty scores,
                // actually let's prefill all users with realistic predictions to start playing immediately.
                // It helps Kevin see data on first load, but let's give different style of guesses!
                val predictedHomeScore = rand.nextInt(3)
                val predictedAwayScore = rand.nextInt(3)
                predictions.add(
                    Prediction(
                        userId = u,
                        matchId = m.id,
                        predictedHomeScore = predictedHomeScore,
                        predictedAwayScore = predictedAwayScore
                    )
                )
            }
        }
        
        // Also pre-create predictions for knockout matches!
        val kMatches = matches.filter { it.phase != "GROUP" }
        for (u in 1..4) {
            for (m in kMatches) {
                predictions.add(
                    Prediction(
                        userId = u,
                        matchId = m.id,
                        predictedHomeScore = rand.nextInt(2) + 1,
                        predictedAwayScore = rand.nextInt(2)
                    )
                )
            }
        }

        for (p in predictions) {
            dao.insertPrediction(p)
        }
    }

    suspend fun resetAll() {
        dao.clearPredictions()
        dao.clearMatches()
        dao.clearTeams()
        seedDatabaseIfNeeded()
    }

    suspend fun saveUser(user: User) {
        dao.insertUsers(listOf(user))
    }

    suspend fun updateUsers(users: List<User>) {
        dao.insertUsers(users)
    }

    suspend fun insertPredictions(preds: List<Prediction>) {
        for (p in preds) {
            dao.insertPrediction(p)
        }
    }
}

/**
 * Convenience data class describing standings statistics for a Team.
 */
data class TeamStats(
    val teamId: String,
    val name: String,
    val flagEmoji: String,
    val group: String,
    val played: Int,
    val wins: Int,
    val draws: Int,
    val losses: Int,
    val goalsFor: Int,
    val goalsAgainst: Int,
    val goalDifference: Int,
    val points: Int
) : Comparable<TeamStats> {
    override fun compareTo(other: TeamStats): Int {
        // Sort criteria: points DESC -> gd DESC -> gf DESC
        if (this.points != other.points) return other.points.compareTo(this.points)
        if (this.goalDifference != other.goalDifference) return other.goalDifference.compareTo(this.goalDifference)
        if (this.goalsFor != other.goalsFor) return other.goalsFor.compareTo(this.goalsFor)
        return this.name.compareTo(other.name)
    }
}
