package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.sp
import com.example.ui.screens.KnockoutScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.PredictionScreen
import com.example.ui.screens.SocialScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.AuthScreen

enum class AppScreen {
    GROUPS,
    KNOCKOUTS,
    LEADERBOARD,
    SOCIAL,
    PROFILE
}

@Composable
fun MainAppContainer(
    viewModel: TournamentViewModel,
    modifier: Modifier = Modifier
) {
    val isLoggedIn by viewModel.isLoggedIn.collectAsState()

    if (!isLoggedIn) {
        AuthScreen(viewModel = viewModel)
    } else {
        var currentScreen by remember { mutableStateOf(AppScreen.GROUPS) }

        Scaffold(
            modifier = modifier.fillMaxSize(),
            bottomBar = {
                NavigationBar(
                    modifier = Modifier.testTag("app_bottom_bar")
                ) {
                    NavigationBarItem(
                        selected = currentScreen == AppScreen.GROUPS,
                        onClick = { currentScreen = AppScreen.GROUPS },
                        icon = { Icon(Icons.Default.SportsSoccer, contentDescription = "Fase de Grupos") },
                        label = { Text("Grupos", fontSize = 11.sp) },
                        modifier = Modifier.testTag("bottom_tab_groups")
                    )
                    NavigationBarItem(
                        selected = currentScreen == AppScreen.KNOCKOUTS,
                        onClick = { currentScreen = AppScreen.KNOCKOUTS },
                        icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Llaves") },
                        label = { Text("Llaves", fontSize = 11.sp) },
                        modifier = Modifier.testTag("bottom_tab_knockouts")
                    )
                    NavigationBarItem(
                        selected = currentScreen == AppScreen.LEADERBOARD,
                        onClick = { currentScreen = AppScreen.LEADERBOARD },
                        icon = { Icon(Icons.Default.EmojiEvents, contentDescription = "Posiciones") },
                        label = { Text("Tabla", fontSize = 11.sp) },
                        modifier = Modifier.testTag("bottom_tab_leaderboard")
                    )
                    NavigationBarItem(
                        selected = currentScreen == AppScreen.SOCIAL,
                        onClick = { currentScreen = AppScreen.SOCIAL },
                        icon = { Icon(Icons.Default.People, contentDescription = "Comunidad") },
                        label = { Text("Comunidad", fontSize = 11.sp) },
                        modifier = Modifier.testTag("bottom_tab_social")
                    )
                    NavigationBarItem(
                        selected = currentScreen == AppScreen.PROFILE,
                        onClick = { currentScreen = AppScreen.PROFILE },
                        icon = { Icon(Icons.Default.Person, contentDescription = "Perfil") },
                        label = { Text("Perfil", fontSize = 11.sp) },
                        modifier = Modifier.testTag("bottom_tab_profile")
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (currentScreen) {
                    AppScreen.GROUPS -> PredictionScreen(viewModel = viewModel)
                    AppScreen.KNOCKOUTS -> KnockoutScreen(viewModel = viewModel)
                    AppScreen.LEADERBOARD -> {
                        LeaderboardScreen(
                            viewModel = viewModel,
                            onCompareWithUser = { userId ->
                                viewModel.selectedCompareUserId.value = userId
                                currentScreen = AppScreen.SOCIAL
                            }
                        )
                    }
                    AppScreen.SOCIAL -> SocialScreen(viewModel = viewModel)
                    AppScreen.PROFILE -> ProfileScreen(viewModel = viewModel)
                }
            }
        }
    }
}
