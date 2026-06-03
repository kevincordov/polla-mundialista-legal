package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchRow(
    match: Match,
    homeTeam: Team?,
    awayTeam: Team?,
    prediction: Prediction?,
    onPredictionChanged: (homeScore: Int, awayScore: Int) -> Unit,
    onMatchClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val predHome = prediction?.predictedHomeScore ?: 0
    val predAway = prediction?.predictedAwayScore ?: 0
    val isPlayed = match.isFinished
    val pts = prediction?.earnedPoints ?: 0

    Card(
        onClick = onMatchClicked,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 8.dp)
            .testTag("match_card_${match.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth()
        ) {
            // Stage/Header Info Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val phaseText = when (match.phase) {
                    "GROUP" -> "Fase de Grupos • Grupo ${match.groupName}"
                    "R32" -> "Dieciseisavos de Final"
                    "R16" -> "Octavos de Final"
                    "QF" -> "Cuartos de Final"
                    "SF" -> "Semifinal"
                    "FINAL" -> "La Gran Final"
                    else -> match.phase
                }
                
                Text(
                    text = phaseText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                    modifier = Modifier.weight(1f)
                )

                if (isPlayed) {
                    val badgeColor = when (pts) {
                        3 -> Color(0xFF2E7D32) // Soft Green (Exact hit)
                        1 -> Color(0xFFF57C00) // Soft Orange (Outcome hit)
                        else -> Color(0xFFD32F2F) // Soft Red (Miss)
                    }
                    val badgeText = when (pts) {
                        3 -> "Exacto (+3 pts)"
                        1 -> "Acierto (+1 pt)"
                        else -> "Fracaso (0 pts)"
                    }
                    Surface(
                        color = badgeColor,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.padding(start = 8.dp)
                    ) {
                        Text(
                            text = badgeText,
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                } else {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "Pendiente",
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Main Matching Score Board
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Home Team flag and info
                Column(
                    modifier = Modifier.weight(1.2f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = homeTeam?.flagEmoji ?: "🌍",
                        fontSize = 32.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = homeTeam?.name ?: match.homeTeamId,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = homeTeam?.id ?: "",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }

                // Interactive Predictor & Actual Score Core
                Column(
                    modifier = Modifier.weight(1.8f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Pronósticos Label
                    Text(
                        text = "TU PRONÓSTICO",
                        fontSize = 9.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Counter controls
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        // Home Team Increment Dec buttons
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            IconButton(
                                onClick = { if (predHome < 9) onPredictionChanged(predHome + 1, predAway) },
                                modifier = Modifier
                                    .size(32.dp)
                                    .testTag("inc_home_${match.id}")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Suma local", tint = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(
                                onClick = { if (predHome > 0) onPredictionChanged(predHome - 1, predAway) },
                                modifier = Modifier
                                    .size(32.dp)
                                    .testTag("dec_home_${match.id}")
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Resta local", tint = MaterialTheme.colorScheme.primary)
                            }
                        }

                        // Predictions Display Card
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier
                                .padding(horizontal = 6.dp)
                                .width(64.dp)
                                .height(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "$predHome - $predAway",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        // Away Team Increment Dec buttons
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            IconButton(
                                onClick = { if (predAway < 9) onPredictionChanged(predHome, predAway + 1) },
                                modifier = Modifier
                                    .size(32.dp)
                                    .testTag("inc_away_${match.id}")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Suma visita", tint = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(
                                onClick = { if (predAway > 0) onPredictionChanged(predHome, predAway - 1) },
                                modifier = Modifier
                                    .size(32.dp)
                                    .testTag("dec_away_${match.id}")
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Resta visita", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }

                    // Display actual match result
                    Spacer(modifier = Modifier.height(10.dp))
                    if (isPlayed) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.padding(horizontal = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Resultado Real: ",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${match.homeScore} - ${match.awayScore}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    } else {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.padding(horizontal = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "📊 Ver en tiempo real",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }

                // Away Team flag and info
                Column(
                    modifier = Modifier.weight(1.2f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = awayTeam?.flagEmoji ?: "🌍",
                        fontSize = 32.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = awayTeam?.name ?: match.awayTeamId,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = awayTeam?.id ?: "",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}
