package com.example.data

import com.example.data.model.ChallengeIntensity
import com.example.data.model.ChallengeType
import com.example.data.model.CouplesCardScope
import com.example.data.model.CouplesFocus
import com.example.data.model.QuitoChallenge

/**
 * Catálogo exclusivo del **Modo Parejas** (90 cartas originales diseñadas para 2 personas a solas).
 *
 * Pensado tanto para quienes quieren **atreverse a conocerse mejor antes de ser pareja** ([CouplesFocus.CONOCIENDOSE])
 * como para quienes **ya son pareja y buscan probar cosas nuevas y reforzar la relación** ([CouplesFocus.YA_PAREJA]),
 * o combinar ambos enfoques ([CouplesFocus.MIXTO]).
 *
 * Distribución equilibrada:
 * - **Para conocerse (`SUAVE`)**: 30 cartas (15 preguntas, 15 retos) · 1 shot.
 * - **Seducción (`INTERMEDIO`)**: 30 cartas (15 preguntas, 15 retos) · 2 shots.
 * - **Pasión +18 (`PICANTE_18`)**: 30 cartas (15 preguntas, 15 retos) · 3–4 shots (`isAdult18 = true`).
 * - Dentro de cada nivel: 10 [CouplesCardScope.UNIVERSAL], 10 [CouplesCardScope.PRE_PAREJA] y 10 [CouplesCardScope.PAREJA_ESTABLE] (5P/5R c/u).
 */
object CouplesContentCatalog {

    fun challengesFor(focus: CouplesFocus): List<QuitoChallenge> =
        if (focus == CouplesFocus.MIXTO) {
            challenges
        } else {
            challenges.filter { it.couplesScope.matches(focus) }
        }

