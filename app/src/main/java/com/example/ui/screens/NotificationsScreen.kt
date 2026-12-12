package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.data.AppNotification
import com.example.data.NotificationType
import com.example.data.TargetSection
import com.example.data.UiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.GrandGtCard
import com.example.ui.components.LoadingStateCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun NotificationsScreen(
    notificationsState: UiState<List<AppNotification>>,
    onBack: () -> Unit,
    onMarkSeen: (Int) -> Unit,
    onNavigateTarget: (TargetSection) -> Unit,
    modifier: Modifier = Modifier
) {
    val list = (notificationsState as? UiState.Success)?.data ?: emptyList()

    LaunchedEffect(list.size) {
        if (list.isNotEmpty()) {
            onMarkSeen(list.size)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Text("Notifications", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (notificationsState) {
                is UiState.Loading -> item { LoadingStateCard("Loading notifications...") }
                is UiState.Error -> item { ErrorStateCard(notificationsState.message) }
                is UiState.Success -> {
                    if (list.isEmpty()) {
                        item {
                            EmptyStateCard(
                                title = "All Caught Up",
                                subtitle = "Alerts for new Gaming files, Study materials, Announcements, and YouTube Live streams will appear here.",
                                icon = Icons.Default.NotificationsNone
                            )
                        }
                    } else {
                        items(list, key = { it.id }) { note ->
                            val (icon, color) = when (note.typeEnum()) {
                                NotificationType.NEW_GAMING_FILE -> Icons.Default.SportsEsports to ElectricCyan
                                NotificationType.NEW_STUDY_MATERIAL -> Icons.Default.School to NeonViolet
                                NotificationType.NEW_ANNOUNCEMENT -> Icons.Default.Campaign to AmberGold
                                NotificationType.GAMING_UPDATE -> Icons.Default.Notifications to ElectricCyan
                                NotificationType.IMPORTANT_NOTIFICATION -> Icons.Default.PriorityHigh to CrimsonAlert
                                NotificationType.YOUTUBE_LIVE -> Icons.Default.LiveTv to CrimsonAlert
                            }
                            GrandGtCard(onClick = { onNavigateTarget(note.targetSectionEnum()) }) {
                                Row(verticalAlignment = Alignment.Top) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(ObsidianElevated),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(icon, contentDescription = note.type, tint = color)
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        StatusBadge(text = note.typeEnum().label, color = color)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(note.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(note.message, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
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
