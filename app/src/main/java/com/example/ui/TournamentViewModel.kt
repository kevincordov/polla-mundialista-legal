package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.util.Log
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

data class UserLeaderboardEntry(
    val userId: Int,
    val userName: String,
    val isMe: Boolean,
    val totalPoints: Int,
    val exactHits: Int,
    val outcomeHits: Int
)

data class SocialPost(
    val id: String,
    val userId: Int,
    val userName: String,
    val userAvatar: String,
    val content: String,
    val timeAgo: String,
    val actionLabel: String? = null,
    val likesCount: Int = 0,
    val matchDetails: String? = null
)

class TournamentViewModel(private val repository: TournamentRepository) : ViewModel() {

    // Is the user currently logged in
    val isLoggedIn = MutableStateFlow(true)

    // ID of the user we are comparing predictions with under Social network screen
    val selectedCompareUserId = MutableStateFlow<Int?>(null)

    // In-memory social feed of posts & comments
    private val _socialPosts = MutableStateFlow<List<SocialPost>>(emptyList())
    val socialPosts: StateFlow<List<SocialPost>> = _socialPosts.asStateFlow()

    init {
        viewModelScope.launch {
            repository.seedDatabaseIfNeeded()
            
            // Observe repository's users flow to keep track of current active user id
            launch {
                repository.allUsers.collect { users ->
                    val me = users.find { it.isMe }
                    if (me != null) {
                        currentUserId.value = me.id
                    }
                }
            }
            
            // Initial pre-filled social posts to bring life to first launch
            _socialPosts.value = listOf(
                SocialPost(
                    id = "init_3",
                    userId = 3,
                    userName = "Don Carlos",
                    userAvatar = "👨‍🦳",
                    content = "¿Listos para el Mundial de la FIFA 2026? Les advierto que voy con toda por el liderato este de la porra. ¡Estudien bien las estadísticas antes de llenar sus resultados!",
                    timeAgo = "Hace 10 min",
                    actionLabel = "Comentó en la Polla"
                ),
                SocialPost(
                    id = "init_2",
                    userId = 2,
                    userName = "Laura",
                    userAvatar = "👩‍🦰",
                    content = "Yo tengo la corazonada de que Colombia llega mínimo a semifinales. ¡Le puse un 2-1 exacto contra USA en el primer partido de fase de grupos! 🇨🇴🔥",
                    timeAgo = "Hace 15 min",
                    actionLabel = "Actualizó su porra",
                    matchDetails = "USA vs COL"
                ),
                SocialPost(
                    id = "init_4",
                    userId = 4,
                    userName = "Majo",
                    userAvatar = "👩",
                    content = "¡Ay, me ganaron los nervios y le puse empate entre Brasil y Suiza! Ojalá sea un partidazo y me gane los 3 puntos plenos.",
                    timeAgo = "Hace 30 min",
                    actionLabel = "Puso un post"
                )
            )
        }
    }

