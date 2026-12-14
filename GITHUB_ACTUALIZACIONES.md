# APK Instalable y Actualizaciones en GitHub (`Pacto Nocturno`)

## 1. Descargar e instalar el APK en Android
El archivo **`Pacto-Nocturno.apk`** está en la raíz del proyecto y se regenera automáticamente en cada compilación:
1. En GitHub, abre **`Pacto-Nocturno.apk`** y toca **Download raw** (o descárgalo desde **Releases** si creas uno).
2. En tu teléfono Android, abre el archivo `.apk` descargado y acepta **"Instalar aplicaciones de fuentes desconocidas"** si Android te lo pide.
3. Si tras usar **Push to GitHub** ves que el código cambió en GitHub pero **`Pacto-Nocturno.apk`** aún no aparece o tiene fecha antigua (algunas subidas web omiten binarios `.apk` de ~18 MB): descarga **`Pacto-Nocturno.apk`** desde el explorador de archivos de AI Studio (panel izquierdo) y súbelo en GitHub con **Add file → Upload files** (o adjúntalo en **Releases**).

## 2. Cómo notifica la app las nuevas actualizaciones
1. Sube la versión en `app/build.gradle.kts` (`versionCode` y `versionName`, actualmente `1.13`) junto con el nuevo **`Pacto-Nocturno.apk`** en GitHub (o crea un **Release / Tag** `v1.13` directamente en GitHub).
2. En la app → **Marcador (🏆)** → vincula `tu-usuario/Pacto-Nocturno` una sola vez.
3. La app detecta automáticamente versiones nuevas desde **Releases**, **Tags** o directamente desde la rama principal (`app/build.gradle.kts` + `Pacto-Nocturno.apk`) y muestra el aviso para descargar el APK.

## 3. ¿Funciona en iPhone / iOS?
- **No directamente.** Este proyecto es una app nativa de Android (Kotlin + Jetpack Compose), y los archivos `.apk` **no son compatibles con iOS/iPhone**.
- Si juegas con amigos que tengan iPhone, pueden jugar todos usando el teléfono Android de un jugador como tablero compartido en la mesa.
