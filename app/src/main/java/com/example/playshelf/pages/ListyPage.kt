package com.example.playshelf.pages

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.playshelf.data.AppDatabase
import com.example.playshelf.repository.MediaListRepository
import com.example.playshelf.viewmodel.MediaListViewModel
import com.example.playshelf.viewmodel.MediaListViewModelFactory

@Composable
fun ListyPage(
    navController: NavController,
    modifier: Modifier = Modifier,
    database: AppDatabase
) {
    val repository = MediaListRepository(
        mediaListDao = database.mediaListDao(),
        mediaListItemDao = database.mediaListItemDao()
    )
    val viewModel: MediaListViewModel = viewModel(
        factory = MediaListViewModelFactory(repository)
    )
    
    var showCreateDialog by remember { mutableStateOf(false) }
    var showViewLists by remember { mutableStateOf(false) }
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Zarządzanie Listami",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Button(
            onClick = { showCreateDialog = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text(
                text = "Utwórz nową listę",
                fontSize = 18.sp
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Button(
            onClick = { showViewLists = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text(
                text = "Pokaż aktualne listy",
                fontSize = 18.sp
            )
        }
    }
    
    if (showCreateDialog) {
        CreateListDialog(
            onDismiss = { showCreateDialog = false },
            onListCreated = { name ->
                viewModel.createList(name)
                showCreateDialog = false
            }
        )
    }
    
    if (showViewLists) {
        ViewListsScreen(
            viewModel = viewModel,
            onDismiss = { showViewLists = false }
        )
    }
}