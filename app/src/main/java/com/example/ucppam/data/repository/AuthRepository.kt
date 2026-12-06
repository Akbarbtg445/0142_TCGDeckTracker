package com.example.ucppam.data.repository

import com.example.ucppam.data.local.TokenManager
import com.example.ucppam.data.model.*
import com.example.ucppam.data.remote.SupabaseAuthApi
import com.example.ucppam.data.remote.SupabaseRestApi

class AuthRepository(
    private val authApi: SupabaseAuthApi,
    private val restApi: SupabaseRestApi,
    private val tokenManager: TokenManager
) {
    suspend fun login(email: String, password: String): Result<UserDto> {
        return try {
            val response = authApi.login(request = LoginRequest(email.trim(), password))
            if (!response.isSuccessful || response.body() == null) {
                return Result.failure(Exception("Email atau kata sandi salah (${response.code()})"))
            }
            val authBody = response.body()!!
            val userId = authBody.user.id

            tokenManager.saveSession(
                accessToken = authBody.accessToken,
                refreshToken = authBody.refreshToken,
                userId = userId,
                role = "player",
                username = email.substringBefore("@"),
                email = email.trim()
            )

            val profileRes = restApi.getUserById("eq.$userId")
            val profile = profileRes.body()?.firstOrNull() ?: UserDto(
                userId = userId,
                username = email.substringBefore("@"),
                email = email.trim(),
                role = "player"
            )

            tokenManager.saveSession(
                accessToken = authBody.accessToken,
                refreshToken = authBody.refreshToken,
                userId = profile.userId,
                role = profile.role,
                username = profile.username,
                email = profile.email
            )
            Result.success(profile)
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun register(username: String, email: String, password: String): Result<String> {
        return try {
            val req = RegisterRequest(
                email = email.trim(),
                password = password,
                data = UserMetadataRequest(username = username.trim(), role = "player")
            )
            val response = authApi.register(req)
            if (response.isSuccessful) {
                Result.success("Registrasi berhasil! Silakan masuk dengan akun Anda.")
            } else {
                Result.failure(Exception("Registrasi gagal (${response.code()}): Email mungkin sudah terdaftar."))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun getCurrentProfile(): Result<UserDto> {
        val userId = tokenManager.getUserId() ?: return Result.failure(Exception("Sesi tidak ditemukan"))
        return try {
            val res = restApi.getUserById("eq.$userId")
            val user = res.body()?.firstOrNull()
            if (res.isSuccessful && user != null) {
                tokenManager.updateUsername(user.username)
                Result.success(user)
            } else {
                Result.failure(Exception("Gagal memuat profil pengguna"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateUsername(newUsername: String): Result<UserDto> {
        val userId = tokenManager.getUserId() ?: return Result.failure(Exception("Sesi tidak ditemukan"))
        return try {
            val res = restApi.updateUser("eq.$userId", UserUpdateRequest(newUsername.trim()))
            val updated = res.body()?.firstOrNull()
            if (res.isSuccessful && updated != null) {
                tokenManager.updateUsername(updated.username)
                Result.success(updated)
            } else {
                Result.failure(Exception("Gagal memperbarui username"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun searchUsers(query: String): Result<List<UserDto>> {
        return try {
            val filter = if (query.isBlank()) "ilike.*" else "ilike.*${query.trim()}*"
            val res = restApi.searchUsers(filter)
            if (res.isSuccessful) Result.success(res.body().orEmpty())
            else Result.failure(Exception("Gagal mencari pemain"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteAccount(): Result<Unit> {
        val userId = tokenManager.getUserId() ?: return Result.failure(Exception("Sesi tidak ditemukan"))
        return try {
            val res = restApi.deleteUser("eq.$userId")
            if (res.isSuccessful) {
                tokenManager.clearSession()
                Result.success(Unit)
            } else {
                Result.failure(Exception("Gagal menghapus akun"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun logout() = tokenManager.clearSession()
    fun isLoggedIn(): Boolean = tokenManager.isLoggedIn()
    fun getSavedRole(): String = tokenManager.getRole()
}