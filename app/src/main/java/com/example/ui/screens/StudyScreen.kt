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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ExternalActionHelper
import com.example.data.LocalizedCopy
import com.example.data.StudyMaterial
import com.example.data.StudyMaterialType
import com.example.data.UiState
import com.example.data.UpdateCategory
import com.example.data.UpdateItem
import com.example.data.isValidHttpUrl
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.FullscreenImageViewerDialog
import com.example.ui.components.GradientActionButton
import com.example.ui.components.GrandGtCard
import com.example.ui.components.LoadingStateCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.CobaltBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun StudyScreen(
    copy: LocalizedCopy,
    studyMaterialsState: UiState<List<StudyMaterial>>,
    updatesState: UiState<List<UpdateItem>>,
    searchQuery: String,
    selectedClass: String?,
    selectedSubject: String?,
    selectedChapter: String?,
    selectedMaterialType: StudyMaterialType?,
    onSearchChange: (String) -> Unit,
    onSelectClass: (String?) -> Unit,
    onSelectSubject: (String?) -> Unit,
    onSelectChapter: (String?) -> Unit,
    onSelectMaterialType: (StudyMaterialType?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val allMaterials = (studyMaterialsState as? UiState.Success)?.data ?: emptyList()

    val studyAnnouncements = remember(updatesState) {
        ((updatesState as? UiState.Success)?.data ?: emptyList())
            .filter { it.categoryEnum() == UpdateCategory.STUDY_ANNOUNCEMENT }
    }

    val availableClasses = remember(allMaterials) {
        allMaterials.map { it.className }.filter { it.isNotBlank() }.distinct().sorted()
    }

    val availableSubjects = remember(allMaterials, selectedClass) {
        if (selectedClass == null) emptyList()
        else allMaterials
            .filter { it.className.equals(selectedClass, ignoreCase = true) }
            .map { it.subject }
            .filter { it.isNotBlank() }
            .distinct()
            .sorted()
    }

    val availableChapters = remember(allMaterials, selectedClass, selectedSubject) {
        if (selectedClass == null || selectedSubject == null) emptyList()
        else allMaterials
            .filter {
                it.className.equals(selectedClass, ignoreCase = true) &&
                    it.subject.equals(selectedSubject, ignoreCase = true)
            }
            .map { it.chapter }
            .filter { it.isNotBlank() }
            .distinct()
            .sorted()
    }

    val filteredMaterials = remember(
        allMaterials,
        searchQuery,
        selectedClass,
        selectedSubject,
        selectedChapter,
        selectedMaterialType
    ) {
        allMaterials.filter { mat ->
            val matchesSearch = searchQuery.isBlank() ||
                mat.title.contains(searchQuery, ignoreCase = true) ||
                mat.description.contains(searchQuery, ignoreCase = true) ||
                mat.subject.contains(searchQuery, ignoreCase = true) ||
                mat.chapter.contains(searchQuery, ignoreCase = true) ||
                mat.className.contains(searchQuery, ignoreCase = true)
            val matchesClass = selectedClass == null || mat.className.equals(selectedClass, ignoreCase = true)
            val matchesSubject = selectedSubject == null || mat.subject.equals(selectedSubject, ignoreCase = true)
            val matchesChapter = selectedChapter == null || mat.chapter.equals(selectedChapter, ignoreCase = true)
            val matchesType = selectedMaterialType == null || mat.materialTypeEnum() == selectedMaterialType
            matchesSearch && matchesClass && matchesSubject && matchesChapter && matchesType
        }
    }

    var previewImageMaterial by remember { mutableStateOf<StudyMaterial?>(null) }

    previewImageMaterial?.let { mat ->
        FullscreenImageViewerDialog(
            title = mat.title,
            imageUrl = mat.fileUrl,
            onDownload = { ExternalActionHelper.downloadFile(context, mat.fileUrl, mat.title, "jpg") },
            onDismiss = { previewImageMaterial = null }
        )
    }

    val isSearchingOrFiltering = searchQuery.isNotBlank() || selectedMaterialType != null

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp)
                    .clip(RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_study_banner),
                    contentDescription = "GRAND GT Study",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(ObsidianVoid.copy(alpha = 0.2f), ObsidianVoid.copy(alpha = 0.92f))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Text(
                        text = copy.studySectionTitle,
                        style = MaterialTheme.typography.headlineLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = copy.studySectionSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = ElectricCyan
                    )
                }
            }
        }

        // Search & Material Type Filter
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier.fillMaxWidth().testTag("study_search_input"),
                placeholder = { Text("Search notes, books, chapters, questions...", color = TextSecondary) },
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
                        selected = selectedMaterialType == null,
                        onClick = { onSelectMaterialType(null) },
                        label = { Text("All Materials") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricCyan.copy(alpha = 0.2f),
                            selectedLabelColor = ElectricCyan
                        )
                    )
                }
                items(StudyMaterialType.entries) { type ->
                    FilterChip(
                        selected = selectedMaterialType == type,
                        onClick = {
                            onSelectMaterialType(if (selectedMaterialType == type) null else type)
                        },
                        label = { Text(type.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricCyan.copy(alpha = 0.2f),
                            selectedLabelColor = ElectricCyan
                        )
                    )
                }
            }
        }

        // Study Announcements Banner if any
        if (studyAnnouncements.isNotEmpty() && selectedClass == null && !isSearchingOrFiltering) {
            item {
                GrandGtCard(
                    accentBrush = Brush.linearGradient(listOf(NeonViolet, ElectricCyan))
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Campaign, contentDescription = null, tint = ElectricCyan)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Study Announcements", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    studyAnnouncements.take(2).forEach { ann ->
                        Text(
                            text = "• ${ann.title}: ${ann.body}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }
            }
        }

        // Breadcrumb Navigation: Class -> Subject -> Chapter -> Material
        if (selectedClass != null) {
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        Surface(
                            onClick = { onSelectClass(null) },
                            shape = RoundedCornerShape(10.dp),
                            color = ObsidianElevated
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ElectricCyan, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Classes", style = MaterialTheme.typography.labelMedium, color = ElectricCyan)
                            }
                        }
                    }
                    item {
                        BreadcrumbChip(
                            label = selectedClass,
                            selected = selectedSubject == null,
                            onClick = { onSelectSubject(null) }
                        )
                    }
                    if (selectedSubject != null) {
                        item {
                            BreadcrumbChip(
                                label = selectedSubject,
                                selected = selectedChapter == null,
                                onClick = { onSelectChapter(null) }
                            )
                        }
                    }
                    if (selectedChapter != null) {
                        item {
                            BreadcrumbChip(
                                label = selectedChapter,
                                selected = true,
                                onClick = {}
                            )
                        }
                    }
                }
            }
        }

        when (studyMaterialsState) {
            is UiState.Loading -> item { LoadingStateCard("Loading study library...") }
            is UiState.Error -> item { ErrorStateCard(studyMaterialsState.message) }
            is UiState.Success -> {
                if (allMaterials.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "Study Library Empty",
                            subtitle = "Admins can add Class, Subject, Chapter notes, PDF books, videos, and images from the Admin Portal.",
                            icon = Icons.Default.School
                        )
                    }
                } else if (!isSearchingOrFiltering && selectedClass == null) {
                    // Step 1: Select Class
                    item {
                        Text("Select Class", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    }
                    items(availableClasses) { className ->
                        val subjectCount = allMaterials
                            .filter { it.className == className }
                            .map { it.subject }
                            .distinct().size
                        val matCount = allMaterials.count { it.className == className }
                        HierarchyFolderCard(
                            title = className,
                            subtitle = "$subjectCount Subjects • $matCount Materials",
                            onClick = { onSelectClass(className) }
                        )
                    }
                } else if (!isSearchingOrFiltering && selectedSubject == null) {
                    // Step 2: Select Subject
                    item {
                        Text("Select Subject ($selectedClass)", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    }
                    items(availableSubjects) { subject ->
                        val chapterCount = allMaterials
                            .filter { it.className == selectedClass && it.subject == subject }
                            .map { it.chapter }
                            .distinct().size
                        val matCount = allMaterials.count { it.className == selectedClass && it.subject == subject }
                        HierarchyFolderCard(
                            title = subject,
                            subtitle = "$chapterCount Chapters • $matCount Materials",
                            onClick = { onSelectSubject(subject) }
                        )
                    }
                } else if (!isSearchingOrFiltering && selectedChapter == null) {
                    // Step 3: Select Chapter
                    item {
                        Text("Select Chapter ($selectedSubject)", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    }
                    items(availableChapters) { chapter ->
                        val matCount = allMaterials.count {
                            it.className == selectedClass &&
                                it.subject == selectedSubject &&
                                it.chapter == chapter
                        }
                        HierarchyFolderCard(
                            title = chapter,
                            subtitle = "$matCount Materials",
                            onClick = { onSelectChapter(chapter) }
                        )
                    }
                } else {
                    // Step 4 (or search/filter active): Show matching materials
                    item {
                        Text(
                            text = if (selectedChapter != null) "$selectedChapter Materials"
                            else "Matching Study Materials (${filteredMaterials.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                    }
                    if (filteredMaterials.isEmpty()) {
                        item {
                            EmptyStateCard(
                                title = "No Matching Materials",
                                subtitle = "Try clearing filters or searching a different topic.",
                                icon = Icons.Default.MenuBook
                            )
                        }
                    } else {
                        items(filteredMaterials, key = { it.id }) { mat ->
                            StudyMaterialCard(
                                material = mat,
                                onOpen = {
                                    when (mat.materialTypeEnum()) {
                                        StudyMaterialType.IMAGE -> previewImageMaterial = mat
                                        else -> ExternalActionHelper.openExternalUrl(context, mat.fileUrl)
                                    }
                                },
                                onDownload = {
                                    val ext = when (mat.materialTypeEnum()) {
                                        StudyMaterialType.IMAGE -> "jpg"
                                        StudyMaterialType.VIDEO -> "mp4"
                                        else -> "pdf"
                                    }
                                    ExternalActionHelper.downloadFile(context, mat.fileUrl, mat.title, ext)
                                }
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
private fun BreadcrumbChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) ElectricCyan.copy(alpha = 0.2f) else ObsidianCard,
        border = BorderStroke(1.dp, if (selected) ElectricCyan else ObsidianBorder)
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) ElectricCyan else TextPrimary
        )
    }
}

@Composable
private fun HierarchyFolderCard(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    GrandGtCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.linearGradient(listOf(CobaltBlue.copy(alpha = 0.3f), NeonViolet.copy(alpha = 0.3f)))),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Folder, contentDescription = null, tint = ElectricCyan)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = "Open $title", tint = ElectricCyan)
        }
    }
}

