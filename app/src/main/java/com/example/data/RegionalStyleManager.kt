package com.example.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import android.os.Looper
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.text.Normalizer
import java.util.Locale
import kotlin.coroutines.resume

enum class RegionalStyleId {
    QUITO,
    GUAYAQUIL,
    ECUADOR,
    COLOMBIA,
    MEXICO,
    PERU,
    ARGENTINA,
    CHILE,
    ESPANA,
    GLOBAL
}

data class RegionalProfile(
    val id: RegionalStyleId,
    val displayTitle: String,
    val shortTitle: String,
    val editionTag: String,
    val defaultPlaceLabel: String,
    val partyWord: String,
    val friendTerm: String,
    val drinkWordSingular: String,
    val drinkWordPlural: String,
    val partyZone: String,
    val partyCallout: String,
    val accentChallenge: String,
    val styleBadge: String
)

data class DetectedLocationResult(
    val profile: RegionalProfile,
    val placeLabel: String,
    val fromGps: Boolean
)

/**
 * Catálogo de estilos regionales y resolución geográfica para adaptar el juego al lugar del usuario.
 *
 * Cadena de resolución (`resolveFromLocation`):
 * 1. Coincidencia por `countryCode` ISO (`EC`, `CO`, `MX`, `PE`, `AR`/`UY`, `CL`, `ES`) o ciudad/provincia.
 * 2. Fallback por caja de coordenadas (`resolveByBoundingBox`) si el `Geocoder` no devuelve texto.
 * 3. Fallback seguro a [RegionalStyleId.GLOBAL] ("Pacto Nocturno").
 */
object RegionalCatalog {

