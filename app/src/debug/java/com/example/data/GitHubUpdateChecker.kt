package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Comprobador de actualizaciones vía GitHub (SOLO variante `debug` para distribución directa).
 *
 * IMPORTANTE — Cumplimiento Google Play Store:
 * Este archivo vive exclusivamente en `src/debug/` para que las compilaciones `release` (AAB de
 * Play Store) no contengan enlaces ni lógica de descarga de APKs externos (prohibido por la
 * política de integridad del sistema / DCL de Google Play).
 *
 * Flujo de resolución en 3 niveles:
 * 1. GitHub Releases (`/repos/{slug}/releases`): detecta versiones mayores o `[build:N]` más alto.
 * 2. GitHub Tags (`/repos/{slug}/tags`): detecta etiquetas `vX.Y` sin Release publicado.
 * 3. Fallback directo a rama (`raw.githubusercontent.com/{slug}/{branch}/app/build.gradle.kts` + `Pacto-Nocturno.apk`).
 *
 * Mantenimiento ante fallas:
 * - Si no avisa tras subir cambios: verificar que `versionCode` o `versionName` haya subido en `app/build.gradle.kts`.
 * - Si hay caché de CDN en `raw.githubusercontent.com`: las consultas incluyen `?cb=<timestamp>` y `Cache-Control: no-cache`.
 * - Los tiempos de espera están acotados a 12s para no bloquear la UI.
 */
