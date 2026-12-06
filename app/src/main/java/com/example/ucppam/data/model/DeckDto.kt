package com.example.ucppam.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DeckCardItem(
    @SerialName("card_id") val cardId: String,
    @SerialName("card_code") val cardCode: String,
    val name: String,
    val supertype: String,
    @SerialName("image_url") val imageUrl: String,
    val quantity: Int
)

@Serializable
data class DeckDto(
    @SerialName("deck_id") val deckId: String? = null,
    @SerialName("user_id") val userId: String,
    @SerialName("deck_name") val deckName: String,
    val format: String,
    @SerialName("cover_image_uri") val coverImageUri: String? = null,
    @SerialName("cards_composition") val cardsComposition: List<DeckCardItem> = emptyList(),
    @SerialName("updated_at") val updatedAt: String? = null
) {
    val totalCards: Int
        get() = cardsComposition.sumOf { it.quantity }
}