    private val profiles: Map<RegionalStyleId, RegionalProfile> = mapOf(
        RegionalStyleId.QUITO to RegionalProfile(
            id = RegionalStyleId.QUITO,
            displayTitle = "Pacto Nocturno",
            shortTitle = "PACTO NOCTURNO",
            editionTag = "✦ EDICIÓN QUITO • +18 ✦",
            defaultPlaceLabel = "Quito, Ecuador",
            partyWord = "farra",
            friendTerm = "pana",
            drinkWordSingular = "shot",
            drinkWordPlural = "shots",
            partyZone = "La Foch o Cumbayá",
            partyCallout = "¡Ya pues, hoy se sale de farra en Quito sí o sí!",
            accentChallenge = "acento exagerado de Cumbayá diciendo 'o sea, qué denso'",
            styleBadge = "Estilo Quiteño"
        ),
        RegionalStyleId.GUAYAQUIL to RegionalProfile(
            id = RegionalStyleId.GUAYAQUIL,
            displayTitle = "Pacto Nocturno",
            shortTitle = "PACTO NOCTURNO",
            editionTag = "✦ EDICIÓN GUAYAQUIL • +18 ✦",
            defaultPlaceLabel = "Guayaquil, Ecuador",
            partyWord = "farra",
            friendTerm = "ñaño",
            drinkWordSingular = "shot",
            drinkWordPlural = "shots",
            partyZone = "Las Peñas o Urdesa",
            partyCallout = "¡Habla serio, ñaño, hoy se arma la farra en Guayaquil!",
            accentChallenge = "acento costeño bien marcado diciendo 'de una, habla serio ñaño'",
            styleBadge = "Estilo Costeño"
        ),
        RegionalStyleId.ECUADOR to RegionalProfile(
            id = RegionalStyleId.ECUADOR,
            displayTitle = "Pacto Nocturno",
            shortTitle = "PACTO NOCTURNO",
            editionTag = "✦ EDICIÓN ECUADOR • +18 ✦",
            defaultPlaceLabel = "Ecuador",
            partyWord = "farra",
            friendTerm = "pana",
            drinkWordSingular = "shot",
            drinkWordPlural = "shots",
            partyZone = "el centro o la zona rosa",
            partyCallout = "¡De una, pana, hoy nos vamos de farra sin miedo!",
            accentChallenge = "acento bien marcado diciendo 'qué bestia, qué loco eso'",
            styleBadge = "Estilo Ecuatoriano"
        ),
        RegionalStyleId.COLOMBIA to RegionalProfile(
            id = RegionalStyleId.COLOMBIA,
            displayTitle = "Pacto Nocturno",
            shortTitle = "PACTO NOCTURNO",
            editionTag = "✦ EDICIÓN COLOMBIA • +18 ✦",
            defaultPlaceLabel = "Colombia",
            partyWord = "rumba",
            friendTerm = "parcero",
            drinkWordSingular = "shot",
            drinkWordPlural = "shots",
            partyZone = "la Zona T o Provenza",
            partyCallout = "¡Parcero, qué chimba, hoy nos vamos de rumba hasta que amanezca!",
            accentChallenge = "acento paisa exagerado diciendo 'oiga pues, qué chimba'",
            styleBadge = "Estilo Colombiano"
        ),
        RegionalStyleId.MEXICO to RegionalProfile(
            id = RegionalStyleId.MEXICO,
            displayTitle = "Pacto Nocturno",
            shortTitle = "PACTO NOCTURNO",
            editionTag = "✦ EDICIÓN MÉXICO • +18 ✦",
            defaultPlaceLabel = "México",
            partyWord = "peda",
            friendTerm = "wey",
            drinkWordSingular = "shot",
            drinkWordPlural = "shots",
            partyZone = "la Roma o Polanco",
            partyCallout = "¡No manches wey, hoy sí se arma la peda!",
            accentChallenge = "tono bien fresa diciendo 'o sea, qué oso wey'",
            styleBadge = "Estilo Mexicano"
        ),
        RegionalStyleId.PERU to RegionalProfile(
            id = RegionalStyleId.PERU,
            displayTitle = "Pacto Nocturno",
            shortTitle = "PACTO NOCTURNO",
            editionTag = "✦ EDICIÓN PERÚ • +18 ✦",
            defaultPlaceLabel = "Perú",
            partyWord = "tono",
            friendTerm = "causa",
            drinkWordSingular = "shot",
            drinkWordPlural = "shots",
            partyZone = "Barranco o Miraflores",
            partyCallout = "¡Habla causa, asu mare, hoy se arma el tono sí o sí!",
            accentChallenge = "jerga limeña diciendo 'asu mare, qué palta causa'",
            styleBadge = "Estilo Peruano"
        ),
        RegionalStyleId.ARGENTINA to RegionalProfile(
            id = RegionalStyleId.ARGENTINA,
            displayTitle = "Pacto Nocturno",
            shortTitle = "PACTO NOCTURNO",
            editionTag = "✦ EDICIÓN ARGENTINA • +18 ✦",
            defaultPlaceLabel = "Argentina",
            partyWord = "joda",
            friendTerm = "che",
            drinkWordSingular = "shot",
            drinkWordPlural = "shots",
            partyZone = "Palermo o Puerto Madero",
            partyCallout = "¡Che, hoy pintó previa fuerte y después joda!",
            accentChallenge = "acento porteño exagerado diciendo 'che boludo, qué flash'",
            styleBadge = "Estilo Rioplatense"
        ),
        RegionalStyleId.CHILE to RegionalProfile(
            id = RegionalStyleId.CHILE,
            displayTitle = "Pacto Nocturno",
            shortTitle = "PACTO NOCTURNO",
            editionTag = "✦ EDICIÓN CHILE • +18 ✦",
            defaultPlaceLabel = "Chile",
            partyWord = "carrete",
            friendTerm = "compa",
            drinkWordSingular = "shot",
            drinkWordPlural = "shots",
            partyZone = "Bellavista o Providencia",
            partyCallout = "¡Ya po compa, hoy se arma el carrete al seco!",
            accentChallenge = "jerga chilena diciendo 'cachái po, qué cuático'",
            styleBadge = "Estilo Chileno"
        ),
        RegionalStyleId.ESPANA to RegionalProfile(
            id = RegionalStyleId.ESPANA,
            displayTitle = "Pacto Nocturno",
            shortTitle = "PACTO NOCTURNO",
            editionTag = "✦ EDICIÓN ESPAÑA • +18 ✦",
            defaultPlaceLabel = "España",
            partyWord = "fiesta",
            friendTerm = "tío",
            drinkWordSingular = "chupito",
            drinkWordPlural = "chupitos",
            partyZone = "Malasaña o el centro",
            partyCallout = "¡Venga tío, hoy salimos de fiesta a tope!",
            accentChallenge = "acento madrileño exagerado diciendo 'qué fuerte tío, flipo'",
            styleBadge = "Estilo Español"
        ),
        RegionalStyleId.GLOBAL to RegionalProfile(
            id = RegionalStyleId.GLOBAL,
            displayTitle = "Pacto Nocturno",
            shortTitle = "PACTO NOCTURNO",
            editionTag = "✦ EDICIÓN INTERNACIONAL • +18 ✦",
            defaultPlaceLabel = "Modo Internacional",
            partyWord = "fiesta",
            friendTerm = "amigo",
            drinkWordSingular = "shot",
            drinkWordPlural = "shots",
            partyZone = "la zona de fiesta",
            partyCallout = "¡Hoy se sale de fiesta sí o sí, sin excusas!",
            accentChallenge = "tono dramático de telenovela diciendo 'esto no puede quedar así'",
            styleBadge = "Estilo Internacional"
        )
    )

