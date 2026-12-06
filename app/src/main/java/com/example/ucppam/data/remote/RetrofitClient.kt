package com.example.ucppam.data.remote

import com.example.ucppam.BuildConfig
import com.example.ucppam.data.local.TokenManager
import com.example.ucppam.data.model.RefreshTokenRequest
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

class SupabaseHeaderInterceptor(private val tokenManager: TokenManager) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val accessToken = tokenManager.getAccessToken()
        val requestBuilder = chain.request().newBuilder()
            .header("apikey", BuildConfig.SUPABASE_ANON_KEY)
            .header("Content-Type", "application/json")

        if (!accessToken.isNullOrBlank()) {
            requestBuilder.header("Authorization", "Bearer $accessToken")
        }

        return chain.proceed(requestBuilder.build())
    }
}

class TokenAuthenticator(
    private val tokenManager: TokenManager,
    private val authApiProvider: () -> SupabaseAuthApi
) : Authenticator {
    override fun authenticate(route: Route?, response: Response): Request? {
        if (response.request.header("X-Retry-Auth") != null) {
            tokenManager.clearSession()
            return null
        }

        val refreshToken = tokenManager.getRefreshToken() ?: return null

        synchronized(this) {
            val newAccessToken = runBlocking {
                try {
                    val res = authApiProvider().refreshToken(
                        request = RefreshTokenRequest(refreshToken)
                    )
                    if (res.isSuccessful && res.body() != null) {
                        val body = res.body()!!
                        tokenManager.updateTokens(body.accessToken, body.refreshToken)
                        body.accessToken
                    } else {
                        tokenManager.clearSession()
                        null
                    }
                } catch (e: Exception) {
                    null
                }
            } ?: return null

            return response.request.newBuilder()
                .header("Authorization", "Bearer $newAccessToken")
                .header("X-Retry-Auth", "true")
                .build()
        }
    }
}

object RetrofitClient {
    @OptIn(ExperimentalSerializationApi::class)
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        explicitNulls = false
    }

    fun create(tokenManager: TokenManager): Pair<SupabaseAuthApi, SupabaseRestApi> {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        val baseUrl = BuildConfig.SUPABASE_URL.trimEnd('/') + "/"
        val contentType = "application/json".toMediaType()

        val authClient = OkHttpClient.Builder()
            .addInterceptor(SupabaseHeaderInterceptor(tokenManager))
            .addInterceptor(logging)
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()

        val authApi = Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(authClient)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
            .create(SupabaseAuthApi::class.java)

        val restClient = OkHttpClient.Builder()
            .addInterceptor(SupabaseHeaderInterceptor(tokenManager))
            .authenticator(TokenAuthenticator(tokenManager) { authApi })
            .addInterceptor(logging)
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()

        val restApi = Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(restClient)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
            .create(SupabaseRestApi::class.java)

        return Pair(authApi, restApi)
    }
}