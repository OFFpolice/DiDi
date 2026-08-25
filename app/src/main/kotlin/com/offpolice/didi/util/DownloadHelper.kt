package com.offpolice.didi.util

import android.app.DownloadManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import android.webkit.CookieManager
import android.webkit.MimeTypeMap
import android.widget.Toast
import com.offpolice.didi.ui.components.CHROMIUM_MOBILE_USER_AGENT
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DownloadHelper {

    private const val DIDI_SUBFOLDER = "DiDi/download"

    /**
     * Get or create the DiDi download directory: /storage/emulated/0/Download/DiDi/download
     */
    fun getDownloadDir(): File {
        val publicDownloads = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        val didiDir = File(publicDownloads, DIDI_SUBFOLDER)
        if (!didiDir.exists()) {
            didiDir.mkdirs()
        }
        return didiDir
    }

    /**
     * Notify Android Media Scanner and MediaStore so downloaded images and videos
     * are immediately indexed and displayed in the system Gallery and Google Photos.
     */
    fun notifyGalleryAndMediaScanner(context: Context, file: File, mimeType: String? = null) {
        val calculatedMime = mimeType ?: getMimeType(file.name)
        
        // 1. MediaScannerConnection scanFile
        MediaScannerConnection.scanFile(
            context.applicationContext,
            arrayOf(file.absolutePath),
            if (calculatedMime.isNotBlank()) arrayOf(calculatedMime) else null
        ) { path, uri ->
            // Scan completed
        }

        // 2. Legacy broadcast for custom gallery indexers (MIUI/HyperOS/OneUI)
        try {
            val mediaScanIntent = Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE).apply {
                data = Uri.fromFile(file)
            }
            context.sendBroadcast(mediaScanIntent)
        } catch (e: Exception) {
            // Ignore if restricted on newer OS
        }

        // 3. If it's an image or video, insert record in MediaStore if API >= 29
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && (calculatedMime.startsWith("image/") || calculatedMime.startsWith("video/"))) {
            try {
                val isVideo = calculatedMime.startsWith("video/")
                val contentUri = if (isVideo) {
                    MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                } else {
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI
                }

                val values = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, file.name)
                    put(MediaStore.MediaColumns.MIME_TYPE, calculatedMime)
                    put(MediaStore.MediaColumns.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/$DIDI_SUBFOLDER")
                    put(MediaStore.MediaColumns.DATA, file.absolutePath)
                }

                context.contentResolver.insert(contentUri, values)
            } catch (e: Exception) {
                // Fail-safe, scanFile already handles system indexing
            }
        }
    }

    /**
     * Download a web URL via Android DownloadManager targeted to Download/DiDi/download
     */
    fun downloadViaDownloadManager(
        context: Context,
        url: String,
        userAgent: String? = CHROMIUM_MOBILE_USER_AGENT,
        contentDisposition: String? = null,
        mimeType: String? = null,
        customTitle: String? = null
    ) {
        try {
            val guessedName = customTitle?.takeIf { it.isNotBlank() }
                ?: android.webkit.URLUtil.guessFileName(url, contentDisposition, mimeType)
            val uniqueName = getUniqueFileName(getDownloadDir(), sanitizeFileName(guessedName))

            val cookies = CookieManager.getInstance().getCookie(url)
            val effectiveMime = mimeType ?: getMimeType(uniqueName)

            val request = DownloadManager.Request(Uri.parse(url)).apply {
                setMimeType(effectiveMime)
                userAgent?.let { addRequestHeader("User-Agent", it) }
                cookies?.let { addRequestHeader("Cookie", it) }
                setDescription("Папка: Download/$DIDI_SUBFOLDER")
                setTitle(uniqueName)
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "$DIDI_SUBFOLDER/$uniqueName")
            }

            val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            dm.enqueue(request)

            Toast.makeText(
                context,
                "Загрузка началась в Download/$DIDI_SUBFOLDER: $uniqueName",
                Toast.LENGTH_LONG
            ).show()
        } catch (e: Exception) {
            try {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                context.startActivity(intent)
            } catch (ex: Exception) {
                Toast.makeText(context, "Ошибка при запуске загрузки", Toast.LENGTH_SHORT).show()
            }
        }
    }

    /**
     * Direct download of image (supports base64 data URLs and HTTP/HTTPS URLs),
     * saves directly to Download/DiDi/download and immediately updates Gallery.
     */
    fun downloadImage(
        context: Context,
        imageUrl: String,
        customTitle: String? = null,
        onComplete: ((Boolean, String) -> Unit)? = null
    ) {
        val appContext = context.applicationContext

        if (imageUrl.startsWith("data:image/", ignoreCase = true)) {
            // Handle Base64 Data URL
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val parts = imageUrl.split(",", limit = 2)
                    if (parts.size < 2) {
                        withContext(Dispatchers.Main) {
                            Toast.makeText(appContext, "Некорректный формат изображения", Toast.LENGTH_SHORT).show()
                            onComplete?.invoke(false, "Некорректный формат")
                        }
                        return@launch
                    }

                    val header = parts[0]
                    val base64Data = parts[1]
                    val mimeType = header.substringAfter("data:").substringBefore(";")
                    val ext = MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType) ?: "jpg"

                    val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
                    val baseName = customTitle?.takeIf { it.isNotBlank() } ?: "IMG_$timestamp"
                    val fileName = getUniqueFileName(getDownloadDir(), "$baseName.$ext")
                    val targetFile = File(getDownloadDir(), fileName)

                    val decodedBytes = Base64.decode(base64Data, Base64.DEFAULT)
                    FileOutputStream(targetFile).use { it.write(decodedBytes) }

                    notifyGalleryAndMediaScanner(appContext, targetFile, mimeType)

                    withContext(Dispatchers.Main) {
                        Toast.makeText(
                            appContext,
                            "Изображение сохранено в Download/$DIDI_SUBFOLDER:\n$fileName",
                            Toast.LENGTH_LONG
                        ).show()
                        onComplete?.invoke(true, targetFile.absolutePath)
                    }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(appContext, "Ошибка при сохранении: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                        onComplete?.invoke(false, e.localizedMessage ?: "Ошибка")
                    }
                }
            }
            return
        }

        // Direct HTTP / HTTPS stream download
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val urlObj = URL(imageUrl)
                val connection = (urlObj.openConnection() as HttpURLConnection).apply {
                    instanceFollowRedirects = true
                    connectTimeout = 15000
                    readTimeout = 15000
                    setRequestProperty("User-Agent", CHROMIUM_MOBILE_USER_AGENT)
                    val cookies = CookieManager.getInstance().getCookie(imageUrl)
                    if (!cookies.isNullOrBlank()) {
                        setRequestProperty("Cookie", cookies)
                    }
                }

                val responseCode = connection.responseCode
                if (responseCode !in 200..299) {
                    // Fallback to DownloadManager
                    withContext(Dispatchers.Main) {
                        downloadViaDownloadManager(appContext, imageUrl, customTitle = customTitle)
                    }
                    return@launch
                }

                val contentType = connection.contentType?.substringBefore(";")?.trim() ?: "image/jpeg"
                val contentDisposition = connection.getHeaderField("Content-Disposition")
                val guessed = customTitle?.takeIf { it.isNotBlank() }
                    ?: android.webkit.URLUtil.guessFileName(imageUrl, contentDisposition, contentType)
                val sanitized = sanitizeFileName(guessed)
                val finalName = if (!sanitized.contains(".")) {
                    val ext = MimeTypeMap.getSingleton().getExtensionFromMimeType(contentType) ?: "jpg"
                    "$sanitized.$ext"
                } else {
                    sanitized
                }

                val uniqueFileName = getUniqueFileName(getDownloadDir(), finalName)
                val targetFile = File(getDownloadDir(), uniqueFileName)

                connection.inputStream.use { input: InputStream ->
                    FileOutputStream(targetFile).use { output: FileOutputStream ->
                        input.copyTo(output)
                    }
                }

                notifyGalleryAndMediaScanner(appContext, targetFile, contentType)

                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        appContext,
                        "Изображение сохранено в Download/$DIDI_SUBFOLDER:\n$uniqueFileName",
                        Toast.LENGTH_LONG
                    ).show()
                    onComplete?.invoke(true, targetFile.absolutePath)
                }
            } catch (e: Exception) {
                // If stream fails, fallback to DownloadManager
                withContext(Dispatchers.Main) {
                    downloadViaDownloadManager(appContext, imageUrl, customTitle = customTitle)
                }
            }
        }
    }

    private fun getMimeType(fileName: String): String {
        val ext = fileName.substringAfterLast('.', "")
        if (ext.isNotBlank()) {
            val mime = MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext.lowercase(Locale.getDefault()))
            if (!mime.isNullOrBlank()) return mime
        }
        return "*/*"
    }

    private fun sanitizeFileName(name: String): String {
        return name.replace("[\\\\/:*?\"<>|]".toRegex(), "_").trim().ifEmpty { "download" }
    }

    private fun getUniqueFileName(dir: File, fileName: String): String {
        var file = File(dir, fileName)
        if (!file.exists()) return fileName

        val baseName = fileName.substringBeforeLast('.', fileName)
        val ext = if (fileName.contains('.')) ".${fileName.substringAfterLast('.')}" else ""

        var counter = 1
        while (file.exists()) {
            file = File(dir, "$baseName ($counter)$ext")
            counter++
        }
        return file.name
    }

    private var isReceiverRegistered = false

    fun initDownloadScanner(context: Context) {
        if (isReceiverRegistered) return
        try {
            val receiver = object : android.content.BroadcastReceiver() {
                override fun onReceive(ctx: Context?, intent: Intent?) {
                    if (intent?.action == DownloadManager.ACTION_DOWNLOAD_COMPLETE) {
                        val downloadId = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1L)
                        if (downloadId != -1L && ctx != null) {
                            try {
                                val dm = ctx.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                                val query = DownloadManager.Query().setFilterById(downloadId)
                                val cursor = dm.query(query)
                                if (cursor != null && cursor.moveToFirst()) {
                                    val statusIdx = cursor.getColumnIndex(DownloadManager.COLUMN_STATUS)
                                    val uriIdx = cursor.getColumnIndex(DownloadManager.COLUMN_LOCAL_URI)
                                    if (statusIdx != -1 && cursor.getInt(statusIdx) == DownloadManager.STATUS_SUCCESSFUL) {
                                        val localUriStr = if (uriIdx != -1) cursor.getString(uriIdx) else null
                                        if (!localUriStr.isNullOrBlank()) {
                                            val uri = Uri.parse(localUriStr)
                                            val path = uri.path ?: uri.toString()
                                            val file = File(path)
                                            if (file.exists()) {
                                                notifyGalleryAndMediaScanner(ctx, file)
                                            }
                                        }
                                    }
                                    cursor.close()
                                }
                            } catch (e: Exception) {
                                // Ignore
                            }
                        }
                    }
                }
            }
            val filter = android.content.IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.applicationContext.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
            } else {
                context.applicationContext.registerReceiver(receiver, filter)
            }
            isReceiverRegistered = true
        } catch (e: Exception) {
            // Ignore
        }
    }
}
