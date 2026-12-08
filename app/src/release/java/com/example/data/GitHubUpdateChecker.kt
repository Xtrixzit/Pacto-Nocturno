package com.example.data

/**
 * Implementación inactiva de actualizaciones externas para la variante `release` (Google Play Store).
 *
 * Política de Google Play (Device & Network Abuse / Dynamic Code Loading):
 * Las apps publicadas en Google Play tienen prohibido descargar o instalar APKs fuera de la tienda.
 * Por ello, en builds `release` este comprobador nunca realiza peticiones de red ni expone enlaces
 * a archivos `.apk`; toda actualización llega automáticamente a través de Google Play Store.
 */
@Suppress("UNUSED_PARAMETER")
class GitHubUpdateChecker {
    suspend fun checkLatestRelease(
        rawRepoSlug: String,
        currentVersionName: String,
        currentVersionCode: Int = 1
    ): UpdateCheckResult = UpdateCheckResult.NotConfigured
}
