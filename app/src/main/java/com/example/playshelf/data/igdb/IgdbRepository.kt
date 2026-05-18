package com.example.playshelf.data.igdb

import com.example.playshelf.BuildConfig
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.Response
import java.util.concurrent.TimeUnit

class IgdbRepository {
    
    private val gson = Gson()
    
    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()
    
    private val igdbAuthService: IgdbAuthService by lazy {
        Retrofit.Builder()
            .baseUrl("https://id.twitch.tv/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(IgdbAuthService::class.java)
    }
    
    private var cachedAccessToken: String? = null
    
    private suspend fun getAccessToken(): Result<String> {
        if (cachedAccessToken != null) {
            return Result.success(cachedAccessToken!!)
        }
        
        return try {
            val clientId = BuildConfig.IGDB_CLIENT_ID
            val clientSecret = BuildConfig.IGDB_CLIENT_SECRET
            
            android.util.Log.d("IGDB", "Client ID: ${clientId.take(10)}...")
            android.util.Log.d("IGDB", "Client Secret: ${clientSecret.take(10)}...")
            
            val response = igdbAuthService.getAccessToken(
                clientId = clientId,
                clientSecret = clientSecret,
                grantType = "client_credentials"
            )
            
            android.util.Log.d("IGDB", "Auth Response code: ${response.code()}, Message: ${response.message()}")
            
            if (response.isSuccessful && response.body() != null) {
                cachedAccessToken = response.body()!!.access_token
                android.util.Log.d("IGDB", "Access token obtained successfully")
                Result.success(cachedAccessToken!!)
            } else {
                val errorBody = response.errorBody()?.string()
                android.util.Log.e("IGDB", "Auth Error: ${response.code()} - ${response.message()}, Body: $errorBody")
                Result.failure(Exception("Auth Error: ${response.code()} - ${response.message()}"))
            }
        } catch (e: Exception) {
            android.util.Log.e("IGDB", "Auth Error: ${e.message}", e)
            Result.failure(e)
        }
    }
    
    suspend fun getPopularGames(limit: Int = 100): Result<List<IgdbGame>> {
        return withContext(Dispatchers.IO) {
            try {
                val authResult = getAccessToken()
                if (authResult.isFailure) {
                    return@withContext authResult.map { emptyList() }
                }
                
                val accessToken = authResult.getOrNull()!!
                val clientId = BuildConfig.IGDB_CLIENT_ID
                
                // Query for popular games with cover, rating, and genres
                val query = """
                    fields name, cover.url, first_release_date, rating, rating_count, genres.name, platforms.name;
                    sort rating_count desc;
                    limit $limit;
                """.trimIndent()
                
                val request = Request.Builder()
                    .url("https://api.igdb.com/v4/games")
                    .addHeader("Client-ID", clientId)
                    .addHeader("Authorization", "Bearer $accessToken")
                    .post(query.toRequestBody("text/plain".toMediaType()))
                    .build()
                
                val response = okHttpClient.newCall(request).execute()
                
                android.util.Log.d("IGDB", "Response code: ${response.code}, Message: ${response.message}")
                
                if (response.isSuccessful && response.body != null) {
                    val responseBody = response.body?.string() ?: ""
                    android.util.Log.d("IGDB", "Raw response: $responseBody")
                    
                    val games = gson.fromJson(responseBody, Array<IgdbGame>::class.java).toList()
                    android.util.Log.d("IGDB", "Received ${games.size} games")
                    android.util.Log.d("IGDB", "First game name: ${games.firstOrNull()?.name}")
                    android.util.Log.d("IGDB", "First game raw: ${games.firstOrNull()}")
                    // Filter out games with null names on client side
                    val filteredGames = games.filter { it.name != null }
                    android.util.Log.d("IGDB", "Filtered to ${filteredGames.size} games with names")
                    Result.success(filteredGames)
                } else {
                    Result.failure(Exception("API Error: ${response.code} - ${response.message}"))
                }
            } catch (e: Exception) {
                android.util.Log.e("IGDB", "Error: ${e.message}", e)
                Result.failure(e)
            }
        }
    }
    
    suspend fun searchGames(query: String, limit: Int = 20): Result<List<IgdbSearchResponse>> {
        if (query.isBlank()) {
            return Result.success(emptyList())
        }
        
        return withContext(Dispatchers.IO) {
            try {
                val authResult = getAccessToken()
                if (authResult.isFailure) {
                    return@withContext authResult.map { emptyList() }
                }
                
                val accessToken = authResult.getOrNull()!!
                val clientId = BuildConfig.IGDB_CLIENT_ID
                
                // Search query
                val searchQuery = """
                    fields name, cover.url, first_release_date, rating, genres.name;
                    search "$query";
                    limit $limit;
                """.trimIndent()
                
                val request = Request.Builder()
                    .url("https://api.igdb.com/v4/games")
                    .addHeader("Client-ID", clientId)
                    .addHeader("Authorization", "Bearer $accessToken")
                    .post(searchQuery.toRequestBody("text/plain".toMediaType()))
                    .build()
                
                val response = okHttpClient.newCall(request).execute()
                
                if (response.isSuccessful && response.body != null) {
                    val responseBody = response.body?.string() ?: ""
                    android.util.Log.d("IGDB", "Search raw response: $responseBody")
                    
                    val results = gson.fromJson(responseBody, Array<IgdbSearchResponse>::class.java).toList()
                    android.util.Log.d("IGDB", "Search received ${results.size} results")
                    android.util.Log.d("IGDB", "First result name: ${results.firstOrNull()?.name}")
                    // Filter out results with null names on client side
                    val filteredResults = results.filter { it.name != null }
                    android.util.Log.d("IGDB", "Filtered to ${filteredResults.size} results with names")
                    Result.success(filteredResults)
                } else {
                    Result.failure(Exception("API Error: ${response.code} - ${response.message}"))
                }
            } catch (e: Exception) {
                android.util.Log.e("IGDB", "Error: ${e.message}", e)
                Result.failure(e)
            }
        }
    }
}
