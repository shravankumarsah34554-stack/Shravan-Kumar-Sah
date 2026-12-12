package com.example.ui.screens

import android.net.Uri
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AppConfig
import com.example.data.AppNotification
import com.example.data.Category
import com.example.data.GamingFile
import com.example.data.StudyMaterial
import com.example.data.UiState
import com.example.data.UpdateItem
import com.example.ui.components.GradientActionButton
import com.example.ui.components.GrandGtCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.CobaltBlue
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.AdminActionState
import com.example.viewmodel.AdminAuthState

@Composable
fun AdminScreen(
    adminAuthState: AdminAuthState,
    adminActionState: AdminActionState,
    appConfigState: UiState<AppConfig>,
    categoriesState: UiState<List<Category>>,
    gamingFilesState: UiState<List<GamingFile>>,
    studyMaterialsState: UiState<List<StudyMaterial>>,
    updatesState: UiState<List<UpdateItem>>,
    notificationsState: UiState<List<AppNotification>>,
    onBack: () -> Unit,
    onSignInAdmin: () -> Unit,
    onSignOutAdmin: () -> Unit,
    onClearActionState: () -> Unit,
    onSaveConfig: (AppConfig) -> Unit,
    onSaveGamingFile: (GamingFile, Uri?, String?) -> Unit,
    onDeleteGamingFile: (String) -> Unit,
    onSaveStudyMaterial: (StudyMaterial, Uri?, String?) -> Unit,
    onDeleteStudyMaterial: (String) -> Unit,
    onSaveUpdate: (UpdateItem) -> Unit,
    onDeleteUpdate: (String) -> Unit,
    onSaveCategory: (Category) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onPublishNotification: (AppNotification) -> Unit,
    onDeleteNotification: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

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
            Column(modifier = Modifier.weight(1f)) {
                Text("ADMIN DASHBOARD", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                Text("Protected by Firebase Auth & Firestore Rules", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
            }
            if (adminAuthState is AdminAuthState.Authorized || adminAuthState is AdminAuthState.Unauthorized) {
                IconButton(onClick = onSignOutAdmin, modifier = Modifier.testTag("admin_signout_button")) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Sign out", tint = CrimsonAlert)
                }
            }
        }

        // Action Status Banner
        when (adminActionState) {
            is AdminActionState.Working -> {
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)) {
                    Text(adminActionState.label, style = MaterialTheme.typography.labelMedium, color = ElectricCyan)
                    Spacer(modifier = Modifier.height(4.dp))
                    if (adminActionState.progress != null) {
                        LinearProgressIndicator(progress = { adminActionState.progress }, modifier = Modifier.fillMaxWidth())
                    } else {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                }
            }
            is AdminActionState.Success -> {
                GrandGtCard(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StatusBadge(text = "SAVED", color = EmeraldLive)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(adminActionState.message, color = TextPrimary, modifier = Modifier.weight(1f))
                    }
                }
                LaunchedEffect(adminActionState) {
                    kotlinx.coroutines.delay(2500)
                    onClearActionState()
                }
            }
            is AdminActionState.Error -> {
                GrandGtCard(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StatusBadge(text = "ERROR", color = CrimsonAlert)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(adminActionState.message, color = TextPrimary, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            AdminActionState.Idle -> Unit
        }

        when (adminAuthState) {
            is AdminAuthState.SignedOut, is AdminAuthState.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    GrandGtCard {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = NeonViolet,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Administrator Authentication", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Normal users do not need an account. Sign in with an authorized administrator Firebase account to upload Gaming files, Study PDFs, manage YouTube Live, WhatsApp links, and publish notifications.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        if (adminAuthState is AdminAuthState.Error) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(adminAuthState.message, color = CrimsonAlert, style = MaterialTheme.typography.bodySmall)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        GradientActionButton(
                            text = "Sign In as Administrator",
                            icon = Icons.Default.AdminPanelSettings,
                            onClick = onSignInAdmin,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "admin_signin_button"
                        )
                    }
                }
            }
            is AdminAuthState.Authenticating -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = ElectricCyan)
                }
            }
            is AdminAuthState.Unauthorized -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    GrandGtCard {
                        StatusBadge(text = "ACCESS DENIED", color = CrimsonAlert)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Unauthorized Account", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${adminAuthState.email.ifBlank { "This account" }} is not listed in the Firestore admins registry. Server security rules block all administrative writes.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        OutlinedButton(
                            onClick = onSignOutAdmin,
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(1.dp, CrimsonAlert)
                        ) {
                            Text("Sign Out", color = CrimsonAlert)
                        }
                    }
                }
            }
            is AdminAuthState.Authorized -> {
                AdminDashboardContent(
                    adminEmail = adminAuthState.email,
                    config = (appConfigState as? UiState.Success)?.data ?: AppConfig(),
                    categories = (categoriesState as? UiState.Success)?.data ?: emptyList(),
                    gamingFiles = (gamingFilesState as? UiState.Success)?.data ?: emptyList(),
                    studyMaterials = (studyMaterialsState as? UiState.Success)?.data ?: emptyList(),
                    updates = (updatesState as? UiState.Success)?.data ?: emptyList(),
                    notifications = (notificationsState as? UiState.Success)?.data ?: emptyList(),
                    onSaveConfig = onSaveConfig,
                    onSaveGamingFile = onSaveGamingFile,
                    onDeleteGamingFile = onDeleteGamingFile,
                    onSaveStudyMaterial = onSaveStudyMaterial,
                    onDeleteStudyMaterial = onDeleteStudyMaterial,
                    onSaveUpdate = onSaveUpdate,
                    onDeleteUpdate = onDeleteUpdate,
                    onSaveCategory = onSaveCategory,
                    onDeleteCategory = onDeleteCategory,
                    onPublishNotification = onPublishNotification,
                    onDeleteNotification = onDeleteNotification
                )
            }
        }
    }
}

