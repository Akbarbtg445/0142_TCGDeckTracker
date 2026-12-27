package com.example.ucppam.di

import android.content.Context
import com.example.ucppam.data.local.TokenManager
import com.example.ucppam.data.remote.RetrofitClient
import com.example.ucppam.data.repository.AuthRepository
import com.example.ucppam.data.repository.CardRepository

class AppContainer(context: Context) {
    val tokenManager = TokenManager(context.applicationContext)
    private val apis = RetrofitClient.create(tokenManager)
    val authApi = apis.first
    val restApi = apis.second

    val authRepository = AuthRepository(authApi, restApi, tokenManager)
    val cardRepository = CardRepository(restApi)
}
