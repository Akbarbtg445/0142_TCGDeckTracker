package com.example.ucppam.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import com.example.ucppam.ui.screens.decks.DeckEditorScreen
import com.example.ucppam.ui.screens.decks.DeckListScreen
import com.example.ucppam.ui.screens.export.SavedDecklistsScreen
import com.example.ucppam.ui.screens.matches.MatchFormScreen
import com.example.ucppam.ui.screens.matches.MatchHistoryScreen
import com.example.ucppam.ui.screens.profile.ProfileScreen
import com.example.ucppam.viewmodel.*

sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    data object Login : Screen("login", "Login", Icons.Default.Lock)
    data object Register : Screen("register", "Register", Icons.Default.PersonAdd)
    data object Cards : Screen("cards", "Katalog", Icons.Default.Style)
    data object CardForm : Screen("card_form", "Form Kartu", Icons.Default.Add)
    data object CardDetail : Screen("card_detail", "Detail Kartu", Icons.Default.Info)
    data object Decks : Screen("decks", "My Decks", Icons.Default.Layers)
    data object DeckEditor : Screen("deck_editor", "Rakit Deck", Icons.Default.Edit)
    data object Exports : Screen("exports", "Decklist", Icons.Default.Image)
    data object Matches : Screen("matches", "Turnamen", Icons.Default.EmojiEvents)
    data object MatchForm : Screen("match_form", "Form Turnamen", Icons.Default.Add)
    data object Profile : Screen("profile", "Profil", Icons.Default.Person)
}

@Composable
fun AppNavGraph(
    authViewModel: AuthViewModel,
    cardViewModel: CardViewModel,
    deckViewModel: DeckViewModel,
    exportViewModel: ExportViewModel,
    matchViewModel: MatchViewModel
) {
    val navController = rememberNavController()
    val authState by authViewModel.uiState.collectAsState()
    val cardState by cardViewModel.uiState.collectAsState()
    val deckState by deckViewModel.uiState.collectAsState()
    val exportState by exportViewModel.uiState.collectAsState()
    val matchState by matchViewModel.uiState.collectAsState()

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
        LaunchedEffect(authState.isLoggedIn) {
            cardViewModel.loadCards()
            deckViewModel.loadDecks()
            matchViewModel.loadMatches()
            exportViewModel.loadSavedFiles()
        }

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
                            cardViewModel.deleteCard(cardId) { navController.popBackStack() }
                        }
                    )
                }
                composable(Screen.Decks.route) {
                    DeckListScreen(
                        uiState = deckState,
                        onSearchChange = { deckViewModel.onSearchQueryChange(it) },
                        onRefresh = { deckViewModel.loadDecks() },
                        onCreateDeckClick = {
                            deckViewModel.startNewDeck()
                            navController.navigate(Screen.DeckEditor.route)
                        },
                        onEditDeckClick = { deck ->
                            deckViewModel.startEditDeck(deck)
                            navController.navigate(Screen.DeckEditor.route)
                        },
                        onExportDeckClick = { deck ->
                            exportViewModel.exportDeck(deck) {
                                navController.navigate(Screen.Exports.route)
                            }
                        },
                        onDeleteDeckClick = { deckId -> deckViewModel.deleteDeck(deckId) }
                    )
                }
                composable(Screen.DeckEditor.route) {
                    DeckEditorScreen(
                        uiState = deckState,
                        availableCards = cardState.cards,
                        onNameChange = { deckViewModel.onDraftNameChange(it) },
                        onFormatChange = { deckViewModel.onDraftFormatChange(it) },
                        onCoverUriChange = { deckViewModel.onDraftCoverUriChange(it) },
                        onAddCard = { deckViewModel.addCardToDraft(it) },
                        onDecrementCard = { deckViewModel.decrementCardInDraft(it) },
                        onSaveClick = {
                            deckViewModel.saveDraftDeck { navController.popBackStack() }
                        },
                        onNavigateBack = { navController.popBackStack() }
                    )
                }
                composable(Screen.Exports.route) {
                    SavedDecklistsScreen(
                        uiState = exportState,
                        onSearchChange = { exportViewModel.onSearchQueryChange(it) },
                        onRefresh = { exportViewModel.loadSavedFiles() },
                        onRenameFile = { item, newName -> exportViewModel.renameFile(item, newName) },
                        onDeleteFile = { item -> exportViewModel.deleteFile(item) }
                    )
                }
                composable(Screen.Matches.route) {
                    MatchHistoryScreen(
                        uiState = matchState,
                        userDecks = deckState.decks,
                        onSearchChange = { matchViewModel.onSearchQueryChange(it) },
                        onResultFilterChange = { matchViewModel.onResultFilterChange(it) },
                        onRefresh = { matchViewModel.loadMatches() },
                        onAddMatchClick = {
                            matchViewModel.selectMatch(null)
                            navController.navigate(Screen.MatchForm.route)
                        },
                        onEditMatchClick = { match ->
                            matchViewModel.selectMatch(match)
                            navController.navigate(Screen.MatchForm.route)
                        },
                        onDeleteMatchClick = { matchId -> matchViewModel.deleteMatch(matchId) }
                    )
                }
                composable(Screen.MatchForm.route) {
                    MatchFormScreen(
                        uiState = matchState,
                        userDecks = deckState.decks,
                        matchToEdit = matchState.selectedMatch,
                        onSaveClick = { id, deckId, tournament, opponent, result, notes ->
                            matchViewModel.saveMatch(
                                matchId = id,
                                deckId = deckId,
                                tournamentName = tournament,
                                opponentDeck = opponent,
                                result = result,
                                notes = notes,
                                onSuccessNavigateBack = { navController.popBackStack() }
                            )
                        },
                        onNavigateBack = { navController.popBackStack() }
                    )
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