    val allProfiles: List<RegionalProfile>
        get() = listOf(
            RegionalStyleId.QUITO,
            RegionalStyleId.GUAYAQUIL,
            RegionalStyleId.ECUADOR,
            RegionalStyleId.COLOMBIA,
            RegionalStyleId.MEXICO,
            RegionalStyleId.PERU,
            RegionalStyleId.ARGENTINA,
            RegionalStyleId.CHILE,
            RegionalStyleId.ESPANA,
            RegionalStyleId.GLOBAL
        ).mapNotNull { profiles[it] }

    fun profileFor(id: RegionalStyleId): RegionalProfile =
        profiles[id] ?: profiles.getValue(RegionalStyleId.GLOBAL)

    fun profileByName(rawId: String?): RegionalProfile {
        val parsed = runCatching {
            if (rawId.isNullOrBlank()) null else RegionalStyleId.valueOf(rawId.trim().uppercase())
        }.getOrNull()
        return profileFor(parsed ?: RegionalStyleId.GLOBAL)
    }

    fun resolveFromLocation(
        latitude: Double,
        longitude: Double,
        city: String? = null,
        adminArea: String? = null,
        countryCode: String? = null,
        countryName: String? = null
    ): DetectedLocationResult {
        val normCity = normalizeText(city)
        val normAdmin = normalizeText(adminArea)
        val normCountry = normalizeText(countryName)
        val code = countryCode?.trim()?.uppercase().orEmpty()

        val styleId: RegionalStyleId = when {
            code == "EC" || "ecuador" in normCountry -> resolveEcuadorStyle(normCity, normAdmin, latitude, longitude)
            code == "CO" || "colombia" in normCountry || anyOf(normCity, "bogota", "medellin", "cali", "barranquilla", "cartagena") ->
                RegionalStyleId.COLOMBIA
            code == "MX" || "mexico" in normCountry || anyOf(normCity, "mexico", "cdmx", "guadalajara", "monterrey", "cancun", "puebla", "tijuana") ->
                RegionalStyleId.MEXICO
            code == "PE" || "peru" in normCountry || anyOf(normCity, "lima", "arequipa", "cusco", "trujillo") ->
                RegionalStyleId.PERU
            code == "AR" || code == "UY" || "argentina" in normCountry || "uruguay" in normCountry ||
                anyOf(normCity, "buenos aires", "cordoba", "rosario", "mendoza", "montevideo") ->
                RegionalStyleId.ARGENTINA
            code == "CL" || "chile" in normCountry || anyOf(normCity, "santiago", "valparaiso", "vina del mar", "concepcion") ->
                RegionalStyleId.CHILE
            code == "ES" || "espana" in normCountry || "spain" in normCountry ||
                anyOf(normCity, "madrid", "barcelona", "valencia", "sevilla", "bilbao", "malaga") ->
                RegionalStyleId.ESPANA
            else -> resolveByBoundingBox(latitude, longitude)
        }

        val profile = profileFor(styleId)
        val nicePlace = listOfNotNull(
            city?.trim()?.takeIf { it.isNotEmpty() },
            countryName?.trim()?.takeIf { it.isNotEmpty() }
        ).distinct().joinToString(", ").ifBlank { profile.defaultPlaceLabel }

        return DetectedLocationResult(
            profile = profile,
            placeLabel = nicePlace,
            fromGps = true
        )
    }

