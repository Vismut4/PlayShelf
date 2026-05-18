package com.example.playshelf.data.igdb

import com.google.gson.annotations.SerializedName

data class IgdbGame(
    @SerializedName("id")
    val id: Long,
    
    @SerializedName("name")
    val name: String?,
    
    @SerializedName("summary")
    val summary: String?,
    
    @SerializedName("cover")
    val cover: IgdbCover?,
    
    @SerializedName("first_release_date")
    val firstReleaseDate: Long?,
    
    @SerializedName("rating")
    val rating: Double?,
    
    @SerializedName("rating_count")
    val ratingCount: Int?,
    
    @SerializedName("genres")
    val genres: List<IgdbGenre>?,
    
    @SerializedName("platforms")
    val platforms: List<IgdbPlatform>?
) {
    val fullCoverUrl: String
        get() = if (cover != null) "https:${cover.url.replace("t_thumb", "t_cover_big")}" else ""
    
    val releaseYear: String?
        get() = firstReleaseDate?.let { 
            java.text.SimpleDateFormat("yyyy", java.util.Locale.getDefault()).format(java.util.Date(it * 1000))
        }
    
    val displayName: String
        get() = name ?: "Nieznana gra"
}

data class IgdbCover(
    @SerializedName("id")
    val id: Long,
    
    @SerializedName("url")
    val url: String
)

data class IgdbGenre(
    @SerializedName("id")
    val id: Long,
    
    @SerializedName("name")
    val name: String
)

data class IgdbPlatform(
    @SerializedName("id")
    val id: Long,
    
    @SerializedName("name")
    val name: String
)

data class IgdbSearchResponse(
    @SerializedName("id")
    val id: Long,
    
    @SerializedName("name")
    val name: String?,
    
    @SerializedName("cover")
    val cover: IgdbCover?,
    
    @SerializedName("first_release_date")
    val firstReleaseDate: Long?,
    
    @SerializedName("rating")
    val rating: Double?,
    
    @SerializedName("genres")
    val genres: List<IgdbGenre>?
) {
    val fullCoverUrl: String
        get() = if (cover != null) "https:${cover.url.replace("t_thumb", "t_cover_big")}" else ""
    
    val releaseYear: String?
        get() = firstReleaseDate?.let { 
            java.text.SimpleDateFormat("yyyy", java.util.Locale.getDefault()).format(java.util.Date(it * 1000))
        }
    
    val displayName: String
        get() = name ?: "Nieznana gra"
}
