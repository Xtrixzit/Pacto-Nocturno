# APK Instalable y Actualizaciones en GitHub (`Chulla-vida`)

## 1. Descargar e instalar el APK en Android
Ya incluimos el archivo **`Chulla-Vida.apk`** directamente en la raíz del proyecto para que quede disponible apenas subas el repositorio a GitHub:
1. Abre **`Chulla-Vida.apk`** en tu repositorio de GitHub y toca **Download raw** (o descárgalo desde **Releases**).
2. En tu teléfono Android, abre el archivo `.apk` descargado y acepta **"Instalar aplicaciones de fuentes desconocidas"** si Android te lo pide.

## 2. Cómo lanzar nuevas actualizaciones automáticas (`v1.2.1`, `v1.3`...)
1. Cada vez que subas cambios a `main` / `master` (o crees un tag `v1.3`) en GitHub, el flujo `.github/workflows/release-apk.yml` compila automáticamente un nuevo APK con versión incremental (`v1.2.1`, `v1.2.2`, ...) usando la misma firma (`debug.keystore.base64`) y lo publica en **Releases**.
2. También puedes subir la versión directamente en `app/build.gradle.kts` (`versionName` y `versionCode`) junto a `Chulla-Vida.apk` en la raíz: la app detecta actualizaciones desde **Releases**, **Tags** o directamente desde la rama principal de GitHub.
3. Los APK compilados desde GitHub Actions ya traen tu repositorio configurado automáticamente; en compilaciones locales solo vincula `tu-usuario/Chulla-vida` una vez desde **Marcador (🏆)**.

## 3. ¿Funciona en iPhone / iOS?
- **No directamente.** Este proyecto es una app nativa de Android (Kotlin + Jetpack Compose), y los archivos `.apk` **no son compatibles con iOS/iPhone** (Apple solo permite instalar paquetes `.ipa` compilados con Xcode para iOS, o apps aprobadas en App Store / TestFlight).
- Si quieres jugar con amigos que tengan iPhone en la misma mesa, todos pueden usar el **teléfono Android de un jugador como tablero central** (los nombres y turnos se llevan en una sola pantalla compartida).
