<p align="center">
  <img src="docs/pacto-nocturno-banner.svg" alt="Pacto Nocturno — Verdad • Reto • Sin Límites" width="800" />
</p>

# Pacto Nocturno (+18)

**Juego social nativo para Android** (Kotlin + Jetpack Compose) de dados, 120 cartas originales de fiesta + 90 íntimas para citas y parejas por niveles de intensidad y adaptación cultural automática de jerga según tu ciudad o país.

> **Solo mayores de 18 años (+18).** Diseñado para jugarse en persona con amigos o en pareja, bajo reglas explícitas de **consentimiento mutuo** y **consumo responsable**.

---

## 1. Propósito del Proyecto

**Pacto Nocturno** nace con el objetivo de ofrecer una aplicación moderna, fluida y sin fricciones para animar reuniones sociales entre adultos (previas, fiestas en casa, cumpleaños, despedidas y noches de amigos), resolviendo tres problemas comunes de los juegos de fiesta tradicionales:

1. **Tener el tablero siempre a la mano en un solo teléfono:** No se necesitan cartas físicas ni dados reales; un solo dispositivo Android funciona como mesa compartida para todo el grupo.
2. **Lenguaje cercano según el lugar donde juegues:** A diferencia de los juegos con modismos genéricos, la app adapta sus expresiones, zonas nocturnas y retos de acento al país o ciudad del grupo (de forma opcional mediante ubicación aproximada en primer plano o selector manual).
3. **Respeto, consentimiento y privacidad:**
   - Exige confirmación explícita de mayoría de edad (+18) y consentimiento mutuo antes de entrar.
   - Permite en todo momento cumplir el reto, reemplazar el alcohol por bebidas sin alcohol o aceptar la penalización de shots sin presión.
   - Funciona **100% de forma local en el dispositivo**: sin registro de cuentas, sin anuncios, sin seguimiento publicitario y sin enviar datos personales a servidores externos.

---

## 2. Cómo Funciona el Juego

### Mecánica Principal
1. **Verificación +18 y Consentimiento:** En el primer inicio todos los participantes confirman mayoría de edad (+18), términos y respeto absoluto de límites personales.
2. **Registro de Mesa y Detección de Género:** Se ingresan los nombres de los jugadores. La app detecta automáticamente el género gramatical (`NameGenderDetector`, editable manualmente) para redactar preguntas con concordancia correcta y equilibrar emparejamientos.
3. **Dados de Orden:** Cada participante lanza los dados para asignar su número de jugador (`#1`, `#2`, `#3`...) y establecer el orden de turnos.
4. **Dos Modalidades (Fiesta o Parejas 💘):**
   - **🎉 Modo Fiesta (120 Cartas):** Para grupos de 2 o más jugadores, con tres mazos por intensidad (valores para meta de 100 pts):
     - 🔵 **Azul — Suave** (40 cartas: 20 preguntas, 20 retos · 1 shot si se rechaza · +10 a 12 pts si se cumple).
     - 🟢 **Verde — Intermedio / Adulto** (40 cartas: 20 preguntas, 20 retos · 2 shots si se rechaza · +12 a 16 pts si se cumple).
     - 🔴 **Roja — Picante +18** (40 cartas: 20 preguntas, 20 retos · 3 a 4 shots si se rechaza · +17 a 20 pts si se cumple · probabilidad 50/50 entre pregunta y reto extremo).
   - **💘 Modo Parejas (90 Cartas Íntimas Exclusivas):** Diseñado únicamente para **2 jugadores** con enfoque seleccionable (**Antes de ser pareja**, **Ya somos pareja** o **Mixto**) para quienes quieren atreverse a conocerse mejor antes de dar el paso o parejas que buscan probar cosas nuevas y reforzar su relación, en 3 niveles: **Para conocerse** (30), **Seducción** (30) y **Pasión +18** (30).
