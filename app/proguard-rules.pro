# ==============================================================================
# Reglas R8 / ProGuard para Pacto Nocturno (compilaciones Release / Play Store)
# ==============================================================================

# Conservar nombres de archivo y números de línea para diagnosticar fallas en Play Console
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# AndroidX DataStore Preferences
-keepclassmembers class * extends androidx.datastore.preferences.protobuf.GeneratedMessageLite {
    <fields>;
}

# Kotlin Coroutines (evita advertencias/recorte de FastServiceLoader en release)
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-dontwarn kotlinx.coroutines.flow.**
