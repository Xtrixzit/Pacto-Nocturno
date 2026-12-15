package com.example.data

import com.example.data.model.ChallengeIntensity
import com.example.data.model.ChallengeTargetGender
import com.example.data.model.ChallengeType
import com.example.data.model.QuitoChallenge

/**
 * Catálogo exclusivo del **Modo Parejas** (72 cartas originales diseñadas para 2 jugadores a solas).
 *
 * Distribución equilibrada:
 * - **Complicidad (`SUAVE`)**: 24 cartas (12 preguntas, 12 retos) · 1 shot.
 * - **Seducción (`INTERMEDIO`)**: 24 cartas (12 preguntas, 12 retos) · 2 shots.
 * - **Pasión +18 (`PICANTE_18`)**: 24 cartas (12 preguntas, 12 retos) · 3–4 shots (`isAdult18 = true`).
 *
 * Todas las cartas usan `{PAREJA}` para personalizar el texto con el nombre real del otro jugador
 * y evitan dinámicas de grupo o dados de selección de pareja (`requiresDiceRollPartner = false`).
 */
object CouplesContentCatalog {

    val challenges: List<QuitoChallenge> = listOf(
        // =====================================================
        // COMPLICIDAD — SUAVE EN PAREJA (24 CARTAS: 12 PREGUNTAS, 12 RETOS • 1 SHOT)
        // =====================================================
        QuitoChallenge(
            id = "par_s_1",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "¿En qué momento exacto te diste cuenta de que {PAREJA} te atraía de verdad?",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "par_s_2",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "¿Qué detalle pequeño que hace {PAREJA} en el día a día te enamora o te derrite sin que lo note?",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "par_s_3",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "Sostén la mirada de {PAREJA} en silencio a pocos centímetros de distancia durante 20 segundos y termina con un beso suave en la frente o mejilla.",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "par_s_4",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "¿Cuál fue la primera impresión que tuviste de {PAREJA} y qué cambió por completo después de conocerse mejor?",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "par_s_5",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "Acaricia lentamente el rostro, el cuello y el cabello de {PAREJA} durante 20 segundos sin decir una sola palabra.",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "par_s_6",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "Si pudieran escaparse mañana mismo los dos solos por un fin de semana sin celular, ¿qué plan elegirías con {PAREJA}?",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "par_s_7",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "Dile al oído a {PAREJA} tres cosas específicas de su cuerpo o personalidad que te vuelven loco/a.",
            promptFemale = "Dile al oído a {PAREJA} tres cosas específicas de su cuerpo o personalidad que te vuelven loca.",
            promptMale = "Dile al oído a {PAREJA} tres cosas específicas de su cuerpo o personalidad que te vuelven loco.",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "par_s_8",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "¿Cuál ha sido tu cita, beso o recuerdo favorito junto a {PAREJA} que repetirías mil veces?",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "par_s_9",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "Abraza fuerte a {PAREJA} por la espalda y dale tres besos lentos en el cuello mientras respiran al mismo ritmo.",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "par_s_10",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "¿Qué canción, olor o lugar te hace pensar automáticamente en {PAREJA} cuando no están juntos?",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "par_s_11",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "Toma las manos de {PAREJA}, bésale suavemente las palmas y confiesa algo lindo que nunca le hayas dicho en voz alta.",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "par_s_12",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "¿Qué prenda o look de {PAREJA} hace que quieras quitarle todo apenas lo ves?",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "par_s_13",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "Baila lento y bien pegado/a con {PAREJA} durante 20 segundos sin música, solo sintiendo su cuerpo.",
            promptFemale = "Baila lento y bien pegada con {PAREJA} durante 20 segundos sin música, solo sintiendo su cuerpo.",
            promptMale = "Baila lento y bien pegado con {PAREJA} durante 20 segundos sin música, solo sintiendo su cuerpo.",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "par_s_14",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "¿Qué gesto tuyo o de {PAREJA} sientes que enciende la química al instante cuando están solos en casa?",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "par_s_15",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "Brinden con un {TRAGO} cruzando los brazos y dense un beso de 5 segundos justo después de beber.",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "par_s_16",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "Dale a {PAREJA} tres besos lentos en distintas partes (mano, cuello y labios) mientras le dices por qué la deseas esta noche.",
            promptFemale = "Dale a {PAREJA} tres besos lentos en distintas partes (mano, cuello y labios) mientras le dices por qué lo deseas esta noche.",
            promptMale = "Dale a {PAREJA} tres besos lentos en distintas partes (mano, cuello y labios) mientras le dices por qué la deseas esta noche.",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "par_s_17",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "¿Qué manía o costumbre tierna de {PAREJA} te saca una sonrisa incluso cuando estás de mal humor?",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "par_s_18",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "Dibuja con la punta de tu dedo un corazón o una palabra corta en la espalda o palma de {PAREJA} hasta que logre adivinar qué pusiste.",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "par_s_19",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "Si hoy tuvieran que recrear desde cero su mejor cita nocturna, ¿qué comida, música y plan no podrían faltar con {PAREJA}?",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "par_s_20",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "Acércate a {PAREJA}, bésale suavemente ambas sienes y la punta de la nariz, y dile una cosa que admiras muchísimo de cómo te trata.",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "par_s_21",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "¿Cuál fue el mensaje, foto o audio de {PAREJA} que más veces has vuelto a leer o escuchar a escondidas?",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "par_s_22",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "Susúrrale al oído a {PAREJA} con tu voz más cálida y seductora un cumplido sincero sobre cómo te hace sentir cuando te abraza.",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "par_s_23",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "¿Qué aventura de viaje o escapada pendiente sueñas vivir a solas con {PAREJA} antes de que termine el año?",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "par_s_24",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "Entrelaza tus dedos con los de {PAREJA}, apoya tu frente contra la suya 15 segundos y cuéntale un deseo sencillo que quieres cumplirle esta semana.",
            shotsPenalty = 1,
            pointsReward = 10
        ),

        // =====================================================
        // SEDUCCIÓN — INTERMEDIO EN PAREJA (24 CARTAS: 12 PREGUNTAS, 12 RETOS • 2 SHOTS)
        // =====================================================
        QuitoChallenge(
            id = "par_i_1",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "¿Cuál es la parte del cuerpo de {PAREJA} que más te provoca besar, tocar o morder suavemente?",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "par_i_2",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Recorre con tus labios desde el lóbulo de la oreja de {PAREJA} hasta su clavícula durante 12 segundos sin usar las manos.",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "par_i_3",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Describe con lujo de detalles qué momento, beso o encuentro íntimo con {PAREJA} te dejó sin aliento y te mueres por repetir hoy.",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "par_i_4",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Dale a {PAREJA} un masaje lento y sensual en cuello, hombros y espalda baja durante 25 segundos.",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "par_i_5",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "¿Qué tipo de caricia o zona de tu cuerpo te hace estremecer al instante cuando {PAREJA} te toca?",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "par_i_6",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Siéntate bien cerca de {PAREJA}, toma su rostro con ambas manos y dale un beso lento que empiece suave y suba de intensidad durante 10 segundos.",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "par_i_7",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "¿Qué te gustaría que {PAREJA} te haga más seguido en la intimidad y todavía no se lo has pedido directo?",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "par_i_8",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Susúrrale al oído a {PAREJA} exactamente qué quieres hacerle cuando apaguen las luces esta noche.",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "par_i_9",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "¿Alguna vez sentiste ganas intensas de estar a solas con {PAREJA} en un lugar público o en medio de una {FIESTA}? Cuenta cuándo.",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "par_i_10",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Pasa suavemente las yemas de tus dedos por los brazos, cintura y muslos de {PAREJA} durante 20 segundos mientras la miras a los ojos.",
            promptFemale = "Pasa suavemente las yemas de tus dedos por los brazos, pecho, cintura y muslos de {PAREJA} durante 20 segundos mientras lo miras a los ojos.",
            promptMale = "Pasa suavemente las yemas de tus dedos por los brazos, cintura, espalda y muslos de {PAREJA} durante 20 segundos mientras la miras a los ojos.",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "par_i_11",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "¿Qué palabra, tono de voz o frase al oído de {PAREJA} te enciende más rápido que cualquier otra cosa?",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "par_i_12",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Juega al 'casi beso': roza los labios de {PAREJA} durante 10 segundos sin llegar a besarlo/a del todo hasta los últimos 2 segundos.",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "par_i_13",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Confiesa un pensamiento atrevido o escena que te imaginaste haciendo con {PAREJA} esta semana y que todavía no le contabas.",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "par_i_14",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Quítale lentamente una prenda o accesorio a {PAREJA} (chaqueta, camisa, cinturón o zapatos) acompañando cada movimiento con un beso.",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "par_i_15",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Si esta noche {PAREJA} tuviera que obedecerte durante 15 minutos sin decir que no a tus besos ni caricias, ¿por dónde empezarías exactamente?",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "par_i_16",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Véndale los ojos a {PAREJA} 15 segundos y dale tres besos sorpresa en distintas zonas de su rostro, cuello o manos.",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "par_i_17",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "¿Qué parte de tu cuello, espalda o cintura responde más rápido cuando {PAREJA} te besa despacio antes de dormir?",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "par_i_18",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Muerde suavemente el labio inferior de {PAREJA} por 2 segundos, suéltalo con una sonrisa y dale luego un beso lento de 10 segundos.",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "par_i_19",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "¿Cuál es el momento del día en que sientes más ganas de desvestir a {PAREJA} apenas cruzan la puerta?",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "par_i_20",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Desliza tus labios muy cerca de la piel del cuello de {PAREJA} sin apenas tocarlo durante 12 segundos para probar cuánto aguanta sin abrazarte.",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "par_i_21",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "¿Qué prenda tuya le encanta ver puesta a {PAREJA} y qué gesto suyo te confirma que esta noche no quiere dormir temprano?",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "par_i_22",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Toma un sorbo pequeño de tu {TRAGO}, acércate a {PAREJA} y bésale los labios lentamente para que pruebe el sabor contigo.",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "par_i_23",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Si pudieras elegir una canción exacta para poner de fondo mientras besas sin prisa a {PAREJA}, ¿cuál elegirías y por qué?",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "par_i_24",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Recuesta o inclina suavemente a {PAREJA}, sujétale ambas muñecas por encima de la cabeza 10 segundos y dale dos besos lentos donde más le guste.",
            shotsPenalty = 2,
            pointsReward = 15
        ),

        // =====================================================
        // PASIÓN +18 — EXTREMO EN PAREJA (24 CARTAS: 12 PREGUNTAS, 12 RETOS • 3-4 SHOTS)
        // =====================================================
        QuitoChallenge(
            id = "par_p_1",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Sin filtros: ¿cuál es la fantasía sexual más intensa que quieres cumplir con {PAREJA} esta misma noche o muy pronto?",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "par_p_2",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Beso profundo +18: besa a {PAREJA} con pasión y lengua durante 15 segundos mientras sus manos recorren tu cintura o espalda por debajo de la ropa.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "par_p_3",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "¿Qué postura íntima contigo y {PAREJA} te hace perder el control más rápido, y prefieres tomar el mando o dejarte llevar?",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "par_p_4",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Striptease privado: báilale de forma bien sensual a {PAREJA} durante 20 segundos y quítate al menos una prenda principal frente a sus ojos.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "par_p_5",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Confiesa qué juego de roles, disfraz, juguete o escenario prohibido te gustaría probar a solas con {PAREJA}.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "par_p_6",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Exploración con hielo o labios: recorre lentamente con tu boca (o un cubo de hielo) desde el cuello de {PAREJA} hasta su abdomen bajo.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "par_p_7",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "¿Cuál ha sido el encuentro sexual más salvaje o inolvidable que tuviste con {PAREJA} y qué detalle específico te enciende al recordarlo?",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "par_p_8",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Body {TRAGO} en pareja: sirve crema, limón o tu {TRAGO} favorito sobre el cuello, clavícula o abdomen de {PAREJA} y bébelo directo de su piel sin usar las manos.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "par_p_9",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "¿Qué sonido, mordida suave, agarre o palabra sucia dicha por {PAREJA} en la cama te vuelve completamente loco/a?",
            promptFemale = "¿Qué sonido, mordida suave, agarre o palabra sucia dicha por {PAREJA} en la cama te vuelve completamente loca?",
            promptMale = "¿Qué sonido, mordida suave, agarre o palabra sucia dicha por {PAREJA} en la cama te vuelve completamente loco?",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "par_p_10",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Véndale los ojos a {PAREJA} durante 25 segundos y bésale y acaricia lentamente las zonas que tú elijas mientras adivina tu próximo movimiento.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "par_p_11",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Si pudieran grabar o fotografiar un momento íntimo privado solo para ustedes dos sin que nadie más lo vea, ¿qué escena elegirías con {PAREJA}?",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "par_p_12",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Posesión 30s: siéntate a horcajadas sobre {PAREJA} (o atráelo/a cuerpo a cuerpo) y bésale cuello, labios y oreja con caricias intensas durante todo el próximo turno.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "par_p_13",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "¿Prefieres un encuentro lento y lleno de tensión con {PAREJA} o intenso, rápido y sin frenos? Explica cómo te gustaría esta noche.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "par_p_14",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Mordida y susurro: besa con lengua el cuello de {PAREJA}, dale una mordida suave y dile al oído con voz agitada la orden exacta que quieres que cumpla en la cama hoy.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "par_p_15",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "¿En qué lugar arriesgado de la casa, del carro o de {ZONA} te encantaría hacerlo con {PAREJA} sabiendo la adrenalina del momento?",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "par_p_16",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "El Paraíso de Dos (+18): pónganse de pie o vayan al cuarto/espacio más cómodo por 5 minutos sin celular ni interrupciones donde todo está permitido entre tú y {PAREJA}, o toman 4 {TRAGOS} cada uno.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "par_p_17",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "¿Qué zona erógena tuya te gustaría que {PAREJA} explore con más calma, lengua y presión la próxima vez que estén en la cama?",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "par_p_18",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Sin soltarle la mirada, desliza tu mano por debajo de la blusa o camisa de {PAREJA} y recorre su abdomen y espalda con caricias firmes durante 20 segundos.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "par_p_19",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Del 1 al 10, ¿qué tanto te excita que {PAREJA} tome el control total y te diga al oído exactamente cómo moverte?",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "par_p_20",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Pega tu boca a la oreja de {PAREJA}, respira hondo y describe en 20 segundos y sin censura cómo te gustaría terminar la noche en la cama.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "par_p_21",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "¿Qué preliminar te hace perder la cabeza al instante con {PAREJA} y cuánto tiempo te gusta que dure antes de ir al plato fuerte?",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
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
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "par_p_23",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "¿Cuál ha sido tu pensamiento más prohibido o atrevido sobre {PAREJA} mientras estaban rodeados de gente o en plena {FIESTA}?",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "par_p_24",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Sesión Privada de 60 segundos (+18): apaga las luces o pon música baja y dedica un minuto entero a besar y acariciar a {PAREJA} sin reglas ni celular, o toman 4 {TRAGOS} cada uno.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
        )
    )
}
