package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Subscriptions
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppConfig
import com.example.data.Category
import com.example.data.ExternalActionHelper
import com.example.data.GamingFile
import com.example.data.GamingFileType
import com.example.data.LocalizedCopy
import com.example.data.SectionType
import com.example.data.UiState
import com.example.data.UpdateCategory
import com.example.data.UpdateItem
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.FullscreenImageViewerDialog
import com.example.ui.components.GradientActionButton
import com.example.ui.components.GrandGtCard
import com.example.ui.components.LiveStatusChip
import com.example.ui.components.LoadingStateCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.CobaltBlue
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TelegramBlue
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.YouTubeRed

@Composable
fun GamingScreen(
    copy: LocalizedCopy,
    appConfigState: UiState<AppConfig>,
    categoriesState: UiState<List<Category>>,
    gamingFilesState: UiState<List<GamingFile>>,
    updatesState: UiState<List<UpdateItem>>,
    searchQuery: String,
    selectedType: GamingFileType?,
    selectedCategory: String?,
    onSearchChange: (String) -> Unit,
    onSelectType: (GamingFileType?) -> Unit,
    onSelectCategory: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val config = (appConfigState as? UiState.Success)?.data ?: AppConfig()
    val gamingCategories = ((categoriesState as? UiState.Success)?.data ?: emptyList())
        .filter { it.sectionEnum() == SectionType.GAMING }
    val allFiles = (gamingFilesState as? UiState.Success)?.data ?: emptyList()

    val filteredFiles = remember(allFiles, searchQuery, selectedType, selectedCategory) {
        allFiles.filter { file ->
            val matchesQuery = searchQuery.isBlank() ||
                file.title.contains(searchQuery, ignoreCase = true) ||
                file.description.contains(searchQuery, ignoreCase = true) ||
                file.category.contains(searchQuery, ignoreCase = true)
            val matchesType = selectedType == null || file.fileTypeEnum() == selectedType
            val matchesCategory = selectedCategory == null || file.category.equals(selectedCategory, ignoreCase = true)
            matchesQuery && matchesType && matchesCategory
        }
    }

    val gamingUpdates = remember(updatesState) {
        ((updatesState as? UiState.Success)?.data ?: emptyList()).filter {
            it.categoryEnum() in listOf(
                UpdateCategory.GAMING_NEWS,
                UpdateCategory.APP_UPDATE,
                UpdateCategory.ANNOUNCEMENT,
                UpdateCategory.IMPORTANT_NOTICE
            )
        }
    }

    var previewImageFile by remember { mutableStateOf<GamingFile?>(null) }

    previewImageFile?.let { file ->
        FullscreenImageViewerDialog(
            title = file.title,
            imageUrl = file.fileUrl,
            onDownload = { ExternalActionHelper.downloadFile(context, file.fileUrl, file.title, "jpg") },
            onDismiss = { previewImageFile = null }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp)
                    .clip(RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_gaming_banner),
                    contentDescription = "GRAND GT Gaming",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(ObsidianVoid.copy(alpha = 0.25f), ObsidianVoid.copy(alpha = 0.9f))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Text(
                        text = copy.gamingSectionTitle,
                        style = MaterialTheme.typography.headlineLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = copy.gamingSectionSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = ElectricCyan
                    )
                }
            }
        }

        // A. YouTube Channel Card
        item {
            GrandGtCard(
                accentBrush = Brush.linearGradient(listOf(YouTubeRed.copy(alpha = 0.7f), NeonViolet.copy(alpha = 0.35f)))
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(YouTubeRed.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "YouTube Logo",
                            tint = YouTubeRed,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Official YouTube Channel", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text("@gt_fill", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { ExternalActionHelper.openExternalUrl(context, config.youtubeUrl) },
                        modifier = Modifier.weight(1f).height(46.dp).testTag("gaming_youtube_subscribe_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = YouTubeRed),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Subscriptions, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Subscribe", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { ExternalActionHelper.openExternalUrl(context, config.youtubeUrl) },
                        modifier = Modifier.weight(1f).height(46.dp).testTag("gaming_youtube_open_button"),
                        border = BorderStroke(1.dp, YouTubeRed.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Open Channel", color = TextPrimary)
                    }
                }
            }
        }

        // B. Telegram Channel Card
        item {
            GrandGtCard(
                accentBrush = Brush.linearGradient(listOf(TelegramBlue.copy(alpha = 0.7f), CobaltBlue.copy(alpha = 0.35f)))
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(TelegramBlue.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Telegram Logo",
                            tint = TelegramBlue,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Official Telegram Channel", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text("t.me/GT_FILL", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { ExternalActionHelper.openExternalUrl(context, config.telegramUrl) },
                        modifier = Modifier.weight(1f).height(46.dp).testTag("gaming_telegram_join_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = TelegramBlue),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Join Channel", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { ExternalActionHelper.openExternalUrl(context, config.telegramUrl) },
                        modifier = Modifier.weight(1f).height(46.dp).testTag("gaming_telegram_open_button"),
                        border = BorderStroke(1.dp, TelegramBlue.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Open Telegram", color = TextPrimary)
                    }
                }
            }
        }

        // C. WhatsApp Card (hidden until admin configures valid links)
        if (config.hasValidWhatsapp()) {
            item {
                GrandGtCard(
                    accentBrush = Brush.linearGradient(listOf(WhatsAppGreen.copy(alpha = 0.7f), ElectricCyan.copy(alpha = 0.3f)))
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(WhatsAppGreen.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Forum,
                                contentDescription = "WhatsApp Logo",
                                tint = WhatsAppGreen,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Official WhatsApp", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("Verified Admin Links", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (config.hasValidWhatsappChannel()) {
                            Button(
                                onClick = { ExternalActionHelper.openExternalUrl(context, config.whatsappChannelUrl) },
                                modifier = Modifier.weight(1f).height(46.dp).testTag("gaming_whatsapp_channel_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = ObsidianVoid),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("WhatsApp Channel", fontWeight = FontWeight.Bold)
                            }
                        }
                        if (config.hasValidWhatsappGroup()) {
                            OutlinedButton(
                                onClick = { ExternalActionHelper.openExternalUrl(context, config.whatsappGroupUrl) },
                                modifier = Modifier.weight(1f).height(46.dp).testTag("gaming_whatsapp_group_button"),
                                border = BorderStroke(1.dp, WhatsAppGreen),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("WhatsApp Group", color = WhatsAppGreen)
                            }
                        }
                    }
                }
            }
        }

        // F. YouTube Live Section
        item {
            GrandGtCard(
                accentBrush = Brush.linearGradient(
                    if (config.hasActiveLiveStream()) listOf(CrimsonAlert, YouTubeRed)
                    else listOf(ObsidianBorder, CobaltBlue.copy(alpha = 0.4f))
                )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LiveTv, contentDescription = null, tint = if (config.hasActiveLiveStream()) CrimsonAlert else ElectricCyan)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(copy.youtubeLive, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    }
                    LiveStatusChip(active = config.hasActiveLiveStream())
                }
                Spacer(modifier = Modifier.height(10.dp))
                if (config.hasActiveLiveStream()) {
                    Text(
                        text = config.youtubeLiveTitle.ifBlank { "GRAND GT Live Gaming Stream" },
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    GradientActionButton(
                        text = "Watch Live Stream",
                        icon = Icons.Default.PlayArrow,
                        onClick = { ExternalActionHelper.openExternalUrl(context, config.youtubeLiveUrl) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = listOf(CrimsonAlert, YouTubeRed),
                        testTag = "gaming_watch_live_button"
                    )
                } else {
                    Text(
                        text = copy.liveOfflineMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }

        // D. Gaming Panel / Files Header & Filters
        item {
            Text(
                text = copy.gamingFilesTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier.fillMaxWidth().testTag("gaming_search_input"),
                placeholder = { Text("Search APKs, ZIPs, configs, PDFs...", color = TextSecondary) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = ElectricCyan) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear search", tint = TextSecondary)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ElectricCyan,
                    unfocusedBorderColor = ObsidianBorder,
                    focusedContainerColor = ObsidianCard,
                    unfocusedContainerColor = ObsidianCard,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedType == null,
                        onClick = { onSelectType(null) },
                        label = { Text("All Types") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricCyan.copy(alpha = 0.2f),
                            selectedLabelColor = ElectricCyan
                        )
                    )
                }
                items(GamingFileType.entries) { type ->
                    FilterChip(
                        selected = selectedType == type,
                        onClick = { onSelectType(if (selectedType == type) null else type) },
                        label = { Text(type.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricCyan.copy(alpha = 0.2f),
                            selectedLabelColor = ElectricCyan
                        )
                    )
                }
            }
            if (gamingCategories.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { onSelectCategory(null) },
                            label = { Text("All Categories") }
                        )
                    }
                    items(gamingCategories, key = { it.id }) { cat ->
                        FilterChip(
                            selected = selectedCategory.equals(cat.name, ignoreCase = true),
                            onClick = {
                                onSelectCategory(
                                    if (selectedCategory.equals(cat.name, ignoreCase = true)) null else cat.name
                                )
                            },
                            label = { Text(cat.name) }
                        )
                    }
                }
            }
        }

        // Gaming Files List
        when (gamingFilesState) {
            is UiState.Loading -> item { LoadingStateCard("Loading gaming files...") }
            is UiState.Error -> item { ErrorStateCard(gamingFilesState.message) }
            is UiState.Success -> {
                if (filteredFiles.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "No Gaming Files Available",
                            subtitle = "Admins can upload APKs, ZIP packs, PDFs, images, or videos from the Admin Dashboard.",
                            icon = Icons.Default.SportsEsports
                        )
                    }
                } else {
                    items(filteredFiles, key = { it.id }) { file ->
                        GamingFileCard(
                            file = file,
                            onDownload = {
                                val ext = when (file.fileTypeEnum()) {
                                    GamingFileType.APK -> "apk"
                                    GamingFileType.ZIP -> "zip"
                                    GamingFileType.PDF -> "pdf"
                                    GamingFileType.IMAGE -> "jpg"
                                    GamingFileType.VIDEO -> "mp4"
                                    GamingFileType.OTHER -> ""
                                }
                                ExternalActionHelper.downloadFile(context, file.fileUrl, file.title, ext)
                            },
                            onPreview = {
                                when (file.fileTypeEnum()) {
                                    GamingFileType.IMAGE -> previewImageFile = file
                                    else -> ExternalActionHelper.openExternalUrl(context, file.fileUrl)
                                }
                            }
                        )
                    }
                }
            }
        }

        // E. Gaming Updates Section
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Gaming Updates & Notices",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )
        }

        if (gamingUpdates.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No Gaming Updates Yet",
                    subtitle = "Latest gaming news, app updates, and important notices will appear here.",
                    icon = Icons.Default.SportsEsports
                )
            }
        } else {
            items(gamingUpdates.take(6), key = { it.id }) { item ->
                GrandGtCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatusBadge(text = item.categoryEnum().label, color = ElectricCyan)
                        StatusBadge(text = item.priorityEnum().label, color = NeonViolet)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(item.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(item.body, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun GamingFileCard(
    file: GamingFile,
    onDownload: () -> Unit,
    onPreview: () -> Unit
) {
    val fileIcon = when (file.fileTypeEnum()) {
        GamingFileType.APK -> Icons.Default.Android
        GamingFileType.ZIP -> Icons.Default.FolderZip
        GamingFileType.PDF -> Icons.Default.PictureAsPdf
        GamingFileType.IMAGE -> Icons.Default.Image
        GamingFileType.VIDEO -> Icons.Default.VideoFile
        GamingFileType.OTHER -> Icons.Default.InsertDriveFile
    }

    GrandGtCard {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ObsidianElevated),
                contentAlignment = Alignment.Center
            ) {
                Icon(fileIcon, contentDescription = file.fileType, tint = ElectricCyan, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadge(text = file.fileTypeEnum().label, color = ElectricCyan)
                    StatusBadge(text = file.category.ifBlank { "General" }, color = NeonViolet)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = file.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                if (file.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = file.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Size: ${file.fileSize}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    Text(
                        text = "Uploaded: ${file.uploadDateLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GradientActionButton(
                text = "Download",
                icon = Icons.Default.Download,
                onClick = onDownload,
                modifier = Modifier.weight(1f),
                colors = listOf(CobaltBlue, ElectricCyan),
                testTag = "gaming_download_${file.id}"
            )
            if (file.fileTypeEnum() in listOf(GamingFileType.IMAGE, GamingFileType.VIDEO, GamingFileType.PDF)) {
                OutlinedButton(
                    onClick = onPreview,
                    modifier = Modifier.height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, NeonViolet.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = if (file.fileTypeEnum() == GamingFileType.IMAGE) "View" else "Open",
                        color = NeonViolet
                    )
                }
            }
        }
    }
}
