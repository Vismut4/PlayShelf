package com.example.playshelf.pages

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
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
import coil.compose.AsyncImage
import com.example.playshelf.data.igdb.IgdbSearchResponse
import com.example.playshelf.data.tmdb.TmdbSearchResult
import com.example.playshelf.viewmodel.IgdbViewModel
import com.example.playshelf.viewmodel.TmdbViewModel

sealed class SearchResult {
    data class TmdbResult(val result: TmdbSearchResult) : SearchResult()
    data class IgdbResult(val result: IgdbSearchResponse) : SearchResult()
}

@Composable
fun SzukajPage(
    modifier: Modifier = Modifier,
    tmdbViewModel: TmdbViewModel = viewModel(),
    igdbViewModel: IgdbViewModel = viewModel()
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedApi by remember { mutableStateOf("all") }
    
    val tmdbResults by tmdbViewModel.searchResults.collectAsState()
    val igdbResults by igdbViewModel.searchResults.collectAsState()
    val tmdbIsLoading by tmdbViewModel.isLoading.collectAsState()
    val igdbIsLoading by igdbViewModel.isLoading.collectAsState()
    val tmdbError by tmdbViewModel.error.collectAsState()
    val igdbError by igdbViewModel.error.collectAsState()
    
    val isLoading = tmdbIsLoading || igdbIsLoading
    val error = tmdbError ?: igdbError
    
    val combinedResults = when (selectedApi) {
        "tmdb" -> tmdbResults.map { SearchResult.TmdbResult(it) }
        "igdb" -> igdbResults.map { SearchResult.IgdbResult(it) }
        else -> {
            val tmdb = tmdbResults.map { SearchResult.TmdbResult(it) }
            val igdb = igdbResults.map { SearchResult.IgdbResult(it) }
            tmdb + igdb
        }
    }
    
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Szukaj",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            modifier = Modifier.padding(16.dp)
        )
        
        // Search bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("Wyszukaj film, serial lub grę") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            singleLine = true,
            trailingIcon = {
                IconButton(onClick = {
                    when (selectedApi) {
                        "tmdb" -> tmdbViewModel.searchMulti(searchQuery)
                        "igdb" -> igdbViewModel.searchGames(searchQuery)
                        else -> {
                            tmdbViewModel.searchMulti(searchQuery)
                            igdbViewModel.searchGames(searchQuery)
                        }
                    }
                }) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Szukaj"
                    )
                }
            }
        )
        
        // API filter
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedApi == "all",
                onClick = { selectedApi = "all" },
                label = { Text("Wszystko") },
                modifier = Modifier.weight(1f)
            )
            FilterChip(
                selected = selectedApi == "tmdb",
                onClick = { selectedApi = "tmdb" },
                label = { Text("TMDB") },
                modifier = Modifier.weight(1f)
            )
            FilterChip(
                selected = selectedApi == "igdb",
                onClick = { selectedApi = "igdb" },
                label = { Text("IGDB") },
                modifier = Modifier.weight(1f)
            )
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        when {
            isLoading -> {
                CircularProgressIndicator(
                    modifier = Modifier.padding(32.dp)
                )
            }
            error != null -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Błąd: $error",
                        color = Color.Red,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { 
                        tmdbViewModel.clearError()
                        igdbViewModel.clearError()
                    }) {
                        Text("OK")
                    }
                }
            }
            combinedResults.isEmpty() && searchQuery.isNotEmpty() -> {
                Text(
                    text = "Brak wyników dla: $searchQuery",
                    fontSize = 16.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(16.dp)
                )
            }
            combinedResults.isEmpty() -> {
                Text(
                    text = "Wpisz frazę, aby wyszukać",
                    fontSize = 16.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(16.dp)
                )
            }
            else -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(combinedResults) { result ->
                        when (result) {
                            is SearchResult.TmdbResult -> SearchResultCard(result.result, "TMDB")
                            is SearchResult.IgdbResult -> IgdbResultCard(result.result, "IGDB")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SearchResultCard(result: TmdbSearchResult, source: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(280.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            AsyncImage(
                model = result.fullPosterUrl,
                contentDescription = result.displayTitle,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            )
            
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Text(
                    text = result.displayTitle,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    color = Color.Black
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$source - ${getMediaTypeText(result.mediaType)}",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
                result.voteAverage?.let {
                    Text(
                        text = "⭐ ${String.format("%.1f", it)}",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
                result.displayDate?.let { date ->
                    if (date.length >= 4) {
                        Text(
                            text = date.substring(0, 4),
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun IgdbResultCard(result: IgdbSearchResponse, source: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(280.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            AsyncImage(
                model = result.fullCoverUrl,
                contentDescription = result.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            )
            
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Text(
                    text = result.displayName,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    color = Color.Black
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = source,
                    fontSize = 11.sp,
                    color = Color.Gray
                )
                result.rating?.let {
                    Text(
                        text = "⭐ ${String.format("%.1f", it)}",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
                result.releaseYear?.let {
                    Text(
                        text = it,
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }
        }
    }
}

fun getMediaTypeText(mediaType: String?): String {
    return when (mediaType) {
        "movie" -> "Film"
        "tv" -> "Serial"
        else -> mediaType ?: "Inne"
    }
}