@Composable
private fun StudyMaterialCard(
    material: StudyMaterial,
    onOpen: () -> Unit,
    onDownload: () -> Unit
) {
    val icon = when (material.materialTypeEnum()) {
        StudyMaterialType.NOTES -> Icons.Default.Description
        StudyMaterialType.PDF_BOOK -> Icons.Default.PictureAsPdf
        StudyMaterialType.CHAPTER_MATERIAL -> Icons.Default.MenuBook
        StudyMaterialType.IMPORTANT_QUESTIONS -> Icons.Default.Quiz
        StudyMaterialType.VIDEO -> Icons.Default.OndemandVideo
        StudyMaterialType.IMAGE -> Icons.Default.Image
        StudyMaterialType.LINK -> Icons.Default.Link
        StudyMaterialType.ANNOUNCEMENT -> Icons.Default.Campaign
    }

    val hasUrl = isValidHttpUrl(material.fileUrl)
    val openLabel = when (material.materialTypeEnum()) {
        StudyMaterialType.IMAGE -> "View Image"
        StudyMaterialType.VIDEO -> "Watch Video"
        StudyMaterialType.LINK -> "Open Link"
        else -> "Open PDF"
    }

    GrandGtCard {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ObsidianElevated),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = material.materialType, tint = ElectricCyan)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                StatusBadge(text = material.materialTypeEnum().label, color = NeonViolet)
                Spacer(modifier = Modifier.height(6.dp))
                Text(material.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${material.className} • ${material.subject} • ${material.chapter}",
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricCyan
                )
                if (material.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(material.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
                if (material.fileSize.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Size: ${material.fileSize}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
            }
        }
        if (hasUrl) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GradientActionButton(
                    text = openLabel,
                    icon = Icons.AutoMirrored.Filled.OpenInNew,
                    onClick = onOpen,
                    modifier = Modifier.weight(1f),
                    colors = listOf(CobaltBlue, NeonViolet)
                )
                if (material.materialTypeEnum() in listOf(
                        StudyMaterialType.NOTES,
                        StudyMaterialType.PDF_BOOK,
                        StudyMaterialType.CHAPTER_MATERIAL,
                        StudyMaterialType.IMPORTANT_QUESTIONS,
                        StudyMaterialType.IMAGE
                    )
                ) {
                    OutlinedButton(
                        onClick = onDownload,
                        modifier = Modifier.height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.6f))
                    ) {
                        Icon(Icons.Default.Download, contentDescription = "Download", tint = ElectricCyan, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Download", color = ElectricCyan)
                    }
                }
            }
        }
    }
}
