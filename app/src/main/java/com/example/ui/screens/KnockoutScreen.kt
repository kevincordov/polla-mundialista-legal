package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Match
import com.example.data.Prediction
import com.example.data.Team
import com.example.ui.TournamentViewModel
import com.example.ui.components.MatchRow
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import com.example.ui.components.LiveGameStatsDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KnockoutScreen(
    viewModel: TournamentViewModel,
    modifier: Modifier = Modifier
) {
    val teams by viewModel.allTeams.collectAsState()
    val matches by viewModel.allMatches.collectAsState()
    val predictions by viewModel.currentUserPredictions.collectAsState()

    val isSyncing by viewModel.isSyncing.collectAsState()
    val syncErrorMessage by viewModel.syncErrorMessage.collectAsState()
    val syncSuccessMessage by viewModel.syncSuccessMessage.collectAsState()

    var activeMatchStats by remember { mutableStateOf<Match?>(null) }

    val stages = listOf(
        "R32" to "1/16 Final",
        "R16" to "Octavos",
        "QF" to "Cuartos",
        "SF" to "Semifinal",
        "FINAL" to "Final"
    )
    var selectedStageIdx by remember { mutableStateOf(0) }
    val (stageKey, stageLabel) = stages[selectedStageIdx]

    // Filtered knockout matches for the selected phase
    val stageMatches = matches.filter { it.phase == stageKey }
    val teamsMap = teams.associateBy { it.id }

    // Helper map to translate TBD placeholder values into user-friendly names
    fun getTeamOrPlaceholder(teamId: String): Team {
        return teamsMap[teamId] ?: Team(
            id = teamId,
            name = when {
                teamId.startsWith("TBD_R16") -> "Ganador R32 (TBD)"
                teamId.startsWith("TBD_QF") -> "Ganador R16 (TBD)"
                teamId.startsWith("TBD_SF") -> "Ganador QF (TBD)"
                teamId.startsWith("TBD_FIN") -> "Ganador Semifinal (TBD)"
                teamId.startsWith("TBD") -> "Por definir"
                else -> teamId
            },
            groupName = "",
            flagEmoji = "🏳️"
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("knockout_screen")
    ) {
        // Hero Header Area
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Llaves Eliminatorias",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Pronósticos del cuadro hasta el campeón",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Real-time API Sync Banner
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "🔴 Marcadores en Tiempo Real",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFF4CAF50))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "FIFA",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = "Arrastra hacia abajo la lista para actualizar automáticamente todos los goles, marcadores de la API e incidencias en tiempo real.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                )
                
                if (syncSuccessMessage != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = syncSuccessMessage!!,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E7D32)
                    )
                }
                if (syncErrorMessage != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = syncErrorMessage!!,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        // Horizontal phases chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            stages.forEachIndexed { idx, (key, label) ->
                FilterChip(
                    selected = selectedStageIdx == idx,
                    onClick = { selectedStageIdx = idx },
                    label = { Text(label, fontSize = 12.sp) },
                    modifier = Modifier.testTag("stage_chip_$key")
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Check if group stage hasn't populated knockout yet
        val allGroupPlayed = matches.filter { it.phase == "GROUP" }.all { it.isFinished }
        if (!allGroupPlayed) {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Info",
                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Nota: La fase de grupos aún tiene partidos pendientes. Los cruces de eliminatorias se calcularán automáticamente una vez se jueguen o sincronicen todos los partidos de grupos.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        PullToRefreshBox(
            isRefreshing = isSyncing,
            onRefresh = { viewModel.syncLiveScoresFromApi() },
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(stageMatches, key = { it.id }) { match ->
                    val homePlaceholder = getTeamOrPlaceholder(match.homeTeamId)
                    val awayPlaceholder = getTeamOrPlaceholder(match.awayTeamId)
                    val matchPred = predictions[match.id]

                    MatchRow(
                        match = match,
                        homeTeam = homePlaceholder,
                        awayTeam = awayPlaceholder,
                        prediction = matchPred,
                        onPredictionChanged = { home, away ->
                            viewModel.updatePrediction(match.id, home, away)
                        },
                        onMatchClicked = {
                            activeMatchStats = match
                        },
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }

                if (stageMatches.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No hay partidos para esta fase",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    // Live details stats overlay dialog
    activeMatchStats?.let { matchForStats ->
        LiveGameStatsDialog(
            match = matchForStats,
            homeTeam = teamsMap[matchForStats.homeTeamId] ?: getTeamOrPlaceholder(matchForStats.homeTeamId),
            awayTeam = teamsMap[matchForStats.awayTeamId] ?: getTeamOrPlaceholder(matchForStats.awayTeamId),
            onDismiss = { activeMatchStats = null }
        )
    }
}
