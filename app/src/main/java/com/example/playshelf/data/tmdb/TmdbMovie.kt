package com.example.playshelf.data.tmdb

import com.google.gson.annotations.SerializedName

data class TmdbMovie(
    @SerializedName("id")
    val id: Int,
    
    @SerializedName("title")
    val title: String,
    
    @SerializedName("overview")
    val overview: String?,
    
    @SerializedName("poster_path")
    val posterPath: String?,
    
    @SerializedName("backdrop_path")
    val backdropPath: String?,
    
    @SerializedName("release_date")
    val releaseDate: String?,
    
    @SerializedName("vote_average")
    val voteAverage: Double,
    
    @SerializedName("vote_count")
    val voteCount: Int,
    
    @SerializedName("popularity")
    val popularity: Double,
    
    @SerializedName("genre_ids")
    val genreIds: List<Int>?,
    
    @SerializedName("adult")
    val adult: Boolean = false,
    
    @SerializedName("original_language")
    val originalLanguage: String?,
    
    @SerializedName("original_title")
    val originalTitle: String?
) {
    val fullPosterUrl: String
        get() = if (posterPath != null) "https://image.tmdb.org/t/p/w500$posterPath" else ""
    
    val fullBackdropUrl: String
        get() = if (backdropPath != null) "https://image.tmdb.org/t/p/w780$backdropPath" else ""
}

data class TmdbTvShow(
    @SerializedName("id")
    val id: Int,
    
    @SerializedName("name")
    val name: String,
    
    @SerializedName("overview")
    val overview: String?,
    
    @SerializedName("poster_path")
    val posterPath: String?,
    
    @SerializedName("backdrop_path")
    val backdropPath: String?,
    
    @SerializedName("first_air_date")
    val firstAirDate: String?,
    
    @SerializedName("vote_average")
    val voteAverage: Double,
    
    @SerializedName("vote_count")
    val voteCount: Int,
    
    @SerializedName("popularity")
    val popularity: Double,
    
    @SerializedName("genre_ids")
    val genreIds: List<Int>?,
    
    @SerializedName("original_language")
    val originalLanguage: String?,
    
    @SerializedName("original_name")
    val originalName: String?
) {
    val fullPosterUrl: String
        get() = if (posterPath != null) "https://image.tmdb.org/t/p/w500$posterPath" else ""
    
    val fullBackdropUrl: String
        get() = if (backdropPath != null) "https://image.tmdb.org/t/p/w780$backdropPath" else ""
}

data class TmdbSearchResponse(
    @SerializedName("page")
    val page: Int,
    
    @SerializedName("results")
    val results: List<TmdbSearchResult>,
    
    @SerializedName("total_pages")
    val totalPages: Int,
    
    @SerializedName("total_results")
    val totalResults: Int
)

data class TmdbSearchResult(
    @SerializedName("id")
    val id: Int,
    
    @SerializedName("media_type")
    val mediaType: String?,
    
    @SerializedName("title")
    val title: String?,
    
    @SerializedName("name")
    val name: String?,
    
    @SerializedName("overview")
    val overview: String?,
    
    @SerializedName("poster_path")
    val posterPath: String?,
    
    @SerializedName("backdrop_path")
    val backdropPath: String?,
    
    @SerializedName("release_date")
    val releaseDate: String?,
    
    @SerializedName("first_air_date")
    val firstAirDate: String?,
    
    @SerializedName("vote_average")
    val voteAverage: Double?,
    
    @SerializedName("popularity")
    val popularity: Double?,
    
    @SerializedName("genre_ids")
    val genreIds: List<Int>?,
    
    @SerializedName("adult")
    val adult: Boolean = false,
    
    @SerializedName("original_language")
    val originalLanguage: String?
) {
    val displayTitle: String
        get() = title ?: name ?: ""
    
    val displayDate: String?
        get() = releaseDate ?: firstAirDate
    
    val fullPosterUrl: String
        get() = if (posterPath != null) "https://image.tmdb.org/t/p/w500$posterPath" else ""
    
    val fullBackdropUrl: String
        get() = if (backdropPath != null) "https://image.tmdb.org/t/p/w780$backdropPath" else ""
}

data class TmdbPopularResponse(
    @SerializedName("page")
    val page: Int,
    
    @SerializedName("results")
    val results: List<TmdbMovie>,
    
    @SerializedName("total_pages")
    val totalPages: Int,
    
    @SerializedName("total_results")
    val totalResults: Int
)