    private fun resolveEcuadorStyle(
        normCity: String,
        normAdmin: String,
        lat: Double,
        lon: Double
    ): RegionalStyleId {
        if (anyOf(normCity, "quito", "cumbaya", "tumbaco", "sangolqui", "ibarra", "ambato", "latacunga", "riobamba", "otavalo", "tulcan") ||
            anyOf(normAdmin, "pichincha", "imbabura", "cotopaxi", "tungurahua", "chimborazo", "carchi")
        ) {
            return RegionalStyleId.QUITO
        }
        if (anyOf(normCity, "guayaquil", "duran", "samborondon", "manta", "portoviejo", "salinas", "machala", "esmeraldas", "babahoyo", "milagro") ||
            anyOf(normAdmin, "guayas", "manabi", "santa elena", "el oro", "los rios", "esmeraldas")
        ) {
            return RegionalStyleId.GUAYAQUIL
        }
        if (lat in -1.6..0.9 && lon in -79.3..-77.6) return RegionalStyleId.QUITO
        if (lat in -3.6..-0.6 && lon in -81.1..-79.3) return RegionalStyleId.GUAYAQUIL
        return RegionalStyleId.ECUADOR
    }

    private fun resolveByBoundingBox(lat: Double, lon: Double): RegionalStyleId = when {
        lat in -1.6..0.9 && lon in -79.3..-77.6 -> RegionalStyleId.QUITO
        lat in -3.6..-0.6 && lon in -81.1..-79.3 -> RegionalStyleId.GUAYAQUIL
        lat in -5.0..1.5 && lon in -81.2..-75.2 -> RegionalStyleId.ECUADOR
        lat in -4.2..12.6 && lon in -79.0..-66.8 -> RegionalStyleId.COLOMBIA
        lat in 14.5..32.7 && lon in -118.4..-86.7 -> RegionalStyleId.MEXICO
        lat in -18.4..-0.1 && lon in -81.4..-68.6 -> RegionalStyleId.PERU
        lat in -55.9..-17.5 && lon in -75.7..-66.9 -> RegionalStyleId.CHILE
        lat in -55.2..-21.7 && lon in -68.9..-53.1 -> RegionalStyleId.ARGENTINA
        lat in 35.9..43.8 && lon in -9.4..4.4 -> RegionalStyleId.ESPANA
        else -> RegionalStyleId.GLOBAL
    }

    private fun anyOf(source: String, vararg tokens: String): Boolean =
        tokens.any { it in source }

    private fun normalizeText(raw: String?): String {
        if (raw.isNullOrBlank()) return ""
        return Normalizer.normalize(raw.trim().lowercase(), Normalizer.Form.NFD)
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
    }
}

/**
 * Detector ligero de ubicación aproximada (`ACCESS_COARSE_LOCATION` / `NETWORK_PROVIDER`).
 *
 * Política Google Play:
 * - Usa exclusivamente ubicación en primer plano bajo petición o permiso ya concedido.
 * - Nunca almacena historial de coordenadas ni envía la ubicación a servidores propios.
 *
 * Mantenimiento en caso de fallas de GPS:
 * - Si siempre devuelve `null` en pruebas: verificar que exista proveedor `network` o `gps` activo
 *   en el dispositivo (`LocationManager.isProviderEnabled`) y timeout de 4.5s en [fetchBestLocation].
 * - Si solo muestra coordenadas o país genérico: `Geocoder.isPresent()` puede ser `false` en
 *   dispositivos sin Google Play Services; en ese caso aplica `resolveByBoundingBox`.
 */
