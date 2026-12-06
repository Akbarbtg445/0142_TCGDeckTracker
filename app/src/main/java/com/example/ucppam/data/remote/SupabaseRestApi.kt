package com.example.ucppam.data.remote

import com.example.ucppam.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface SupabaseRestApi {

    // --- USERS (CRUDS) ---
    @GET("rest/v1/users")
    suspend fun getUserById(
        @Query("user_id") userIdFilter: String,
        @Query("select") select: String = "*"
    ): Response<List<UserDto>>

    @GET("rest/v1/users")
    suspend fun searchUsers(
        @Query("username") usernameFilter: String,
        @Query("select") select: String = "*"
    ): Response<List<UserDto>>

    @Headers("Prefer: return=representation")
    @PATCH("rest/v1/users")
    suspend fun updateUser(
        @Query("user_id") userIdFilter: String,
        @Body body: UserUpdateRequest
    ): Response<List<UserDto>>

    @DELETE("rest/v1/users")
    suspend fun deleteUser(@Query("user_id") userIdFilter: String): Response<Unit>

    // --- CARDS (CRUDS) ---
    @GET("rest/v1/cards")
    suspend fun getCards(
        @Query("select") select: String = "*",
        @Query("order") order: String = "created_at.desc",
        @Query("or") searchOr: String? = null,
        @Query("supertype") supertypeFilter: String? = null,
        @Query("energy_type") energyFilter: String? = null
    ): Response<List<CardDto>>

    @Headers("Prefer: return=representation")
    @POST("rest/v1/cards")
    suspend fun createCard(@Body card: CardDto): Response<List<CardDto>>

    @Headers("Prefer: return=representation")
    @PATCH("rest/v1/cards")
    suspend fun updateCard(
        @Query("card_id") cardIdFilter: String,
        @Body card: CardDto
    ): Response<List<CardDto>>

    @DELETE("rest/v1/cards")
    suspend fun deleteCard(@Query("card_id") cardIdFilter: String): Response<Unit>

    // --- DECKS (CRUDS) ---
    @GET("rest/v1/decks")
    suspend fun getDecks(
        @Query("user_id") userIdFilter: String,
        @Query("deck_name") nameFilter: String? = null,
        @Query("order") order: String = "updated_at.desc"
    ): Response<List<DeckDto>>

    @Headers("Prefer: return=representation")
    @POST("rest/v1/decks")
    suspend fun createDeck(@Body deck: DeckDto): Response<List<DeckDto>>

    @Headers("Prefer: return=representation")
    @PATCH("rest/v1/decks")
    suspend fun updateDeck(
        @Query("deck_id") deckIdFilter: String,
        @Body deck: DeckDto
    ): Response<List<DeckDto>>

    @DELETE("rest/v1/decks")
    suspend fun deleteDeck(@Query("deck_id") deckIdFilter: String): Response<Unit>

    // --- MATCH_HISTORY (CRUDS) ---
    @GET("rest/v1/match_history")
    suspend fun getMatches(
        @Query("user_id") userIdFilter: String,
        @Query("or") searchOr: String? = null,
        @Query("result") resultFilter: String? = null,
        @Query("order") order: String = "played_at.desc"
    ): Response<List<MatchHistoryDto>>

    @Headers("Prefer: return=representation")
    @POST("rest/v1/match_history")
    suspend fun createMatch(@Body match: MatchHistoryDto): Response<List<MatchHistoryDto>>

    @Headers("Prefer: return=representation")
    @PATCH("rest/v1/match_history")
    suspend fun updateMatch(
        @Query("match_id") matchIdFilter: String,
        @Body match: MatchHistoryDto
    ): Response<List<MatchHistoryDto>>

    @DELETE("rest/v1/match_history")
    suspend fun deleteMatch(@Query("match_id") matchIdFilter: String): Response<Unit>
}