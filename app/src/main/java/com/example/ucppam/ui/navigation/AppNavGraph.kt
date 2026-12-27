package com.example.ucppam.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ucppam.ui.screens.auth.LoginScreen
import com.example.ucppam.ui.screens.auth.RegisterScreen
import com.example.ucppam.ui.screens.cards.CardCatalogScreen
import com.example.ucppam.ui.screens.cards.CardDetailScreen
import com.example.ucppam.ui.screens.cards.CardFormScreen
import com.example.ucppam.ui.screens.profile.ProfileScreen
import com.example.ucppam.viewmodel.AuthViewModel
import com.example.ucppam.viewmodel.CardViewModel

sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    data object Login : Screen("login", "Login", Icons.Default.Lock)
    data object Register : Screen("register", "Register", Icons.Default.PersonAdd)
    data object Cards : Screen("cards", "Katalog", Icons.Default.Style)
    data object CardForm : Screen("card_form", "Form Kartu", Icons.Default.Add)
    data object CardDetail : Screen("card_detail", "Detail Kartu", Icons.Default.Info)
    data object Decks : Screen("decks", "My Decks", Icons.Default.Layers)
    data object Exports : Screen("exports", "Decklist", Icons.Default.Image)
    data object Matches : Screen("matches", "Turnamen", Icons.Default.EmojiEvents)
    data object Profile : Screen("profile", "Profil", Icons.Default.Person)
}

@Composable
fun AppNavGraph(
    authViewModel: AuthViewModel,
    cardViewModel: CardViewModel
) {
    val navController = rememberNavController()
    val authState by authViewModel.uiState.collectAsState()
    val cardState by cardViewModel.uiState.collectAsState()

    if (!authState.isLoggedIn) {
        NavHost(navController = navController, startDestination = Screen.Login.route) {
            composable(Screen.Login.route) {
                LoginScreen(
                    uiState = authState,
                    onLoginClick = { email, pass -> authViewModel.login(email, pass) },
                    onNavigateToRegister = { navController.navigate(Screen.Register.route) },
                    onClearMessages = { authViewModel.clearMessages() }
                )
            }
            composable(Screen.Register.route) {
                RegisterScreen(
                    uiState = authState,
                    onRegisterClick = { user, email, pass -> authViewModel.register(user, email, pass) },
                    onNavigateBackToLogin = { navController.popBackStack() },
                    onClearMessages = { authViewModel.clearMessages() }
                )
            }
        }
    } else {
        val isAdmin = authState.userRole == "admin"
        val navItems = if (isAdmin) {
            listOf(Screen.Cards, Screen.Profile)
        } else {
            listOf(Screen.Cards, Screen.Decks, Screen.Exports, Screen.Matches, Screen.Profile)
        }

        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route ?: Screen.Cards.route
        val showBottomBar = navItems.any { it.route == currentRoute }

        Scaffold(
            bottomBar = {
                if (showBottomBar) {
                    NavigationBar {
                        navItems.forEach { screen ->
                            NavigationBarItem(
                                selected = currentRoute == screen.route,
                                onClick = {
                                    navController.navigate(screen.route) {
                                        popUpTo(Screen.Cards.route) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = { Icon(screen.icon, contentDescription = screen.label) },
                                label = { Text(screen.label) }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Screen.Cards.route,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(Screen.Cards.route) {
                    CardCatalogScreen(
                        uiState = cardState,
                        isAdmin = isAdmin,
                        onSearchChange = { cardViewModel.onSearchQueryChange(it) },
                        onSupertypeChange = { cardViewModel.onSupertypeChange(it) },
                        onEnergyChange = { cardViewModel.onEnergyTypeChange(it) },
                        onRefresh = { cardViewModel.loadCards() },
                        onCardClick = { card ->
                            cardViewModel.selectCard(card)
                            navController.navigate(Screen.CardDetail.route)
                        },
                        onAddCardClick = {
                            cardViewModel.selectCard(null)
                            cardViewModel.clearMessages()
                            navController.navigate(Screen.CardForm.route)
                        },
                        onEditCardClick = { card ->
                            cardViewModel.selectCard(card)
                            cardViewModel.clearMessages()
                            navController.navigate(Screen.CardForm.route)
                        },
                        onDeleteCardClick = { cardId -> cardViewModel.deleteCard(cardId) }
                    )
                }
                composable(Screen.CardForm.route) {
                    CardFormScreen(
                        uiState = cardState,
                        cardToEdit = cardState.selectedCard,
                        onSaveClick = { id, code, name, supertype, energy, set, rarity, imgUrl ->
                            cardViewModel.saveCard(
                                cardId = id,
                                cardCode = code,
                                name = name,
                                supertype = supertype,
                                energyType = energy,
                                setName = set,
                                rarity = rarity,
                                imageUrl = imgUrl,
                                onSuccessNavigateBack = { navController.popBackStack() }
                            )
                        },
                        onNavigateBack = { navController.popBackStack() },
                        onClearMessages = { cardViewModel.clearMessages() }
                    )
                }
                composable(Screen.CardDetail.route) {
                    CardDetailScreen(
                        card = cardState.selectedCard,
                        isAdmin = isAdmin,
                        onNavigateBack = { navController.popBackStack() },
                        onEditClick = { card ->
                            cardViewModel.selectCard(card)
                            navController.navigate(Screen.CardForm.route)
                        },
                        onDeleteClick = { cardId ->
                            cardViewModel.deleteCard(cardId) {
                                navController.popBackStack()
                            }
                        }
                    )
                }
                composable(Screen.Decks.route) {
                    PlaceholderFeatureScreen("Manajemen Komposisi Deck (Player)")
                }
                composable(Screen.Exports.route) {
                    PlaceholderFeatureScreen("Berkas Decklist PNG Lokal")
                }
                composable(Screen.Matches.route) {
                    PlaceholderFeatureScreen("Riwayat Pertandingan & Win Rate")
                }
                composable(Screen.Profile.route) {
                    ProfileScreen(
                        uiState = authState,
                        onLoadProfile = { authViewModel.loadProfile() },
                        onUpdateUsername = { authViewModel.updateUsername(it) },
                        onSearchUsers = { authViewModel.searchUsers(it) },
                        onDeleteAccount = { authViewModel.deleteAccount() },
                        onLogout = { authViewModel.logout() }
                    )
                }
            }
        }
    }
}

@Composable
private fun PlaceholderFeatureScreen(title: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = title, style = MaterialTheme.typography.titleMedium)
    }
}