class AndroidGpsLocationDetector(private val context: Context) {

    fun hasLocationPermission(): Boolean {
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return coarse || fine
    }

    suspend fun detectRegionalStyle(): DetectedLocationResult? {
        if (!hasLocationPermission()) return null
        val location = fetchBestLocation() ?: return null
        val address = reverseGeocode(location.latitude, location.longitude)
        return RegionalCatalog.resolveFromLocation(
            latitude = location.latitude,
            longitude = location.longitude,
            city = address?.locality ?: address?.subAdminArea,
            adminArea = address?.adminArea,
            countryCode = address?.countryCode,
            countryName = address?.countryName
        )
    }

    @SuppressLint("MissingPermission")
    private suspend fun fetchBestLocation(): Location? {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return null

        val enabledProviders = listOf(
            LocationManager.NETWORK_PROVIDER,
            LocationManager.GPS_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        ).filter { provider ->
            runCatching { locationManager.isProviderEnabled(provider) }.getOrDefault(false)
        }

        val lastKnown = enabledProviders
            .mapNotNull { provider -> runCatching { locationManager.getLastKnownLocation(provider) }.getOrNull() }
            .maxByOrNull { it.time }

        if (lastKnown != null && (System.currentTimeMillis() - lastKnown.time) < 15 * 60 * 1000L) {
            return lastKnown
        }

        val activeProvider = enabledProviders.firstOrNull {
            it == LocationManager.NETWORK_PROVIDER || it == LocationManager.GPS_PROVIDER
        } ?: return lastKnown

        val fresh = withTimeoutOrNull(4500L) {
            requestSingleLocation(locationManager, activeProvider)
        }
        return fresh ?: lastKnown
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestSingleLocation(
        locationManager: LocationManager,
        provider: String
    ): Location? = suspendCancellableCoroutine { cont ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val cancellationSignal = CancellationSignal()
            cont.invokeOnCancellation { cancellationSignal.cancel() }
            runCatching {
                locationManager.getCurrentLocation(
                    provider,
                    cancellationSignal,
                    ContextCompat.getMainExecutor(context)
                ) { location ->
                    if (cont.isActive) cont.resume(location)
                }
            }.onFailure {
                if (cont.isActive) cont.resume(null)
            }
        } else {
            val listener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    runCatching { locationManager.removeUpdates(this) }
                    if (cont.isActive) cont.resume(location)
                }

                @Deprecated("Deprecated in Java")
                override fun onStatusChanged(p: String?, status: Int, extras: android.os.Bundle?) = Unit
                override fun onProviderEnabled(p: String) = Unit
                override fun onProviderDisabled(p: String) = Unit
            }
            cont.invokeOnCancellation {
                runCatching { locationManager.removeUpdates(listener) }
            }
            runCatching {
                @Suppress("DEPRECATION")
                locationManager.requestSingleUpdate(provider, listener, Looper.getMainLooper())
            }.onFailure {
                if (cont.isActive) cont.resume(null)
            }
        }
    }

    private suspend fun reverseGeocode(lat: Double, lon: Double): Address? = withContext(Dispatchers.IO) {
        if (!Geocoder.isPresent()) return@withContext null
        val geocoder = Geocoder(context, Locale("es"))
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            withTimeoutOrNull(3500L) {
                suspendCancellableCoroutine { cont ->
                    runCatching {
                        geocoder.getFromLocation(lat, lon, 1) { list ->
                            if (cont.isActive) cont.resume(list.firstOrNull())
                        }
                    }.onFailure {
                        if (cont.isActive) cont.resume(null)
                    }
                }
            }
        } else {
            runCatching {
                @Suppress("DEPRECATION")
                geocoder.getFromLocation(lat, lon, 1)?.firstOrNull()
            }.getOrNull()
        }
    }
}
