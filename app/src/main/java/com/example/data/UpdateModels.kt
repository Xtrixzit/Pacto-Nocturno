package com.example.data

/**
 * Metadatos de una versión disponible encontrada en el canal de distribución externo (solo build debug).
 *
 * En compilaciones `release` destinadas a Google Play Store, las actualizaciones se gestionan
 * exclusivamente mediante Google Play y nunca mediante descarga directa de APK.
 */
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

/**
 * Estado del comprobador de actualizaciones.
 *
 * Mantenimiento en caso de fallas:
 * - Si queda en [NotConfigured], verificar `PreferencesRepository` (`github_repo_slug`) o `BuildConfig.DEFAULT_GITHUB_REPO`.
 * - Si devuelve [Error], revisar conectividad, límites HTTP 403/404 de GitHub API o formato `usuario/repositorio`.
 */
sealed interface UpdateCheckResult {
    data object NotConfigured : UpdateCheckResult
    data class UpToDate(val latestVersion: String) : UpdateCheckResult
    data class UpdateAvailable(val release: GitHubReleaseInfo) : UpdateCheckResult
    data class Error(val message: String) : UpdateCheckResult
}

/**
 * Utilidad pura (sin dependencias de Android ni red) para normalizar enlaces de repositorios
 * y comparar versiones semánticas o números de compilación (`versionCode` / `[build:N]`).
 */
object GitHubRepoSlugParser {
    private val slugRegex = Regex("^[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+$")
    private val buildNumberRegex = Regex("\\[build:(\\d+)\\]", RegexOption.IGNORE_CASE)

    /** Convierte URLs completas o texto libre en el formato `usuario/repositorio`. */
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
            val owner = parts[0].trim()
            val repo = parts[1].trim().replace(Regex("\\s+"), "-")
            val candidate = "$owner/$repo"
            return if (slugRegex.matches(candidate)) candidate else ""
        }
        return ""
    }

    /** Compara segmentos numéricos (ej. `v1.5.0` > `1.4`). Ignora sufijos `-beta` o `+build`. */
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

    fun extractBuildNumber(text: String?): Int? {
        if (text.isNullOrBlank()) return null
        return buildNumberRegex.find(text)?.groupValues?.getOrNull(1)?.toIntOrNull()
    }

    fun parseNumericParts(version: String): List<Int> {
        val core = version.trim()
            .removePrefix("v")
            .removePrefix("V")
            .substringBefore("-")
            .substringBefore("+")
        return core.split(".")
            .mapNotNull { segment -> segment.filter { it.isDigit() }.toIntOrNull() }
    }

    /** Lee `versionName` desde `app/build.gradle.kts` remoto cuando no existen Releases ni Tags. */
    fun extractVersionNameFromGradle(gradleContent: String): String? {
        val envFallback = Regex("""versionName\s*=.*\?:\s*"([^"]+)"""")
            .find(gradleContent)?.groupValues?.getOrNull(1)?.trim()
        if (!envFallback.isNullOrBlank()) return envFallback
        return Regex("""versionName\s*=\s*"([^"]+)"""")
            .find(gradleContent)?.groupValues?.getOrNull(1)?.trim()
    }

    /** Lee `versionCode` desde `app/build.gradle.kts` remoto cuando no existen Releases ni Tags. */
    fun extractVersionCodeFromGradle(gradleContent: String): Int? {
        val envFallback = Regex("""versionCode\s*=.*\?:\s*(\d+)""")
            .find(gradleContent)?.groupValues?.getOrNull(1)?.toIntOrNull()
        if (envFallback != null) return envFallback
        return Regex("""versionCode\s*=\s*(\d+)""")
            .find(gradleContent)?.groupValues?.getOrNull(1)?.toIntOrNull()
    }
}
