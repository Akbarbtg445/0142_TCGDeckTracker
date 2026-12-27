package com.example.ucppam.di

import android.content.Context
import com.example.ucppam.data.local.LocalDecklistStorage
import com.example.ucppam.data.local.TokenManager
import com.example.ucppam.data.remote.RetrofitClient
import com.example.ucppam.data.repository.*

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    val tokenManager = TokenManager(appContext)
    val localDecklistStorage = LocalDecklistStorage(appContext)

    private val apis = RetrofitClient.create(tokenManager)
    val authApi = apis.first
    val restApi = apis.second

    val authRepository = AuthRepository(authApi, restApi, tokenManager)
    val cardRepository = CardRepository(restApi)
    val deckRepository = DeckRepository(restApi, tokenManager)
    val matchRepository = MatchRepository(restApi, tokenManager)
}
