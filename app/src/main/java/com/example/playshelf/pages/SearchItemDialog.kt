package com.example.playshelf.pages

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.rememberAsyncImagePainter
import com.example.playshelf.data.MediaType
import com.example.playshelf.data.igdb.IgdbSearchResponse
import com.example.playshelf.data.tmdb.TmdbSearchResult
import com.example.playshelf.viewmodel.IgdbViewModel
import com.example.playshelf.viewmodel.TmdbViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

sealed class SearchDialogResult {
    data class TmdbResult(val result: TmdbSearchResult) : SearchDialogResult()
    data class IgdbResult(val result: IgdbSearchResponse) : SearchDialogResult()
}

@Composable
fun SearchItemDialog(
    onDismiss: () -> Unit,
    onItemAdded: (String, String, MediaType, String?, String?, Int?) -> Unit
) {
    var title by remember { mutableStateOf(TextFieldValue("")) }
    var genre by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(MediaType.FILM) }
    var year by remember { mutableStateOf("") }
    
    val tmdbViewModel: TmdbViewModel = viewModel()
    val igdbViewModel: IgdbViewModel = viewModel()
    
    val tmdbResults by tmdbViewModel.searchResults.collectAsState()
    val igdbResults by igdbViewModel.searchResults.collectAsState()
    val tmdbIsLoading by tmdbViewModel.isLoading.collectAsState()
    val igdbIsLoading by igdbViewModel.isLoading.collectAsState()
    
    val isLoading = tmdbIsLoading || igdbIsLoading
    
    val searchResults = when (selectedType) {
        MediaType.GRA -> igdbResults.map { SearchDialogResult.IgdbResult(it) }
        else -> tmdbResults.map { SearchDialogResult.TmdbResult(it) }
    }
    
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(12.dp)
                    .fillMaxSize()
            ) {
                Text(
                    text = "Szukaj filmu/serialu/gry",
                    style = MaterialTheme.typography.headlineSmall
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Tytuł") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                OutlinedTextField(
                    value = genre,
                    onValueChange = { genre = it },
                    label = { Text("Gatunek (opcjonalnie)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                OutlinedTextField(
                    value = year,
                    onValueChange = { year = it },
                    label = { Text("Rok (opcjonalnie)") },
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
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Button(
                    onClick = {
                        val yearInt = year.toIntOrNull()
                        when (selectedType) {
                            MediaType.FILM -> tmdbViewModel.searchMovies(title.text, year = yearInt, withGenres = genre.takeIf { it.isNotBlank() })
                            MediaType.SERIAL -> tmdbViewModel.searchTvShows(title.text, firstAirDateYear = yearInt, withGenres = genre.takeIf { it.isNotBlank() })
                            MediaType.GRA -> igdbViewModel.searchGames(title.text)
                            MediaType.MULTISEK -> tmdbViewModel.searchMulti(title.text)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = title.text.isNotBlank()
                ) {
                    Text("Szukaj")
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                if (isLoading) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else if (searchResults.isEmpty()) {
                    Text(
                        text = "Wpisz tytuł i kliknij Szukaj",
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        contentPadding = PaddingValues(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(searchResults) { result ->
                            when (result) {
                                is SearchDialogResult.TmdbResult -> {
                                    SearchResultItem(
                                        result = result.result,
                                        onClick = {
                                            val mediaType = when (result.result.mediaType) {
                                                "movie" -> MediaType.FILM
                                                "tv" -> MediaType.SERIAL
                                                else -> selectedType
                                            }
                                            val releaseYear = result.result.displayDate?.take(4)
                                            onItemAdded(
                                                result.result.displayTitle,
                                                genre.takeIf { it.isNotBlank() } ?: "Nieznany",
                                                mediaType,
                                                result.result.fullPosterUrl,
                                                releaseYear,
                                                result.result.id
                                            )
                                            onDismiss()
                                        }
                                    )
                                }
                                is SearchDialogResult.IgdbResult -> {
                                    IgdbSearchResultItem(
                                        result = result.result,
                                        onClick = {
                                            onItemAdded(
                                                result.result.displayName,
                                                genre.takeIf { it.isNotBlank() } ?: "Nieznany",
                                                MediaType.GRA,
                                                result.result.fullCoverUrl,
                                                result.result.releaseYear,
                                                result.result.id.toInt()
                                            )
                                            onDismiss()
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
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
fun SearchResultItem(
    result: TmdbSearchResult,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(2f / 3f)
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box {
            if (result.posterPath != null) {
                Image(
                    painter = rememberAsyncImagePainter(result.fullPosterUrl),
                    contentDescription = result.displayTitle,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = result.displayTitle,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(4.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun IgdbSearchResultItem(
    result: IgdbSearchResponse,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(2f / 3f)
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box {
            if (result.cover != null) {
                Image(
                    painter = rememberAsyncImagePainter(result.fullCoverUrl),
                    contentDescription = result.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = result.displayName,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(4.dp)
                    )
                }
            }
        }
    }
}
