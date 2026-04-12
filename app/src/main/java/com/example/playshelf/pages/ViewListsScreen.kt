package com.example.playshelf.pages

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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import com.example.playshelf.viewmodel.MediaListViewModel

@Composable
fun ViewListsScreen(
    viewModel: MediaListViewModel,
    onDismiss: () -> Unit
) {
    val lists by viewModel.allLists.observeAsState(emptyList())
    val selectedList by viewModel.selectedList.observeAsState(null)
    val listItems by viewModel.currentListItems.observeAsState(emptyList())
    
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
        AddItemDialog(
            onDismiss = { showAddItemDialog = false },
            onItemAdded = { title, genre, type, isFavorite ->
                viewModel.addListItem(
                    listId = selectedList!!.id,
                    title = title,
                    genre = genre,
                    type = type,
                    isFavorite = isFavorite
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
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "${item.genre} - ${when (item.type) {
                        com.example.playshelf.data.MediaType.FILM -> "Film"
                        com.example.playshelf.data.MediaType.SERIAL -> "Serial"
                        com.example.playshelf.data.MediaType.GRA -> "Gra"
                        com.example.playshelf.data.MediaType.MULTISEK -> "Mult"
                    }}",
                    style = MaterialTheme.typography.bodyMedium
                )
                if (item.isFavorite) {
                    Text(
                        text = "❤️ Ulubione",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
            
            Row {
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (item.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = if (item.isFavorite) "Usuń z ulubionych" else "Dodaj do ulubionych",
                        tint = if (item.isFavorite) Color.Red else MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(onClick = onEdit) {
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
