# Cómo publicar el APK actualizable en GitHub (`Chulla-vida`)

Este proyecto ya incluye el flujo automático de GitHub Actions en `.github/workflows/release-apk.yml` y el verificador de actualizaciones dentro de la app (`GitHubUpdateChecker`), usando la misma firma (`debug.keystore.base64`) para que las actualizaciones se instalen sobre la app existente sin perder datos.

## Pasos para activar tus actualizaciones en GitHub

1. **Sube este proyecto a GitHub:**
   - Desde el menú de configuración de AI Studio (**Push to GitHub**), crea o vincula tu repositorio con el nombre **`Chulla-vida`**.
2. **Genera el APK actualizable en GitHub Releases:**
   - Entra a tu repositorio en GitHub → pestaña **Actions** → selecciona **"Publicar APK Actualizable (Chulla Vida)"** → **Run workflow**.
   - Escribe la versión (por ejemplo `v1.0` para la primera entrega, o `v1.1` cuando lances una actualización) y ejecuta el flujo.
   - También se ejecuta automáticamente cada vez que hagas push de un tag como `git tag v1.1 && git push origin v1.1`.
   - Al terminar, GitHub publicará un **Release** con el archivo **`Chulla-Vida-vX.Y.apk`** listo para descargar.
3. **Vincula el repositorio en la app:**
   - Abre **Chulla Vida** → toca el ícono de **Marcador / Ajustes** → en **"Actualizaciones desde GitHub"** escribe `tu-usuario/Chulla-vida` y presiona **Vincular y buscar**.
   - Cada vez que exista un Release con una versión mayor a la instalada, los usuarios recibirán el aviso automático para descargar e instalar el nuevo APK.
