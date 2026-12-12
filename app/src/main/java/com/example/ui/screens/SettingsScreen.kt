package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppConfig
import com.example.data.AppLanguage
import com.example.data.ExternalActionHelper
import com.example.data.LocalizedCopy
import com.example.data.UiState
import com.example.data.UserPreferences
import com.example.ui.components.GrandGtCard
import com.example.ui.theme.CobaltBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TelegramBlue
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.YouTubeRed

@Composable
fun SettingsScreen(
    copy: LocalizedCopy,
    appConfigState: UiState<AppConfig>,
    userPreferences: UserPreferences,
    onLanguageSelected: (AppLanguage) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onOpenAdminPortal: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val config = (appConfigState as? UiState.Success)?.data ?: AppConfig()
    val appVersion = stringResource(id = R.string.app_version_label)

    var showAboutDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onToggleNotifications(granted)
    }

    if (showAboutDialog) {
        InfoDialog(
            title = "About GRAND GT",
            body = config.aboutText,
            onDismiss = { showAboutDialog = false }
        )
    }

    if (showPrivacyDialog) {
        InfoDialog(
            title = "Privacy Policy",
            body = config.privacyPolicyText,
            onDismiss = { showPrivacyDialog = false }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(copy.settingsTitle, style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
            Text(
                text = "App info, official links, language & admin access",
                style = MaterialTheme.typography.bodySmall,
                color = ElectricCyan
            )
        }

        // Language & Notifications Card
        item {
            GrandGtCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Language, contentDescription = null, tint = ElectricCyan)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Language Selection", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AppLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = userPreferences.language == lang,
                            onClick = { onLanguageSelected(lang) },
                            label = { Text(lang.displayName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricCyan.copy(alpha = 0.2f),
                                selectedLabelColor = ElectricCyan
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Notifications, contentDescription = null, tint = NeonViolet)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Push Notifications", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Text("Files, Study updates & YouTube Live", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    Switch(
                        checked = userPreferences.notificationsEnabled,
                        onCheckedChange = { enabled ->
                            if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                onToggleNotifications(enabled)
                            }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ObsidianVoid,
                            checkedTrackColor = ElectricCyan
                        )
                    )
                }
            }
        }

        // Official Social Links
        item {
            Text("Official Channels", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SettingsRowCard(
                    title = "YouTube Channel",
                    subtitle = "@gt_fill",
                    icon = Icons.Default.PlayArrow,
                    iconTint = YouTubeRed,
                    onClick = { ExternalActionHelper.openExternalUrl(context, config.youtubeUrl) },
                    testTag = "settings_youtube_row"
                )
                SettingsRowCard(
                    title = "Telegram Channel",
                    subtitle = "t.me/GT_FILL",
                    icon = Icons.AutoMirrored.Filled.Send,
                    iconTint = TelegramBlue,
                    onClick = { ExternalActionHelper.openExternalUrl(context, config.telegramUrl) },
                    testTag = "settings_telegram_row"
                )
                if (config.hasValidWhatsappChannel()) {
                    SettingsRowCard(
                        title = "WhatsApp Channel",
                        subtitle = "Official WhatsApp Broadcast",
                        icon = Icons.Default.Forum,
                        iconTint = WhatsAppGreen,
                        onClick = { ExternalActionHelper.openExternalUrl(context, config.whatsappChannelUrl) },
                        testTag = "settings_whatsapp_channel_row"
                    )
                }
                if (config.hasValidWhatsappGroup()) {
                    SettingsRowCard(
                        title = "WhatsApp Group",
                        subtitle = "Official Community Group",
                        icon = Icons.Default.Forum,
                        iconTint = WhatsAppGreen,
                        onClick = { ExternalActionHelper.openExternalUrl(context, config.whatsappGroupUrl) },
                        testTag = "settings_whatsapp_group_row"
                    )
                }
            }
        }

        // App Information & Actions
        item {
            Text("Information & Support", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SettingsRowCard(
                    title = "About GRAND GT",
                    subtitle = "Learn about the Gaming & Study platform",
                    icon = Icons.Default.Info,
                    iconTint = ElectricCyan,
                    onClick = { showAboutDialog = true },
                    testTag = "settings_about_row"
                )
                SettingsRowCard(
                    title = "Privacy Policy",
                    subtitle = "Data & privacy commitments",
                    icon = Icons.Default.PrivacyTip,
                    iconTint = CobaltBlue,
                    onClick = { showPrivacyDialog = true },
                    testTag = "settings_privacy_row"
                )
                SettingsRowCard(
                    title = "Contact Us",
                    subtitle = config.contactEmail,
                    icon = Icons.Default.Email,
                    iconTint = ElectricCyan,
                    onClick = { ExternalActionHelper.contactSupport(context, config.contactEmail) },
                    testTag = "settings_contact_row"
                )
                SettingsRowCard(
                    title = "Share App",
                    subtitle = "Invite friends to GRAND GT",
                    icon = Icons.Default.Share,
                    iconTint = NeonViolet,
                    onClick = { ExternalActionHelper.shareApp(context) },
                    testTag = "settings_share_row"
                )
                SettingsRowCard(
                    title = "App Version",
                    subtitle = "v$appVersion (Production Build)",
                    icon = Icons.Default.Verified,
                    iconTint = ElectricCyan,
                    onClick = {},
                    showChevron = false
                )
            }
        }

        // Separate Secure Admin Portal Entry
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                onClick = onOpenAdminPortal,
                modifier = Modifier.fillMaxWidth().testTag("settings_admin_portal_button"),
                shape = RoundedCornerShape(18.dp),
                color = ObsidianElevated,
                border = BorderStroke(1.dp, Brush.horizontalGradient(listOf(NeonViolet, ElectricCyan)))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(NeonViolet.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.AdminPanelSettings, contentDescription = "Admin Portal", tint = NeonViolet)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(copy.adminPortalTitle, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(
                            text = "Authorized administrators only",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = ElectricCyan)
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun SettingsRowCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    onClick: () -> Unit,
    showChevron: Boolean = true,
    testTag: String = ""
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
        color = ObsidianCard,
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconTint.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = iconTint, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            if (showChevron) {
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextSecondary)
            }
        }
    }
}

@Composable
private fun InfoDialog(
    title: String,
    body: String,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCard,
        title = { Text(title, style = MaterialTheme.typography.titleLarge, color = TextPrimary) },
        text = { Text(body, style = MaterialTheme.typography.bodyMedium, color = TextSecondary) },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = ElectricCyan)
            }
        }
    )
}
