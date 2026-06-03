package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import com.example.ui.SocialPost
import com.example.ui.TournamentViewModel
import com.example.ui.LevelSystem

@Composable
fun SocialScreen(
    viewModel: TournamentViewModel,
    modifier: Modifier = Modifier
) {
    val socialPosts by viewModel.socialPosts.collectAsState()
    val selectedCompareUserId by viewModel.selectedCompareUserId.collectAsState()
    val allUsers by viewModel.allUsers.collectAsState()
    val allMatches by viewModel.allMatches.collectAsState()
    val allTeams by viewModel.allTeams.collectAsState()
    val allPredictions by viewModel.allPredictions.collectAsState()
    val leaderboard by viewModel.leaderboard.collectAsState()

    var activeTab by remember { mutableStateOf(0) } // 0 = Comunidad, 1 = Comparador
    var postText by remember { mutableStateOf("") }

    // If a user was requested to comparison externally, flip to Comparador tab
    LaunchedEffect(selectedCompareUserId) {
        if (selectedCompareUserId != null) {
            activeTab = 1
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("social_screen")
    ) {
        // Aesthetic Social Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Polla Social 🏆",
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Muro de amigos y análisis comparativo en tiempo real",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Custom M3 Tab Layout
        TabRow(
            selectedTabIndex = activeTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier.fillMaxWidth()
        ) {
            Tab(
                selected = activeTab == 0,
                onClick = { activeTab = 0 },
                text = { Text("Comunidad", fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.Forum, contentDescription = "Muro") }
            )
            Tab(
                selected = activeTab == 1,
                onClick = { activeTab = 1 },
                text = { Text("Comparador", fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.CompareArrows, contentDescription = "Comparación") }
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
                .background(MaterialTheme.colorScheme.background)
        ) {
            if (activeTab == 0) {
                // TAB 0: COMMUNITY MURO FEED
                Column(modifier = Modifier.fillMaxSize()) {
                    // Compose New Post Bar
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("⚽", fontSize = 20.sp)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            OutlinedTextField(
                                value = postText,
                                onValueChange = { postText = it },
                                placeholder = { Text("¿Qué opinas de la porra? Comenta...", fontSize = 13.sp) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("social_post_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                                ),
                                shape = RoundedCornerShape(20.dp),
                                singleLine = true,
                                trailingIcon = {
                                    if (postText.isNotBlank()) {
                                        IconButton(
                                            onClick = {
                                                viewModel.addSocialPost(postText)
                                                postText = ""
                                            },
                                            modifier = Modifier.testTag("social_send_btn")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Send,
                                                contentDescription = "Enviar post",
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            )
                        }
                    }

                    // Feed List
                    if (socialPosts.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Aún no hay comentarios en la porra. ¡Sé el primero!", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .weight(1f),
                            contentPadding = PaddingValues(bottom = 16.dp)
                        ) {
                            items(socialPosts, key = { it.id }) { post ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                        .testTag("social_post_card_${post.id}"),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (post.userId == 1) {
                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
                                        } else {
                                            MaterialTheme.colorScheme.surface
                                        }
                                    )
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .background(
                                                        MaterialTheme.colorScheme.surfaceVariant,
                                                        CircleShape
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(post.userAvatar, fontSize = 18.sp)
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                val entry = leaderboard.find { it.userId == post.userId }
                                                val points = entry?.totalPoints ?: 0
                                                val userLvl = LevelSystem.getLevelForPoints(points)
                                                
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Text(
                                                        text = if (post.userId == 1) "${post.userName} (Tú)" else post.userName,
                                                        fontSize = 14.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (post.userId == 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                                    )
                                                    
                                                    // Beautiful Badge
                                                    Box(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(6.dp))
                                                            .background(userLvl.color.copy(alpha = 0.12f))
                                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                                    ) {
                                                        Text(
                                                            text = "${userLvl.icon} Niv.${userLvl.levelNumber}",
                                                            fontSize = 9.sp,
                                                            fontWeight = FontWeight.Black,
                                                            color = userLvl.color
                                                        )
                                                    }
                                                }
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    if (post.actionLabel != null) {
                                                        Text(
                                                            text = post.actionLabel,
                                                            fontSize = 11.sp,
                                                            color = MaterialTheme.colorScheme.primary,
                                                            fontWeight = FontWeight.SemiBold
                                                        )
                                                        Text(
                                                            text = " • ",
                                                            fontSize = 11.sp,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                    Text(
                                                        text = post.timeAgo,
                                                        fontSize = 11.sp,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                        
                                        Spacer(modifier = Modifier.height(8.dp))
                                        
                                        // Post content text
                                        Text(
                                            text = post.content,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )

                                        // Match badge
                                        if (post.matchDetails != null) {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Row(
                                                modifier = Modifier
                                                    .background(
                                                        MaterialTheme.colorScheme.surfaceVariant,
                                                        RoundedCornerShape(8.dp)
                                                    )
                                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.SportsSoccer,
                                                    contentDescription = "Partido",
                                                    modifier = Modifier.size(14.dp),
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = post.matchDetails,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                        Spacer(modifier = Modifier.height(6.dp))

                                        // Like Action Button
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .clickable { viewModel.addLikeToPost(post.id) }
                                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = if (post.likesCount > 0) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                                    tint = if (post.likesCount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    contentDescription = "Likes",
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = "${post.likesCount} Likes",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }

                                            // Shared stamp icon
                                            IconButton(
                                                onClick = {},
                                                modifier = Modifier.size(24.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Share,
                                                    contentDescription = "Compartir",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // TAB 1: REAL-TIME COMPARISON
                // Retrieve list of mock users (excl. Me, so Laura, Carlos, Majo)
                val peerUsers = allUsers.filter { !it.isMe }
                var selectedPeerId by remember { mutableStateOf<Int?>(selectedCompareUserId ?: peerUsers.firstOrNull()?.id) }
                
                // Keep selectedPeerId in sync with VM
                LaunchedEffect(selectedCompareUserId) {
                    if (selectedCompareUserId != null) {
                        selectedPeerId = selectedCompareUserId
                    }
                }

                val currentPeer = peerUsers.find { it.id == selectedPeerId } ?: peerUsers.firstOrNull()

                if (currentPeer == null) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No hay otros participantes para comparar en este momento.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // User Picker Horizontal Selector
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surface)
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "Comparar mis pronósticos con:",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                peerUsers.forEach { peer ->
                                    val isSelected = peer.id == selectedPeerId
                                    val emoji = when (peer.id) {
                                        2 -> "👩‍🦰"
                                        3 -> "👨‍🦳"
                                        4 -> "👩"
                                        else -> "⚽"
                                    }

                                    Card(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable {
                                                selectedPeerId = peer.id
                                                viewModel.selectedCompareUserId.value = peer.id
                                            }
                                            .testTag("compare_user_pill_${peer.id}"),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isSelected) {
                                                MaterialTheme.colorScheme.primaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                            }
                                        ),
                                        border = if (isSelected) {
                                            BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                                        } else null
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 8.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Text(emoji, fontSize = 16.sp)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = peer.name,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Side-by-Side Comparison List
                        // Retrieve Kevin's and Current Peer's predictions
                        val myPredictions = allPredictions.filter { it.userId == 1 }.associateBy { it.matchId }
                        val peerPredictions = allPredictions.filter { it.userId == currentPeer.id }.associateBy { it.matchId }
                        
                        // Active group/knockout matches
                        val activeMatches = allMatches.filter { 
                            // Only games with predictions
                            myPredictions.containsKey(it.id) || peerPredictions.containsKey(it.id)
                        }

                        // Compute basic metrics
                        val commonExacts = activeMatches.count {
                            val my = myPredictions[it.id]
                            val pr = peerPredictions[it.id]
                            my != null && pr != null && 
                            my.predictedHomeScore == pr.predictedHomeScore && 
                            my.predictedAwayScore == pr.predictedAwayScore
                        }

                        val pointMe = myPredictions.values.sumOf { it.earnedPoints }
                        val pointPeer = peerPredictions.values.sumOf { it.earnedPoints }

                        // Scoreboard Comparison Highlight
                        val myLvl = LevelSystem.getLevelForPoints(pointMe)
                        val peerLvl = LevelSystem.getLevelForPoints(pointPeer)

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f)
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceAround,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("Kevin (Tú)", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                        Text("$pointMe pts", fontSize = 20.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                                        Text(
                                            text = "${myLvl.icon} ${myLvl.name}",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = myLvl.color
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .background(MaterialTheme.colorScheme.primary, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CompareArrows,
                                            contentDescription = "VS icon",
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(currentPeer.name, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                        Text("$pointPeer pts", fontSize = 20.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.secondary)
                                        Text(
                                            text = "${peerLvl.icon} ${peerLvl.name}",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = peerLvl.color
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = "Coinciden en marcador exacto: ",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "$commonExacts partidos",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        // Match Grid Comparison
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .weight(1f),
                            contentPadding = PaddingValues(12.dp)
                        ) {
                            item {
                                Text(
                                    text = "Comparación Partido por Partido",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                            }

                            items(activeMatches, key = { it.id }) { match ->
                                val myPred = myPredictions[match.id]
                                val peerPred = peerPredictions[match.id]
                                val homeTeam = allTeams.find { it.id == match.homeTeamId }
                                val awayTeam = allTeams.find { it.id == match.awayTeamId }
                                
                                val homeFlag = homeTeam?.flagEmoji ?: "⚽"
                                val awayFlag = awayTeam?.flagEmoji ?: "⚽"
                                val homeName = homeTeam?.name ?: match.homeTeamId
                                val awayName = awayTeam?.name ?: match.awayTeamId

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        // Match title & Real outcome line
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(homeFlag, fontSize = 16.sp)
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("$homeName vs $awayName", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(awayFlag, fontSize = 16.sp)
                                            }

                                            // Real Marker
                                            if (match.isFinished) {
                                                Text(
                                                    text = "Real: ${match.homeScore} - ${match.awayScore}",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF2E7D32),
                                                    modifier = Modifier
                                                        .background(Color(0xFFE8F5E9), RoundedCornerShape(4.dp))
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            } else {
                                                Text(
                                                    text = "Por Jugar",
                                                    fontSize = 10.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier
                                                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(4.dp))
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))

                                        // Side-by-Side Predicts cards
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            // My Predict Card
                                            Card(
                                                modifier = Modifier.weight(1f),
                                                colors = CardDefaults.cardColors(
                                                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.1f)
                                                ),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(6.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally
                                                ) {
                                                    Text("Tú (Kevin)", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    Text(
                                                        text = if (myPred != null) "${myPred.predictedHomeScore} - ${myPred.predictedAwayScore}" else "- vs -",
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Black,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                    if (match.isFinished && myPred != null) {
                                                        Text(
                                                            text = "+${myPred.earnedPoints} pts",
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (myPred.earnedPoints == 3) Color(0xFF2E7D32) else Color(0xFFE65100)
                                                        )
                                                    }
                                                }
                                            }

                                            // Peer Predict Card
                                            Card(
                                                modifier = Modifier.weight(1f),
                                                colors = CardDefaults.cardColors(
                                                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.1f)
                                                ),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(6.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally
                                                ) {
                                                    Text(currentPeer.name, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    Text(
                                                        text = if (peerPred != null) "${peerPred.predictedHomeScore} - ${peerPred.predictedAwayScore}" else "- vs -",
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Black,
                                                        color = MaterialTheme.colorScheme.secondary
                                                    )
                                                    if (match.isFinished && peerPred != null) {
                                                        Text(
                                                            text = "+${peerPred.earnedPoints} pts",
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (peerPred.earnedPoints == 3) Color(0xFF2E7D32) else Color(0xFFE65100)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
