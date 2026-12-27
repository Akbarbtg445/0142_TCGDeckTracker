package com.example.ucppam

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucppam.di.AppContainer
import com.example.ucppam.ui.navigation.AppNavGraph
import com.example.ucppam.ui.theme.UCPPAMTheme
import com.example.ucppam.viewmodel.AuthViewModel
import com.example.ucppam.viewmodel.CardViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val appContainer = AppContainer(applicationContext)

        setContent {
            UCPPAMTheme {
                val authViewModel: AuthViewModel = viewModel(
                    factory = AuthViewModel.provideFactory(appContainer.authRepository)
                )
                val cardViewModel: CardViewModel = viewModel(
                    factory = CardViewModel.provideFactory(appContainer.cardRepository)
                )
                AppNavGraph(
                    authViewModel = authViewModel,
                    cardViewModel = cardViewModel
                )
            }
        }
    }
}
