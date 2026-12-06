package com.example.ucppam.data.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CardDto(
    @SerialName("card_id") val cardId: String? = null,
    @SerialName("card_code") val cardCode: String,
    val name: String,
    val supertype: String,
    @SerialName("energy_type") val energyType: String,
    @SerialName("set_name") val setName: String,
    val rarity: String,
    @SerialName("image_url") val imageUrl: String,
    @SerialName("created_at") val createdAt: String? = null
)