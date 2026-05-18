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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.rememberAsyncImagePainter
import com.example.playshelf.viewmodel.MediaListViewModel

@Composable
fun ViewListsScreen(
    viewModel: MediaListViewModel,
    onDismiss: () -> Unit
) {
    val lists by viewModel.allLists.collectAsStateWithLifecycle(initialValue = emptyList())
    val selectedList by viewModel.selectedList.collectAsStateWithLifecycle(initialValue = null)
    val listItems by viewModel.currentListItems.collectAsStateWithLifecycle(initialValue = emptyList())
    
    var showEditListDialog by remember { mutableStateOf(false) }
    var showAddItemDialog by remember { mutableStateOf(false) }
    var showEditItemDialog by remember { mutableStateOf(false) }
    var itemToEdit by remember { mutableStateOf<com.example.playshelf.data.MediaListItem?>(null) }
    
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
                .padding(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxSize()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (selectedList != null) "Lista: ${selectedList?.name}" else "Moje listy",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    
                    if (selectedList != null) {
                        IconButton(
                            onClick = { 
                                viewModel.clearSelectedList()
                            }
                        ) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Powrót do list")
                        }
                    } else {
                        Button(onClick = onDismiss) {
                            Text("Zamknij")
                        }
                    }
                }
                
                Divider(modifier = Modifier.padding(vertical = 8.dp))
                
                if (selectedList == null) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(lists) { list ->
                            ListCard(
                                list = list,
                                onEdit = { 
                                    viewModel.selectList(list)
                                },
                                onDelete = { 
                                    viewModel.deleteList(list)
                                },
                                onRename = { 
                                    showEditListDialog = true
                                }
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { showEditListDialog = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Edytuj nazw\u0119")
                        }
                        
                        Button(
                            onClick = { showAddItemDialog = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Dodaj element")
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(listItems) { item ->
                            ListItemCard(
                                item = item,
                                onEdit = { 
                                    itemToEdit = item
                                    showEditItemDialog = true
                                },
                                onDelete = { 
                                    viewModel.deleteListItem(item)
                                },
                                onToggleFavorite = { 
                                    viewModel.toggleFavorite(item)
                                },
                                onRatingChange = { rating ->
                                    viewModel.updateRating(item, rating)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
    
    if (showEditListDialog && selectedList != null) {
        EditListNameDialog(
            currentName = selectedList!!.name,
            onDismiss = { showEditListDialog = false },
            onNameChanged = { newName ->
                val updatedList = selectedList!!.copy(name = newName)
                viewModel.updateList(updatedList)
                showEditListDialog = false
            }
        )
    }
    
    if (showAddItemDialog && selectedList != null) {
        SearchItemDialog(
            onDismiss = { showAddItemDialog = false },
            onItemAdded = { title, genre, type, posterUrl, year, tmdbId ->
                viewModel.addListItem(
                    listId = selectedList!!.id,
                    title = title,
                    genre = genre,
                    type = type,
                    isFavorite = false,
                    posterUrl = posterUrl,
                    rating = null,
                    year = year,
                    tmdbId = tmdbId
                )
                showAddItemDialog = false
            }
        )
    }
    
    if (showEditItemDialog && itemToEdit != null) {
        EditListItemDialog(
            item = itemToEdit!!,
            onDismiss = { 
                showEditItemDialog = false
                itemToEdit = null
            },
            onItemUpdated = { updatedItem ->
                viewModel.updateListItem(updatedItem)
                showEditItemDialog = false
                itemToEdit = null
            }
        )
    }
}

@Composable
fun ListCard(
    list: com.example.playshelf.data.MediaList,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onRename: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = list.name,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Utworzono: ${java.text.SimpleDateFormat("dd.MM.yyyy", java.util.Locale.getDefault()).format(java.util.Date(list.createdAt))}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Row {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Info, contentDescription = "Pokaż")
                }
                IconButton(onClick = onRename) {
                    Icon(Icons.Default.Edit, contentDescription = "Edytuj")
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Usuń")
                }
            }
        }
    }
}

@Composable
fun ListItemCard(
    item: com.example.playshelf.data.MediaListItem,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggleFavorite: () -> Unit,
    onRatingChange: (Int) -> Unit
) {
    var showRatingDialog by remember { mutableStateOf(false) }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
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
                    
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Edytuj")
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Usuń")
                    }
                }
            }
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (item.year != null) {
                    Text(
                        text = item.year,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = { showRatingDialog = true },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Oceń",
                            tint = if (item.rating != null) Color(0xFFFFA500) else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    if (item.rating != null) {
                        Text(
                            text = "${item.rating}/10",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFFFA500)
                        )
                    }
                }
                
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = if (item.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = if (item.isFavorite) "Usuń z ulubionych" else "Dodaj do ulubionych",
                        tint = if (item.isFavorite) Color.Red else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
    
    if (showRatingDialog) {
        RatingDialog(
            currentRating = item.rating,
            onDismiss = { showRatingDialog = false },
            onRatingSelected = { rating ->
                onRatingChange(rating)
                showRatingDialog = false
            }
        )
    }
}

@Composable
fun RatingDialog(
    currentRating: Int?,
    onDismiss: () -> Unit,
    onRatingSelected: (Int) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Oceń",
                    style = MaterialTheme.typography.headlineSmall
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(10) { rating ->
                        val ratingValue = 10 - rating
                        FilterChip(
                            onClick = { onRatingSelected(ratingValue) },
                            label = { Text("$ratingValue/10") },
                            selected = currentRating == ratingValue,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Anuluj")
                }
            }
        }
    }
}

@Composable
fun EditListNameDialog(
    currentName: String,
    onDismiss: () -> Unit,
    onNameChanged: (String) -> Unit
) {
    var newName by remember { mutableStateOf(currentName) }
    
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Edytuj nazw\u0119 listy",
                    style = MaterialTheme.typography.headlineSmall
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text("Nowa nazwa") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Anuluj")
                    }
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    Button(
                        onClick = { onNameChanged(newName) },
                        modifier = Modifier.weight(1f),
                        enabled = newName.isNotBlank()
                    ) {
                        Text("Zapisz")
                    }
                }
            }
        }
    }
}
