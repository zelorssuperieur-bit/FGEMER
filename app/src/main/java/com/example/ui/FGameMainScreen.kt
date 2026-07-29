package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.InstallAppDialog
import com.example.ui.screens.*
import com.example.ui.theme.FGAMETheme
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple

enum class FGameScreen {
    FEED,
    MESSAGING,
    CHAT_DETAIL,
    TOURNAMENTS,
    PROFILE,
    SETTINGS,
    ADMIN,
    AUTH
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FGameMainScreen(viewModel: MainViewModel) {
    val isDarkMode by viewModel.isDarkMode.collectAsState()
    val authState by viewModel.authState.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    var currentScreen by remember { mutableStateOf(FGameScreen.FEED) }
    var showInstallAppDialog by remember { mutableStateOf(false) }

    FGAMETheme(darkTheme = isDarkMode) {
        if (!authState.isLoggedIn) {
            AuthScreen(
                viewModel = viewModel,
                onLoginSuccess = { currentScreen = FGameScreen.FEED }
            )
        } else {
            Scaffold(
                topBar = {
                    if (currentScreen != FGameScreen.CHAT_DETAIL && currentScreen != FGameScreen.ADMIN) {
                        TopAppBar(
                            title = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "FGAME",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.Black,
                                            letterSpacing = 2.sp
                                        ),
                                        color = MaterialTheme.colorScheme.primary
                                    )

                                    if (currentUser.role == "ADMIN") {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = NeonPurple,
                                            modifier = Modifier.padding(vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "ADMIN",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                                color = Color.Black,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                            },
                            actions = {
                                IconButton(onClick = { showInstallAppDialog = true }) {
                                    Icon(
                                        imageVector = Icons.Default.InstallMobile,
                                        contentDescription = "Télécharger sur l'écran d'accueil",
                                        tint = NeonCyan
                                    )
                                }

                                if (currentUser.role == "ADMIN") {
                                    IconButton(onClick = { currentScreen = FGameScreen.ADMIN }) {
                                        Icon(
                                            imageVector = Icons.Default.AdminPanelSettings,
                                            contentDescription = "Panneau Administrateur",
                                            tint = NeonCyan
                                        )
                                    }
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            )
                        )
                    }
                },
                bottomBar = {
                    if (currentScreen != FGameScreen.CHAT_DETAIL && currentScreen != FGameScreen.ADMIN) {
                        NavigationBar(
                            modifier = Modifier.navigationBarsPadding(),
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            NavigationBarItem(
                                selected = currentScreen == FGameScreen.FEED,
                                onClick = { currentScreen = FGameScreen.FEED },
                                icon = { Icon(Icons.Default.DynamicFeed, contentDescription = "Accueil") },
                                label = { Text("Accueil") }
                            )

                            NavigationBarItem(
                                selected = currentScreen == FGameScreen.MESSAGING,
                                onClick = { currentScreen = FGameScreen.MESSAGING },
                                icon = { Icon(Icons.Default.Forum, contentDescription = "Messagerie") },
                                label = { Text("Messagerie") }
                            )

                            NavigationBarItem(
                                selected = currentScreen == FGameScreen.TOURNAMENTS,
                                onClick = { currentScreen = FGameScreen.TOURNAMENTS },
                                icon = { Icon(Icons.Default.EmojiEvents, contentDescription = "Tournois") },
                                label = { Text("Tournois") }
                            )

                            NavigationBarItem(
                                selected = currentScreen == FGameScreen.PROFILE,
                                onClick = { currentScreen = FGameScreen.PROFILE },
                                icon = { Icon(Icons.Default.Person, contentDescription = "Profil") },
                                label = { Text("Profil") }
                            )

                            NavigationBarItem(
                                selected = currentScreen == FGameScreen.SETTINGS,
                                onClick = { currentScreen = FGameScreen.SETTINGS },
                                icon = { Icon(Icons.Default.Settings, contentDescription = "Paramètres") },
                                label = { Text("Paramètres") }
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (currentScreen) {
                        FGameScreen.FEED -> FeedScreen(viewModel = viewModel)
                        FGameScreen.MESSAGING -> MessagingScreen(
                            viewModel = viewModel,
                            onOpenChat = { currentScreen = FGameScreen.CHAT_DETAIL }
                        )
                        FGameScreen.CHAT_DETAIL -> ChatDetailScreen(
                            viewModel = viewModel,
                            onBack = { currentScreen = FGameScreen.MESSAGING }
                        )
                        FGameScreen.TOURNAMENTS -> TournamentsScreen(viewModel = viewModel)
                        FGameScreen.PROFILE -> ProfileScreen(viewModel = viewModel)
                        FGameScreen.SETTINGS -> SettingsScreen(
                            viewModel = viewModel,
                            onNavigateToEditProfile = { currentScreen = FGameScreen.PROFILE },
                            onNavigateToAdmin = { currentScreen = FGameScreen.ADMIN }
                        )
                        FGameScreen.ADMIN -> AdminDashboardScreen(
                            viewModel = viewModel,
                            onBack = { currentScreen = FGameScreen.SETTINGS }
                        )
                        FGameScreen.AUTH -> AuthScreen(
                            viewModel = viewModel,
                            onLoginSuccess = { currentScreen = FGameScreen.FEED }
                        )
                    }
                }
            }
        }

        if (showInstallAppDialog) {
            InstallAppDialog(onDismiss = { showInstallAppDialog = false })
        }
    }
}
