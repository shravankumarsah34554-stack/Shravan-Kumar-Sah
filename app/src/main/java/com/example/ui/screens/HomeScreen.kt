package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppConfig
import com.example.data.AppNotification
import com.example.data.ExternalActionHelper
import com.example.data.GamingFile
import com.example.data.LocalizedCopy
import com.example.data.StudyMaterial
import com.example.data.UiState
import com.example.data.UpdateItem
import com.example.data.UpdatePriority
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.GrandGtCard
import com.example.ui.components.LiveStatusChip
import com.example.ui.components.LoadingStateCard
import com.example.ui.components.SocialActionRow
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CobaltBlue
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun HomeScreen(
    copy: LocalizedCopy,
    appConfigState: UiState<AppConfig>,
    gamingFilesState: UiState<List<GamingFile>>,
    studyMaterialsState: UiState<List<StudyMaterial>>,
    updatesState: UiState<List<UpdateItem>>,
    notificationsState: UiState<List<AppNotification>>,
    seenNotificationCount: Int,
    onOpenGaming: () -> Unit,
    onOpenStudy: () -> Unit,
    onOpenUpdates: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenNotifications: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val config = (appConfigState as? UiState.Success)?.data ?: AppConfig()
    val gamingCount = (gamingFilesState as? UiState.Success)?.data?.size ?: 0
    val studyCount = (studyMaterialsState as? UiState.Success)?.data?.size ?: 0
    val notificationList = (notificationsState as? UiState.Success)?.data ?: emptyList()
    val unreadCount = (notificationList.size - seenNotificationCount).coerceAtLeast(0)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Brand Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.grand_gt_icon),
                    contentDescription = "GRAND GT",
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, ElectricCyan.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "GRAND GT",
                        style = TextStyle(
                            fontFamily = OrbitronFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 22.sp,
                            letterSpacing = 1.5.sp,
                            brush = Brush.linearGradient(listOf(ElectricCyan, CobaltBlue, NeonViolet))
                        )
                    )
                    Text(
                        text = "GAMING & STUDY PLATFORM",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
                IconButton(
                    onClick = onOpenNotifications,
                    modifier = Modifier.testTag("home_notifications_button")
                ) {
                    BadgedBox(
                        badge = {
                            if (unreadCount > 0) {
                                Badge(containerColor = CrimsonAlert, contentColor = Color.White) {
                                    Text(text = unreadCount.coerceAtMost(99).toString())
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notifications",
                            tint = ElectricCyan
                        )
                    }
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("home_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Settings",
                        tint = TextPrimary
                    )
                }
            }
        }

        // Live Stream Alert Banner if active
        if (config.hasActiveLiveStream()) {
            item {
                GrandGtCard(
                    accentBrush = Brush.linearGradient(listOf(CrimsonAlert, NeonViolet)),
                    onClick = { ExternalActionHelper.openExternalUrl(context, config.youtubeLiveUrl) }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LiveStatusChip(active = true)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = config.youtubeLiveTitle.ifBlank { "GRAND GT Live Stream" },
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Watch Live",
                            tint = ElectricCyan
                        )
                    }
                }
            }
        }

        // Two Main Sections: GAMING & STUDY
        item {
            HeroSectionCard(
                title = copy.gamingSectionTitle,
                subtitle = copy.gamingSectionSubtitle,
                badgeText = "$gamingCount Files",
                imageRes = R.drawable.img_gaming_banner,
                icon = Icons.Default.SportsEsports,
                gradientColors = listOf(ElectricCyan, CobaltBlue),
                onClick = onOpenGaming,
                testTag = "home_gaming_card"
            )
        }

        item {
            HeroSectionCard(
                title = copy.studySectionTitle,
                subtitle = copy.studySectionSubtitle,
                badgeText = "$studyCount Materials",
                imageRes = R.drawable.img_study_banner,
                icon = Icons.Default.School,
                gradientColors = listOf(CobaltBlue, NeonViolet),
                onClick = onOpenStudy,
                testTag = "home_study_card"
            )
        }

        // Official Social Buttons
        item {
            Text(
                text = copy.communityChannels,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(10.dp))
            SocialActionRow(config = config, context = context)
        }

        // Latest Announcements Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = copy.latestAnnouncements,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onOpenUpdates) {
                    Text("View All", color = ElectricCyan)
                }
            }
        }

        when (updatesState) {
            is UiState.Loading -> item { LoadingStateCard("Loading announcements...") }
            is UiState.Error -> item { ErrorStateCard(updatesState.message) }
            is UiState.Success -> {
                val recent = updatesState.data.take(4)
                if (recent.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "No Announcements Yet",
                            subtitle = "New gaming news and study announcements published by admin will appear here automatically.",
                            icon = Icons.Default.Campaign
                        )
                    }
                } else {
                    items(recent, key = { it.id }) { update ->
                        val priorityColor = when (update.priorityEnum()) {
                            UpdatePriority.URGENT -> CrimsonAlert
                            UpdatePriority.HIGH -> AmberGold
                            UpdatePriority.NORMAL -> ElectricCyan
                        }
                        GrandGtCard(
                            onClick = {
                                val url = update.actionUrl
                                if (!url.isNullOrBlank()) {
                                    ExternalActionHelper.openExternalUrl(context, url)
                                } else {
                                    onOpenUpdates()
                                }
                            }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusBadge(
                                    text = update.categoryEnum().label,
                                    color = priorityColor
                                )
                                if (update.pinned) {
                                    StatusBadge(text = "PINNED", color = NeonViolet)
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = update.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = update.body,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun HeroSectionCard(
    title: String,
    subtitle: String,
    badgeText: String,
    imageRes: Int,
    icon: ImageVector,
    gradientColors: List<Color>,
    onClick: () -> Unit,
    testTag: String
) {
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(164.dp)
            .clip(shape)
            .background(ObsidianCard)
            .border(1.5.dp, Brush.linearGradient(gradientColors), shape)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = title,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            ObsidianVoid.copy(alpha = 0.92f),
                            ObsidianVoid.copy(alpha = 0.68f),
                            ObsidianVoid.copy(alpha = 0.25f)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Brush.linearGradient(gradientColors)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                }
                StatusBadge(text = badgeText, color = gradientColors.first())
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineLarge,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(ObsidianElevated.copy(alpha = 0.85f))
                        .border(1.dp, gradientColors.first().copy(alpha = 0.6f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Open $title",
                        tint = gradientColors.first(),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
