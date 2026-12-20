package com.freehtml.app.data.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.core.content.FileProvider
import com.freehtml.app.BuildConfig
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

/** Resultado de buscar actualizaciones en los releases de GitHub. */
sealed interface UpdateResult {
    /** La versión instalada es igual o más nueva que el último release. */
    data object UpToDate : UpdateResult

    data class Available(
        val versionName: String,
        val downloadUrl: String,
        val notes: String,
    ) : UpdateResult

    data object Error : UpdateResult
}

object UpdateChecker {

    private const val LATEST_RELEASE_URL =
        "https://api.github.com/repos/bash-666/FreeHtml/releases/latest"

    /**
     * Consulta el último release publicado y solo reporta actualización si su
     * versión es ESTRICTAMENTE mayor que la instalada. Si el release es la
     * misma versión que ya tienes (o una anterior), devuelve [UpdateResult.UpToDate],
     * así la app nunca se detecta a sí misma como actualización.
     */
    suspend fun checkForUpdate(): UpdateResult = withContext(Dispatchers.IO) {
        runCatching {
            val json = JSONObject(get(LATEST_RELEASE_URL))
            val remoteVersion = json.optString("tag_name").trim().removePrefix("v")
            if (remoteVersion.isEmpty()) return@runCatching UpdateResult.Error

            if (compareVersions(remoteVersion, BuildConfig.VERSION_NAME) <= 0) {
                return@runCatching UpdateResult.UpToDate
            }

            val assets = json.optJSONArray("assets")
            var apkUrl: String? = null
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.optJSONObject(i) ?: continue
                    if (asset.optString("name").endsWith(".apk", ignoreCase = true)) {
                        apkUrl = asset.optString("browser_download_url")
                        break
                    }
                }
            }
            if (apkUrl.isNullOrEmpty()) return@runCatching UpdateResult.Error

            UpdateResult.Available(
                versionName = remoteVersion,
                downloadUrl = apkUrl,
                notes = json.optString("body").trim(),
            )
        }.getOrElse { UpdateResult.Error }
    }

    /** true si la app ya puede pedir la instalación de APKs. */
    fun canInstall(context: Context): Boolean =
        context.packageManager.canRequestPackageInstalls()

    /** Abre el ajuste del sistema para permitir instalar apps desde FreeHtml. */
    fun requestInstallPermission(context: Context) {
        val intent = Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:${context.packageName}"),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    /** Descarga el APK del release y abre el instalador del sistema. */
    suspend fun downloadAndInstall(context: Context, update: UpdateResult.Available): Boolean =
        withContext(Dispatchers.IO) {
            runCatching {
                val dir = File(context.cacheDir, "updates").apply { mkdirs() }
                val apk = File(dir, "FreeHtml-${update.versionName}.apk")
                download(update.downloadUrl, apk)

                val uri = FileProvider.getUriForFile(
                    context,
                    "${BuildConfig.APPLICATION_ID}.fileprovider",
                    apk,
                )
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, "application/vnd.android.package-archive")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
                true
            }.getOrElse { false }
        }

    /**
     * Compara versiones tipo "1.0.2" segmento a segmento.
     * Devuelve >0 si [a] es más nueva que [b], 0 si son iguales y <0 si es anterior.
     */
    internal fun compareVersions(a: String, b: String): Int {
        val partsA = a.split('.')
        val partsB = b.split('.')
        val size = maxOf(partsA.size, partsB.size)
        for (i in 0 until size) {
            val numA = partsA.getOrNull(i)?.takeWhile { it.isDigit() }?.toIntOrNull() ?: 0
            val numB = partsB.getOrNull(i)?.takeWhile { it.isDigit() }?.toIntOrNull() ?: 0
            if (numA != numB) return numA.compareTo(numB)
        }
        return 0
    }

    private fun get(url: String): String {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15_000
            readTimeout = 15_000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "FreeHtml/${BuildConfig.VERSION_NAME}")
        }
        try {
            if (connection.responseCode !in 200..299) {
                error("HTTP ${connection.responseCode}")
            }
            return connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    private fun download(url: String, destination: File) {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15_000
            readTimeout = 60_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "FreeHtml/${BuildConfig.VERSION_NAME}")
        }
        try {
            if (connection.responseCode !in 200..299) {
                error("HTTP ${connection.responseCode}")
            }
            connection.inputStream.use { input ->
                destination.outputStream().use { output -> input.copyTo(output) }
            }
        } finally {
            connection.disconnect()
        }
    }
}
