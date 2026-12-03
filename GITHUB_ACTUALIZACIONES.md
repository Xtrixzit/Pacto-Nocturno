# APK Instalable y Actualizaciones en GitHub (`Chulla-vida`)

## 1. Descargar e instalar el APK en Android
Ya incluimos el archivo **`Chulla-Vida.apk`** directamente en la raíz del proyecto para que quede disponible apenas subas el repositorio a GitHub:
1. Abre **`Chulla-Vida.apk`** en tu repositorio de GitHub y toca **Download raw** (o descárgalo desde **Releases**).
2. En tu teléfono Android, abre el archivo `.apk` descargado y acepta **"Instalar aplicaciones de fuentes desconocidas"** si Android te lo pide.

## 2. Cómo lanzar nuevas actualizaciones automáticas (`v1.1`, `v1.2`...)
1. En `app/build.gradle.kts`, sube el valor por defecto de `versionName` (por ejemplo de `"1.0"` a `"1.1"`) o crea un tag `v1.1` al subir tus cambios a `Chulla-vida`.
2. GitHub Actions (`.github/workflows/release-apk.yml`) compilará automáticamente el nuevo **`Chulla-Vida-v1.1.apk`** con la misma firma (`debug.keystore.base64`) y lo publicará en **Releases**.
3. En la app **Chulla Vida** → **Marcador / Ajustes** → vincula `tu-usuario/Chulla-vida` una sola vez para que los jugadores reciban el aviso de actualización al abrir el juego.

## 3. ¿Funciona en iPhone / iOS?
- **No directamente.** Este proyecto es una app nativa de Android (Kotlin + Jetpack Compose), y los archivos `.apk` **no son compatibles con iOS/iPhone** (Apple solo permite instalar paquetes `.ipa` compilados con Xcode para iOS, o apps aprobadas en App Store / TestFlight).
- Si quieres jugar con amigos que tengan iPhone en la misma mesa, todos pueden usar el **teléfono Android de un jugador como tablero central** (los nombres y turnos se llevan en una sola pantalla compartida).