    val challenges: List<QuitoChallenge> = listOf(
        // =====================================================
        // PARA CONOCERSE — AZUL / SUAVE EN PAREJA (30 CARTAS: 15 PREGUNTAS, 15 RETOS • 1 SHOT)
        // =====================================================
        QuitoChallenge(
            id = "par_s_1",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "¿Cuál es un sueño personal o meta de vida que todavía no has cumplido y por qué te ilusiona contárselo a {PAREJA}?",
            shotsPenalty = 1,
            pointsReward = 10,
            couplesScope = CouplesCardScope.UNIVERSAL
        ),
        QuitoChallenge(
            id = "par_s_2",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "Cuéntale a {PAREJA} en 30 segundos una historia real de tu infancia o adolescencia que casi nadie conozca y te defina tal como eres.",
            shotsPenalty = 1,
            pointsReward = 10,
            couplesScope = CouplesCardScope.UNIVERSAL
        ),
        QuitoChallenge(
            id = "par_s_3",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "¿Qué es lo que más valoras en una relación o conexión real, y qué límite personal jamás negociarías con nadie?",
            shotsPenalty = 1,
            pointsReward = 10,
            couplesScope = CouplesCardScope.UNIVERSAL
        ),
        QuitoChallenge(
            id = "par_s_4",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "Adivina 3 cosas de {PAREJA} ahora mismo (su comida favorita, su película preferida y su mayor manía); por cada fallo tomas un sorbo de tu {TRAGO}.",
            shotsPenalty = 1,
            pointsReward = 10,
            couplesScope = CouplesCardScope.UNIVERSAL
        ),
        QuitoChallenge(
            id = "par_s_5",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "¿Cuál fue la primera impresión exacta que tuviste de {PAREJA} al conocerla y qué descubriste después que te llamó más la atención?",
            promptFemale = "¿Cuál fue la primera impresión exacta que tuviste de {PAREJA} al conocerlo y qué descubriste después que te llamó más la atención?",
            promptMale = "¿Cuál fue la primera impresión exacta que tuviste de {PAREJA} al conocerla y qué descubriste después que te llamó más la atención?",
            shotsPenalty = 1,
            pointsReward = 10,
            couplesScope = CouplesCardScope.PRE_PAREJA
        ),
        QuitoChallenge(
            id = "par_s_6",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "Muestra a {PAREJA} una foto guardada en tu celular que signifique mucho para ti y cuéntale la historia detrás de ese momento.",
            shotsPenalty = 1,
            pointsReward = 10,
            couplesScope = CouplesCardScope.UNIVERSAL
        ),
        QuitoChallenge(
            id = "par_s_7",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "¿Cuál es tu forma natural de demostrar cariño cuando alguien te importa de verdad (palabras, tiempo de calidad, detalles o contacto)?",
            shotsPenalty = 1,
            pointsReward = 10,
            couplesScope = CouplesCardScope.UNIVERSAL
        ),
        QuitoChallenge(
            id = "par_s_8",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "Hazle a {PAREJA} 3 preguntas rápidas sin filtro para conocerla mejor antes de dar el siguiente paso (sobre viajes, miedos o citas) y responde tú también la que elijas.",
            promptFemale = "Hazle a {PAREJA} 3 preguntas rápidas sin filtro para conocerlo mejor antes de dar el siguiente paso (sobre viajes, miedos o citas) y responde tú también la que elijas.",
            promptMale = "Hazle a {PAREJA} 3 preguntas rápidas sin filtro para conocerla mejor antes de dar el siguiente paso (sobre viajes, miedos o citas) y responde tú también la que elijas.",
            shotsPenalty = 1,
            pointsReward = 10,
            couplesScope = CouplesCardScope.PRE_PAREJA
        ),
        QuitoChallenge(
            id = "par_s_9",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "¿Qué hábito diario, costumbre curiosa o manía tuya debería saber {PAREJA} desde ya antes de salir más en serio contigo?",
            shotsPenalty = 1,
            pointsReward = 10,
            couplesScope = CouplesCardScope.PRE_PAREJA
        ),
        QuitoChallenge(
            id = "par_s_10",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "Elige una canción que represente quién eres en esta etapa de tu vida, pon 15 segundos o tararéala y explícale a {PAREJA} por qué te identifica.",
            shotsPenalty = 1,
            pointsReward = 10,
            couplesScope = CouplesCardScope.UNIVERSAL
        ),
        QuitoChallenge(
            id = "par_s_11",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "¿Cuál ha sido la enseñanza más grande o el reto personal que más te hizo crecer en los últimos años?",
            shotsPenalty = 1,
            pointsReward = 10,
            couplesScope = CouplesCardScope.UNIVERSAL
        ),
        QuitoChallenge(
            id = "par_s_12",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "Describan al mismo tiempo a la cuenta de tres un plan distinto para salir de la rutina este fin de semana; si coinciden en algún detalle, chocan vasos con {PAREJA}.",
            shotsPenalty = 1,
            pointsReward = 10,
            couplesScope = CouplesCardScope.PAREJA_ESTABLE
        ),
        QuitoChallenge(
            id = "par_s_13",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "Cuando tienes un mal día o estás cansado/a, ¿qué gesto de {PAREJA} te recarga más y refuerza tu calma: escucharte, abrazarte o cambiar de plan?",
            promptFemale = "Cuando tienes un mal día o estás cansada, ¿qué gesto de {PAREJA} te recarga más y refuerza tu calma: escucharte, abrazarte o cambiar de plan?",
            promptMale = "Cuando tienes un mal día o estás cansado, ¿qué gesto de {PAREJA} te recarga más y refuerza tu calma: escucharte, abrazarte o cambiar de plan?",
            shotsPenalty = 1,
            pointsReward = 10,
            couplesScope = CouplesCardScope.PAREJA_ESTABLE
        ),
        QuitoChallenge(
            id = "par_s_14",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "Dile a {PAREJA} 3 virtudes de su personalidad que te atraen sinceramente y 1 cosa que todavía te da mucha curiosidad descubrir si siguen conociéndose.",
            shotsPenalty = 1,
            pointsReward = 10,
            couplesScope = CouplesCardScope.PRE_PAREJA
        ),
        QuitoChallenge(
            id = "par_s_15",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "¿Qué pasatiempo, tema o proyecto personal te apasiona tanto que podrías hablar horas con {PAREJA} sin darte cuenta del tiempo?",
            shotsPenalty = 1,
            pointsReward = 10,
            couplesScope = CouplesCardScope.UNIVERSAL
        ),
        QuitoChallenge(
            id = "par_s_16",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "Dos verdades y una mentira entre dos: cuéntale a {PAREJA} 2 hechos reales de tu pasado y 1 inventado; si adivina la mentira, tomas 1 {TRAGO}.",
            shotsPenalty = 1,
            pointsReward = 10,
            couplesScope = CouplesCardScope.UNIVERSAL
        ),
        QuitoChallenge(
            id = "par_s_17",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "¿Qué detalle cotidiano o gesto pequeño de {PAREJA} te sigue conquistando hoy y fortalece la relación entre ustedes?",
            shotsPenalty = 1,
            pointsReward = 10,
            couplesScope = CouplesCardScope.PAREJA_ESTABLE
        ),
        QuitoChallenge(
            id = "par_s_18",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "Sostén la mirada de {PAREJA} 15 segundos y cuéntale qué rasgo suyo te dio el empujón para atreverte a conocerla más.",
            promptFemale = "Sostén la mirada de {PAREJA} 15 segundos y cuéntale qué rasgo suyo te dio el empujón para atreverte a conocerlo más.",
            promptMale = "Sostén la mirada de {PAREJA} 15 segundos y cuéntale qué rasgo suyo te dio el empujón para atreverte a conocerla más.",
            shotsPenalty = 1,
            pointsReward = 10,
            couplesScope = CouplesCardScope.PRE_PAREJA
        ),
        QuitoChallenge(
            id = "par_s_19",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "Pensando en su relación hoy, ¿qué viaje, escapada o experiencia nueva que nunca hayan hecho juntos te gustaría estrenar con {PAREJA}?",
            shotsPenalty = 1,
            pointsReward = 10,
            couplesScope = CouplesCardScope.PAREJA_ESTABLE
        ),
        QuitoChallenge(
            id = "par_s_20",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "Ronda relámpago de pareja (20 segundos): descubran en qué cambiaron sus gustos este último año y elijan una actividad nueva que probarán este mes.",
            shotsPenalty = 1,
            pointsReward = 10,
            couplesScope = CouplesCardScope.PAREJA_ESTABLE
        ),
        QuitoChallenge(
            id = "par_s_21",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "¿Cuál es un miedo real o inseguridad al conocer a alguien que pocas veces dices en voz alta pero te atreves a compartir hoy con {PAREJA}?",
            shotsPenalty = 1,
            pointsReward = 10,
            couplesScope = CouplesCardScope.PRE_PAREJA
        ),
        QuitoChallenge(
            id = "par_s_22",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "Brinden con un {TRAGO} por algo nuevo que quieran intentar como pareja para salir de la rutina y pongan una fecha tentativa ahora mismo.",
            shotsPenalty = 1,
            pointsReward = 10,
            couplesScope = CouplesCardScope.PAREJA_ESTABLE
        ),
        QuitoChallenge(
            id = "par_s_23",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "¿Qué aprendizaje o momento difícil superado juntos sientes que reforzó más la confianza en su relación?",
            shotsPenalty = 1,
            pointsReward = 10,
            couplesScope = CouplesCardScope.PAREJA_ESTABLE
        ),
        QuitoChallenge(
            id = "par_s_24",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "Turno de pregunta libre para {PAREJA}: puede hacerte cualquier pregunta sincera sobre lo que esperas antes de ser pareja y debes responder sin rodeos.",
            shotsPenalty = 1,
            pointsReward = 10,
            couplesScope = CouplesCardScope.PRE_PAREJA
        ),
        QuitoChallenge(
            id = "par_s_25",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "¿Qué 'señal verde' te convence de arriesgarte a algo serio con una persona y qué bandera roja te frena en seco al conocerla?",
            shotsPenalty = 1,
            pointsReward = 10,
            couplesScope = CouplesCardScope.PRE_PAREJA
        ),
        QuitoChallenge(
            id = "par_s_26",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "Diseñen en 20 segundos una cita fuera de lo común que jamás hayan hecho antes y decidan quién organiza el primer paso con {PAREJA}.",
            shotsPenalty = 1,
            pointsReward = 10,
            couplesScope = CouplesCardScope.PRE_PAREJA
        ),
        QuitoChallenge(
            id = "par_s_27",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "Si hoy tuvieras que confesar qué es lo que más te ilusiona —y qué te da un poco de vértigo— de empezar algo más con {PAREJA}, ¿qué dirías?",
            shotsPenalty = 1,
            pointsReward = 10,
            couplesScope = CouplesCardScope.PRE_PAREJA
        ),
        QuitoChallenge(
            id = "par_s_28",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "Mírate con {PAREJA} de frente, dile una cosa concreta que agradeces de su relación este último mes y sella el momento con un abrazo largo de 15 segundos.",
            shotsPenalty = 1,
            pointsReward = 10,
            couplesScope = CouplesCardScope.PAREJA_ESTABLE
        ),
        QuitoChallenge(
            id = "par_s_29",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "¿Qué costumbre bonita o locura de sus primeros días juntos te gustaría rescatar o reinventar con {PAREJA} para fortalecer su conexión?",
            shotsPenalty = 1,
            pointsReward = 10,
            couplesScope = CouplesCardScope.PAREJA_ESTABLE
        ),
        QuitoChallenge(
            id = "par_s_30",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "Hagan un pacto positivo de pareja: cada uno dice en voz alta un hábito nuevo para cuidarse mejor estas semanas y brindan por cumplirlo.",
            shotsPenalty = 1,
            pointsReward = 10,
            couplesScope = CouplesCardScope.PAREJA_ESTABLE
        ),

        // =====================================================
        // SEDUCCIÓN — INTERMEDIO EN PAREJA (30 CARTAS: 15 PREGUNTAS, 15 RETOS • 2 SHOTS)
        // =====================================================
        QuitoChallenge(
            id = "par_i_1",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "¿Cuál es la parte del cuerpo de {PAREJA} que más te provoca besar, tocar o morder suavemente?",
            shotsPenalty = 2,
            pointsReward = 15,
            couplesScope = CouplesCardScope.UNIVERSAL
        ),
        QuitoChallenge(
            id = "par_i_2",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Recorre con tus labios desde el lóbulo de la oreja de {PAREJA} hasta su clavícula durante 12 segundos sin usar las manos.",
            shotsPenalty = 2,
            pointsReward = 15,
            couplesScope = CouplesCardScope.UNIVERSAL
        ),
        QuitoChallenge(
            id = "par_i_3",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Describe con detalle qué momento o encuentro íntimo con {PAREJA} te dejó sin aliento y cómo te gustaría reinventarlo hoy probando algo distinto.",
            shotsPenalty = 2,
            pointsReward = 15,
            couplesScope = CouplesCardScope.PAREJA_ESTABLE
        ),
        QuitoChallenge(
            id = "par_i_4",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Dale a {PAREJA} un masaje lento y sensual en cuello, hombros y espalda baja durante 25 segundos.",
            shotsPenalty = 2,
            pointsReward = 15,
            couplesScope = CouplesCardScope.UNIVERSAL
        ),
        QuitoChallenge(
            id = "par_i_5",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "¿Qué tipo de caricia o zona de tu cuerpo te hace estremecer al instante cuando {PAREJA} te toca?",
            shotsPenalty = 2,
            pointsReward = 15,
            couplesScope = CouplesCardScope.UNIVERSAL
        ),
        QuitoChallenge(
            id = "par_i_6",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Siéntate bien cerca de {PAREJA}, toma su rostro con ambas manos y dale un beso lento que empiece suave y suba de intensidad durante 10 segundos.",
            shotsPenalty = 2,
            pointsReward = 15,
            couplesScope = CouplesCardScope.UNIVERSAL
        ),
        QuitoChallenge(
            id = "par_i_7",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "¿Qué cosa nueva te gustaría probar con {PAREJA} en su intimidad para romper la rutina y todavía no se lo has pedido directo?",
            shotsPenalty = 2,
            pointsReward = 15,
            couplesScope = CouplesCardScope.PAREJA_ESTABLE
        ),
        QuitoChallenge(
            id = "par_i_8",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Acércate al oído de {PAREJA} y susúrrale qué te encantaría que pasara entre ustedes si esta noche deciden dejar atrás la timidez.",
            shotsPenalty = 2,
            pointsReward = 15,
            couplesScope = CouplesCardScope.PRE_PAREJA
        ),
        QuitoChallenge(
            id = "par_i_9",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "¿En qué momento reciente o en medio de qué {FIESTA} sentiste por primera vez ganas claras de quedarte a solas con {PAREJA}?",
            shotsPenalty = 2,
            pointsReward = 15,
            couplesScope = CouplesCardScope.PRE_PAREJA
        ),
        QuitoChallenge(
            id = "par_i_10",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Pasa suavemente las yemas de tus dedos por los brazos, cintura y muslos de {PAREJA} durante 20 segundos mientras la miras a los ojos.",
            promptFemale = "Pasa suavemente las yemas de tus dedos por los brazos, pecho, cintura y muslos de {PAREJA} durante 20 segundos mientras lo miras a los ojos.",
            promptMale = "Pasa suavemente las yemas de tus dedos por los brazos, cintura, espalda y muslos de {PAREJA} durante 20 segundos mientras la miras a los ojos.",
            shotsPenalty = 2,
            pointsReward = 15,
            couplesScope = CouplesCardScope.UNIVERSAL
        ),
        QuitoChallenge(
            id = "par_i_11",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "¿Qué palabra, tono de voz o frase al oído de {PAREJA} te enciende más rápido que cualquier otra cosa?",
            shotsPenalty = 2,
            pointsReward = 15,
            couplesScope = CouplesCardScope.UNIVERSAL
        ),
        QuitoChallenge(
            id = "par_i_12",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Juega al 'casi beso': roza los labios de {PAREJA} durante 10 segundos sin llegar a besarlo/a del todo hasta los últimos 2 segundos.",
            shotsPenalty = 2,
            pointsReward = 15,
            couplesScope = CouplesCardScope.UNIVERSAL
        ),
        QuitoChallenge(
            id = "par_i_13",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Confiesa un pensamiento atrevido o escena que te imaginaste haciendo con {PAREJA} esta semana y que todavía no le contabas.",
            shotsPenalty = 2,
            pointsReward = 15,
            couplesScope = CouplesCardScope.UNIVERSAL
        ),
        QuitoChallenge(
            id = "par_i_14",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Quítale lentamente una prenda o accesorio a {PAREJA} (chaqueta, camisa, cinturón o zapatos) acompañando cada movimiento con un beso distinto.",
            shotsPenalty = 2,
            pointsReward = 15,
            couplesScope = CouplesCardScope.PAREJA_ESTABLE
        ),
        QuitoChallenge(
            id = "par_i_15",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Si hoy {PAREJA} y tú tuvieran 15 minutos sin frenos para descubrir qué tanta química física tienen, ¿por dónde empezarías tú?",
            shotsPenalty = 2,
            pointsReward = 15,
            couplesScope = CouplesCardScope.PRE_PAREJA
        ),
        QuitoChallenge(
            id = "par_i_16",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Prueba de confianza: véndale los ojos a {PAREJA} 15 segundos y dale tres besos sorpresa en rostro, cuello o manos.",
            shotsPenalty = 2,
            pointsReward = 15,
            couplesScope = CouplesCardScope.PRE_PAREJA
        ),
        QuitoChallenge(
            id = "par_i_17",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "¿Qué parte de tu cuello, espalda o cintura responde mejor cuando {PAREJA} cambia la rutina y te besa despacio antes de dormir?",
            shotsPenalty = 2,
            pointsReward = 15,
            couplesScope = CouplesCardScope.PAREJA_ESTABLE
        ),
        QuitoChallenge(
            id = "par_i_18",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Acerca tu boca a milímetros de la de {PAREJA} por 8 segundos y pregúntale qué le gustaría explorar contigo esta noche antes de besarle suave.",
            shotsPenalty = 2,
            pointsReward = 15,
            couplesScope = CouplesCardScope.PRE_PAREJA
        ),
        QuitoChallenge(
            id = "par_i_19",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "¿Cuál es el momento inesperado del día en que sientes más ganas de sorprender a {PAREJA} apenas llegan a casa?",
            shotsPenalty = 2,
            pointsReward = 15,
            couplesScope = CouplesCardScope.PAREJA_ESTABLE
        ),
        QuitoChallenge(
            id = "par_i_20",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Desliza tus labios muy cerca de la piel del cuello de {PAREJA} sin apenas tocarlo durante 12 segundos para medir cuánta tensión aguanta.",
            shotsPenalty = 2,
            pointsReward = 15,
            couplesScope = CouplesCardScope.PRE_PAREJA
        ),
        QuitoChallenge(
            id = "par_i_21",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "¿Qué señal secreta o gesto tuyo le confirma a {PAREJA} que hoy quieres reforzar la chispa y olvidarte del reloj?",
            shotsPenalty = 2,
            pointsReward = 15,
            couplesScope = CouplesCardScope.PAREJA_ESTABLE
        ),
        QuitoChallenge(
            id = "par_i_22",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Toma un sorbo pequeño de tu {TRAGO}, acércate a {PAREJA} y bésale los labios lentamente para romper el hielo y probar el sabor contigo.",
            shotsPenalty = 2,
            pointsReward = 15,
            couplesScope = CouplesCardScope.PRE_PAREJA
        ),
        QuitoChallenge(
            id = "par_i_23",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Si pudieras elegir una canción exacta para poner de fondo mientras besas sin prisa a {PAREJA}, ¿cuál elegirías y por qué?",
            shotsPenalty = 2,
            pointsReward = 15,
            couplesScope = CouplesCardScope.UNIVERSAL
        ),
        QuitoChallenge(
            id = "par_i_24",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Inclina suavemente a {PAREJA}, sujétale ambas muñecas por encima de la cabeza 10 segundos y dale dos besos lentos en un punto distinto al habitual.",
            shotsPenalty = 2,
            pointsReward = 15,
            couplesScope = CouplesCardScope.PAREJA_ESTABLE
        ),
        QuitoChallenge(
            id = "par_i_25",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "¿Qué detalle físico o gesto romántico de {PAREJA} te intriga descubrir si se atreven a ir un paso más allá de conocerse?",
            shotsPenalty = 2,
            pointsReward = 15,
            couplesScope = CouplesCardScope.PRE_PAREJA
        ),
        QuitoChallenge(
            id = "par_i_26",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Del 1 al 10, ¿cuánta química o tensión acumulada sientes hoy con {PAREJA} y qué señal tuya suele pasar desapercibida?",
            shotsPenalty = 2,
            pointsReward = 15,
            couplesScope = CouplesCardScope.PRE_PAREJA
        ),
        QuitoChallenge(
            id = "par_i_27",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Antes de formalizar una relación, ¿qué te gusta aclarar o cuidar cuando hay tanta atracción mutua sobre la mesa?",
            shotsPenalty = 2,
            pointsReward = 15,
            couplesScope = CouplesCardScope.PRE_PAREJA
        ),
        QuitoChallenge(
            id = "par_i_28",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Propón en voz alta una experiencia nueva (cita distinta, juego íntimo o escapada) que nunca hayan probado como pareja y acuerden cuándo estrenarla.",
            shotsPenalty = 2,
            pointsReward = 15,
            couplesScope = CouplesCardScope.PAREJA_ESTABLE
        ),
        QuitoChallenge(
            id = "par_i_29",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Dile a {PAREJA} qué es lo que más deseas de su cuerpo y lo que más te fortalece de su vínculo mientras acaricias su cuello y manos.",
            shotsPenalty = 2,
            pointsReward = 15,
            couplesScope = CouplesCardScope.PAREJA_ESTABLE
        ),
        QuitoChallenge(
            id = "par_i_30",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Prueben un beso nuevo de 15 segundos cambiando tres veces de ritmo (suave, intenso y lento) sin soltarse la cintura.",
            shotsPenalty = 2,
            pointsReward = 15,
            couplesScope = CouplesCardScope.PAREJA_ESTABLE
        ),

        // =====================================================
        // PASIÓN +18 — EXTREMO EN PAREJA (30 CARTAS: 15 PREGUNTAS, 15 RETOS • 3-4 SHOTS)
        // =====================================================
        QuitoChallenge(
            id = "par_p_1",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Sin filtros: ¿cuál es la fantasía sexual más intensa que quieres cumplir con {PAREJA} esta misma noche o muy pronto?",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            couplesScope = CouplesCardScope.UNIVERSAL
        ),
        QuitoChallenge(
            id = "par_p_2",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Beso profundo +18: besa a {PAREJA} con pasión y lengua durante 15 segundos mientras sus manos recorren tu cintura o espalda por debajo de la ropa.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            couplesScope = CouplesCardScope.UNIVERSAL
        ),
        QuitoChallenge(
            id = "par_p_3",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "¿Qué postura o dinámica nueva te gustaría probar con {PAREJA} para salir de lo habitual, y prefieres tomar el mando o dejarte llevar?",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            couplesScope = CouplesCardScope.PAREJA_ESTABLE
        ),
        QuitoChallenge(
            id = "par_p_4",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Striptease privado: báilale de forma bien sensual a {PAREJA} durante 20 segundos y quítate al menos una prenda principal frente a sus ojos.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            couplesScope = CouplesCardScope.UNIVERSAL
        ),
        QuitoChallenge(
            id = "par_p_5",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Confiesa qué juego de roles, disfraz, accesorio o escenario prohibido te gustaría probar a solas con {PAREJA}.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            couplesScope = CouplesCardScope.UNIVERSAL
        ),
        QuitoChallenge(
            id = "par_p_6",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Exploración con hielo o labios: recorre lentamente con tu boca (o un cubo de hielo) desde el cuello de {PAREJA} hasta su abdomen bajo.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            couplesScope = CouplesCardScope.UNIVERSAL
        ),
        QuitoChallenge(
            id = "par_p_7",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "¿Cuál ha sido el encuentro más inolvidable que ya tuviste con {PAREJA} y qué ingrediente nuevo le sumarías la próxima vez?",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            couplesScope = CouplesCardScope.PAREJA_ESTABLE
        ),
        QuitoChallenge(
            id = "par_p_8",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Body {TRAGO} en pareja: sirve crema, limón o tu {TRAGO} favorito sobre el cuello, clavícula o abdomen de {PAREJA} y bébelo directo de su piel sin usar las manos.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            couplesScope = CouplesCardScope.UNIVERSAL
        ),
        QuitoChallenge(
            id = "par_p_9",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "¿Qué sonido, mordida suave, agarre o palabra dicha por {PAREJA} en la cama sigue haciéndote perder el control como el primer día?",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            couplesScope = CouplesCardScope.PAREJA_ESTABLE
        ),
        QuitoChallenge(
            id = "par_p_10",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Véndale los ojos a {PAREJA} durante 25 segundos y bésale y acaricia lentamente las zonas que tú elijas mientras adivina tu próximo movimiento.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            couplesScope = CouplesCardScope.PRE_PAREJA
        ),
        QuitoChallenge(
            id = "par_p_11",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Si decidieran estrenar algo totalmente distinto para reforzar la pasión entre ustedes dos (espejo, luces, juego o escena privada), ¿qué elegirías con {PAREJA}?",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            couplesScope = CouplesCardScope.PAREJA_ESTABLE
        ),
        QuitoChallenge(
            id = "par_p_12",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Posesión 30s: siéntate a horcajadas sobre {PAREJA} (o atráelo/a cuerpo a cuerpo) y bésale cuello, labios y oreja con caricias intensas durante el próximo turno.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            couplesScope = CouplesCardScope.PAREJA_ESTABLE
        ),
        QuitoChallenge(
            id = "par_p_13",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "¿Prefieres un encuentro lento y lleno de tensión con {PAREJA} o intenso, rápido y sin frenos? Explica cómo te gustaría esta noche.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            couplesScope = CouplesCardScope.UNIVERSAL
        ),
        QuitoChallenge(
            id = "par_p_14",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Mordida y susurro: besa el cuello de {PAREJA}, dale una mordida suave y dile al oído qué te atreverías a hacerle hoy si cruzan la línea.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            couplesScope = CouplesCardScope.PRE_PAREJA
        ),
        QuitoChallenge(
            id = "par_p_15",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Si se atrevieran a vivir una noche sin frenos en un lugar arriesgado (en casa, en el carro o escapándose de {ZONA}), ¿cuál elegirías con {PAREJA}?",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            couplesScope = CouplesCardScope.PRE_PAREJA
        ),
        QuitoChallenge(
            id = "par_p_16",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "El Paraíso de Dos (+18): 5 minutos en un espacio cómodo sin celular ni interrupciones para probar algo distinto entre tú y {PAREJA}, o toman 4 {TRAGOS} cada uno.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            couplesScope = CouplesCardScope.PAREJA_ESTABLE
        ),
        QuitoChallenge(
            id = "par_p_17",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "¿Qué zona erógena tuya casi nadie sabe estimular bien y te encantaría mostrarle algún día a {PAREJA}?",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            couplesScope = CouplesCardScope.PRE_PAREJA
        ),
        QuitoChallenge(
            id = "par_p_18",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Sin soltarle la mirada, desliza tu mano por debajo de la blusa o camisa de {PAREJA} y recorre su abdomen y espalda con caricias firmes durante 20 segundos.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            couplesScope = CouplesCardScope.UNIVERSAL
        ),
        QuitoChallenge(
            id = "par_p_19",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Del 1 al 10, ¿qué tanto te excita que {PAREJA} tome el control total y te diga al oído exactamente cómo moverte?",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            couplesScope = CouplesCardScope.UNIVERSAL
        ),
        QuitoChallenge(
            id = "par_p_20",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Pega tu boca a la oreja de {PAREJA}, respira hondo y describe en 20 segundos sin censura cómo te imaginas una primera noche intensa juntos.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            couplesScope = CouplesCardScope.PRE_PAREJA
        ),
        QuitoChallenge(
            id = "par_p_21",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "¿Qué preliminar te hace perder la cabeza al instante con {PAREJA} y cuánto tiempo te gusta que dure antes de ir al plato fuerte?",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            couplesScope = CouplesCardScope.UNIVERSAL
        ),
        QuitoChallenge(
            id = "par_p_22",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Desabrocha o quita dos prendas (o accesorios grandes) de {PAREJA} usando solo una mano mientras con la otra mantienes su cuerpo pegado al tuyo.",
            promptFemale = "Desabrocha o quita dos prendas (o accesorios grandes) de {PAREJA} usando solo una mano mientras con la otra lo mantienes pegado a tu cuerpo.",
            promptMale = "Desabrocha o quita dos prendas (o accesorios grandes) de {PAREJA} usando solo una mano mientras con la otra la mantienes pegada a tu cuerpo.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            couplesScope = CouplesCardScope.PRE_PAREJA
        ),
        QuitoChallenge(
            id = "par_p_23",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "¿Cuál ha sido tu pensamiento más prohibido sobre {PAREJA} mientras fingías calma en medio de una {FIESTA} o salida?",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            couplesScope = CouplesCardScope.PRE_PAREJA
        ),
        QuitoChallenge(
            id = "par_p_24",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Sesión Privada de 60 segundos (+18): apaga las luces o pon música baja y dedica un minuto entero a reconectar con besos y caricias lentas sin celular, o toman 4 {TRAGOS} cada uno.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            couplesScope = CouplesCardScope.PAREJA_ESTABLE
        ),
        QuitoChallenge(
            id = "par_p_25",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "¿Qué curiosidad o tabú íntimo nunca has confesado al empezar a conocer a alguien y hoy te atreves a soltarle sin rodeos a {PAREJA}?",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            couplesScope = CouplesCardScope.PRE_PAREJA
        ),
        QuitoChallenge(
            id = "par_p_26",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "¿Qué es lo primero que te gustaría que {PAREJA} descubra de ti en la cama antes de ponerle etiqueta a lo suyo?",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            couplesScope = CouplesCardScope.PRE_PAREJA
        ),
        QuitoChallenge(
            id = "par_p_27",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Tensión al límite 20s: acércate cuerpo a cuerpo con {PAREJA} y bésale cuello, mandíbula y oreja sin tocarle los labios hasta el último segundo.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            couplesScope = CouplesCardScope.PRE_PAREJA
        ),
        QuitoChallenge(
            id = "par_p_28",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "¿Qué deseo o fantasía guardada todavía no han cumplido como pareja y te ilusiona estrenar juntos para salir de la rutina?",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            couplesScope = CouplesCardScope.PAREJA_ESTABLE
        ),
        QuitoChallenge(
            id = "par_p_29",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Reto de novedad: elige una zona del cuerpo de {PAREJA} que casi nunca exploran y dedícale 25 segundos de besos y caricias lentas sin prisa.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            couplesScope = CouplesCardScope.PAREJA_ESTABLE
        ),
        QuitoChallenge(
            id = "par_p_30",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Pacto íntimo de esta noche: dile a {PAREJA} frente a frente algo nuevo que harán al terminar la partida y séllenlo con un beso profundo de 12 segundos.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            couplesScope = CouplesCardScope.PAREJA_ESTABLE
        )
    )
}
