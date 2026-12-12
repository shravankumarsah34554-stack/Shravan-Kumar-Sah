package com.example.data

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.provider.OpenableColumns
import android.widget.Toast
import com.example.R

object ExternalActionHelper {

    fun openExternalUrl(context: Context, rawUrl: String) {
        if (!isValidHttpUrl(rawUrl)) {
            Toast.makeText(context, "Invalid or unconfigured link", Toast.LENGTH_SHORT).show()
            return
        }
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(rawUrl.trim())).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(
                context,
                "No app available to open this link",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun downloadFile(context: Context, rawUrl: String, title: String, fileExtensionHint: String = "") {
        if (!isValidHttpUrl(rawUrl)) {
            Toast.makeText(context, "Download link is not configured", Toast.LENGTH_SHORT).show()
            return
        }
        try {
            val safeName = title.trim()
                .replace(Regex("[^a-zA-Z0-9._-]"), "_")
                .ifBlank { "grand_gt_file" }
            val ext = fileExtensionHint.trim().lowercase().removePrefix(".")
            val finalName = if (ext.isNotEmpty() && !safeName.endsWith(".$ext", ignoreCase = true)) {
                "$safeName.$ext"
            } else {
                safeName
            }
            val request = DownloadManager.Request(Uri.parse(rawUrl.trim())).apply {
                setTitle(title.ifBlank { finalName })
                setDescription("Downloading from GRAND GT")
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, finalName)
                setAllowedOverMetered(true)
                setAllowedOverRoaming(true)
            }
            val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager
            if (dm != null) {
                dm.enqueue(request)
                Toast.makeText(context, "Downloading $finalName...", Toast.LENGTH_SHORT).show()
            } else {
                openExternalUrl(context, rawUrl)
            }
        } catch (e: Exception) {
            // Fallback to browser if DownloadManager rejects a non-direct redirect link
            openExternalUrl(context, rawUrl)
        }
    }

    fun shareApp(context: Context) {
        val shareText = context.getString(R.string.share_app_text)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.app_name))
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        try {
            context.startActivity(Intent.createChooser(intent, "Share GRAND GT"))
        } catch (_: Exception) {
            Toast.makeText(context, "Unable to share right now", Toast.LENGTH_SHORT).show()
        }
    }

    fun contactSupport(context: Context, email: String) {
        val target = email.trim().ifBlank { OfficialLinks.DEFAULT_CONTACT_EMAIL }
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:$target")
            putExtra(Intent.EXTRA_SUBJECT, "GRAND GT Support")
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "Contact: $target", Toast.LENGTH_LONG).show()
        }
    }

    fun resolveFileMetadata(context: Context, uri: Uri): Pair<String, String> {
        var name = "upload_${System.currentTimeMillis()}"
        var sizeLabel = "Unknown"
        try {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (nameIdx >= 0) {
                        cursor.getString(nameIdx)?.let { name = it }
                    }
                    if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                        val bytes = cursor.getLong(sizeIdx)
                        sizeLabel = formatBytes(bytes)
                    }
                }
            }
        } catch (_: Exception) {
        }
        return name to sizeLabel
    }

    private fun formatBytes(bytes: Long): String {
        if (bytes <= 0L) return "0 KB"
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        return when {
            mb >= 1.0 -> String.format("%.1f MB", mb)
            else -> String.format("%.0f KB", kb.coerceAtLeast(1.0))
        }
    }
}
