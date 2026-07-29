package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ConversationEntity
import com.example.ui.MainViewModel
import com.example.ui.components.FGameEmptyState
import com.example.ui.components.UserAvatar
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessagingScreen(
    viewModel: MainViewModel,
    onOpenChat: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val conversations by viewModel.conversations.collectAsState()
    var selectedTab by remember { mutableStateOf("ALL") } // ALL, PRIVATE, GROUP, CHANNEL
    var showCreateDialog by remember { mutableStateOf(false) }

    val filteredConversations = remember(conversations, selectedTab) {
        when (selectedTab) {
            "PRIVATE" -> conversations.filter { it.type == "PRIVATE" }
            "GROUP" -> conversations.filter { it.type == "GROUP" }
            "CHANNEL" -> conversations.filter { it.type == "CHANNEL" }
            else -> conversations
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Filter Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedTab == "ALL",
                    onClick = { selectedTab = "ALL" },
                    label = { Text("Toutes") }
                )
                FilterChip(
                    selected = selectedTab == "PRIVATE",
                    onClick = { selectedTab = "PRIVATE" },
                    label = { Text("Privées") }
                )
                FilterChip(
                    selected = selectedTab == "GROUP",
                    onClick = { selectedTab = "GROUP" },
                    label = { Text("Groupes") }
                )
                FilterChip(
                    selected = selectedTab == "CHANNEL",
                    onClick = { selectedTab = "CHANNEL" },
                    label = { Text("Chaînes") }
                )
            }

            if (filteredConversations.isEmpty()) {
                FGameEmptyState(
                    icon = Icons.Default.ChatBubbleOutline,
                    title = "Aucune conversation.",
                    actionLabel = "Nouvelle discussion",
                    onAction = { showCreateDialog = true }
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(filteredConversations, key = { it.id }) { conv ->
                        ConversationItem(
                            conversation = conv,
                            onClick = {
                                viewModel.openConversation(conv.id)
                                onOpenChat(conv.id)
                            },
                            onDelete = { viewModel.deleteConversation(conv.id) }
                        )
                    }
                }
            }
        }

        // FAB to start discussion
        FloatingActionButton(
            onClick = { showCreateDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color.Black
        ) {
            Icon(Icons.Default.AddComment, contentDescription = "Nouvelle conversation")
        }
    }

    if (showCreateDialog) {
        CreateConversationDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { title, type ->
                viewModel.createConversation(title, type)
                showCreateDialog = false
            }
        )
    }
}

@Composable
fun ConversationItem(
    conversation: ConversationEntity,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon / Avatar based on type
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            when (conversation.type) {
                                "GROUP" -> listOf(NeonPurple, NeonCyan)
                                "CHANNEL" -> listOf(Color(0xFFFF9800), NeonCyan)
                                else -> listOf(NeonCyan, NeonPurple)
                            }
                        )
                    )
                    .border(1.dp, MaterialTheme.colorScheme.primary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                val icon = when (conversation.type) {
                    "GROUP" -> Icons.Default.Groups
                    "CHANNEL" -> Icons.Default.Campaign
                    else -> Icons.Default.Person
                }
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = conversation.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    val timeStr = remember(conversation.lastTimestamp) {
                        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
                        sdf.format(Date(conversation.lastTimestamp))
                    }

                    Text(
                        text = timeStr,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = conversation.lastMessage.ifBlank { "Nouvelle discussion" },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    // Type badge
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.padding(start = 6.dp)
                    ) {
                        Text(
                            text = when (conversation.type) {
                                "GROUP" -> "Groupe"
                                "CHANNEL" -> "Chaîne"
                                else -> "Privé"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CreateConversationDialog(
    onDismiss: () -> Unit,
    onCreate: (title: String, type: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("PRIVATE") } // PRIVATE, GROUP, CHANNEL

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Créer une discussion",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Type de conversation :",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedType == "PRIVATE",
                        onClick = { selectedType = "PRIVATE" },
                        label = { Text("Privée") }
                    )
                    FilterChip(
                        selected = selectedType == "GROUP",
                        onClick = { selectedType = "GROUP" },
                        label = { Text("Groupe") }
                    )
                    FilterChip(
                        selected = selectedType == "CHANNEL",
                        onClick = { selectedType = "CHANNEL" },
                        label = { Text("Chaîne") }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = {
                        Text(
                            when (selectedType) {
                                "GROUP" -> "Nom du groupe"
                                "CHANNEL" -> "Nom de la chaîne"
                                else -> "Nom du destinataire"
                            }
                        )
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onCreate(title, selectedType)
                    }
                },
                enabled = title.isNotBlank()
            ) {
                Text("Démarrer")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuler")
            }
        }
    )
}
