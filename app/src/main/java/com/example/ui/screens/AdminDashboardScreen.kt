package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.example.data.TournamentEntity
import com.example.data.UserEntity
import com.example.ui.MainViewModel
import com.example.ui.components.UserAvatar
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val posts by viewModel.posts.collectAsState()
    val tournaments by viewModel.tournaments.collectAsState()
    val allUsers by viewModel.allUsers.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) } // 0: Utilisateurs, 1: Tournois, 2: Publications
    var searchQuery by remember { mutableStateOf("") }
    var tournamentStatusFilter by remember { mutableStateOf("ALL") } // "ALL", "UPCOMING", "ONGOING", "FINISHED"

    var showCreateTournamentDialog by remember { mutableStateOf(false) }
    var tournamentToEdit by remember { mutableStateOf<TournamentEntity?>(null) }
    var userToDelete by remember { mutableStateOf<UserEntity?>(null) }
    var tournamentToDelete by remember { mutableStateOf<TournamentEntity?>(null) }

    val context = LocalContext.current

    val filteredUsers = remember(allUsers, searchQuery) {
        if (searchQuery.isBlank()) allUsers
        else allUsers.filter {
            it.username.contains(searchQuery, ignoreCase = true) ||
            it.email.contains(searchQuery, ignoreCase = true) ||
            it.phone.contains(searchQuery, ignoreCase = true)
        }
    }

    val filteredTournaments = remember(tournaments, searchQuery, tournamentStatusFilter) {
        tournaments.filter { t ->
            val matchesQuery = searchQuery.isBlank() ||
                    t.title.contains(searchQuery, ignoreCase = true) ||
                    t.gameName.contains(searchQuery, ignoreCase = true)
            val matchesFilter = when (tournamentStatusFilter) {
                "UPCOMING" -> t.status == "UPCOMING"
                "ONGOING" -> t.status == "ONGOING"
                "FINISHED" -> t.status == "FINISHED"
                else -> true
            }
            matchesQuery && matchesFilter
        }
    }

    val filteredPosts = remember(posts, searchQuery) {
        if (searchQuery.isBlank()) posts
        else posts.filter {
            it.content.contains(searchQuery, ignoreCase = true) ||
            it.authorName.contains(searchQuery, ignoreCase = true)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Supervision & Administration 🛡️",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Retour")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // KPI / Analytics Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AdminKpiCard(
                    title = "Utilisateurs",
                    value = allUsers.size.toString(),
                    icon = Icons.Default.People,
                    color = NeonCyan,
                    modifier = Modifier.weight(1f)
                )
                AdminKpiCard(
                    title = "Tournois",
                    value = tournaments.size.toString(),
                    icon = Icons.Default.EmojiEvents,
                    color = NeonPurple,
                    modifier = Modifier.weight(1f)
                )
                AdminKpiCard(
                    title = "Posts",
                    value = posts.size.toString(),
                    icon = Icons.Default.Article,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
            }

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                placeholder = {
                    Text(
                        when (selectedTab) {
                            0 -> "Rechercher un utilisateur..."
                            1 -> "Rechercher un tournoi ou un jeu..."
                            else -> "Rechercher dans les publications..."
                        }
                    )
                },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Effacer")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Navigation Tabs
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Utilisateurs (${filteredUsers.size})") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Tournois (${filteredTournaments.size})") }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Publications (${filteredPosts.size})") }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            when (selectedTab) {
                0 -> {
                    // TAB 0: USER MANAGEMENT
                    if (filteredUsers.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (searchQuery.isNotBlank()) "Aucun utilisateur trouvé pour \"$searchQuery\"." else "Aucun utilisateur.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(filteredUsers, key = { it.id }) { user ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            UserAvatar(avatarUrl = user.avatarUrl, username = user.username, size = 48.dp)
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(
                                                        text = user.username,
                                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                                    )
                                                    if (user.role == "ADMIN") {
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Surface(
                                                            shape = RoundedCornerShape(8.dp),
                                                            color = NeonPurple
                                                        ) {
                                                            Text(
                                                                text = "ADMIN",
                                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                                color = Color.Black,
                                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                            )
                                                        }
                                                    }
                                                }

                                                Text(
                                                    text = if (user.email.isNotBlank()) user.email else user.phone,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )

                                                if (user.bio.isNotBlank()) {
                                                    Text(
                                                        text = user.bio,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))
                                        Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                                        Spacer(modifier = Modifier.height(8.dp))

                                        // Admin Action Buttons
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.End,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            // Toggle Role Button
                                            OutlinedButton(
                                                onClick = {
                                                    val newRole = if (user.role == "ADMIN") "USER" else "ADMIN"
                                                    viewModel.updateUser(user.copy(role = newRole))
                                                    Toast.makeText(context, "Rôle de ${user.username} changé en $newRole", Toast.LENGTH_SHORT).show()
                                                },
                                                modifier = Modifier.padding(end = 8.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (user.role == "ADMIN") Icons.Default.PersonOff else Icons.Default.AdminPanelSettings,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(if (user.role == "ADMIN") "Rétrograder" else "Promouvoir Admin")
                                            }

                                            // Delete User Button
                                            IconButton(
                                                onClick = { userToDelete = user }
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Delete,
                                                    contentDescription = "Supprimer l'utilisateur",
                                                    tint = MaterialTheme.colorScheme.error
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // TAB 1: TOURNAMENT SUPERVISION
                    Box(modifier = Modifier.fillMaxSize()) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            // Status Filter Chips
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = tournamentStatusFilter == "ALL",
                                    onClick = { tournamentStatusFilter = "ALL" },
                                    label = { Text("Tous") }
                                )
                                FilterChip(
                                    selected = tournamentStatusFilter == "UPCOMING",
                                    onClick = { tournamentStatusFilter = "UPCOMING" },
                                    label = { Text("À venir") }
                                )
                                FilterChip(
                                    selected = tournamentStatusFilter == "ONGOING",
                                    onClick = { tournamentStatusFilter = "ONGOING" },
                                    label = { Text("En cours") }
                                )
                                FilterChip(
                                    selected = tournamentStatusFilter == "FINISHED",
                                    onClick = { tournamentStatusFilter = "FINISHED" },
                                    label = { Text("Terminés") }
                                )
                            }

                            if (filteredTournaments.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .weight(1f),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            imageVector = Icons.Default.EmojiEvents,
                                            contentDescription = null,
                                            modifier = Modifier.size(48.dp),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = if (searchQuery.isNotBlank()) "Aucun tournoi ne correspond." else "Aucun tournoi enregistré.",
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Button(onClick = { showCreateTournamentDialog = true }) {
                                            Icon(Icons.Default.Add, contentDescription = null)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Créer un tournoi")
                                        }
                                    }
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(16.dp, bottom = 88.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(filteredTournaments, key = { it.id }) { t ->
                                        Card(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(16.dp),
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                                        ) {
                                            Column(modifier = Modifier.padding(14.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.Top
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = t.title,
                                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                                        )
                                                        Text(
                                                            text = "Jeu : ${t.gameName} • Cashprize : ${t.prizePool}",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                        Text(
                                                            text = "Inscriptions : ${t.entryType} • Date : ${t.startDate}",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }

                                                    // Status badge
                                                    val (statusLabel, statusColor) = when (t.status) {
                                                        "ONGOING" -> "EN COURS ⚡" to Color(0xFFFF9800)
                                                        "FINISHED" -> "TERMINÉ 🏆" to Color(0xFF9E9E9E)
                                                        else -> "À VENIR ⏳" to NeonCyan
                                                    }

                                                    Surface(
                                                        shape = RoundedCornerShape(12.dp),
                                                        color = statusColor.copy(alpha = 0.2f),
                                                        border = androidx.compose.foundation.BorderStroke(1.dp, statusColor)
                                                    ) {
                                                        Text(
                                                            text = statusLabel,
                                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                            color = statusColor,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                        )
                                                    }
                                                }

                                                Spacer(modifier = Modifier.height(10.dp))

                                                // Progress bar for participants
                                                val progress = if (t.maxParticipants > 0) t.currentParticipants.toFloat() / t.maxParticipants.toFloat() else 0f
                                                Column {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween
                                                    ) {
                                                        Text(
                                                            text = "Participants : ${t.currentParticipants} / ${t.maxParticipants}",
                                                            style = MaterialTheme.typography.labelMedium
                                                        )
                                                        Text(
                                                            text = "${(progress * 100).toInt()}%",
                                                            style = MaterialTheme.typography.labelMedium,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    LinearProgressIndicator(
                                                        progress = { progress.coerceIn(0f, 1f) },
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .height(6.dp)
                                                            .clip(RoundedCornerShape(3.dp)),
                                                        color = NeonCyan,
                                                        trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
                                                    )
                                                }

                                                Spacer(modifier = Modifier.height(12.dp))
                                                Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                                                Spacer(modifier = Modifier.height(8.dp))

                                                // Supervision Action Controls
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    // Advance status button
                                                    val nextStatusText = when (t.status) {
                                                        "UPCOMING" -> "Démarrer"
                                                        "ONGOING" -> "Clôturer"
                                                        else -> "Réouvrir"
                                                    }
                                                    val nextStatus = when (t.status) {
                                                        "UPCOMING" -> "ONGOING"
                                                        "ONGOING" -> "FINISHED"
                                                        else -> "UPCOMING"
                                                    }

                                                    FilledTonalButton(
                                                        onClick = {
                                                            val updated = t.copy(status = nextStatus)
                                                            viewModel.updateTournament(updated)
                                                            Toast.makeText(context, "Statut du tournoi changé à : $nextStatus", Toast.LENGTH_SHORT).show()
                                                        }
                                                    ) {
                                                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text(nextStatusText)
                                                    }

                                                    Row {
                                                        // Edit button
                                                        IconButton(onClick = { tournamentToEdit = t }) {
                                                            Icon(
                                                                imageVector = Icons.Default.Edit,
                                                                contentDescription = "Modifier",
                                                                tint = MaterialTheme.colorScheme.primary
                                                            )
                                                        }

                                                        // Delete button
                                                        IconButton(onClick = { tournamentToDelete = t }) {
                                                            Icon(
                                                                imageVector = Icons.Default.Delete,
                                                                contentDescription = "Supprimer",
                                                                tint = MaterialTheme.colorScheme.error
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Floating Action Button
                        FloatingActionButton(
                            onClick = { showCreateTournamentDialog = true },
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(16.dp),
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.Black
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Créer un tournoi")
                        }
                    }
                }

                2 -> {
                    // TAB 2: POSTS MODERATION
                    if (filteredPosts.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (searchQuery.isNotBlank()) "Aucune publication trouvée." else "Aucune publication.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(filteredPosts, key = { it.id }) { post ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(text = "Auteur : ${post.authorName}", fontWeight = FontWeight.Bold)
                                            Text(text = post.content, maxLines = 3)
                                            Text(
                                                text = "Likes: ${post.likesCount} • Commentaires: ${post.commentsCount}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        IconButton(onClick = {
                                            viewModel.deletePost(post.id)
                                            Toast.makeText(context, "Publication supprimée par l'administrateur.", Toast.LENGTH_SHORT).show()
                                        }) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Supprimer la publication",
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Dialog: Create Tournament
    if (showCreateTournamentDialog) {
        CreateOrEditTournamentDialog(
            tournament = null,
            onDismiss = { showCreateTournamentDialog = false },
            onSubmit = { title, game, desc, prize, date, maxPart, entryType ->
                viewModel.createTournament(title, game, desc, prize, date, maxPart, entryType = entryType)
                showCreateTournamentDialog = false
                Toast.makeText(context, "Tournoi créé par l'Administrateur !", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // Dialog: Edit Tournament
    if (tournamentToEdit != null) {
        CreateOrEditTournamentDialog(
            tournament = tournamentToEdit,
            onDismiss = { tournamentToEdit = null },
            onSubmit = { title, game, desc, prize, date, maxPart, entryType ->
                val updated = tournamentToEdit!!.copy(
                    title = title,
                    gameName = game,
                    description = desc,
                    prizePool = prize,
                    startDate = date,
                    maxParticipants = maxPart,
                    entryType = entryType
                )
                viewModel.updateTournament(updated)
                tournamentToEdit = null
                Toast.makeText(context, "Tournoi mis à jour !", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // Dialog: Delete User Confirmation
    if (userToDelete != null) {
        AlertDialog(
            onDismissRequest = { userToDelete = null },
            title = { Text("Supprimer l'utilisateur ?") },
            text = { Text("Êtes-vous sûr de vouloir supprimer définitivement le compte de ${userToDelete?.username} ? Cette action est irréversible.") },
            confirmButton = {
                Button(
                    onClick = {
                        userToDelete?.let { viewModel.deleteUser(it.id) }
                        Toast.makeText(context, "Compte supprimé avec succès.", Toast.LENGTH_SHORT).show()
                        userToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Supprimer")
                }
            },
            dismissButton = {
                TextButton(onClick = { userToDelete = null }) {
                    Text("Annuler")
                }
            }
        )
    }

    // Dialog: Delete Tournament Confirmation
    if (tournamentToDelete != null) {
        AlertDialog(
            onDismissRequest = { tournamentToDelete = null },
            title = { Text("Supprimer le tournoi ?") },
            text = { Text("Êtes-vous sûr de vouloir supprimer le tournoi \"${tournamentToDelete?.title}\" ?") },
            confirmButton = {
                Button(
                    onClick = {
                        tournamentToDelete?.let { viewModel.deleteTournament(it.id) }
                        Toast.makeText(context, "Tournoi supprimé.", Toast.LENGTH_SHORT).show()
                        tournamentToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Supprimer")
                }
            },
            dismissButton = {
                TextButton(onClick = { tournamentToDelete = null }) {
                    Text("Annuler")
                }
            }
        )
    }
}

@Composable
fun AdminKpiCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp
                ),
                color = color
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

