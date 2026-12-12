package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties

object OfficialLinks {
    const val DEFAULT_YOUTUBE_URL = "https://youtube.com/@gt_fill?si=V0ybaKFLX5H6DE-7"
    const val DEFAULT_TELEGRAM_URL = "https://t.me/GT_FILL"
    const val DEFAULT_CONTACT_EMAIL = "support@grandgt.app"
    const val DEFAULT_ABOUT_TEXT =
        "GRAND GT is a unified Gaming and Study platform delivering curated gaming files, live streams, community channels, and structured class-wise educational resources."
    const val DEFAULT_PRIVACY_POLICY =
        "GRAND GT respects your privacy. Normal browsing requires no registration or personal account. Downloads use the Android system DownloadManager, and administrative operations are protected by Firebase Authentication and server-side Firestore security rules."
    const val ADMIN_EMAIL = "shravankumarsah34554@gmail.com"
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class SectionType(val label: String) {
    GAMING("Gaming"),
    STUDY("Study");

    companion object {
        fun fromRaw(raw: String?): SectionType =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: GAMING
    }
}

enum class GamingFileType(val label: String) {
    APK("APK"),
    ZIP("ZIP"),
    PDF("PDF"),
    IMAGE("Image"),
    VIDEO("Video"),
    OTHER("Other");

    companion object {
        fun fromRaw(raw: String?): GamingFileType =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: OTHER
    }
}

enum class StudyMaterialType(val label: String) {
    NOTES("Study Notes"),
    PDF_BOOK("PDF Book"),
    CHAPTER_MATERIAL("Chapter Material"),
    IMPORTANT_QUESTIONS("Important Questions"),
    VIDEO("Video"),
    IMAGE("Image"),
    LINK("Study Link"),
    ANNOUNCEMENT("Announcement");

    companion object {
        fun fromRaw(raw: String?): StudyMaterialType =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: NOTES
    }
}

enum class UpdateCategory(val label: String) {
    GAMING_NEWS("Gaming News"),
    APP_UPDATE("App Update"),
    ANNOUNCEMENT("Announcement"),
    IMPORTANT_NOTICE("Important Notice"),
    STUDY_ANNOUNCEMENT("Study Notice");

    companion object {
        fun fromRaw(raw: String?): UpdateCategory =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: ANNOUNCEMENT
    }
}

enum class UpdatePriority(val label: String) {
    NORMAL("Normal"),
    HIGH("High"),
    URGENT("Urgent");

    companion object {
        fun fromRaw(raw: String?): UpdatePriority =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: NORMAL
    }
}

enum class NotificationType(val label: String, val channelId: String) {
    NEW_GAMING_FILE("New Gaming File", "gt_new_gaming_files"),
    NEW_STUDY_MATERIAL("New Study Material", "gt_new_study_materials"),
    NEW_ANNOUNCEMENT("New Announcement", "gt_new_announcements"),
    GAMING_UPDATE("Gaming Update", "gt_gaming_updates"),
    IMPORTANT_NOTIFICATION("Important Notification", "gt_important_alerts"),
    YOUTUBE_LIVE("YouTube Live Stream", "gt_youtube_live");

    companion object {
        fun fromRaw(raw: String?): NotificationType =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: NEW_ANNOUNCEMENT
    }
}

enum class TargetSection(val label: String) {
    HOME("Home"),
    GAMING("Gaming"),
    STUDY("Study"),
    UPDATES("Updates");

