package com.example.playshelf.data.tmdb

import com.example.playshelf.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class TmdbRepository {
    
    private val tmdbApiService: TmdbApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.themoviedb.org/3/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TmdbApiService::class.java)
    }
    
    suspend fun getPopularMovies(page: Int = 1): Result<TmdbPopularResponse> {
        return try {
            val apiKey = BuildConfig.TMDB_API_KEY
            android.util.Log.d("TMDB", "API Key length: ${apiKey.length}, Key: ${apiKey.take(10)}...")
            val response = tmdbApiService.getPopularMovies(
                apiKey = apiKey,
                page = page
            )
            android.util.Log.d("TMDB", "Response code: ${response.code()}, Message: ${response.message()}")
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("API Error: ${response.code()} - ${response.message()}"))
            }
        } catch (e: Exception) {
            android.util.Log.e("TMDB", "Error: ${e.message}", e)
            Result.failure(e)
        }
    }
    
    suspend fun searchMulti(query: String, page: Int = 1): Result<TmdbSearchResponse> {
        return try {
            val response = tmdbApiService.searchMulti(
                apiKey = BuildConfig.TMDB_API_KEY,
                query = query,
                page = page
            )
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("API Error: ${response.code()} - ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun searchMovies(query: String, page: Int = 1, year: Int? = null, withGenres: String? = null): Result<TmdbPopularResponse> {
        return try {
            val response = tmdbApiService.searchMovies(
                apiKey = BuildConfig.TMDB_API_KEY,
                query = query,
                page = page,
                year = year,
                withGenres = withGenres
            )
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("API Error: ${response.code()} - ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun searchTvShows(query: String, page: Int = 1, firstAirDateYear: Int? = null, withGenres: String? = null): Result<TmdbSearchResponse> {
        return try {
            val response = tmdbApiService.searchTvShows(
                apiKey = BuildConfig.TMDB_API_KEY,
                query = query,
                page = page,
                firstAirDateYear = firstAirDateYear,
                withGenres = withGenres
            )
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("API Error: ${response.code()} - ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
