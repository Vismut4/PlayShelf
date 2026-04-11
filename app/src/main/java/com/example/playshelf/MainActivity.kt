package com.example.playshelf

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.playshelf.data.AppDatabase
import com.example.playshelf.navigation.AppNavigation
import com.example.playshelf.repository.AuthRepository
import com.example.playshelf.viewmodel.AuthViewModel
import com.example.playshelf.viewmodel.AuthViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppContent()
        }
    }
}

@Composable
fun AppContent() {
    val database = AppDatabase.getDatabase(LocalContext.current)
    val authRepository = AuthRepository(database.userDao())
    val authViewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory(authRepository))
    
    AppNavigation(authViewModel = authViewModel)
}