5. **Regla Sin Vuelta Atrás:** Una vez destapada la carta, no se puede retroceder ni cambiar de nivel; se cumple la pregunta/reto (suma puntos), se gira la ruleta de castigos +18 o se toman los shots correspondientes (sin sumar puntos).
6. **Retos de Pareja con Dados (Modo Fiesta):** Ciertas cartas grupales activan una tirada de dados adicional en mesa para elegir aleatoriamente al compañero del reto (con ponderación configurable del 75% hacia el género opuesto cuando la mesa es mixta).
7. **Meta y Ganador:** El primer jugador en alcanzar la meta de puntos (100 pts por defecto, ajustable) —o el líder al finalizar manualmente— gana la partida.

### Capturas Reales de la App

| 1. Puerta +18 y Consentimiento | 2. Mesa, Género y Dados | 3. Mazos por Intensidad |
| :---: | :---: | :---: |
| <img src="docs/screenshots/01_consentimiento_18.png" alt="Puerta +18 y consentimiento mutuo" width="240" /> | <img src="docs/screenshots/02_mesa_dados.png" alt="Registro de jugadores, GPS regional y dados de orden" width="240" /> | <img src="docs/screenshots/03_selector_cartas.png" alt="Selección entre carta Azul, Verde y Roja +18" width="240" /> |

| 4. Carta Fijada + Dados de Pareja | 5. Podio Final y Tabla |
| :---: | :---: |
| <img src="docs/screenshots/04_carta_revelada.png" alt="Carta revelada sin vuelta atrás y dados de pareja" width="240" /> | <img src="docs/screenshots/05_ganador_final.png" alt="Ganador de la partida y tabla final de posiciones" width="240" /> |

### Regiones y Jergas Soportadas
Mediante ubicación aproximada opcional (`ACCESS_COARSE_LOCATION`) o selección manual en la cabecera:
- **Ecuador:** Quito, Guayaquil y perfil nacional Ecuador.
- **Latinoamérica y España:** Colombia, México, Perú, Argentina / Cono Sur, Chile y España.
- **Modo Internacional (`GLOBAL`):** Español neutro para cualquier lugar del mundo.

---

## 3. Inspiración, Derechos de Autor y Deslinde Legal (Aviso Importante)

Esta sección documenta de forma transparente el origen de la idea y las medidas legales tomadas para respetar íntegramente la propiedad intelectual de terceros.

### ¿En quién nos inspiramos?
**Pacto Nocturno** toma como **inspiración conceptual** la dinámica de mesa y convivencia social popularizada en Latinoamérica por el juego de cartas y dados para adultos conocido comercialmente como **"La Profecía"**, así como por los juegos sociales de dominio público basados en dinámicas clásicas de *"Verdad o Reto"* y *"Reto o Shot"*.

### Diferenciación Legal y Obra 100% Original
De conformidad con los principios generales del Derecho de Autor y de la Propiedad Industrial (marcas comerciales):
- Las **ideas generales, reglas lúdicas abstractas o mecánicas de juego** (por ejemplo: lanzar dados para asignar turnos, escoger cartas según niveles de intensidad, responder preguntas o aceptar un castigo/shot) no son apropiables en exclusiva por ningún titular.
- Por el contrario, **el nombre comercial/marca, la identidad visual, los logotipos, el diseño gráfico, las ilustraciones y la redacción literal de las cartas sí están protegidos por derechos de autor y derechos marcarios**.

Para evitar cualquier infracción de derechos de autor, competencia desleal o confusión de marca frente al público, este proyecto aplica estrictamente las siguientes salvaguardas:

1. **Cambio total de nombre e identidad:** El proyecto **no** utiliza el nombre *"La Profecía"* ni variantes que puedan inducir a confusión comercial; su título único e independiente es **`Pacto Nocturno`**.
2. **Textos y catálogo 100% originales:** Ninguna de las 120 cartas incluidas en [`QuitoContentCatalog.kt`](app/src/main/java/com/example/data/QuitoContentCatalog.kt) ni de las 90 cartas en [`CouplesContentCatalog.kt`](app/src/main/java/com/example/data/CouplesContentCatalog.kt) ha sido copiada, escaneada ni transcrita de barajas comerciales de terceros. Todas las preguntas, retos, sistema de puntuación y textos de adaptación regional fueron redactados desde cero como obra literaria y de software original.
3. **Código fuente, diseño e iconografía propios:** Toda la interfaz en Jetpack Compose, lógica de estado (`GameViewModel`), sistema de dados por jugador, detector de nombres/género y recursos visuales pertenecen originalmente a este proyecto.
4. **Sin fines de suplantación:** La app no reproduce empaques, tipografías, colores corporativos ni material promocional de *"La Profecía"* ni de ningún otro juego físico o digital existente.