@Composable
private fun AdminDashboardContent(
    adminEmail: String,
    config: AppConfig,
    categories: List<Category>,
    gamingFiles: List<GamingFile>,
    studyMaterials: List<StudyMaterial>,
    updates: List<UpdateItem>,
    notifications: List<AppNotification>,
    onSaveConfig: (AppConfig) -> Unit,
    onSaveGamingFile: (GamingFile, Uri?, String?) -> Unit,
    onDeleteGamingFile: (String) -> Unit,
    onSaveStudyMaterial: (StudyMaterial, Uri?, String?) -> Unit,
    onDeleteStudyMaterial: (String) -> Unit,
    onSaveUpdate: (UpdateItem) -> Unit,
    onDeleteUpdate: (String) -> Unit,
    onSaveCategory: (Category) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onPublishNotification: (AppNotification) -> Unit,
    onDeleteNotification: (String) -> Unit
) {
    val tabs = listOf("Gaming", "Study", "Updates", "Links & Live", "Notify")
    var selectedTab by remember { mutableIntStateOf(0) }

    var editingGaming by remember { mutableStateOf<GamingFile?>(null) }
    var showGamingDialog by remember { mutableStateOf(false) }

    var editingStudy by remember { mutableStateOf<StudyMaterial?>(null) }
    var showStudyDialog by remember { mutableStateOf(false) }

    var editingUpdate by remember { mutableStateOf<UpdateItem?>(null) }
    var showUpdateDialog by remember { mutableStateOf(false) }

    var showCategoryDialog by remember { mutableStateOf(false) }
    var showNotificationDialog by remember { mutableStateOf(false) }

    if (showGamingDialog) {
        GamingFileEditorDialog(
            initial = editingGaming,
            onDismiss = { showGamingDialog = false },
            onSave = { model, uri, name ->
                showGamingDialog = false
                onSaveGamingFile(model, uri, name)
            }
        )
    }

    if (showStudyDialog) {
        StudyMaterialEditorDialog(
            initial = editingStudy,
            onDismiss = { showStudyDialog = false },
            onSave = { model, uri, name ->
                showStudyDialog = false
                onSaveStudyMaterial(model, uri, name)
            }
        )
    }

    if (showUpdateDialog) {
        UpdateEditorDialog(
            initial = editingUpdate,
            onDismiss = { showUpdateDialog = false },
            onSave = { model ->
                showUpdateDialog = false
                onSaveUpdate(model)
            }
        )
    }

    if (showCategoryDialog) {
        CategoryEditorDialog(
            onDismiss = { showCategoryDialog = false },
            onSave = { cat ->
                showCategoryDialog = false
                onSaveCategory(cat)
            }
        )
    }

    if (showNotificationDialog) {
        NotificationComposerDialog(
            onDismiss = { showNotificationDialog = false },
            onPublish = { note ->
                showNotificationDialog = false
                onPublishNotification(note)
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatusBadge(text = "ADMIN VERIFIED", color = EmeraldLive)
            Spacer(modifier = Modifier.width(8.dp))
            Text(adminEmail, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        }

        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = ObsidianSurface,
            contentColor = ElectricCyan,
            edgePadding = 12.dp
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title) }
                )
            }
        }

        when (selectedTab) {
            0 -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    GradientActionButton(
                        text = "Upload / Add Gaming File",
                        icon = Icons.Default.Add,
                        onClick = {
                            editingGaming = null
                            showGamingDialog = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "admin_add_gaming_button"
                    )
                }
                items(gamingFiles, key = { it.id }) { file ->
                    GrandGtCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(file.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text("${file.fileType} • ${file.category} • ${file.fileSize}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            IconButton(onClick = { editingGaming = file; showGamingDialog = true }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit", tint = ElectricCyan)
                            }
                            IconButton(onClick = { onDeleteGamingFile(file.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = CrimsonAlert)
                            }
                        }
                    }
                }
            }
            1 -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    GradientActionButton(
                        text = "Add Study Material / PDF / Video",
                        icon = Icons.Default.Add,
                        onClick = {
                            editingStudy = null
                            showStudyDialog = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = listOf(CobaltBlue, NeonViolet),
                        testTag = "admin_add_study_button"
                    )
                }
                items(studyMaterials, key = { it.id }) { mat ->
                    GrandGtCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(mat.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text("${mat.className} → ${mat.subject} → ${mat.chapter}", style = MaterialTheme.typography.bodySmall, color = ElectricCyan)
                            }
                            IconButton(onClick = { editingStudy = mat; showStudyDialog = true }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit", tint = ElectricCyan)
                            }
                            IconButton(onClick = { onDeleteStudyMaterial(mat.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = CrimsonAlert)
                            }
                        }
                    }
                }
            }
            2 -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GradientActionButton(
                            text = "New Update",
                            icon = Icons.Default.Add,
                            onClick = { editingUpdate = null; showUpdateDialog = true },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = { showCategoryDialog = true },
                            modifier = Modifier.height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, NeonViolet)
                        ) {
                            Icon(Icons.Default.Category, contentDescription = null, tint = NeonViolet)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add Category", color = NeonViolet)
                        }
                    }
                }
                if (categories.isNotEmpty()) {
                    item {
                        Text("Managed Categories", style = MaterialTheme.typography.titleSmall, color = ElectricCyan)
                    }
                    items(categories, key = { it.id }) { cat ->
                        GrandGtCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(cat.name, color = TextPrimary, style = MaterialTheme.typography.titleSmall)
                                    Text(cat.section, color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                                }
                                IconButton(onClick = { onDeleteCategory(cat.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = CrimsonAlert)
                                }
                            }
                        }
                    }
                }
                item {
                    Text("Published Updates & Announcements", style = MaterialTheme.typography.titleSmall, color = ElectricCyan)
                }
                items(updates, key = { it.id }) { item ->
                    GrandGtCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text("${item.categoryEnum().label} • ${item.priorityEnum().label}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            IconButton(onClick = { editingUpdate = item; showUpdateDialog = true }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit", tint = ElectricCyan)
                            }
                            IconButton(onClick = { onDeleteUpdate(item.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = CrimsonAlert)
                            }
                        }
                    }
                }
            }
            3 -> {
                ConfigEditorTab(config = config, onSaveConfig = onSaveConfig)
            }
            4 -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    GradientActionButton(
                        text = "Publish New Notification",
                        icon = Icons.Default.NotificationsActive,
                        onClick = { showNotificationDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                items(notifications, key = { it.id }) { note ->
                    GrandGtCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(note.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text("${note.typeEnum().label} • ${note.message}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            IconButton(onClick = { onDeleteNotification(note.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = CrimsonAlert)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ConfigEditorTab(
    config: AppConfig,
    onSaveConfig: (AppConfig) -> Unit
) {
    var youtubeUrl by remember(config) { mutableStateOf(config.youtubeUrl) }
    var telegramUrl by remember(config) { mutableStateOf(config.telegramUrl) }
    var whatsappChannelUrl by remember(config) { mutableStateOf(config.whatsappChannelUrl) }
    var whatsappGroupUrl by remember(config) { mutableStateOf(config.whatsappGroupUrl) }
    var youtubeLiveUrl by remember(config) { mutableStateOf(config.youtubeLiveUrl) }
    var youtubeLiveTitle by remember(config) { mutableStateOf(config.youtubeLiveTitle) }
    var liveActive by remember(config) { mutableStateOf(config.liveActive) }
    var contactEmail by remember(config) { mutableStateOf(config.contactEmail) }
    var aboutText by remember(config) { mutableStateOf(config.aboutText) }
    var privacyText by remember(config) { mutableStateOf(config.privacyPolicyText) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("YouTube Live Stream", style = MaterialTheme.typography.titleMedium, color = ElectricCyan)
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Stream Currently Live", color = TextPrimary)
                Switch(checked = liveActive, onCheckedChange = { liveActive = it })
            }
            OutlinedTextField(value = youtubeLiveTitle, onValueChange = { youtubeLiveTitle = it }, label = { Text("Live Stream Title") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(value = youtubeLiveUrl, onValueChange = { youtubeLiveUrl = it }, label = { Text("YouTube Live URL (https://...)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        }
        item {
            Text("Social Media & WhatsApp Links", style = MaterialTheme.typography.titleMedium, color = ElectricCyan)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(value = youtubeUrl, onValueChange = { youtubeUrl = it }, label = { Text("YouTube Channel URL") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(value = telegramUrl, onValueChange = { telegramUrl = it }, label = { Text("Telegram Channel URL") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(value = whatsappChannelUrl, onValueChange = { whatsappChannelUrl = it }, label = { Text("WhatsApp Channel URL (leave blank to hide)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(value = whatsappGroupUrl, onValueChange = { whatsappGroupUrl = it }, label = { Text("WhatsApp Group URL (leave blank to hide)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        }
        item {
            Text("App Information", style = MaterialTheme.typography.titleMedium, color = ElectricCyan)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(value = contactEmail, onValueChange = { contactEmail = it }, label = { Text("Contact Email") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(value = aboutText, onValueChange = { aboutText = it }, label = { Text("About GRAND GT") }, modifier = Modifier.fillMaxWidth(), maxLines = 4)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(value = privacyText, onValueChange = { privacyText = it }, label = { Text("Privacy Policy") }, modifier = Modifier.fillMaxWidth(), maxLines = 4)
        }
        item {
            GradientActionButton(
                text = "Save All Links & Config",
                icon = Icons.Default.Save,
                onClick = {
                    onSaveConfig(
                        config.copy(
                            youtubeUrl = youtubeUrl,
                            telegramUrl = telegramUrl,
                            whatsappChannelUrl = whatsappChannelUrl,
                            whatsappGroupUrl = whatsappGroupUrl,
                            youtubeLiveUrl = youtubeLiveUrl,
                            youtubeLiveTitle = youtubeLiveTitle,
                            liveActive = liveActive,
                            contactEmail = contactEmail,
                            aboutText = aboutText,
                            privacyPolicyText = privacyText
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
