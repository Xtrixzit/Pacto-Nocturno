# APK Instalable y Actualizaciones en GitHub (`Chulla-vida`)

## 1. Descargar e instalar el APK en Android
El archivo **`Chulla-Vida.apk`** está en la raíz del proyecto para que quede disponible apenas subas los cambios a GitHub:
1. En GitHub, abre **`Chulla-Vida.apk`** y toca **Download raw** (o descárgalo desde **Releases** si creas uno).
2. En tu teléfono Android, abre el archivo `.apk` descargado y acepta **"Instalar aplicaciones de fuentes desconocidas"** si Android te lo pide.

## 2. Cómo notifica la app las nuevas actualizaciones
1. Sube la versión en `app/build.gradle.kts` (`versionCode` y `versionName`, por ejemplo `1.3`) junto con el nuevo **`Chulla-Vida.apk`** al subir tus cambios a GitHub (o crea un **Release / Tag** `v1.3` directamente en GitHub).
2. En la app → **Marcador (🏆)** → vincula `tu-usuario/Chulla-vida` una sola vez.
3. La app detecta automáticamente versiones nuevas desde **Releases**, **Tags** o directamente desde la rama principal (`app/build.gradle.kts` + `Chulla-Vida.apk`) y muestra el aviso para descargar el APK.

## 3. ¿Funciona en iPhone / iOS?
- **No directamente.** Este proyecto es una app nativa de Android (Kotlin + Jetpack Compose), y los archivos `.apk` **no son compatibles con iOS/iPhone**.
- Si juegas con amigos que tengan iPhone, pueden jugar todos usando el teléfono Android de un jugador como tablero compartido en la mesa.
