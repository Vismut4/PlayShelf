package com.example.playshelf.pages

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.example.playshelf.data.AppDatabase
import com.example.playshelf.repository.MediaListRepository
import com.example.playshelf.viewmodel.MediaListViewModel
import com.example.playshelf.viewmodel.MediaListViewModelFactory
import kotlinx.coroutines.flow.collectLatest

@Composable
fun UlubionePage(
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
    
    var favoriteItems by remember { mutableStateOf<List<com.example.playshelf.data.MediaListItem>>(emptyList()) }
    
    LaunchedEffect(Unit) {
        repository.getAllFavoriteItems().collectLatest { items ->
            favoriteItems = items
        }
    }
    
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Ulubione",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        if (favoriteItems.isEmpty()) {
            Text(
                text = "Brak ulubionych elementów",
                fontSize = 16.sp,
                color = Color.Gray
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            ) {
                items(favoriteItems) { item ->
                    FavoriteItemCard(
                        item = item,
                        onToggleFavorite = {
                            viewModel.toggleFavorite(item)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun FavoriteItemCard(
    item: com.example.playshelf.data.MediaListItem,
    onToggleFavorite: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (item.posterUrl != null) {
                    Image(
                        painter = rememberAsyncImagePainter(item.posterUrl),
                        contentDescription = item.title,
                        modifier = Modifier
                            .width(60.dp)
                            .height(90.dp)
                            .padding(end = 12.dp),
                        contentScale = ContentScale.Crop
                    )
                }
                
                Column {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium
                    )
                    if (item.year != null) {
                        Text(
                            text = item.year,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (item.rating != null) {
                        Text(
                            text = "⭐ ${item.rating}/10",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFFFA500)
                        )
                    }
                    Text(
                        text = when (item.type) {
                            com.example.playshelf.data.MediaType.FILM -> "Film"
                            com.example.playshelf.data.MediaType.SERIAL -> "Serial"
                            com.example.playshelf.data.MediaType.GRA -> "Gra"
                            com.example.playshelf.data.MediaType.MULTISEK -> "Multisek"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = "Usuń z ulubionych",
                    tint = Color.Red
                )
            }
        }
    }
}