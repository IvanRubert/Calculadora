package com.example.calculadora.data

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.annotation.RequiresApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

private const val APK_MIME = "application/vnd.android.package-archive"

data class UpdateInfo(
    val version: String,
    val releaseUrl: String,
    val apkUrl: String?
)

data class DownloadedUpdate(
    val fileName: String,
    val location: String
)

sealed interface UpdateResult {
    data class Available(val info: UpdateInfo) : UpdateResult
    data class UpToDate(val currentVersion: String) : UpdateResult
    data class Failed(val message: String) : UpdateResult
}

private const val GITHUB_OWNER = "IvanRubert"
private const val GITHUB_REPO = "Calculadora"
private const val LATEST_RELEASE_URL =
    "https://api.github.com/repos/$GITHUB_OWNER/$GITHUB_REPO/releases/latest"

fun currentVersionName(context: Context): String =
    runCatching {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName
    }.getOrNull().orEmpty().ifBlank { "1.0" }

private fun versionParts(version: String): List<Int> =
    Regex("\\d+").findAll(version).map { it.value.toIntOrNull() ?: 0 }.toList()

private fun isNewerVersion(remote: String, local: String): Boolean {
    val remoteParts = versionParts(remote)
    val localParts = versionParts(local)
    if (remoteParts.isEmpty()) return false
    val size = maxOf(remoteParts.size, localParts.size)
    for (index in 0 until size) {
        val remotePart = remoteParts.getOrElse(index) { 0 }
        val localPart = localParts.getOrElse(index) { 0 }
        if (remotePart != localPart) return remotePart > localPart
    }
    return false
}

suspend fun checkForUpdate(context: Context): UpdateResult = withContext(Dispatchers.IO) {
    val current = currentVersionName(context)
    var connection: HttpURLConnection? = null
    try {
        connection = (URL(LATEST_RELEASE_URL).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 10_000
            readTimeout = 10_000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "Calculadora-Android")
        }
        val code = connection.responseCode
        if (code == HttpURLConnection.HTTP_NOT_FOUND) {
            return@withContext UpdateResult.Failed(
                "Todavía no hay una release publicada en GitHub."
            )
        }
        if (code !in 200..299) {
            return@withContext UpdateResult.Failed(
                "No se pudo comprobar la actualización (código $code)."
            )
        }
        val body = connection.inputStream.bufferedReader().use { it.readText() }
        val json = JSONObject(body)
        val tag = json.optString("tag_name").ifBlank { json.optString("name") }
        val releaseUrl = json.optString("html_url")
        val assets = json.optJSONArray("assets")
        var apkUrl: String? = null
        if (assets != null) {
            for (index in 0 until assets.length()) {
                val asset = assets.optJSONObject(index) ?: continue
                val name = asset.optString("name")
                if (name.endsWith(".apk", ignoreCase = true)) {
                    apkUrl = asset.optString("browser_download_url").ifBlank { null }
                    if (apkUrl != null) break
                }
            }
        }
        if (isNewerVersion(tag, current)) {
            UpdateResult.Available(UpdateInfo(tag, releaseUrl, apkUrl))
        } else {
            UpdateResult.UpToDate(current)
        }
    } catch (error: Exception) {
        UpdateResult.Failed("No se pudo comprobar la actualización: ${error.message.orEmpty()}")
    } finally {
        connection?.disconnect()
    }
}

suspend fun downloadUpdate(context: Context, info: UpdateInfo): DownloadedUpdate =
    withContext(Dispatchers.IO) {
        val url = info.apkUrl ?: throw IllegalStateException("La release no incluye un archivo APK.")
        val safeVersion = info.version.replace(Regex("[^A-Za-z0-9._-]"), "_")
        val fileName = "Calculadora-$safeVersion.apk"
        var connection: HttpURLConnection? = null
        try {
            connection = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 20_000
                readTimeout = 60_000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "Calculadora-Android")
            }
            val code = connection.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("No se pudo descargar el APK (código $code).")
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                saveToPublicDownloads(context, connection, fileName)
            } else {
                saveToAppDownloads(context, connection, fileName)
            }
        } finally {
            connection?.disconnect()
        }
    }

@RequiresApi(Build.VERSION_CODES.Q)
private fun saveToPublicDownloads(
    context: Context,
    connection: HttpURLConnection,
    fileName: String
): DownloadedUpdate {
    val resolver = context.contentResolver
    val collection = MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
    val values = ContentValues().apply {
        put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
        put(MediaStore.MediaColumns.MIME_TYPE, APK_MIME)
        put(
            MediaStore.MediaColumns.RELATIVE_PATH,
            Environment.DIRECTORY_DOWNLOADS + File.separator + "Calculadora"
        )
        put(MediaStore.MediaColumns.IS_PENDING, 1)
    }
    val uri = resolver.insert(collection, values)
        ?: throw IllegalStateException("No se pudo crear el archivo en la carpeta Descargas.")
    try {
        connection.inputStream.use { input ->
            val output = resolver.openOutputStream(uri)
                ?: throw IllegalStateException("No se pudo escribir el archivo en Descargas.")
            output.use { input.copyTo(it) }
        }
        val publish = ContentValues().apply { put(MediaStore.MediaColumns.IS_PENDING, 0) }
        resolver.update(uri, publish, null, null)
        val savedName = runCatching {
            resolver.query(
                uri,
                arrayOf(MediaStore.MediaColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
        }.getOrNull() ?: fileName
        return DownloadedUpdate(
            fileName = savedName,
            location = "${Environment.DIRECTORY_DOWNLOADS}/Calculadora/$savedName"
        )
    } catch (error: Exception) {
        resolver.delete(uri, null, null)
        throw error
    }
}

@Suppress("DEPRECATION")
private fun saveToAppDownloads(
    context: Context,
    connection: HttpURLConnection,
    fileName: String
): DownloadedUpdate {
    val root = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
        ?: context.filesDir
    val directory = File(root, "Calculadora").apply { mkdirs() }
    val file = File(directory, fileName)
    connection.inputStream.use { input ->
        file.outputStream().use { output -> input.copyTo(output) }
    }
    return DownloadedUpdate(fileName = file.name, location = file.absolutePath)
}
