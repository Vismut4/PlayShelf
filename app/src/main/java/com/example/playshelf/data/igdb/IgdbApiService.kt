package com.example.playshelf.data.igdb

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.Header
import retrofit2.http.POST

interface IgdbApiService {

    @POST("games")
    suspend fun getPopularGames(
        @Header("Client-ID") clientId: String,
        @Header("Authorization") authorization: String,
        @Header("Content-Type") contentType: String = "text/plain",
        @Body body: String
    ): Response<List<IgdbGame>>

    @POST("games")
    suspend fun searchGames(
        @Header("Client-ID") clientId: String,
        @Header("Authorization") authorization: String,
        @Header("Content-Type") contentType: String = "text/plain",
        @Body body: String
    ): Response<List<IgdbSearchResponse>>
}

interface IgdbAuthService {
    
    @FormUrlEncoded
    @POST("oauth2/token")
    suspend fun getAccessToken(
        @Field("client_id") clientId: String,
        @Field("client_secret") clientSecret: String,
        @Field("grant_type") grantType: String = "client_credentials"
    ): Response<IgdbAuthResponse>
}

data class IgdbAuthResponse(
    val access_token: String,
    val expires_in: Long,
    val token_type: String
)
