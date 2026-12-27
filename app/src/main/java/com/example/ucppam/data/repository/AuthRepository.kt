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
        val cleanEmail = email.trim()
        if (cleanEmail.isEmpty() || password.isEmpty()) {
            return Result.failure(Exception("Email dan kata sandi wajib diisi."))
        }

        return try {
            val response = authApi.login(request = LoginRequest(cleanEmail, password))
            if (!response.isSuccessful) {
                val errorBody = response.errorBody()?.string().orEmpty()
                val message = when {
                    errorBody.contains("email_not_confirmed", ignoreCase = true) ->
                        "Email belum dikonfirmasi di Supabase. Konfirmasi akun terlebih dahulu."
                    errorBody.contains("invalid_credentials", ignoreCase = true) ->
                        "Email atau kata sandi salah."
                    response.code() == 429 || errorBody.contains("rate_limit", ignoreCase = true) ->
                        "Terlalu banyak percobaan login. Tunggu sebentar lalu coba lagi."
                    else ->
                        "Login gagal (${response.code()}): ${errorBody.ifBlank { response.message() }}"
                }
                return Result.failure(Exception(message))
            }

            val authBody = response.body()
                ?: return Result.failure(Exception("Respons login dari server kosong."))
            val userId = authBody.user.id

            // Simpan token sementara agar interceptor mengirim Authorization Bearer saat getUserById
            tokenManager.saveSession(
                accessToken = authBody.accessToken,
                refreshToken = authBody.refreshToken,
                userId = userId,
                role = "player",
                username = cleanEmail.substringBefore("@"),
                email = cleanEmail
            )

            val profileRes = restApi.getUserById("eq.$userId")
            val profile = if (profileRes.isSuccessful) {
                profileRes.body()?.firstOrNull()
            } else {
                null
            } ?: UserDto(
                userId = userId,
                username = cleanEmail.substringBefore("@"),
                email = cleanEmail,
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
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage ?: "Kesalahan tidak diketahui"}"))
        }
    }

    suspend fun register(username: String, email: String, password: String): Result<String> {
        val cleanUsername = username.trim()
        val cleanEmail = email.trim()
        if (cleanUsername.isEmpty() || cleanEmail.isEmpty() || password.isEmpty()) {
            return Result.failure(Exception("Username, email, dan kata sandi wajib diisi."))
        }

        return try {
            val req = RegisterRequest(
                email = cleanEmail,
                password = password,
                data = UserMetadataRequest(username = cleanUsername, role = "player")
            )
            val response = authApi.register(req)
            if (response.isSuccessful) {
                val bodyText = response.body()?.toString().orEmpty()
                val compactBody = bodyText.replace(" ", "")
                when {
                    // Supabase mengembalikan 200 dengan identities kosong jika email sudah terdaftar saat Confirm Email aktif
                    compactBody.contains("\"identities\":[]") ->
                        Result.failure(Exception("Email sudah terdaftar. Silakan langsung masuk."))
                    bodyText.contains("confirmation_sent_at") && !bodyText.contains("access_token") ->
                        Result.success("Registrasi berhasil, tetapi Confirm Email Supabase masih aktif. Konfirmasi email atau matikan di dashboard sebelum masuk.")
                    else ->
                        Result.success("Registrasi berhasil! Silakan masuk dengan akun Anda.")
                }
            } else {
                val errorBody = response.errorBody()?.string().orEmpty()
                val message = when {
                    response.code() == 429 || errorBody.contains("rate_limit", ignoreCase = true) ->
                        "Batas kirim email Supabase tercapai (429). Matikan Confirm Email di dashboard Supabase."
                    errorBody.contains("user_already_exists", ignoreCase = true) ||
                            errorBody.contains("already registered", ignoreCase = true) ->
                        "Email sudah terdaftar. Silakan langsung masuk."
                    errorBody.contains("weak_password", ignoreCase = true) ->
                        "Kata sandi terlalu lemah. Gunakan minimal 8 karakter."
                    else ->
                        "Registrasi gagal (${response.code()}): ${errorBody.ifBlank { response.message() }}"
                }
                Result.failure(Exception(message))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage ?: "Kesalahan tidak diketahui"}"))
        }
    }

    suspend fun getCurrentProfile(): Result<UserDto> {
        val userId = tokenManager.getUserId()
            ?: return Result.failure(Exception("Sesi tidak ditemukan"))
        return try {
            val res = restApi.getUserById("eq.$userId")
            val user = res.body()?.firstOrNull()
            if (res.isSuccessful && user != null) {
                tokenManager.updateUsername(user.username)
                Result.success(user)
            } else {
                val errorBody = res.errorBody()?.string().orEmpty()
                Result.failure(Exception(formatRestError("Gagal memuat profil pengguna", res.code(), errorBody)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memuat profil: ${e.localizedMessage ?: "Kesalahan tidak diketahui"}"))
        }
    }

    suspend fun updateUsername(newUsername: String): Result<UserDto> {
        val cleanUsername = newUsername.trim()
        if (cleanUsername.isEmpty()) {
            return Result.failure(Exception("Username tidak boleh kosong."))
        }
        val userId = tokenManager.getUserId()
            ?: return Result.failure(Exception("Sesi tidak ditemukan"))
        return try {
            val res = restApi.updateUser("eq.$userId", UserUpdateRequest(cleanUsername))
            val updated = res.body()?.firstOrNull()
            if (res.isSuccessful && updated != null) {
                tokenManager.updateUsername(updated.username)
                Result.success(updated)
            } else {
                val errorBody = res.errorBody()?.string().orEmpty()
                Result.failure(Exception(formatRestError("Gagal memperbarui username", res.code(), errorBody)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memperbarui username: ${e.localizedMessage ?: "Kesalahan tidak diketahui"}"))
        }
    }

    suspend fun searchUsers(query: String): Result<List<UserDto>> {
        return try {
            val cleanQuery = query.trim()
            val filter = if (cleanQuery.isEmpty()) "ilike.*" else "ilike.*$cleanQuery*"
            val res = restApi.searchUsers(filter)
            if (res.isSuccessful) {
                Result.success(res.body().orEmpty())
            } else {
                val errorBody = res.errorBody()?.string().orEmpty()
                Result.failure(Exception(formatRestError("Gagal mencari pemain", res.code(), errorBody)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal mencari pemain: ${e.localizedMessage ?: "Kesalahan tidak diketahui"}"))
        }
    }

    suspend fun deleteAccount(): Result<Unit> {
        val userId = tokenManager.getUserId()
            ?: return Result.failure(Exception("Sesi tidak ditemukan"))
        return try {
            val res = restApi.deleteUser("eq.$userId")
            if (res.isSuccessful) {
                tokenManager.clearSession()
                Result.success(Unit)
            } else {
                val errorBody = res.errorBody()?.string().orEmpty()
                Result.failure(Exception(formatRestError("Gagal menghapus akun", res.code(), errorBody)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menghapus akun: ${e.localizedMessage ?: "Kesalahan tidak diketahui"}"))
        }
    }

    private fun formatRestError(defaultMsg: String, code: Int, errorBody: String): String {
        return when {
            errorBody.contains("42501") || errorBody.contains("permission denied", ignoreCase = true) ->
                "$defaultMsg ($code): Izin akses tabel ditolak (cek GRANT & RLS di Supabase)."
            errorBody.isNotBlank() ->
                "$defaultMsg ($code): $errorBody"
            else ->
                "$defaultMsg ($code)"
        }
    }

    fun logout() = tokenManager.clearSession()
    fun isLoggedIn(): Boolean = tokenManager.isLoggedIn()
    fun getSavedRole(): String = tokenManager.getRole()
}
