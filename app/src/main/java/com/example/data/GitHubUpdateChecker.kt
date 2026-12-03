package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class GitHubReleaseInfo(
    val tagName: String,
    val title: String,
    val notes: String,
    val releasePageUrl: String,
    val apkDownloadUrl: String?
) {
    val preferredOpenUrl: String
        get() = apkDownloadUrl ?: releasePageUrl
}

sealed interface UpdateCheckResult {
    data object NotConfigured : UpdateCheckResult
    data class UpToDate(val latestVersion: String) : UpdateCheckResult
    data class UpdateAvailable(val release: GitHubReleaseInfo) : UpdateCheckResult
    data class Error(val message: String) : UpdateCheckResult
}

object GitHubRepoSlugParser {
    private val slugRegex = Regex("^[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+$")

    fun normalize(rawInput: String): String {
        val trimmed = rawInput.trim().removeSuffix("/")
        if (trimmed.isEmpty()) return ""

        val cleaned = trimmed
            .removePrefix("https://github.com/")
            .removePrefix("http://github.com/")
            .removePrefix("github.com/")
            .removeSuffix(".git")

        val parts = cleaned.split("/").filter { it.isNotBlank() }
        if (parts.size >= 2) {
            val candidate = "${parts[0]}/${parts[1]}"
            return if (slugRegex.matches(candidate)) candidate else ""
        }
        return ""
    }

    fun isNewerVersion(remoteTag: String, currentVersion: String): Boolean {
        val remoteParts = parseNumericParts(remoteTag)
        val currentParts = parseNumericParts(currentVersion)
        if (remoteParts.isEmpty() || currentParts.isEmpty()) return false

        val maxLen = maxOf(remoteParts.size, currentParts.size)
        for (i in 0 until maxLen) {
            val r = remoteParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (r > c) return true
            if (r < c) return false
        }
        return false
    }

    private fun parseNumericParts(version: String): List<Int> {
        val core = version.trim()
            .removePrefix("v")
            .removePrefix("V")
            .substringBefore("-")
            .substringBefore("+")
        return core.split(".")
            .mapNotNull { segment -> segment.filter { it.isDigit() }.toIntOrNull() }
    }
}

class GitHubUpdateChecker(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(6, TimeUnit.SECONDS)
        .build()
) {
    suspend fun checkLatestRelease(
        rawRepoSlug: String,
        currentVersionName: String
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        val slug = GitHubRepoSlugParser.normalize(rawRepoSlug)
        if (slug.isEmpty()) return@withContext UpdateCheckResult.NotConfigured

        val apiUrl = "https://api.github.com/repos/$slug/releases/latest"
        val request = Request.Builder()
            .url(apiUrl)
            .header("Accept", "application/vnd.github+json")
            .header("User-Agent", "ChullaVida-Android/$currentVersionName")
            .build()

        runCatching {
            client.newCall(request).execute().use { response ->
                if (response.code == 404) {
                    return@withContext UpdateCheckResult.Error(
                        "No se encontró un Release publicado en $slug."
                    )
                }
                if (!response.isSuccessful) {
                    return@withContext UpdateCheckResult.Error(
                        "No se pudo verificar GitHub (HTTP ${response.code})."
                    )
                }

                val bodyStr = response.body?.string().orEmpty()
                if (bodyStr.isBlank()) {
                    return@withContext UpdateCheckResult.Error("Respuesta vacía de GitHub.")
                }

                val json = JSONObject(bodyStr)
                val tagName = json.optString("tag_name", "").trim()
                val title = json.optString("name", tagName).ifBlank { tagName }
                val notes = json.optString("body", "").trim()
                val htmlUrl = json.optString("html_url", "https://github.com/$slug/releases")

                var apkUrl: String? = null
                val assets = json.optJSONArray("assets")
                if (assets != null) {
                    for (i in 0 until assets.length()) {
                        val asset = assets.optJSONObject(i) ?: continue
                        val name = asset.optString("name", "")
                        val download = asset.optString("browser_download_url", "")
                        if (name.endsWith(".apk", ignoreCase = true) && download.isNotBlank()) {
                            apkUrl = download
                            break
                        }
                    }
                }

                if (tagName.isBlank()) {
                    return@withContext UpdateCheckResult.UpToDate(currentVersionName)
                }

                if (GitHubRepoSlugParser.isNewerVersion(tagName, currentVersionName)) {
                    UpdateCheckResult.UpdateAvailable(
                        GitHubReleaseInfo(
                            tagName = tagName,
                            title = title,
                            notes = notes.ifBlank { "Nueva versión disponible en GitHub." },
                            releasePageUrl = htmlUrl,
                            apkDownloadUrl = apkUrl
                        )
                    )
                } else {
                    UpdateCheckResult.UpToDate(tagName)
                }
            }
        }.getOrElse { ex ->
            UpdateCheckResult.Error(
                ex.localizedMessage ?: "Sin conexión para verificar actualizaciones."
            )
        }
    }
}