    companion object {
        fun fromRaw(raw: String?): TargetSection =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: HOME
    }
}

@Keep
@IgnoreExtraProperties
data class AppConfig(
    @DocumentId val id: String = "main",
    val youtubeUrl: String = OfficialLinks.DEFAULT_YOUTUBE_URL,
    val telegramUrl: String = OfficialLinks.DEFAULT_TELEGRAM_URL,
    val whatsappChannelUrl: String = "",
    val whatsappGroupUrl: String = "",
    val youtubeLiveUrl: String = "",
    val youtubeLiveTitle: String = "",
    val liveActive: Boolean = false,
    val contactEmail: String = OfficialLinks.DEFAULT_CONTACT_EMAIL,
    val privacyPolicyText: String = OfficialLinks.DEFAULT_PRIVACY_POLICY,
    val aboutText: String = OfficialLinks.DEFAULT_ABOUT_TEXT,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun hasValidWhatsappChannel(): Boolean = isValidHttpUrl(whatsappChannelUrl)
    fun hasValidWhatsappGroup(): Boolean = isValidHttpUrl(whatsappGroupUrl)
    fun hasValidWhatsapp(): Boolean = hasValidWhatsappChannel() || hasValidWhatsappGroup()
    fun hasActiveLiveStream(): Boolean = liveActive && isValidHttpUrl(youtubeLiveUrl)

    fun toCreateMap(): Map<String, Any> = mapOf(
        "youtubeUrl" to youtubeUrl.ifBlank { OfficialLinks.DEFAULT_YOUTUBE_URL },
        "telegramUrl" to telegramUrl.ifBlank { OfficialLinks.DEFAULT_TELEGRAM_URL },
        "whatsappChannelUrl" to whatsappChannelUrl.trim(),
        "whatsappGroupUrl" to whatsappGroupUrl.trim(),
        "youtubeLiveUrl" to youtubeLiveUrl.trim(),
        "youtubeLiveTitle" to youtubeLiveTitle.trim(),
        "liveActive" to liveActive,
        "contactEmail" to contactEmail.ifBlank { OfficialLinks.DEFAULT_CONTACT_EMAIL },
        "privacyPolicyText" to privacyPolicyText.ifBlank { OfficialLinks.DEFAULT_PRIVACY_POLICY },
        "aboutText" to aboutText.ifBlank { OfficialLinks.DEFAULT_ABOUT_TEXT },
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toUpdateMap(): Map<String, Any> = mapOf(
        "youtubeUrl" to youtubeUrl.ifBlank { OfficialLinks.DEFAULT_YOUTUBE_URL },
        "telegramUrl" to telegramUrl.ifBlank { OfficialLinks.DEFAULT_TELEGRAM_URL },
        "whatsappChannelUrl" to whatsappChannelUrl.trim(),
        "whatsappGroupUrl" to whatsappGroupUrl.trim(),
        "youtubeLiveUrl" to youtubeLiveUrl.trim(),
        "youtubeLiveTitle" to youtubeLiveTitle.trim(),
        "liveActive" to liveActive,
        "contactEmail" to contactEmail.ifBlank { OfficialLinks.DEFAULT_CONTACT_EMAIL },
        "privacyPolicyText" to privacyPolicyText.ifBlank { OfficialLinks.DEFAULT_PRIVACY_POLICY },
        "aboutText" to aboutText.ifBlank { OfficialLinks.DEFAULT_ABOUT_TEXT },
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class Category(
    @DocumentId val id: String = "",
    val name: String = "",
    val section: String = SectionType.GAMING.name,
    val description: String = "",
    val sortOrder: Long = 0L,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun sectionEnum(): SectionType = SectionType.fromRaw(section)

    fun toCreateMap(): Map<String, Any> = mapOf(
        "name" to name.trim(),
        "section" to sectionEnum().name,
        "description" to description.trim(),
        "sortOrder" to sortOrder.coerceIn(0L, 10000L),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toUpdateMap(): Map<String, Any> = mapOf(
        "name" to name.trim(),
        "section" to sectionEnum().name,
        "description" to description.trim(),
        "sortOrder" to sortOrder.coerceIn(0L, 10000L),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class GamingFile(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val fileUrl: String = "",
    val fileSize: String = "",
    val fileType: String = GamingFileType.OTHER.name,
    val category: String = "",
    val uploadDateLabel: String = "",
    val downloadCount: Long = 0L,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun fileTypeEnum(): GamingFileType = GamingFileType.fromRaw(fileType)

    fun toCreateMap(): Map<String, Any> = mapOf(
        "title" to title.trim(),
        "description" to description.trim(),
        "fileUrl" to fileUrl.trim(),
        "fileSize" to fileSize.trim().ifBlank { "Unknown" },
        "fileType" to fileTypeEnum().name,
        "category" to category.trim().ifBlank { "General" },
        "uploadDateLabel" to uploadDateLabel.trim().ifBlank { "Recent" },
        "downloadCount" to downloadCount.coerceAtLeast(0L),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toUpdateMap(): Map<String, Any> = mapOf(
        "title" to title.trim(),
        "description" to description.trim(),
        "fileUrl" to fileUrl.trim(),
        "fileSize" to fileSize.trim().ifBlank { "Unknown" },
        "fileType" to fileTypeEnum().name,
        "category" to category.trim().ifBlank { "General" },
        "uploadDateLabel" to uploadDateLabel.trim().ifBlank { "Recent" },
        "downloadCount" to downloadCount.coerceAtLeast(0L),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class StudyMaterial(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val className: String = "",
    val subject: String = "",
    val chapter: String = "",
    val materialType: String = StudyMaterialType.NOTES.name,
    val fileUrl: String = "",
    val fileSize: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun materialTypeEnum(): StudyMaterialType = StudyMaterialType.fromRaw(materialType)

    fun toCreateMap(): Map<String, Any> = mapOf(
        "title" to title.trim(),
        "description" to description.trim(),
        "className" to className.trim(),
        "subject" to subject.trim(),
        "chapter" to chapter.trim(),
        "materialType" to materialTypeEnum().name,
        "fileUrl" to fileUrl.trim(),
        "fileSize" to fileSize.trim(),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toUpdateMap(): Map<String, Any> = mapOf(
        "title" to title.trim(),
        "description" to description.trim(),
        "className" to className.trim(),
        "subject" to subject.trim(),
        "chapter" to chapter.trim(),
        "materialType" to materialTypeEnum().name,
        "fileUrl" to fileUrl.trim(),
        "fileSize" to fileSize.trim(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class UpdateItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = UpdateCategory.ANNOUNCEMENT.name,
    val priority: String = UpdatePriority.NORMAL.name,
    val actionUrl: String? = null,
    val pinned: Boolean = false,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun categoryEnum(): UpdateCategory = UpdateCategory.fromRaw(category)
    fun priorityEnum(): UpdatePriority = UpdatePriority.fromRaw(priority)

    @Suppress("UNCHECKED_CAST")
    fun toCreateMap(): Map<String, Any> = mapOf(
        "title" to title.trim(),
        "body" to body.trim(),
        "category" to categoryEnum().name,
        "priority" to priorityEnum().name,
        "actionUrl" to actionUrl?.trim()?.takeIf { it.isNotEmpty() },
        "pinned" to pinned,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    ).filterValues { it != null } as Map<String, Any>

    @Suppress("UNCHECKED_CAST")
    fun toUpdateMap(): Map<String, Any> = mapOf(
        "title" to title.trim(),
        "body" to body.trim(),
        "category" to categoryEnum().name,
        "priority" to priorityEnum().name,
        "actionUrl" to (actionUrl?.trim() ?: ""),
        "pinned" to pinned,
        "updatedAt" to FieldValue.serverTimestamp()
    ).filterValues { it != null } as Map<String, Any>
}

@Keep
@IgnoreExtraProperties
data class AppNotification(
    @DocumentId val id: String = "",
    val title: String = "",
    val message: String = "",
    val type: String = NotificationType.NEW_ANNOUNCEMENT.name,
    val targetSection: String = TargetSection.HOME.name,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun typeEnum(): NotificationType = NotificationType.fromRaw(type)
    fun targetSectionEnum(): TargetSection = TargetSection.fromRaw(targetSection)

    fun toCreateMap(): Map<String, Any> = mapOf(
        "title" to title.trim(),
        "message" to message.trim(),
        "type" to typeEnum().name,
        "targetSection" to targetSectionEnum().name,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

fun isValidHttpUrl(url: String?): Boolean {
    if (url.isNullOrBlank()) return false
    val trimmed = url.trim()
    return (trimmed.startsWith("https://", ignoreCase = true) ||
        trimmed.startsWith("http://", ignoreCase = true)) &&
        trimmed.length >= 8
}
