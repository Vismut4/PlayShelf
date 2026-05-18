package com.example.playshelf.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.playshelf.MainScreenWithDrawer
import com.example.playshelf.data.AppDatabase
import com.example.playshelf.screens.LoginScreen
import com.example.playshelf.screens.RegistrationScreen
import com.example.playshelf.screens.WelcomeScreen
import com.example.playshelf.viewmodel.AuthViewModel
import com.example.playshelf.pages.*

@Composable
fun AppNavigation(authViewModel: AuthViewModel) {
    val navController = rememberNavController()
    val currentUser by authViewModel.currentUser.collectAsStateWithLifecycle()
    
    NavHost(
        navController = navController,
        startDestination = if (currentUser != null) "filmy" else "welcome"
    ) {
        composable("welcome") {
            WelcomeScreen(
                onNavigateToLogin = { navController.navigate("login") },
                onNavigateToRegister = { navController.navigate("register") }
            )
        }
        
        composable("login") {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = { 
                    navController.navigate("filmy") {
                        popUpTo("welcome") { inclusive = true }
                    }
                },
                onNavigateToRegister = { navController.navigate("register") }
            )
        }
        
        composable("register") {
            RegistrationScreen(
                authViewModel = authViewModel,
                onRegistrationSuccess = { 
                    navController.navigate("filmy") {
                        popUpTo("welcome") { inclusive = true }
                    }
                },
                onNavigateToLogin = { navController.navigate("login") }
            )
        }
        
        // Main app pages
        composable("filmy") {
            MainScreenWithDrawer(navController = navController, authViewModel = authViewModel) {
                FilmyPage()
            }
        }
        
        composable("gry") {
            MainScreenWithDrawer(navController = navController, authViewModel = authViewModel) {
                GryPage()
            }
        }
        
        composable("szukaj") {
            MainScreenWithDrawer(navController = navController, authViewModel = authViewModel) {
                SzukajPage()
            }
        }
        
        composable("ulubione") {
            val database = AppDatabase.getDatabase(LocalContext.current)
            MainScreenWithDrawer(navController = navController, authViewModel = authViewModel) {
                UlubionePage(database = database)
            }
        }
        
        composable("listy") {
            val database = AppDatabase.getDatabase(LocalContext.current)
            MainScreenWithDrawer(navController = navController, authViewModel = authViewModel) {
                ListyPage(navController = navController, database = database)
            }
        }
        
        composable("profil") {
            MainScreenWithDrawer(navController = navController, authViewModel = authViewModel) {
                MojProfilPage()
            }
        }
        
        composable("historia") {
            MainScreenWithDrawer(navController = navController, authViewModel = authViewModel) {
                HistoriaPage()
            }
        }
        
        composable("ustawienia") {
            MainScreenWithDrawer(navController = navController, authViewModel = authViewModel) {
                UstawieniaPage()
            }
        }
    }
}
