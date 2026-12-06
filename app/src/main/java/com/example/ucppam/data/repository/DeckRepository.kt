package com.example.ucppam.data.repository

import com.example.ucppam.data.local.TokenManager
import com.example.ucppam.data.model.DeckDto
import com.example.ucppam.data.remote.SupabaseRestApi

class DeckRepository(
    private val restApi: SupabaseRestApi,
    private val tokenManager: TokenManager
) {
    suspend fun getMyDecks(query: String = ""): Result<List<DeckDto>> {
        val userId = tokenManager.getUserId() ?: return Result.failure(Exception("Sesi pengguna tidak ditemukan"))
        return try {
            val nameFilter = if (query.isNotBlank()) "ilike.*${query.trim()}*" else null
            val response = restApi.getDecks(
                userIdFilter = "eq.$userId",
                nameFilter = nameFilter
            )
            if (response.isSuccessful) {
                Result.success(response.body().orEmpty())
            } else {
                Result.failure(Exception("Gagal memuat daftar deck (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Kesalahan jaringan: ${e.localizedMessage}"))
        }
    }

    suspend fun createDeck(deck: DeckDto): Result<DeckDto> {
        val userId = tokenManager.getUserId() ?: return Result.failure(Exception("Sesi pengguna tidak ditemukan"))
        return try {
            val payload = deck.copy(userId = userId)
            val response = restApi.createDeck(payload)
            val created = response.body()?.firstOrNull()
            if (response.isSuccessful && created != null) {
                Result.success(created)
            } else {
                Result.failure(Exception("Gagal menyimpan deck baru (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Kesalahan jaringan: ${e.localizedMessage}"))
        }
    }

    suspend fun updateDeck(deckId: String, deck: DeckDto): Result<DeckDto> {
        val userId = tokenManager.getUserId() ?: return Result.failure(Exception("Sesi pengguna tidak ditemukan"))
        return try {
            val payload = deck.copy(userId = userId)
            val response = restApi.updateDeck("eq.$deckId", payload)
            val updated = response.body()?.firstOrNull()
            if (response.isSuccessful && updated != null) {
                Result.success(updated)
            } else {
                Result.failure(Exception("Gagal memperbarui deck (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Kesalahan jaringan: ${e.localizedMessage}"))
        }
    }

    suspend fun deleteDeck(deckId: String): Result<Unit> {
        return try {
            val response = restApi.deleteDeck("eq.$deckId")
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Gagal menghapus deck (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Kesalahan jaringan: ${e.localizedMessage}"))
        }
    }
}