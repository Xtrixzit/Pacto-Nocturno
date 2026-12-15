package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.GamePreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Archivo físico de DataStore Preferences.
 * NO cambiar `"chulla_vida_prefs"` en actualizaciones futuras sin añadir `SharedPreferencesMigration`
 * o migración explícita; de lo contrario los usuarios perderán el estado de consentimiento +18 y región.
 */
private val Context.chullaDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "chulla_vida_prefs"
)

/**
 * Repositorio local de preferencias (sin servidores externos ni cuentas de usuario).
 *
 * Mantenimiento en caso de fallas:
 * - Si el aviso +18 vuelve a aparecer tras aceptarlo: revisar [markFirstLaunchConsentAccepted],
 *   [Keys.REQUIRE_AGE_CHECK_EVERY_LAUNCH] y [GameViewModel] (`shouldSkipConsent`).
 * - Si el bloqueo de menor (-18) no persiste: revisar [Keys.MINOR_LOCK_UNTIL_MS].
 */
class PreferencesRepository(private val context: Context) {

    private object Keys {
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val CONSENT_ACCEPTED_FIRST_LAUNCH = booleanPreferencesKey("consent_accepted_first_launch")
        val REQUIRE_AGE_CHECK_EVERY_LAUNCH = booleanPreferencesKey("require_age_check_every_launch")
        val MINOR_LOCK_UNTIL_MS = longPreferencesKey("minor_lock_until_ms")
        val GUIDE_SEEN_FIRST_LAUNCH = booleanPreferencesKey("guide_seen_first_launch")
        val GITHUB_REPO_SLUG = stringPreferencesKey("github_repo_slug")
        val PREFERRED_REGION_ID = stringPreferencesKey("preferred_region_id")
        val TOTAL_RETOS_DONE = intPreferencesKey("total_retos_done")
        val TOTAL_SHOTS_SERVED = intPreferencesKey("total_shots_served")
        val ROUNDS_PLAYED = intPreferencesKey("rounds_played")
    }

    val preferencesFlow: Flow<GamePreferences> = context.chullaDataStore.data.map { prefs ->
        GamePreferences(
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            hasAcceptedFirstLaunchConsent = prefs[Keys.CONSENT_ACCEPTED_FIRST_LAUNCH] ?: false,
            requireAgeCheckEveryLaunch = prefs[Keys.REQUIRE_AGE_CHECK_EVERY_LAUNCH] ?: false,
            minorLockUntilEpochMillis = prefs[Keys.MINOR_LOCK_UNTIL_MS] ?: 0L,
            hasSeenFirstLaunchGuide = prefs[Keys.GUIDE_SEEN_FIRST_LAUNCH] ?: false,
            githubRepoSlug = prefs[Keys.GITHUB_REPO_SLUG].orEmpty(),
            preferredRegionId = prefs[Keys.PREFERRED_REGION_ID].orEmpty(),
            totalRetosDone = prefs[Keys.TOTAL_RETOS_DONE] ?: 0,
            totalShotsServed = prefs[Keys.TOTAL_SHOTS_SERVED] ?: 0,
            roundsPlayed = prefs[Keys.ROUNDS_PLAYED] ?: 0
        )
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.chullaDataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.chullaDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun markFirstLaunchConsentAccepted() {
        context.chullaDataStore.edit {
            it[Keys.CONSENT_ACCEPTED_FIRST_LAUNCH] = true
            it[Keys.MINOR_LOCK_UNTIL_MS] = 0L
        }
    }

    suspend fun setRequireAgeCheckEveryLaunch(enabled: Boolean) {
        context.chullaDataStore.edit { it[Keys.REQUIRE_AGE_CHECK_EVERY_LAUNCH] = enabled }
    }

    suspend fun setMinorLockUntil(untilEpochMillis: Long) {
        context.chullaDataStore.edit {
            it[Keys.MINOR_LOCK_UNTIL_MS] = untilEpochMillis
            if (untilEpochMillis > 0L) {
                it[Keys.CONSENT_ACCEPTED_FIRST_LAUNCH] = false
            }
        }
    }

    suspend fun markFirstLaunchGuideSeen() {
        context.chullaDataStore.edit { it[Keys.GUIDE_SEEN_FIRST_LAUNCH] = true }
    }

    suspend fun setGithubRepoSlug(slug: String) {
        context.chullaDataStore.edit {
            it[Keys.GITHUB_REPO_SLUG] = GitHubRepoSlugParser.normalize(slug)
        }
    }

    suspend fun setPreferredRegionId(regionId: String) {
        context.chullaDataStore.edit {
            it[Keys.PREFERRED_REGION_ID] = regionId
        }
    }

    suspend fun incrementRetosDone() {
        context.chullaDataStore.edit { prefs ->
            prefs[Keys.TOTAL_RETOS_DONE] = (prefs[Keys.TOTAL_RETOS_DONE] ?: 0) + 1
            prefs[Keys.ROUNDS_PLAYED] = (prefs[Keys.ROUNDS_PLAYED] ?: 0) + 1
        }
    }

    suspend fun incrementShotsServed(shots: Int) {
        context.chullaDataStore.edit { prefs ->
            prefs[Keys.TOTAL_SHOTS_SERVED] = (prefs[Keys.TOTAL_SHOTS_SERVED] ?: 0) + shots
            prefs[Keys.ROUNDS_PLAYED] = (prefs[Keys.ROUNDS_PLAYED] ?: 0) + 1
        }
    }
}
