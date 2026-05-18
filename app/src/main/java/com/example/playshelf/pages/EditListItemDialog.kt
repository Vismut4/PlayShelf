package com.example.playshelf.pages

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.playshelf.data.MediaType

@Composable
fun EditListItemDialog(
    item: com.example.playshelf.data.MediaListItem,
    onDismiss: () -> Unit,
    onItemUpdated: (com.example.playshelf.data.MediaListItem) -> Unit
) {
    var title by remember { mutableStateOf(item.title) }
    var genre by remember { mutableStateOf(item.genre) }
    var selectedType by remember { mutableStateOf(item.type) }
    var isFavorite by remember { mutableStateOf(item.isFavorite) }
    var rating by remember { mutableStateOf(item.rating?.toString() ?: "") }
    var year by remember { mutableStateOf(item.year ?: "") }
    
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
                    text = "Edytuj element",
                    style = MaterialTheme.typography.headlineSmall
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Tytu\u0142") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                OutlinedTextField(
                    value = genre,
                    onValueChange = { genre = it },
                    label = { Text("Gatunek") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                OutlinedTextField(
                    value = year,
                    onValueChange = { year = it },
                    label = { Text("Rok") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                OutlinedTextField(
                    value = rating,
                    onValueChange = { 
                        if (it.isEmpty() || it.all { char -> char.isDigit() }) {
                            rating = it
                        }
                    },
                    label = { Text("Ocena (1-10)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Text(
                    text = "Typ:",
                    modifier = Modifier.align(Alignment.Start)
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    MediaType.values().forEach { type ->
                        FilterChip(
                            onClick = { selectedType = type },
                            label = { 
                                Text(
                                    when (type) {
                                        MediaType.FILM -> "Film"
                                        MediaType.SERIAL -> "Serial"
                                        MediaType.GRA -> "Gra"
                                        MediaType.MULTISEK -> "Multisek"
                                    }
                                )
                            },
                            selected = selectedType == type
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = isFavorite,
                        onCheckedChange = { isFavorite = it }
                    )
                    Text(
                        text = "Ulubione",
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
                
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
                        onClick = { 
                            if (title.isNotBlank() && genre.isNotBlank()) {
                                val ratingValue = rating.toIntOrNull()?.let { 
                                    if (it in 1..10) it else null 
                                }
                                val updatedItem = item.copy(
                                    title = title,
                                    genre = genre,
                                    type = selectedType,
                                    isFavorite = isFavorite,
                                    rating = ratingValue,
                                    year = year.takeIf { it.isNotBlank() }
                                )
                                onItemUpdated(updatedItem)
                            }
                        },
                        modifier = Modifier.weight(1f),
                        enabled = title.isNotBlank() && genre.isNotBlank()
                    ) {
                        Text("Zapisz")
                    }
                }
            }
        }
    }
}
