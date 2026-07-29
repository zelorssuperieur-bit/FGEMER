package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.TournamentEntity
import com.example.ui.MainViewModel
import com.example.ui.components.FGameEmptyState
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TournamentsScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val tournaments by viewModel.tournaments.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    var showCreateDialog by remember { mutableStateOf(false) }
    var tournamentToEdit by remember { mutableStateOf<TournamentEntity?>(null) }
    val context = LocalContext.current

    Box(modifier = modifier.fillMaxSize()) {
        if (tournaments.isEmpty()) {
            FGameEmptyState(
                icon = Icons.Default.EmojiEvents,
                title = "Aucun tournoi disponible.",
                actionLabel = if (currentUser.role == "ADMIN") "Créer un tournoi (Admin)" else null,
                onAction = if (currentUser.role == "ADMIN") { { showCreateDialog = true } } else null
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp, bottom = 80.dp)
            ) {
                // Info Banner
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (currentUser.role == "ADMIN")
                                    "Vous êtes Administrateur. Vous pouvez créer, modifier ou supprimer des tournois."
                                else
                                    "Consultez et rejoignez les tournois officiels FGAME !",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                items(tournaments, key = { it.id }) { t ->
                    TournamentCard(
                        tournament = t,
                        isAdmin = currentUser.role == "ADMIN",
                        onJoin = {
                            viewModel.toggleJoinTournament(t)
                            val msg = if (!t.isJoinedByMe) "Vous avez rejoint le tournoi !" else "Vous avez quitté le tournoi."
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        },
                        onEdit = { tournamentToEdit = t },
                        onDelete = { viewModel.deleteTournament(t.id) }
                    )
                }
            }
        }

        // Admin FAB
        if (currentUser.role == "ADMIN") {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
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

    if (showCreateDialog) {
        CreateOrEditTournamentDialog(
            tournament = null,
            onDismiss = { showCreateDialog = false },
            onSubmit = { title, game, desc, prize, date, maxPart, entryType ->
                viewModel.createTournament(title, game, desc, prize, date, maxPart, entryType = entryType)
                showCreateDialog = false
                Toast.makeText(context, "Tournoi créé avec succès !", Toast.LENGTH_SHORT).show()
            }
        )
    }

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
}

@Composable
fun TournamentCard(
    tournament: TournamentEntity,
    isAdmin: Boolean,
    onJoin: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column {
            // Banner / Game Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .background(
                        Brush.horizontalGradient(listOf(NeonPurple, NeonCyan))
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (tournament.bannerUrl.isNotBlank()) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(tournament.bannerUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = tournament.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.SportsEsports,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = tournament.gameName.uppercase(),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                letterSpacing = 2.sp
                            ),
                            color = Color.Black
                        )
                    }
                }

                // Entry Fee Type tag (Gratuit / Payant)
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (tournament.entryType == "Payant") Color(0xFFFF9800) else Color(0xFF4CAF50),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                ) {
                    Text(
                        text = if (tournament.entryType == "Payant") "Payant 💳" else "Gratuit 🎟️",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.Black,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                // Prize tag
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.Black.copy(alpha = 0.8f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.MilitaryTech,
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = tournament.prizePool,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = NeonCyan
                        )
                    }
                }
            }

            // Tournament Info Body
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = tournament.title,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )

                    if (isAdmin) {
                        Row {
                            IconButton(onClick = onEdit) {
                                Icon(Icons.Default.Edit, contentDescription = "Modifier", tint = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(onClick = onDelete) {
                                Icon(Icons.Default.Delete, contentDescription = "Supprimer", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }

                if (tournament.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = tournament.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Event,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = tournament.startDate,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Group,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${tournament.currentParticipants} / ${tournament.maxParticipants} joueurs",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Progress Bar
                val progress = if (tournament.maxParticipants > 0)
                    (tournament.currentParticipants.toFloat() / tournament.maxParticipants.toFloat()).coerceIn(0f, 1f)
                else 0f

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surface
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Join Button
                Button(
                    onClick = onJoin,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (tournament.isJoinedByMe) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                        contentColor = Color.Black
                    )
                ) {
                    Icon(
                        imageVector = if (tournament.isJoinedByMe) Icons.Default.CheckCircle else Icons.Default.HowToReg,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (tournament.isJoinedByMe) "Inscrit ✓ (Cliquer pour quitter)" else "Rejoindre le tournoi",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun CreateOrEditTournamentDialog(
    tournament: TournamentEntity?,
    onDismiss: () -> Unit,
    onSubmit: (title: String, game: String, desc: String, prize: String, date: String, maxPart: Int, entryType: String) -> Unit
) {
    var title by remember { mutableStateOf(tournament?.title ?: "") }
    var gameName by remember { mutableStateOf(tournament?.gameName ?: "") }
    var description by remember { mutableStateOf(tournament?.description ?: "") }
    var prizePool by remember { mutableStateOf(tournament?.prizePool ?: "100 €") }
    var startDate by remember { mutableStateOf(tournament?.startDate ?: "Ce Samedi, 20:00") }
    var maxParticipantsText by remember { mutableStateOf(tournament?.maxParticipants?.toString() ?: "16") }
    var entryType by remember { mutableStateOf(tournament?.entryType ?: "Gratuit") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (tournament == null) "Créer un tournoi" else "Modifier le tournoi",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Gratuit / Payant selector
                Text(
                    text = "Type d'inscription :",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = entryType == "Gratuit",
                        onClick = { entryType = "Gratuit" },
                        label = { Text("Gratuit 🎟️") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = entryType == "Payant",
                        onClick = { entryType = "Payant" },
                        label = { Text("Payant 💳") },
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Titre du tournoi") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = gameName,
                    onValueChange = { gameName = it },
                    label = { Text("Jeu (ex: Valorant, FC 24, League of Legends)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Règles & Description") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = prizePool,
                        onValueChange = { prizePool = it },
                        label = { Text("Cashprize") },
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = maxParticipantsText,
                        onValueChange = { maxParticipantsText = it },
                        label = { Text("Max Joueurs") },
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = startDate,
                    onValueChange = { startDate = it },
                    label = { Text("Date & Heure") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val maxPart = maxParticipantsText.toIntOrNull() ?: 16
                    if (title.isNotBlank() && gameName.isNotBlank()) {
                        onSubmit(title, gameName, description, prizePool, startDate, maxPart, entryType)
                    }
                },
                enabled = title.isNotBlank() && gameName.isNotBlank()
            ) {
                Text(if (tournament == null) "Créer" else "Sauvegarder")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuler")
            }
        }
    )
}
