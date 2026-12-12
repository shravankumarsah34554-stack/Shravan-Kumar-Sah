package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.data.AppNotification
import com.example.data.Category
import com.example.data.ExternalActionHelper
import com.example.data.GamingFile
import com.example.data.GamingFileType
import com.example.data.NotificationType
import com.example.data.SectionType
import com.example.data.StudyMaterial
import com.example.data.StudyMaterialType
import com.example.data.TargetSection
import com.example.data.UpdateCategory
import com.example.data.UpdateItem
import com.example.data.UpdatePriority
import com.example.ui.components.GradientActionButton
import com.example.ui.theme.CobaltBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun GamingFileEditorDialog(
    initial: GamingFile?,
    onDismiss: () -> Unit,
    onSave: (GamingFile, Uri?, String?) -> Unit
) {
    val context = LocalContext.current
    val todayLabel = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var fileUrl by remember { mutableStateOf(initial?.fileUrl ?: "") }
    var fileSize by remember { mutableStateOf(initial?.fileSize ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: "Configs") }
    var uploadDate by remember { mutableStateOf(initial?.uploadDateLabel ?: todayLabel) }
    var fileType by remember { mutableStateOf(initial?.fileTypeEnum() ?: GamingFileType.APK) }
    var pickedUri by remember { mutableStateOf<Uri?>(null) }
    var pickedName by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            val (name, size) = ExternalActionHelper.resolveFileMetadata(context, uri)
            pickedUri = uri
            pickedName = name
            if (title.isBlank()) title = name.substringBeforeLast('.')
            if (fileSize.isBlank()) fileSize = size
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCard,
        title = { Text(if (initial == null) "Add Gaming File" else "Edit Gaming File", color = TextPrimary) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { picker.launch("*/*") },
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, ElectricCyan)
                ) {
                    Icon(Icons.Default.AttachFile, contentDescription = null, tint = ElectricCyan)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = pickedName ?: "Pick File (APK/ZIP/PDF/Image/Video)",
                        color = ElectricCyan
                    )
                }
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("File Name *") }, singleLine = true)
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, maxLines = 3)
                OutlinedTextField(value = fileUrl, onValueChange = { fileUrl = it }, label = { Text("Direct HTTPS URL (or upload picked file)") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = fileSize, onValueChange = { fileSize = it }, label = { Text("Size (e.g. 12 MB)") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = uploadDate, onValueChange = { uploadDate = it }, label = { Text("Date") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, singleLine = true)
                Text("File Type", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(GamingFileType.entries) { type ->
                        FilterChip(
                            selected = fileType == type,
                            onClick = { fileType = type },
                            label = { Text(type.label) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            GradientActionButton(
                text = "Save",
                icon = Icons.Default.Save,
                onClick = {
                    val model = (initial ?: GamingFile()).copy(
                        title = title,
                        description = description,
                        fileUrl = fileUrl,
                        fileSize = fileSize.ifBlank { "Unknown" },
                        fileType = fileType.name,
                        category = category.ifBlank { "General" },
                        uploadDateLabel = uploadDate.ifBlank { todayLabel }
                    )
                    onSave(model, pickedUri, pickedName)
                },
                colors = listOf(CobaltBlue, ElectricCyan)
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@Composable
fun StudyMaterialEditorDialog(
    initial: StudyMaterial?,
    onDismiss: () -> Unit,
    onSave: (StudyMaterial, Uri?, String?) -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var className by remember { mutableStateOf(initial?.className ?: "Class 10") }
    var subject by remember { mutableStateOf(initial?.subject ?: "Physics") }
    var chapter by remember { mutableStateOf(initial?.chapter ?: "Chapter 1") }
    var fileUrl by remember { mutableStateOf(initial?.fileUrl ?: "") }
    var fileSize by remember { mutableStateOf(initial?.fileSize ?: "") }
    var materialType by remember { mutableStateOf(initial?.materialTypeEnum() ?: StudyMaterialType.NOTES) }
    var pickedUri by remember { mutableStateOf<Uri?>(null) }
    var pickedName by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            val (name, size) = ExternalActionHelper.resolveFileMetadata(context, uri)
            pickedUri = uri
            pickedName = name
            if (title.isBlank()) title = name.substringBeforeLast('.')
            if (fileSize.isBlank()) fileSize = size
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCard,
        title = { Text(if (initial == null) "Add Study Material" else "Edit Study Material", color = TextPrimary) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { picker.launch("*/*") },
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, ElectricCyan)
                ) {
                    Icon(Icons.Default.AttachFile, contentDescription = null, tint = ElectricCyan)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(pickedName ?: "Pick PDF / Image from Device", color = ElectricCyan)
                }
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title *") }, singleLine = true)
                OutlinedTextField(value = className, onValueChange = { className = it }, label = { Text("Class (e.g. Class 10) *") }, singleLine = true)
                OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject (e.g. Physics) *") }, singleLine = true)
                OutlinedTextField(value = chapter, onValueChange = { chapter = it }, label = { Text("Chapter (e.g. Chapter 1) *") }, singleLine = true)
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, maxLines = 3)
                OutlinedTextField(value = fileUrl, onValueChange = { fileUrl = it }, label = { Text("PDF / Image / Video / Link URL") }, singleLine = true)
                OutlinedTextField(value = fileSize, onValueChange = { fileSize = it }, label = { Text("File Size (optional)") }, singleLine = true)
                Text("Material Type", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(StudyMaterialType.entries) { type ->
                        FilterChip(
                            selected = materialType == type,
                            onClick = { materialType = type },
                            label = { Text(type.label) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            GradientActionButton(
                text = "Save",
                icon = Icons.Default.Save,
                onClick = {
                    val model = (initial ?: StudyMaterial()).copy(
                        title = title,
                        description = description,
                        className = className,
                        subject = subject,
                        chapter = chapter,
                        materialType = materialType.name,
                        fileUrl = fileUrl,
                        fileSize = fileSize
                    )
                    onSave(model, pickedUri, pickedName)
                },
                colors = listOf(CobaltBlue, NeonViolet)
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@Composable
fun UpdateEditorDialog(
    initial: UpdateItem?,
    onDismiss: () -> Unit,
    onSave: (UpdateItem) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var body by remember { mutableStateOf(initial?.body ?: "") }
    var actionUrl by remember { mutableStateOf(initial?.actionUrl ?: "") }
    var category by remember { mutableStateOf(initial?.categoryEnum() ?: UpdateCategory.ANNOUNCEMENT) }
    var priority by remember { mutableStateOf(initial?.priorityEnum() ?: UpdatePriority.NORMAL) }
    var pinned by remember { mutableStateOf(initial?.pinned ?: false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCard,
        title = { Text(if (initial == null) "Publish Update" else "Edit Update", color = TextPrimary) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Headline *") }, singleLine = true)
                OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Details *") }, maxLines = 4)
                OutlinedTextField(value = actionUrl, onValueChange = { actionUrl = it }, label = { Text("Optional Link (https://...)") }, singleLine = true)
                Text("Category", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(UpdateCategory.entries) { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat.label) })
                    }
                }
                Text("Priority", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(UpdatePriority.entries) { pri ->
                        FilterChip(selected = priority == pri, onClick = { priority = pri }, label = { Text(pri.label) })
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Pin to Top", color = TextPrimary)
                    Switch(checked = pinned, onCheckedChange = { pinned = it })
                }
            }
        },
        confirmButton = {
            GradientActionButton(
                text = "Publish",
                icon = Icons.Default.Save,
                onClick = {
                    val model = (initial ?: UpdateItem()).copy(
                        title = title,
                        body = body,
                        category = category.name,
                        priority = priority.name,
                        actionUrl = actionUrl.ifBlank { null },
                        pinned = pinned
                    )
                    onSave(model)
                }
            )
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) } }
    )
}

@Composable
fun CategoryEditorDialog(
    onDismiss: () -> Unit,
    onSave: (Category) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var section by remember { mutableStateOf(SectionType.GAMING) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCard,
        title = { Text("New Category", color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Category Name *") }, singleLine = true)
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, maxLines = 2)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionType.entries.forEach { sec ->
                        FilterChip(selected = section == sec, onClick = { section = sec }, label = { Text(sec.label) })
                    }
                }
            }
        },
        confirmButton = {
            GradientActionButton(
                text = "Add",
                icon = Icons.Default.Save,
                onClick = {
                    onSave(Category(name = name, section = section.name, description = description))
                }
            )
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) } }
    )
}

@Composable
fun NotificationComposerDialog(
    onDismiss: () -> Unit,
    onPublish: (AppNotification) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(NotificationType.NEW_ANNOUNCEMENT) }
    var target by remember { mutableStateOf(TargetSection.HOME) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCard,
        title = { Text("Publish Notification", color = TextPrimary) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Notification Title *") }, singleLine = true)
                OutlinedTextField(value = message, onValueChange = { message = it }, label = { Text("Message *") }, maxLines = 3)
                Text("Notification Type", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(NotificationType.entries) { nt ->
                        FilterChip(selected = type == nt, onClick = { type = nt }, label = { Text(nt.label) })
                    }
                }
                Text("Target Section", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(TargetSection.entries) { ts ->
                        FilterChip(selected = target == ts, onClick = { target = ts }, label = { Text(ts.label) })
                    }
                }
            }
        },
        confirmButton = {
            GradientActionButton(
                text = "Send Alert",
                icon = Icons.Default.Save,
                onClick = {
                    onPublish(
                        AppNotification(
                            title = title,
                            message = message,
                            type = type.name,
                            targetSection = target.name
                        )
                    )
                }
            )
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) } }
    )
}
