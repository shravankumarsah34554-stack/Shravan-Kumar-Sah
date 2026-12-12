package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.data.ExternalActionHelper
import com.example.data.UiState
import com.example.data.UpdateCategory
import com.example.data.UpdateItem
import com.example.data.UpdatePriority
import com.example.data.isValidHttpUrl
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.ExternalLinkButton
import com.example.ui.components.GrandGtCard
import com.example.ui.components.LoadingStateCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun UpdatesScreen(
    updatesState: UiState<List<UpdateItem>>,
    selectedCategory: UpdateCategory?,
    onSelectCategory: (UpdateCategory?) -> Unit,
    onOpenNotifications: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val allUpdates = (updatesState as? UiState.Success)?.data ?: emptyList()

    val filtered = remember(allUpdates, selectedCategory) {
        if (selectedCategory == null) allUpdates
        else allUpdates.filter { it.categoryEnum() == selectedCategory }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("UPDATES & NEWS", style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
                    Text(
                        text = "Gaming news, app releases & study notices",
                        style = MaterialTheme.typography.bodySmall,
                        color = ElectricCyan
                    )
                }
                TextButton(onClick = onOpenNotifications) {
                    Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = ElectricCyan)
                    Text(" Alerts", color = ElectricCyan)
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { onSelectCategory(null) },
                        label = { Text("All Updates") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricCyan.copy(alpha = 0.2f),
                            selectedLabelColor = ElectricCyan
                        )
                    )
                }
                items(UpdateCategory.entries) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { onSelectCategory(if (selectedCategory == cat) null else cat) },
                        label = { Text(cat.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricCyan.copy(alpha = 0.2f),
                            selectedLabelColor = ElectricCyan
                        )
                    )
                }
            }
        }

        when (updatesState) {
            is UiState.Loading -> item { LoadingStateCard("Loading updates...") }
            is UiState.Error -> item { ErrorStateCard(updatesState.message) }
            is UiState.Success -> {
                if (filtered.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "No Updates Found",
                            subtitle = "Announcements and news updates published by admins will show up here in real time.",
                            icon = Icons.Default.Campaign
                        )
                    }
                } else {
                    items(filtered, key = { it.id }) { item ->
                        val priorityColor = when (item.priorityEnum()) {
                            UpdatePriority.URGENT -> CrimsonAlert
                            UpdatePriority.HIGH -> AmberGold
                            UpdatePriority.NORMAL -> ElectricCyan
                        }
                        GrandGtCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    StatusBadge(text = item.categoryEnum().label, color = ElectricCyan)
                                    StatusBadge(text = item.priorityEnum().label, color = priorityColor)
                                }
                                if (item.pinned) {
                                    Icon(
                                        imageVector = Icons.Default.PushPin,
                                        contentDescription = "Pinned",
                                        tint = NeonViolet
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(item.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(item.body, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            if (isValidHttpUrl(item.actionUrl)) {
                                Spacer(modifier = Modifier.height(12.dp))
                                ExternalLinkButton(
                                    label = "Open Link",
                                    onClick = { ExternalActionHelper.openExternalUrl(context, item.actionUrl.orEmpty()) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}
