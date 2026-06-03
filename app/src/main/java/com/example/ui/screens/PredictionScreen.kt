package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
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
import com.example.data.TeamStats
import com.example.ui.TournamentViewModel
import com.example.ui.components.MatchRow

import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import com.example.ui.components.LiveGameStatsDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PredictionScreen(
    viewModel: TournamentViewModel,
    modifier: Modifier = Modifier
) {
    val teams by viewModel.allTeams.collectAsState()
    val matches by viewModel.allMatches.collectAsState()
    val predictions by viewModel.currentUserPredictions.collectAsState()
    val standingsAll by viewModel.groupStandings.collectAsState()

    val isSyncing by viewModel.isSyncing.collectAsState()
    val syncErrorMessage by viewModel.syncErrorMessage.collectAsState()
    val syncSuccessMessage by viewModel.syncSuccessMessage.collectAsState()

    var selectedGroupIdx by remember { mutableStateOf(0) }
    val groups = listOf("A", "B", "C", "D", "E", "F", "G", "H", "I", "J", "K", "L")
    val selectedGroup = groups[selectedGroupIdx]

    var activeMatchStats by remember { mutableStateOf<Match?>(null) }

    // Filtered data for this group
    val groupMatches = matches.filter { it.phase == "GROUP" && it.groupName == selectedGroup }
    val groupStandings = standingsAll[selectedGroup] ?: emptyList()
    val teamsMap = teams.associateBy { it.id }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("prediction_screen")
    ) {
        // Active Hero Action Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Fase de Grupos",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Pronósticos e ingresos de marcadores",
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

        // Dropdown tabs of Goups (A to L)
        ScrollableTabRow(
            selectedTabIndex = selectedGroupIdx,
            edgePadding = 16.dp,
            divider = {},
            indicator = { tabPositions ->
                if (selectedGroupIdx < tabPositions.size) {
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedGroupIdx]),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            },
            modifier = Modifier.testTag("groups_tab_row")
        ) {
            groups.forEachIndexed { index, groupName ->
                Tab(
                    selected = selectedGroupIdx == index,
                    onClick = { selectedGroupIdx = index },
                    modifier = Modifier.testTag("group_tab_$groupName")
                ) {
                    Box(
                        modifier = Modifier
                            .padding(vertical = 12.dp, horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Grupo $groupName",
                            fontSize = 14.sp,
                            fontWeight = if (selectedGroupIdx == index) FontWeight.Bold else FontWeight.Normal,
                            color = if (selectedGroupIdx == index) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        PullToRefreshBox(
            isRefreshing = isSyncing,
            onRefresh = { viewModel.syncLiveScoresFromApi() },
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                // Match Fixtures Header
                item {
                    Text(
                        text = "Partidos del Grupo $selectedGroup",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 4.dp)
                    )
                }

                // Group Matches
                items(groupMatches, key = { it.id }) { match ->
                    val homeTeam = teamsMap[match.homeTeamId]
                    val awayTeam = teamsMap[match.awayTeamId]
                    val matchPred = predictions[match.id]

                    MatchRow(
                        match = match,
                        homeTeam = homeTeam,
                        awayTeam = awayTeam,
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

            // Standings table header
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Tabla de Posiciones Real",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "(Calculada al instante)",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
            }

            // Render calculations table of group standings
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .testTag("standings_table"),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                    )
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        // Header row of columns
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                                .padding(vertical = 6.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Equipo", modifier = Modifier.weight(3.5f), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Text("PJ", modifier = Modifier.weight(1f), fontSize = 10.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Text("G-E-P", modifier = Modifier.weight(1.8f), fontSize = 10.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Text("GF-GC", modifier = Modifier.weight(1.8f), fontSize = 10.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Text("PTS", modifier = Modifier.weight(1.2f), fontSize = 10.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }

                        if (groupStandings.isEmpty()) {
                            Text(
                                "No hay datos de equipo",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                textAlign = TextAlign.Center,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            groupStandings.forEachIndexed { idx, stats ->
                                val rowColor = if (idx < 2) {
                                    // Qualified
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
                                } else {
                                    Color.Transparent
                                }
                                
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(rowColor, RoundedCornerShape(2.dp))
                                        .padding(vertical = 8.dp, horizontal = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Team & Flag
                                    Row(
                                        modifier = Modifier.weight(3.5f),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(stats.flagEmoji, fontSize = 14.sp)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = stats.name,
                                            fontSize = 11.sp,
                                            fontWeight = if (idx < 2) FontWeight.Bold else FontWeight.Normal,
                                            maxLines = 1,
                                            color = if (idx < 2) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    
                                    // Played
                                    Text(
                                        text = stats.played.toString(),
                                        modifier = Modifier.weight(1f),
                                        fontSize = 11.sp,
                                        textAlign = TextAlign.Center,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    
                                    // Won-Drawn-Lost
                                    Text(
                                        text = "${stats.wins}-${stats.draws}-${stats.losses}",
                                        modifier = Modifier.weight(1.8f),
                                        fontSize = 10.sp,
                                        textAlign = TextAlign.Center,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    
                                    // Goals For - Goals Against
                                    Text(
                                        text = "${stats.goalsFor}-${stats.goalsAgainst}",
                                        modifier = Modifier.weight(1.8f),
                                        fontSize = 10.sp,
                                        textAlign = TextAlign.Center,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    
                                    // Points
                                    Text(
                                        text = stats.points.toString(),
                                        modifier = Modifier.weight(1.2f),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        color = if (idx < 2) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                
                                if (idx < 3) {
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                        thickness = 0.5.dp
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }

    } // Closes PullToRefreshBox
    } // Closes outer Column
    
    // Live Details Dialog overlay
    activeMatchStats?.let { matchForStats ->
        LiveGameStatsDialog(
            match = matchForStats,
            homeTeam = teamsMap[matchForStats.homeTeamId],
            awayTeam = teamsMap[matchForStats.awayTeamId],
            onDismiss = { activeMatchStats = null }
        )
    }
}
