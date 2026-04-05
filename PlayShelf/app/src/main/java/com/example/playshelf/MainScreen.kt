package com.example.playshelf

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.playshelf.pages.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreenWithDrawer(navController: NavHostController) {

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val navItemList = listOf(
        NavItem("Filmy", Icons.Default.Home),
        NavItem("Gry", Icons.Default.Star),
        NavItem("Szukaj", Icons.Default.Search),
        NavItem("Ulubione", Icons.Default.Favorite),
        NavItem("Listy", Icons.Default.List)
    )

    val drawerItems = listOf(
        Triple("Mój Profil", "profil", Icons.Default.Person),
        Triple("Historia", "historia", Icons.Default.CheckCircle),
        Triple("Ustawienia", "ustawienia", Icons.Default.Settings),
        Triple("Wyloguj", "logout", null)
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            Box(modifier = Modifier
                .fillMaxHeight()
                .width(300.dp)
                .background(Color.White)
                .padding(16.dp)
            ) {
                Column {
                    drawerItems.forEach { (label, route, _) ->
                        Text(
                            text = label,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    scope.launch { drawerState.close() }
                                    if (route == "logout") {
                                        navController.navigate("glowna") {
                                            popUpTo(0)
                                            launchSingleTop = true
                                        }
                                    } else {
                                        navController.navigate(route)
                                    }
                                }
                                .padding(vertical = 12.dp)
                        )
                    }
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {},
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    }
                )
            },
            bottomBar = {
                NavigationBar {
                    navItemList.forEach { navItem ->
                        NavigationBarItem(
                            selected = currentRoute == navItem.label.lowercase(),
                            onClick = { navController.navigate(navItem.label.lowercase()) },
                            icon = { Icon(navItem.icon, contentDescription = navItem.label) },
                            label = { Text(navItem.label) }
                        )
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = "Filmy",
                modifier = Modifier.padding(innerPadding)
            ) {
                composable("filmy") { FilmyPage() }
                composable("gry") { GryPage() }
                composable("szukaj") { SzukajPage() }
                composable("ulubione") { UlubionePage() }
                composable("listy") { ListyPage() }

                composable("profil") { MojProfilPage() }
                composable("historia") { HistoriaPage() }
                composable("ustawienia") { UstawieniaPage() }
            }
        }
    }
}