    // Live streams from DB
    val allTeams: StateFlow<List<Team>> = repository.allTeams
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allMatches: StateFlow<List<Match>> = repository.allMatches
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allUsers: StateFlow<List<User>> = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeUser: StateFlow<User?> = allUsers
        .map { users -> users.find { it.isMe } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allPredictions: StateFlow<List<Prediction>> = repository.allPredictions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Currently focused user for editing predictions (Local User Kevin - ID 1)
    val currentUserId = MutableStateFlow(1)

    // Filtered predictions for the currently selected user
    val currentUserPredictions: StateFlow<Map<Int, Prediction>> = combine(
        allPredictions,
        currentUserId
    ) { predictions, uid ->
        predictions.filter { it.userId == uid }.associateBy { it.matchId }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    // Group-stage standings computed dynamically
    val groupStandings: StateFlow<Map<String, List<TeamStats>>> = combine(
        allMatches,
        allTeams
    ) { matches, teams ->
        StandingsCalculator.calculate(matches, teams)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    // Live reactive Leaderboard
    val leaderboard: StateFlow<List<UserLeaderboardEntry>> = combine(
        allUsers,
        allPredictions,
        allMatches
    ) { users, predictions, matches ->
        users.map { user ->
            val userPreds = predictions.filter { it.userId == user.id }
            val totalPoints = userPreds.sumOf { it.earnedPoints }
            val exact = userPreds.count { it.earnedPoints == 3 }
            val outcome = userPreds.count { it.earnedPoints == 1 }
            
            UserLeaderboardEntry(
                userId = user.id,
                userName = user.name,
                isMe = user.isMe,
                totalPoints = totalPoints,
                exactHits = exact,
                outcomeHits = outcome
            )
        }.sortedByDescending { it.totalPoints }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /**
     * Updates an active user's prediction score for a specific match
     */
    fun updatePrediction(matchId: Int, homeScore: Int, awayScore: Int) {
        viewModelScope.launch {
            val uid = currentUserId.value
            val existing = currentUserPredictions.value[matchId]
            
            // Look up corresponding actual match score if finished
            val match = allMatches.value.find { it.id == matchId }
            val realHome = match?.homeScore
            val realAway = match?.awayScore
            val pts = Prediction.calculatePoints(homeScore, awayScore, realHome, realAway)
            
            val prediction = existing?.copy(
                predictedHomeScore = homeScore,
                predictedAwayScore = awayScore,
                earnedPoints = pts
            ) ?: Prediction(
                userId = uid,
                matchId = matchId,
                predictedHomeScore = homeScore,
                predictedAwayScore = awayScore,
                earnedPoints = pts
            )
            
            repository.savePrediction(prediction)
        }
    }

    /**
     * Sets or simulates actual match scores
     */
    fun updateMatchResult(matchId: Int, homeScore: Int, awayScore: Int) {
        viewModelScope.launch {
            val match = allMatches.value.find { it.id == matchId } ?: return@launch
            val updated = match.copy(
                homeScore = homeScore,
                awayScore = awayScore,
                isFinished = true
            )
            repository.updateMatch(updated)
            
            // Automatically drive brackets forward if group stage matches are getting updated
            if (match.phase == "GROUP") {
                advanceKnockoutSlots()
            } else {
                advanceSubsequentKnockouts()
            }

            // Generate fun real-time social banter from mock friends based on exact outcomes!
            generateBanterPost(matchId, homeScore, awayScore)
        }
    }

    /**
     * Automatically advance knockout slot pairings based on group standings
     */
    private suspend fun advanceKnockoutSlots() {
        val standings = groupStandings.value
        val qualified = StandingsCalculator.getQualifiedTeams(standings)
        
        // If 32 teams are qualified based on simulated data, lets map them to Round of 32
        val activeMatches = allMatches.value.toMutableList()
        var updatedAny = false
        
        // Match IDs 73 to 88 represent the Round of 32
        // Map top qualifiers to R32 slots
        val mappingRules = listOf(
            // Home, Away
            0 to 1,   // Winner A vs Runner B
            2 to 3,   // Winner C vs Runner D
            4 to 5,   // Winner E vs Runner F
            6 to 7,   // Winner G vs Runner H
            8 to 9,   // Winner I vs Runner J
            10 to 11, // Winner K vs Runner L
            12 to 13, // Runner A vs Winner B
            14 to 15, // Runner C vs Winner D
            16 to 17, // Runner E vs Winner F
            18 to 19, // Runner G vs Winner H
            20 to 21, // Runner I vs Winner J
            22 to 23, // Runner K vs Winner L
            24 to 25, // Third place 1 vs Third place 2
            26 to 27, // Third place 3 vs Third place 4
            28 to 29, // Third place 5 vs Third place 6
            30 to 31  // Third place 7 vs Third place 8
        )

        for (i in 0..15) {
            val matchIndex = activeMatches.indexOfFirst { it.id == 73 + i }
            if (matchIndex != -1) {
                val m = activeMatches[matchIndex]
                val rule = mappingRules.getOrNull(i)
                if (rule != null) {
                    val homeId = qualified.getOrNull(rule.first) ?: "TBD_R32_${i}_L"
                    val awayId = qualified.getOrNull(rule.second) ?: "TBD_R32_${i}_R"
                    
                    if (m.homeTeamId != homeId || m.awayTeamId != awayId) {
                        val updated = m.copy(homeTeamId = homeId, awayTeamId = awayId)
                        activeMatches[matchIndex] = updated
                        repository.updateMatch(updated)
                        updatedAny = true
                    }
                }
            }
        }
    }

    /**
     * Drives knockout progression dynamically (R32 -> R16 -> QF -> SF -> FINAL)
     */
    private suspend fun advanceSubsequentKnockouts() {
        val matches = allMatches.value
        
        fun getWinner(matchId: Int): String {
            val m = matches.find { it.id == matchId } ?: return "TBD_W_$matchId"
            if (!m.isFinished) return "TBD_W_$matchId"
            
            val hScore = m.homeScore ?: 0
            val aScore = m.awayScore ?: 0
            return when {
                hScore > aScore -> m.homeTeamId
                aScore > hScore -> m.awayTeamId
                else -> m.homeTeamId // Default tie-breaker
            }
        }

        // R16 (Matches 89 to 96) are populated by R32 matches
        val r16Pairings = listOf(
            (73 to 74), (75 to 76), (77 to 78), (79 to 80),
            (81 to 82), (83 to 84), (85 to 86), (87 to 88)
        )
        for (i in 0..7) {
            val m16 = matches.find { it.id == 89 + i } ?: continue
            val h = getWinner(r16Pairings[i].first)
            val a = getWinner(r16Pairings[i].second)
            if (m16.homeTeamId != h || m16.awayTeamId != a) {
                repository.updateMatch(m16.copy(homeTeamId = h, awayTeamId = a))
            }
        }

        // QF (Matches 97 to 100) from R16
        val qfPairings = listOf(
            (89 to 90), (91 to 92), (93 to 94), (95 to 96)
        )
        for (i in 0..3) {
            val mqf = matches.find { it.id == 97 + i } ?: continue
            val h = getWinner(qfPairings[i].first)
            val a = getWinner(qfPairings[i].second)
            if (mqf.homeTeamId != h || mqf.awayTeamId != a) {
                repository.updateMatch(mqf.copy(homeTeamId = h, awayTeamId = a))
            }
        }

        // SF (Matches 101 to 102) from QF
        val sfPairings = listOf(
            (97 to 98), (99 to 100)
        )
        for (i in 0..1) {
            val msf = matches.find { it.id == 101 + i } ?: continue
            val h = getWinner(sfPairings[i].first)
            val a = getWinner(sfPairings[i].second)
            if (msf.homeTeamId != h || msf.awayTeamId != a) {
                repository.updateMatch(msf.copy(homeTeamId = h, awayTeamId = a))
            }
        }

        // FINAL (Match 103) from SF
        val mFinal = matches.find { it.id == 103 }
        if (mFinal != null) {
            val h = getWinner(101)
            val a = getWinner(102)
            if (mFinal.homeTeamId != h || mFinal.awayTeamId != a) {
                repository.updateMatch(mFinal.copy(homeTeamId = h, awayTeamId = a))
            }
        }
    }

    /**
     * Overrides teams manually in a match for testing and simulation purposes
     */
    fun overrideMatchTeams(matchId: Int, homeTeamId: String, awayTeamId: String) {
        viewModelScope.launch {
            val match = allMatches.value.find { it.id == matchId } ?: return@launch
            repository.updateMatch(match.copy(homeTeamId = homeTeamId, awayTeamId = awayTeamId))
        }
    }

    /**
     * Simulates a single match with random scores (for playground simulation)
     */
    fun simulateMatch(matchId: Int) {
        val rand = Random.Default
        val homeScore = rand.nextInt(4)
        val awayScore = rand.nextInt(4)
        
        // Prevent draws in knockouts
        val finalAway = if (matchId >= 73 && homeScore == awayScore) {
            if (homeScore > 0) homeScore - 1 else 1
        } else {
            awayScore
        }
        
        updateMatchResult(matchId, homeScore, finalAway)
    }

    /**
     * Simulates all remaining group stage matches
     */
    fun simulateAllGroupStage() {
        viewModelScope.launch {
            val matches = allMatches.value.filter { it.phase == "GROUP" && !it.isFinished }
            for (m in matches) {
                simulateMatch(m.id)
            }
        }
    }

    /**
     * Simulates the entire World Cup matches (Group + Knockouts) instantly
     */
    fun simulateEntireWorldCup() {
        viewModelScope.launch {
            // 1. Simulate Groups
            val groupMatches = allMatches.value.filter { it.phase == "GROUP" }
            for (m in groupMatches) {
                if (!m.isFinished) {
                    val hs = Random.nextInt(4)
                    val aws = Random.nextInt(4)
                    repository.updateMatch(m.copy(homeScore = hs, awayScore = aws, isFinished = true))
                }
            }
            advanceKnockoutSlots()

            // 2. Simulate subsequent stages sequentially
            // Let database updates propagate, then simulate stage by stage
            simulateStage("R32")
            simulateStage("R16")
            simulateStage("QF")
            simulateStage("SF")
            simulateStage("FINAL")
        }
    }

    private suspend fun simulateStage(stage: String) {
        advanceSubsequentKnockouts()
        // Reload fresh matches
        val matches = repository.allMatches.first().filter { it.phase == stage }
        for (m in matches) {
            val hs = Random.nextInt(4)
            var aws = Random.nextInt(4)
            if (hs == aws) {
                aws = if (hs > 0) hs - 1 else 1
            }
            repository.updateMatch(m.copy(homeScore = hs, awayScore = aws, isFinished = true))
        }
    }

    /**
     * Resets the entire tournament to starting slate
     */
    fun resetMatchesAndScores() {
        viewModelScope.launch {
            repository.resetAll()
        }
    }

    /**
     * Register or Authenticate a User with email, avatar, and auth provider (Google/Facebook/Email)
     */
    fun registerOrLogin(name: String, email: String, avatar: String, provider: String) {
        viewModelScope.launch {
            val trimmedEmail = email.trim()
            val existingUser = allUsers.value.find { 
                it.email.lowercase().trim() == trimmedEmail.lowercase() && trimmedEmail.isNotEmpty() 
            }
            if (existingUser != null) {
                // User already exists physically in database, switch isMe status to this user
                val updatedUsers = allUsers.value.map { 
                    it.copy(isMe = (it.id == existingUser.id))
                }
                repository.updateUsers(updatedUsers)
                isLoggedIn.value = true
            } else {
                // Create a completely new user
                val currentList = allUsers.value
                val updatedUsers = currentList.map { it.copy(isMe = false) }
                repository.updateUsers(updatedUsers)

                val newId = if (currentList.isNotEmpty()) currentList.maxOf { it.id } + 1 else 1
                val newUser = User(
                    id = newId,
                    name = name,
                    isMe = true,
                    email = trimmedEmail,
                    avatar = avatar,
                    provider = provider
                )
                repository.saveUser(newUser)

                // Clone initial standard group and knockout predictions for this user to make listing seamless
                val matches = allMatches.value
                val rand = Random(newId * 3)
                val newPreds = matches.map { match ->
                    Prediction(
                        userId = newId,
                        matchId = match.id,
                        predictedHomeScore = rand.nextInt(3),
                        predictedAwayScore = rand.nextInt(3),
                        earnedPoints = 0
                    )
                }
                repository.insertPredictions(newPreds)
                isLoggedIn.value = true
            }
        }
    }

    /**
     * Log out the active profile session
     */
    fun logout() {
        isLoggedIn.value = false
    }

    /**
     * Update current profile details (Name, avatar, email)
     */
    fun updateProfile(name: String, avatar: String, email: String) {
        val me = activeUser.value ?: return
        viewModelScope.launch {
            val updated = me.copy(name = name, avatar = avatar, email = email.trim())
            repository.saveUser(updated)
        }
    }

    /**
     * Add a social post from Kevin (the current user)
     */
    fun addSocialPost(content: String) {
        if (content.isBlank()) return
        viewModelScope.launch {
            val user = allUsers.value.find { it.id == currentUserId.value } ?: User(1, "Kevin (Tú)", true)
            val newPost = SocialPost(
                id = "post_${System.currentTimeMillis()}",
                userId = user.id,
                userName = user.name,
                userAvatar = user.avatar,
                content = content,
                timeAgo = "Ahora",
                actionLabel = "Comentó"
            )
            _socialPosts.value = listOf(newPost) + _socialPosts.value
        }
    }

    /**
     * Increment like counts of a post
     */
    fun addLikeToPost(postId: String) {
        _socialPosts.value = _socialPosts.value.map {
            if (it.id == postId) {
                it.copy(likesCount = it.likesCount + 1)
            } else {
                it
            }
        }
    }

    /**
     * Generate funny comments dynamically based on simulated or entered game outcomes
     */
    fun generateBanterPost(matchId: Int, homeScore: Int, awayScore: Int) {
        viewModelScope.launch {
            val matches = allMatches.value
            val match = matches.find { it.id == matchId } ?: return@launch
            val teams = allTeams.value
            val homeT = teams.find { it.id == match.homeTeamId }?.name ?: match.homeTeamId
            val awayT = teams.find { it.id == match.awayTeamId }?.name ?: match.awayTeamId
            
            val preds = repository.allPredictions.first().filter { it.matchId == matchId }
            val users = allUsers.value
            
            val banterCandidates = mutableListOf<SocialPost>()
            val matchTitle = "$homeT vs $awayT"

            for (user in users) {
                val userPred = preds.find { it.userId == user.id } ?: continue
                val pts = Prediction.calculatePoints(
                    userPred.predictedHomeScore, userPred.predictedAwayScore,
                    homeScore, awayScore
                )
                
                val timeLabel = "Hace un momento"
                val actLabel = "Reaccionó al marcador"
                val uAvatar = when(user.id) {
                    2 -> "👩‍🦰"
                    3 -> "👨‍🦳"
                    4 -> "👩"
                    else -> "⚽"
                }

                if (user.isMe) {
                    if (pts == 3) {
                        banterCandidates.add(
                            SocialPost(
                                id = "banter_${System.currentTimeMillis()}_${user.id}",
                                userId = 2,
                                userName = "Laura",
                                userAvatar = "👩‍🦰",
                                content = "¡No puede ser! ¡Kevin le atinó al marcador exacto de $matchTitle ($homeScore-$awayScore)! 🎉 +3 puntazos para él. ¡Qué suerte!",
                                timeAgo = timeLabel,
                                actionLabel = actLabel,
                                matchDetails = matchTitle
                            )
                        )
                    }
                    continue
                }

                val postContent = when {
                    pts == 3 -> {
                        val comments = listOf(
                            "¡Golazo! Le pegué al marcador exacto de $matchTitle ($homeScore-$awayScore). ¡Subiendo en la tabla de inmediato! 🥳🔮",
                            "¿Quién es el gurú de los resultados? ¡Yo de nuevo! Pronostiqué justo el $homeScore-$awayScore. ¡Qué delicia de 3 puntos! 🥇",
                            "Sabía que iba a quedar exactamente $homeScore-$awayScore. ¡Espectacular partido de $matchTitle! El liderato me espera. 😎"
                        )
                        comments[Random.nextInt(comments.size)]
                    }
                    pts == 1 -> {
                        val comments = listOf(
                            "Bueno, al menos le pegué al ganador de $matchTitle. Sumamos de a 1 punto, todo sirve en esta reñida polla. 👍",
                            "Casi lo acierto exacto, pero $matchTitle terminó $homeScore-$awayScore. ¡Un puntito a la bolsa! ⚽",
                            "La victoria era evidente. No obtuve los 3 puntos plenos pero sigo sumando. 📈"
                        )
                        comments[Random.nextInt(comments.size)]
                    }
                    else -> {
                        val comments = listOf(
                            "¡Qué desastre total! No di una en el $matchTitle. Ese $homeScore-$awayScore me costó caro en la porra. 😭❌",
                            "¡Un robo! Ese gol de último minuto arruinó mi pronóstico de $matchTitle por completo. Quedo con cero puntos esta vez. 💔",
                            "Vaya, no me esperaba ese resultado de $homeScore-$awayScore. $matchTitle me dejó con las manos vacías en el torneo de líderes. 🫣"
                        )
                        comments[Random.nextInt(comments.size)]
                    }
                }

                banterCandidates.add(
                    SocialPost(
                        id = "banter_${System.currentTimeMillis()}_${user.id}",
                        userId = user.id,
                        userName = user.name,
                        userAvatar = uAvatar,
                        content = postContent,
                        timeAgo = timeLabel,
                        actionLabel = actLabel,
                        matchDetails = matchTitle
                    )
                )
            }

            if (banterCandidates.isNotEmpty()) {
                banterCandidates.shuffle()
                val selectedBanter = banterCandidates.take(2)
                _socialPosts.value = selectedBanter + _socialPosts.value
            }
        }
    }

    val isSyncing = MutableStateFlow(false)
    val syncErrorMessage = MutableStateFlow<String?>(null)
    val syncSuccessMessage = MutableStateFlow<String?>(null)

    fun syncLiveScoresFromApi() {
        viewModelScope.launch {
            isSyncing.value = true
            syncErrorMessage.value = null
            syncSuccessMessage.value = null
            try {
                val urlStr = "https://worldcupjson.net/matches"
                val jsonText = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    val url = java.net.URL(urlStr)
                    val conn = url.openConnection() as java.net.HttpURLConnection
                    conn.requestMethod = "GET"
                    conn.connectTimeout = 12000
                    conn.readTimeout = 12000
                    conn.inputStream.bufferedReader().use { it.readText() }
                }
                
                val jsonArray = org.json.JSONArray(jsonText)
                var countUpdated = 0
                
                val currentMatches = allMatches.value
                
                for (i in 0 until jsonArray.length()) {
                    val matchObj = jsonArray.optJSONObject(i) ?: continue
                    val homeTeamObj = matchObj.optJSONObject("home_team") ?: continue
                    val awayTeamObj = matchObj.optJSONObject("away_team") ?: continue
                    
                    val homeCode = homeTeamObj.optString("country", "").trim()
                    val awayCode = awayTeamObj.optString("country", "").trim()
                    
                    if (homeCode.isEmpty() || awayCode.isEmpty()) continue
                    
                    val status = matchObj.optString("status", "")
                    val isFinished = status.lowercase() == "completed"
                    
                    val homeGoalsVal = homeTeamObj.opt("goals")
                    val awayGoalsVal = awayTeamObj.opt("goals")
                    
                    val homeScore: Int? = if (homeGoalsVal != null && homeGoalsVal != org.json.JSONObject.NULL) homeTeamObj.optInt("goals") else null
                    val awayScore: Int? = if (awayGoalsVal != null && awayGoalsVal != org.json.JSONObject.NULL) awayTeamObj.optInt("goals") else null
                    
                    val localMatch = currentMatches.find { local ->
                        val localHome = local.homeTeamId.trim().lowercase()
                        val localAway = local.awayTeamId.trim().lowercase()
                        val apiHome = homeCode.trim().lowercase()
                        val apiAway = awayCode.trim().lowercase()
                        
                        (localHome == apiHome && localAway == apiAway) ||
                        (localHome == apiHome && localAway.startsWith("tbd")) ||
                        (localAway == apiAway && localHome.startsWith("tbd"))
                    }
                    
                    if (localMatch != null) {
                        val updated = localMatch.copy(
                            homeScore = homeScore ?: localMatch.homeScore,
                            awayScore = awayScore ?: localMatch.awayScore,
                            isFinished = isFinished
                        )
                        if (updated.homeScore != localMatch.homeScore || 
                            updated.awayScore != localMatch.awayScore || 
                            updated.isFinished != localMatch.isFinished
                        ) {
                            repository.updateMatch(updated)
                            countUpdated++
                        }
                    }
                }
                
                if (countUpdated > 0) {
                    syncSuccessMessage.value = "¡Actualización exitosa! Se procesaron $countUpdated partidos reales."
                    advanceKnockoutSlots()
                    advanceSubsequentKnockouts()
                } else {
                    syncSuccessMessage.value = "Marcadores al día según la API oficial."
                }
            } catch (e: Exception) {
                Log.e("TournamentViewModel", "Error at syncLiveScoresFromApi: ", e)
                syncErrorMessage.value = "Imposible conectar con servidores de la FIFA temporalmente."
            } finally {
                isSyncing.value = false
            }
        }
    }
}
