package com.example.ucppam.data.repository

import com.example.ucppam.data.model.CardDto
import com.example.ucppam.data.remote.SupabaseRestApi

class CardRepository(private val restApi: SupabaseRestApi) {

    suspend fun getCards(
        query: String = "",
        supertype: String = "Semua",
        energyType: String = "Semua"
    ): Result<List<CardDto>> {
        return try {
            val cleanQuery = query.trim()
            val searchOr = if (cleanQuery.isNotEmpty()) {
                "(name.ilike.*$cleanQuery*,card_code.ilike.*$cleanQuery*,set_name.ilike.*$cleanQuery*)"
            } else {
                null
            }
            val supertypeFilter = if (supertype != "Semua") "eq.$supertype" else null
            val energyFilter = if (energyType != "Semua") "eq.$energyType" else null

            val response = restApi.getCards(
                searchOr = searchOr,
                supertypeFilter = supertypeFilter,
                energyFilter = energyFilter
            )
            if (response.isSuccessful) {
                Result.success(response.body().orEmpty())
            } else {
                Result.failure(Exception("Gagal memuat katalog kartu (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Kesalahan jaringan: ${e.localizedMessage}"))
        }
    }

    suspend fun createCard(card: CardDto): Result<CardDto> {
        return try {
            val response = restApi.createCard(card)
            val created = response.body()?.firstOrNull()
            if (response.isSuccessful && created != null) {
                Result.success(created)
            } else {
                Result.failure(Exception("Gagal menambah kartu (${response.code()}). Pastikan kode kartu unik & role Anda Admin."))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Kesalahan jaringan: ${e.localizedMessage}"))
        }
    }

    suspend fun updateCard(cardId: String, card: CardDto): Result<CardDto> {
        return try {
            val response = restApi.updateCard("eq.$cardId", card)
            val updated = response.body()?.firstOrNull()
            if (response.isSuccessful && updated != null) {
                Result.success(updated)
            } else {
                Result.failure(Exception("Gagal memperbarui kartu (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Kesalahan jaringan: ${e.localizedMessage}"))
        }
    }

    suspend fun deleteCard(cardId: String): Result<Unit> {
        return try {
            val response = restApi.deleteCard("eq.$cardId")
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Gagal menghapus kartu (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Kesalahan jaringan: ${e.localizedMessage}"))
        }
    }
}