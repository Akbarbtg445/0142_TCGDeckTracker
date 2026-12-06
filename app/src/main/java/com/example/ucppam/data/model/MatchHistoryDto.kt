package com.example.ucppam.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MatchHistoryDto(
    @SerialName("match_id") val matchId: String? = null,
    @SerialName("user_id") val userId: String,
    @SerialName("deck_id") val deckId: String,
    @SerialName("tournament_name") val tournamentName: String,
    @SerialName("opponent_deck") val opponentDeck: String,
    val result: String,
    val notes: String = "",
    @SerialName("played_at") val playedAt: String? = null
)