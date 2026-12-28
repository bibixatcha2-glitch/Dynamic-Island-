package com.example.data

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import com.example.model.DownloadItem

class DownloadTracker(private val context: Context) {
    private val dm = context.applicationContext.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager

    fun enqueueDownload(url: String, title: String): Result<Long> = runCatching {
        val cleanUrl = url.trim()
        require(cleanUrl.startsWith("https://") || cleanUrl.startsWith("http://")) {
            "Havola http:// yoki https:// bilan boshlanishi kerak"
        }
        val safeTitle = title.ifBlank {
            Uri.parse(cleanUrl).lastPathSegment?.take(36) ?: "Dynamic_Island_File"
        }
        val request = DownloadManager.Request(Uri.parse(cleanUrl))
            .setTitle(safeTitle)
            .setDescription("Dynamic Island yuklama menejeri")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationInExternalFilesDir(context, Environment.DIRECTORY_DOWNLOADS, safeTitle)
            .setAllowedOverMetered(true)
            .setAllowedOverRoaming(false)
        dm.enqueue(request)
    }

    fun queryDownloads(): List<DownloadItem> {
        val result = mutableListOf<DownloadItem>()
        runCatching {
            val cursor = dm.query(DownloadManager.Query()) ?: return emptyList()
            cursor.use { c ->
                val idIdx = c.getColumnIndex(DownloadManager.COLUMN_ID)
                val titleIdx = c.getColumnIndex(DownloadManager.COLUMN_TITLE)
                val statusIdx = c.getColumnIndex(DownloadManager.COLUMN_STATUS)
                val downIdx = c.getColumnIndex(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)
                val totalIdx = c.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)
                while (c.moveToNext()) {
                    val id = if (idIdx >= 0) c.getLong(idIdx) else continue
                    val title = if (titleIdx >= 0) c.getString(titleIdx) ?: "Fayl" else "Fayl"
                    val status = if (statusIdx >= 0) c.getInt(statusIdx) else DownloadManager.STATUS_PENDING
                    val downloaded = if (downIdx >= 0) c.getLong(downIdx).coerceAtLeast(0L) else 0L
                    val total = if (totalIdx >= 0) c.getLong(totalIdx).coerceAtLeast(0L) else 0L
                    val progress = when {
                        status == DownloadManager.STATUS_SUCCESSFUL -> 100
                        total > 0L -> ((downloaded * 100L) / total).toInt().coerceIn(0, 99)
                        else -> 0
                    }
                    val statusText = when (status) {
                        DownloadManager.STATUS_PENDING -> "Navbatda"
                        DownloadManager.STATUS_RUNNING -> "Yuklanmoqda..."
                        DownloadManager.STATUS_PAUSED -> "To‘xtatilgan"
                        DownloadManager.STATUS_SUCCESSFUL -> "Yakunlandi"
                        DownloadManager.STATUS_FAILED -> "Xatolik"
                        else -> "Jarayonda"
                    }
                    result.add(
                        DownloadItem(
                            id = id,
                            title = title,
                            statusUz = statusText,
                            progressPercent = progress,
                            bytesDownloaded = downloaded,
                            bytesTotal = total,
                            isComplete = status == DownloadManager.STATUS_SUCCESSFUL,
                            isFailed = status == DownloadManager.STATUS_FAILED
                        )
                    )
                }
            }
        }
        return result.sortedByDescending { it.id }.take(15)
    }

    fun remove(id: Long) {
        runCatching { dm.remove(id) }
    }
}
