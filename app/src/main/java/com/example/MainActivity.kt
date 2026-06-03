package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.data.AppDatabase
import com.example.data.TournamentRepository
import com.example.ui.MainAppContainer
import com.example.ui.TournamentViewModel
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize Room Database & DAO
        val database = AppDatabase.getDatabase(this)
        val dao = database.tournamentDao()
        val repository = TournamentRepository(dao)

        // Manual constructor-injected Factory for MVVM Architecture
        val viewModelFactory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(TournamentViewModel::class.java)) {
                    @Suppress("UNCHECKED_CAST")
                    return TournamentViewModel(repository) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class class: ${modelClass.name}")
            }
        }

        // Retrieve ViewModel
        val viewModel = ViewModelProvider(this, viewModelFactory)[TournamentViewModel::class.java]

        setContent {
            MyApplicationTheme {
                MainAppContainer(viewModel = viewModel)
            }
        }
    }
}
