# Guía de Publicación en Google Play Store y Mantenimiento (`Pacto Nocturno`)

## 1. Estado Técnico y Cumplimiento Google Play (Listo en Código)
- **Identidad y Metadatos**:
  - `applicationId`: `com.aistudio.chullareto.qtecmv` (no cambiar en actualizaciones para no romper firmas).
  - `app_name` / `metadata.json`: `Pacto Nocturno` (14 caracteres, sin emojis, sin mayúsculas repetitivas ni palabras promocionales).
  - `compileSdk = 36`, `targetSdk = 36`, `minSdk = 24`.
- **Integridad y Política de Descarga de APKs**:
  - La comprobación y descarga de `Pacto-Nocturno.apk` desde GitHub vive **exclusivamente en `src/debug`** (`BuildConfig.ENABLE_GITHUB_APK_UPDATES = true`).
  - La variante **`release`** (el `.aab` para Play Store) usa un stub inactivo en `src/release` sin OkHttp ni descargas externas, cumpliendo al 100% la política contra distribución/actualización de código fuera de Google Play.
- **Permisos y Privacidad**:
  - Solo declara `INTERNET` y `ACCESS_COARSE_LOCATION` (primer plano, opcional y activado por botón del usuario; sin ubicación exacta ni en segundo plano).
  - Incluye **Política de Privacidad** visible dentro de la app (`PrivacyPolicyDialog`) tanto en la pantalla +18 inicial como en el panel de Marcador.
  - No solicita permisos prohibidos de almacenamiento (`READ_EXTERNAL_STORAGE` / `READ_MEDIA_*`) ni `REQUEST_INSTALL_PACKAGES`.
- **Audiencia Adulta (+18)**:
  - Puerta obligatoria de mayoría de edad (+18), consentimiento mutuo y opción de bebidas sin alcohol, más aviso final de no responsabilidad.

---

## 2. Pendientes Fuera del Código (Tu Cuenta en Google Play Console)
Para publicar el `.aab` en Google Play Store necesitas completar estos pasos en tu cuenta:

1. **Cuenta de Desarrollador de Google Play**: Crear/verificar la cuenta en [play.google.com/console](https://play.google.com/console) (pago único de $25 USD y verificación de identidad).
2. **Llave de firma Release (`my-upload-key.jks`) y `.aab`**:
   - Genera tu keystore privado (respaldarlo en lugar seguro; si se pierde no podrás actualizar la app):
     ```bash
     keytool -genkey -v -keystore my-upload-key.jks -keyalg RSA -keysize 2048 -validity 10000 -alias upload
     ```
   - Activa `isMinifyEnabled = true` y `isShrinkResources = true` en `app/build.gradle.kts` (`buildTypes.release`) y genera el App Bundle firmado con `./gradlew bundleRelease` (o desde AI Studio → Generate AAB).
3. **URL pública de Política de Privacidad**:
   - Play Console exige un enlace web público (puedes publicar el texto de `PrivacyPolicyDialog` en GitHub Pages, un archivo público o Notion/Google Sites) y pegarlo en **Contenido de la app → Política de privacidad**.
4. **Cuestionario de Seguridad de Datos (Data Safety)**:
   - **Ubicación aproximada**: Sí se recopila de forma opcional y efímera (solo para elegir la jerga regional en el dispositivo); **no** se almacena en servidores ni se comparte con terceros.
   - **Cuentas / Datos personales / Publicidad**: No se recopilan; no hay anuncios ni SDKs de rastreo.
5. **Clasificación de Contenido (IARC) y Audiencia Objetivo**:
   - Seleccionar **Solo mayores de 18 años (+18)** en Audiencia objetivo.
   - Declarar honestamente en IARC **referencias al consumo de alcohol** y **temas sugestivos / humor adulto (+18)** para recibir la clasificación adecuada sin rechazo en revisión.
6. **Recursos Gráficos de la Ficha de Tienda**:
   - Ícono de alta resolución: `512 × 512 px` (PNG).
   - Gráfico de funciones (banner): `1024 × 500 px`.
   - Mínimo 2 capturas de pantalla del teléfono (puedes tomarlas del emulador o dispositivo real).
   - Declarar en Play Console qué cuentas o instrucciones de prueba aplican (ninguna; marcar la casilla de app sin inicio de sesión).

---

## 3. Guía Rápida de Mantenimiento ante Fallas

| Síntoma / Falla | Causa Probable | Archivo y Método a Revisar |
| :--- | :--- | :--- |
| El usuario queda atrapado o no avanza de carta | Carta bloqueada en `REVEAL_CARD` esperando tirada de dados de pareja | `GameViewModel.kt` (`canConfirmCardCompletion`, `rollDiceForChallengePartner`, `completeCardSuccess`, `declineAndDrinkShots`) |
| Al tomar shots se suman puntos por error | Regla modificada en `declineAndDrinkShots` | `GameViewModel.kt` (`declineAndDrinkShots` debe dejar `score` intacto) y `ExampleRobolectricTest.kt` |
| Un nombre se detecta con género incorrecto | Falta en diccionario o terminación atípica | `QuitoModels.kt` → `NameGenderDetector.detect()` (`femaleNames` / `maleNames` / `neutralNames`) |
| La pareja aleatoria no prioriza 75% género opuesto | Cambio en pesos o `orderPartnersForDisplay` | `QuitoModels.kt` → `ChallengePartnerSelector.pickWeightedPartner()` |
| El GPS no detecta ciudad o se queda en Internacional | Sin permiso, proveedor de red apagado o `Geocoder` ausente | `RegionalStyleManager.kt` → `AndroidGpsLocationDetector.fetchBestLocation()` / `resolveByBoundingBox()` |
| Aparece `{ZONA}` o `{FIESTA}` literal en una carta | Marcador mal escrito en catálogo | `QuitoContentCatalog.kt` y `QuitoModels.kt` (`QuitoChallenge.promptFor`) |
| El aviso +18 reaparece en cada apertura | Cambio accidental del nombre DataStore `"chulla_vida_prefs"` | `PreferencesRepository.kt` (`Keys.CONSENT_ACCEPTED_FIRST_LAUNCH`) |
| El comprobador GitHub (debug) no detecta nueva versión | No se incrementó `versionCode`/`versionName` o caché CDN | `app/build.gradle.kts` (`versionCode`, `versionName`) y `src/debug/.../GitHubUpdateChecker.kt` |
| Error al subir cambios desde AI Studio a GitHub | Archivo en `.github/workflows/` o `.apk` duplicado fuera de `.gitignore` | `.gitignore` (mantener sin `.github/workflows/` al usar OAuth de AI Studio) |

---

## 4. Comandos de Verificación antes de Cada Entrega
- Compilar APK debug (actualiza automáticamente `Pacto-Nocturno.apk`):
  ```bash
  ./gradlew :app:assembleDebug
  ```
- Ejecutar pruebas unitarias y Robolectric:
  ```bash
  ./gradlew :app:testDebugUnitTest
  ```
- Revisar advertencias y reglas Play de Android Lint:
  ```bash
  ./gradlew :app:lintDebug
  ```
