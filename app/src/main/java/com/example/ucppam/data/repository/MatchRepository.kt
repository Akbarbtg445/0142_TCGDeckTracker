package com.example.ucppam.data.repository

import com.example.ucppam.data.local.TokenManager
import com.example.ucppam.data.model.MatchHistoryDto
import com.example.ucppam.data.remote.SupabaseRestApi

class MatchRepository(
    private val restApi: SupabaseRestApi,
    private val tokenManager: TokenManager
) {
    suspend fun getMatches(query: String = "", resultFilter: String = "Semua"): Result<List<MatchHistoryDto>> {
        val userId = tokenManager.getUserId() ?: return Result.failure(Exception("Sesi pengguna tidak ditemukan"))
        return try {
            val cleanQuery = query.trim()
            val searchOr = if (cleanQuery.isNotEmpty()) {
                "(tournament_name.ilike.*$cleanQuery*,opponent_deck.ilike.*$cleanQuery*)"
            } else {
                null
            }
            val filterRes = if (resultFilter != "Semua") "eq.$resultFilter" else null

            val response = restApi.getMatches(
                userIdFilter = "eq.$userId",
                searchOr = searchOr,
                resultFilter = filterRes
            )
            if (response.isSuccessful) {
                Result.success(response.body().orEmpty())
            } else {
                Result.failure(Exception("Gagal memuat riwayat turnamen (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Kesalahan jaringan: ${e.localizedMessage}"))
        }
    }

    suspend fun createMatch(match: MatchHistoryDto): Result<MatchHistoryDto> {
        val userId = tokenManager.getUserId() ?: return Result.failure(Exception("Sesi pengguna tidak ditemukan"))
        return try {
            val response = restApi.createMatch(match.copy(userId = userId))
            val created = response.body()?.firstOrNull()
            if (response.isSuccessful && created != null) {
                Result.success(created)
            } else {
                Result.failure(Exception("Gagal mencatat pertandingan (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Kesalahan jaringan: ${e.localizedMessage}"))
        }
    }

    suspend fun updateMatch(matchId: String, match: MatchHistoryDto): Result<MatchHistoryDto> {
        val userId = tokenManager.getUserId() ?: return Result.failure(Exception("Sesi pengguna tidak ditemukan"))
        return try {
            val response = restApi.updateMatch("eq.$matchId", match.copy(userId = userId))
            val updated = response.body()?.firstOrNull()
            if (response.isSuccessful && updated != null) {
                Result.success(updated)
            } else {
                Result.failure(Exception("Gagal memperbarui catatan pertandingan (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Kesalahan jaringan: ${e.localizedMessage}"))
        }
    }

    suspend fun deleteMatch(matchId: String): Result<Unit> {
        return try {
            val response = restApi.deleteMatch("eq.$matchId")
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Gagal menghapus riwayat pertandingan (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Kesalahan jaringan: ${e.localizedMessage}"))
        }
    }
}