class GitHubUpdateChecker(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build(),
    private val apiBaseUrl: String = "https://api.github.com",
    private val rawBaseUrl: String = "https://raw.githubusercontent.com",
    private val webBaseUrl: String = "https://github.com"
) {
    suspend fun checkLatestRelease(
        rawRepoSlug: String,
        currentVersionName: String,
        currentVersionCode: Int = 1
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        val slug = GitHubRepoSlugParser.normalize(rawRepoSlug)
        if (slug.isEmpty()) return@withContext UpdateCheckResult.NotConfigured

        var lastHttpError: Int? = null
        var hadNetworkFailure = false

        // 1. Revisar GitHub Releases (incluye releases normales y prereleases no borrador)
        val releasesResp = fetchBody("$apiBaseUrl/repos/$slug/releases?per_page=10", isGitHubApi = true)
        when (releasesResp) {
            is FetchResult.NetworkError -> hadNetworkFailure = true
            is FetchResult.HttpError -> lastHttpError = releasesResp.code
            is FetchResult.Success -> {
                val releaseCheck = evaluateReleasesJson(
                    bodyStr = releasesResp.body,
                    slug = slug,
                    currentVersionName = currentVersionName,
                    currentVersionCode = currentVersionCode
                )
                if (releaseCheck is UpdateCheckResult.UpdateAvailable) {
                    val enriched = if (releaseCheck.release.apkDownloadUrl != null) {
                        releaseCheck.release
                    } else {
                        val fallbackApk = findRawApkDownloadUrl(slug, listOf("main", "master"))
                        releaseCheck.release.copy(apkDownloadUrl = fallbackApk)
                    }
                    return@withContext UpdateCheckResult.UpdateAvailable(enriched)
                }
            }
        }

        // 2. Revisar Tags en GitHub (por si subieron tag v1.X sin crear Release)
        val tagsResp = fetchBody("$apiBaseUrl/repos/$slug/tags?per_page=10", isGitHubApi = true)
        if (tagsResp is FetchResult.Success) {
            val tagCheck = evaluateTagsJson(
                bodyStr = tagsResp.body,
                slug = slug,
                currentVersionName = currentVersionName
            )
            if (tagCheck != null) {
                val rawApk = findRawApkDownloadUrl(slug, listOf("main", "master"))
                return@withContext UpdateCheckResult.UpdateAvailable(
                    tagCheck.copy(apkDownloadUrl = rawApk)
                )
            }
        } else if (tagsResp is FetchResult.NetworkError) {
            hadNetworkFailure = true
        } else if (tagsResp is FetchResult.HttpError && lastHttpError == null) {
            lastHttpError = tagsResp.code
        }

        // 3. Revisar archivos directos en la rama principal (push directo sin Release ni Tag)
        val branchCandidates = detectCandidateBranches(slug)
        val branchUpdate = checkBranchGradleAndApk(
            slug = slug,
            branches = branchCandidates,
            currentVersionName = currentVersionName,
            currentVersionCode = currentVersionCode
        )
        if (branchUpdate != null) {
            return@withContext branchUpdate
        }

        // 4. Reportar estado final claro
        if (releasesResp is FetchResult.Success) {
            val latestTag = runCatching {
                val arr = JSONArray(releasesResp.body)
                if (arr.length() > 0) arr.optJSONObject(0)?.optString("tag_name", "") else ""
            }.getOrNull().orEmpty()
            if (latestTag.isNotBlank()) {
                return@withContext UpdateCheckResult.UpToDate(latestTag)
            }
        }

        if (tagsResp is FetchResult.Success) {
            val topTag = runCatching {
                val arr = JSONArray(tagsResp.body)
                if (arr.length() > 0) arr.optJSONObject(0)?.optString("name", "") else ""
            }.getOrNull().orEmpty()
            if (topTag.isNotBlank()) {
                return@withContext UpdateCheckResult.UpToDate(topTag)
            }
        }

        return@withContext when {
            hadNetworkFailure -> UpdateCheckResult.Error(
                "Sin conexión para consultar GitHub. Verifica tu internet e intenta de nuevo."
            )
            lastHttpError == 404 -> UpdateCheckResult.Error(
                "No se encontró el repositorio o una versión en $slug. Verifica que el repo sea público y el nombre esté bien."
            )
            lastHttpError == 403 -> UpdateCheckResult.Error(
                "GitHub limitó temporalmente las consultas desde esta red. Intenta en unos minutos."
            )
            lastHttpError != null -> UpdateCheckResult.Error(
                "No se pudo consultar GitHub (HTTP $lastHttpError)."
            )
            else -> UpdateCheckResult.UpToDate("v$currentVersionName")
        }
    }

    internal fun evaluateReleasesJson(
        bodyStr: String,
        slug: String,
        currentVersionName: String,
        currentVersionCode: Int
    ): UpdateCheckResult? {
        val arr = runCatching { JSONArray(bodyStr) }.getOrNull() ?: return null
        var bestCandidate: GitHubReleaseInfo? = null

        for (i in 0 until arr.length()) {
            val json = arr.optJSONObject(i) ?: continue
            if (json.optBoolean("draft", false)) continue

            val tagName = json.optString("tag_name", "").trim()
            val title = json.optString("name", tagName).ifBlank { tagName }
            val notes = json.optString("body", "").trim()
            val htmlUrl = json.optString("html_url", "$webBaseUrl/$slug/releases")
            val apkUrl = extractApkAssetUrl(json)

            val remoteBuild = GitHubRepoSlugParser.extractBuildNumber(notes)
                ?: GitHubRepoSlugParser.extractBuildNumber(title)
            val versionIsNewer = GitHubRepoSlugParser.isNewerVersion(tagName, currentVersionName) ||
                GitHubRepoSlugParser.isNewerVersion(title, currentVersionName)
            val buildIsNewer = remoteBuild != null && remoteBuild > currentVersionCode

            if (versionIsNewer || buildIsNewer) {
                val candidate = GitHubReleaseInfo(
                    tagName = tagName.ifBlank { "v$currentVersionName" },
                    title = title,
                    notes = notes.ifBlank { "Nueva versión disponible en GitHub." },
                    releasePageUrl = htmlUrl,
                    apkDownloadUrl = apkUrl
                )
                if (bestCandidate == null ||
                    GitHubRepoSlugParser.isNewerVersion(candidate.tagName, bestCandidate.tagName)
                ) {
                    bestCandidate = candidate
                }
            }
        }
        return bestCandidate?.let { UpdateCheckResult.UpdateAvailable(it) }
    }

    internal fun evaluateTagsJson(
        bodyStr: String,
        slug: String,
        currentVersionName: String
    ): GitHubReleaseInfo? {
        val arr = runCatching { JSONArray(bodyStr) }.getOrNull() ?: return null
        var bestTag: String? = null
        for (i in 0 until arr.length()) {
            val tagObj = arr.optJSONObject(i) ?: continue
            val name = tagObj.optString("name", "").trim()
            if (name.isBlank()) continue
            if (GitHubRepoSlugParser.isNewerVersion(name, currentVersionName)) {
                if (bestTag == null || GitHubRepoSlugParser.isNewerVersion(name, bestTag)) {
                    bestTag = name
                }
            }
        }
        return bestTag?.let { tag ->
            GitHubReleaseInfo(
                tagName = tag,
                title = "Versión $tag",
                notes = "Nueva etiqueta $tag publicada en GitHub.",
                releasePageUrl = "$webBaseUrl/$slug/releases/tag/$tag",
                apkDownloadUrl = null
            )
        }
    }

    private fun extractApkAssetUrl(releaseJson: JSONObject): String? {
        val assets = releaseJson.optJSONArray("assets") ?: return null
        for (i in 0 until assets.length()) {
            val asset = assets.optJSONObject(i) ?: continue
            val name = asset.optString("name", "")
            val download = asset.optString("browser_download_url", "")
            if (name.endsWith(".apk", ignoreCase = true) && download.isNotBlank()) {
                return download
            }
        }
        return null
    }

    private fun detectCandidateBranches(slug: String): List<String> {
        val repoResp = fetchBody("$apiBaseUrl/repos/$slug", isGitHubApi = true)
        val defaultBranch = if (repoResp is FetchResult.Success) {
            runCatching { JSONObject(repoResp.body).optString("default_branch", "").trim() }.getOrNull()
        } else null
        return listOfNotNull(defaultBranch?.takeIf { it.isNotBlank() }, "main", "master").distinct()
    }

    private fun checkBranchGradleAndApk(
        slug: String,
        branches: List<String>,
        currentVersionName: String,
        currentVersionCode: Int
    ): UpdateCheckResult? {
        for (branch in branches) {
            val cacheBust = System.currentTimeMillis()
            val gradleResp = fetchBody(
                url = "$rawBaseUrl/$slug/$branch/app/build.gradle.kts?cb=$cacheBust",
                isGitHubApi = false
            )
            if (gradleResp is FetchResult.Success) {
                val remoteVerName = GitHubRepoSlugParser.extractVersionNameFromGradle(gradleResp.body)
                val remoteVerCode = GitHubRepoSlugParser.extractVersionCodeFromGradle(gradleResp.body)
                val isNewerName = !remoteVerName.isNullOrBlank() &&
                    GitHubRepoSlugParser.isNewerVersion(remoteVerName, currentVersionName)
                val isNewerCode = remoteVerCode != null && remoteVerCode > currentVersionCode

                if (isNewerName || isNewerCode) {
                    val labelVersion = remoteVerName?.let {
                        if (it.startsWith("v", ignoreCase = true)) it else "v$it"
                    } ?: "Build #$remoteVerCode"
                    val rawApkUrl = findRawApkDownloadUrl(slug, listOf(branch))
                    return UpdateCheckResult.UpdateAvailable(
                        GitHubReleaseInfo(
                            tagName = labelVersion,
                            title = "Nueva actualización en GitHub ($labelVersion)",
                            notes = "Se encontró una versión más reciente en la rama $branch de $slug.",
                            releasePageUrl = "$webBaseUrl/$slug/tree/$branch",
                            apkDownloadUrl = rawApkUrl
                        )
                    )
                }
                return UpdateCheckResult.UpToDate(
                    remoteVerName?.let { if (it.startsWith("v", true)) it else "v$it" }
                        ?: "v$currentVersionName"
                )
            }
        }
        return null
    }

    private fun findRawApkDownloadUrl(slug: String, branches: List<String>): String? {
        for (branch in branches) {
            val rawCheckUrl = "$rawBaseUrl/$slug/$branch/Pacto-Nocturno.apk?cb=${System.currentTimeMillis()}"
            val request = Request.Builder()
                .url(rawCheckUrl)
                .head()
                .header("Cache-Control", "no-cache")
                .header("User-Agent", "PactoNocturno-Android")
                .build()
            val exists = runCatching {
                client.newCall(request).execute().use { it.isSuccessful }
            }.getOrDefault(false)
            if (exists) {
                return "$webBaseUrl/$slug/raw/$branch/Pacto-Nocturno.apk"
            }
        }
        return null
    }

    private sealed interface FetchResult {
        data class Success(val body: String) : FetchResult
        data class HttpError(val code: Int) : FetchResult
        data object NetworkError : FetchResult
    }

    private fun fetchBody(url: String, isGitHubApi: Boolean): FetchResult {
        val builder = Request.Builder()
            .url(url)
            .header("Cache-Control", "no-cache")
            .header("User-Agent", "PactoNocturno-Android")
        if (isGitHubApi) {
            builder.header("Accept", "application/vnd.github+json")
        }
        return runCatching {
            client.newCall(builder.build()).execute().use { response ->
                if (!response.isSuccessful) {
                    FetchResult.HttpError(response.code)
                } else {
                    val body = response.body?.string().orEmpty()
                    if (body.isBlank()) FetchResult.HttpError(204) else FetchResult.Success(body)
                }
            }
        }.getOrElse {
            FetchResult.NetworkError
        }
    }
}