### Declaración de No Afiliación (Disclaimer)
- **Pacto Nocturno** es una obra de software independiente y **no está afiliada, asociada, autorizada, patrocinada ni respaldada** por los creadores, autores, titulares de marca o distribuidores de *"La Profecía"* ni de ningún otro juego de mesa comercial.
- La mención a *"La Profecía"* en este documento se realiza únicamente con carácter informativo, histórico y de transparencia sobre la inspiración conceptual del proyecto.
- Si eres titular de algún derecho de propiedad intelectual y consideras que algún elemento específico requiere aclaración o ajuste, puedes abrir un *Issue* en este repositorio o comunicarte con el mantenedor para revisarlo y atenderlo de inmediato.

### Exención de Responsabilidad de Uso (+18)
- El juego está destinado **estrictamente a personas mayores de 18 años** (o la mayoría de edad legal en su país).
- Todo reto debe ejecutarse bajo **consentimiento libre y explícito** de los involucrados; nadie está obligado a realizar acciones físicas, íntimas o de consumo contra su voluntad.
- Se recomienda alternar con agua o jugar con bebidas sin alcohol. El autor del software no se responsabiliza por el uso indebido de la aplicación ni por el consumo excesivo de alcohol de los participantes.

---

## 4. Instalación en Android desde GitHub

El archivo **`Pacto-Nocturno.apk`** en la raíz del repositorio es la aplicación compilada y lista para instalar en dispositivos Android:
- Revisa las instrucciones paso a paso y cómo funcionan las notificaciones de nuevas versiones en [**`GITHUB_ACTUALIZACIONES.md`**](GITHUB_ACTUALIZACIONES.md).
- *Nota:* Al ser una app nativa de Android (`.apk`), no es instalable directamente en iOS/iPhone; en mesas mixtas se juega compartiendo un dispositivo Android en el centro.

---

## 5. Arquitectura y Estructura del Código

| Ruta | Responsabilidad |
| :--- | :--- |
| `app/src/main/java/com/example/MainActivity.kt` | Actividad principal Edge-to-Edge y solicitud de permiso `ACCESS_COARSE_LOCATION`. |
| `app/src/main/java/com/example/ui/GameViewModel.kt` | Máquina de estados (`GameStage`), turnos, dados, bloqueo de carta revelada y preferencias. |
| `app/src/main/java/com/example/data/QuitoContentCatalog.kt` | Catálogo original de 120 cartas para Modo Fiesta (Azul / Verde / Roja) y marcadores regionales. |
| `app/src/main/java/com/example/data/CouplesContentCatalog.kt` | Catálogo exclusivo de 90 cartas íntimas para Modo Parejas (Para conocerse / Seducción / Pasión +18) con enfoque pre-pareja y pareja estable. |
| `app/src/main/java/com/example/data/RegionalStyleManager.kt` | Perfiles regionales (10 zonas) y detección geográfica en primer plano. |
| `app/src/main/java/com/example/data/model/QuitoModels.kt` | Modelos de jugador, detector de género, selector ponderado de pareja y puntuación. |
| `app/src/main/java/com/example/data/PreferencesRepository.kt` | Persistencia local en Jetpack DataStore (consentimiento +18, meta, región). |
| `app/src/debug/` y `app/src/release/` | Separación de build: actualizador GitHub activo solo en `debug`; stub inactivo en `release`. |
| `app/src/test/` | Pruebas unitarias (`ExampleUnitTest`) y Robolectric (`ExampleRobolectricTest`). |

---

## 6. Compilación y Pruebas Locales

```bash
# Compilar APK debug (regenera Pacto-Nocturno.apk en la raíz)
./gradlew :app:assembleDebug

# Ejecutar pruebas unitarias y Robolectric
./gradlew :app:testDebugUnitTest

# Verificar compilación release y reglas de Lint
./gradlew :app:compileReleaseSources :app:lintDebug
```
