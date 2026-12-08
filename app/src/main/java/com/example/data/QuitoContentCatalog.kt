package com.example.data

import com.example.data.model.ChallengeIntensity
import com.example.data.model.ChallengeTargetGender
import com.example.data.model.ChallengeType
import com.example.data.model.QuitoChallenge

/**
 * Catálogo estático de las 80 cartas oficiales de **Pacto Nocturno**.
 *
 * Distribución validada por pruebas unitarias (`ExampleUnitTest`):
 * - **Azul (`SUAVE`)**: 25 cartas · 1 shot.
 * - **Verde (`INTERMEDIO`)**: 25 cartas · 2 shots.
 * - **Roja (`PICANTE_18`)**: 30 cartas · 3 a 4 shots (`isAdult18 = true`).
 *
 * Mantenimiento al agregar o editar cartas:
 * 1. Usar únicamente los marcadores soportados por [com.example.data.model.QuitoChallenge.promptFor]:
 *    `{ZONA}`, `{AUDIO_SALIDA}`, `{ACENTO}`, `{FIESTA}`, `{AMIGO}`, `{TRAGO}`, `{TRAGOS}`.
 *    Cualquier `{llave}` desconocida hará fallar `regionalCatalogResolvesGpsLocationsAndInterpolatesAll80CardsCleanly`.
 * 2. Respetar los conteos esperados (25 / 25 / 30 = 80) o actualizar las pruebas unitarias junto al texto de la UI.
 * 3. Mantener lenguaje libre de marcas externas y evitar textos coercitivos (política Play Store +18).
 */
object QuitoContentCatalog {

    val suggestedAvatars = listOf("🎲", "🥃", "🔥", "😈", "💘", "🃏", "⚡", "🪩")

    val defaultPlayerSuggestions = listOf(
        "Camila",
        "Mateo",
        "Valentina",
        "Sebastián",
        "Sofía",
        "Diego"
    )

    val challenges: List<QuitoChallenge> = listOf(
        // =====================================================
        // CARTA AZUL — SUAVE (25 CARTAS: 13 PREGUNTAS, 12 RETOS • 1 SHOT)
        // =====================================================
        QuitoChallenge(
            id = "az_1",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "¿Cuál es la excusa más exagerada que has inventado para dejar de salir con alguien?",
            promptFemale = "¿Cuál es la excusa más exagerada que has inventado para dejar de salir con un chico?",
            promptMale = "¿Cuál es la excusa más exagerada que has inventado para dejar de salir con una chica?",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "az_2",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "¿Quién de esta mesa dice 'ya estoy saliendo' cuando ni siquiera se ha empezado a arreglar?",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "az_3",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "Manda un audio al último grupo de WhatsApp diciendo: '{AUDIO_SALIDA}'",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "az_4",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "¿A quién de aquí has revisado el perfil más de tres veces en redes sin darle like por vergüenza?",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "az_5",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "Habla tus próximos dos turnos con {ACENTO} en cada frase.",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "az_6",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "¿Qué es lo más extraño que has comido de madrugada después de una {FIESTA}?",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "az_7",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "Deja que el jugador de tu derecha te tome una selfie graciosa y compártela en mejores amigos 10 minutos.",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "az_8",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "¿Alguna vez fingiste estar dormido/a para no saludar o evitar una conversación incómoda?",
            promptFemale = "¿Alguna vez fingiste estar dormida en el transporte o carro para no saludar a alguien?",
            promptMale = "¿Alguna vez fingiste estar dormido en el transporte o carro para no saludar a alguien?",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "az_9",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "De quienes están aquí, ¿quién exagera más sus historias cuando sale de {FIESTA}?",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "az_10",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "Imita durante 15 segundos a la persona de la mesa que se pone más seria cuando toma.",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "az_11",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "¿Cuál fue tu peor caída o papelón frente a alguien que te gustaba?",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "az_12",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.SUAVE,
            targetGender = ChallengeTargetGender.FEMENINO,
            prompt = "¿Qué detalle o actitud de un chico hace que pierdas el interés al instante en una primera cita?",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "az_13",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.SUAVE,
            targetGender = ChallengeTargetGender.MASCULINO,
            prompt = "¿Qué es lo primero que te fijas en una chica cuando la conoces en una {FIESTA} y qué te desanima al instante?",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "az_14",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.SUAVE,
            targetGender = ChallengeTargetGender.FEMENINO,
            prompt = "Confiesa qué tipo de chicos suelen ser tu debilidad aunque tus amigas te digan 'ahí no es'.",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "az_15",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.SUAVE,
            targetGender = ChallengeTargetGender.MASCULINO,
            prompt = "Confiesa cuál fue tu intento más fallido por impresionar a una chica y qué salió mal.",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "az_16",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "¿Cuál es el mensaje más vergonzoso que mandaste por error al grupo equivocado?",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "az_17",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "Tira los dados para elegir jugador: haz un brindis exagerado mirando solo a esa persona como si fuera película.",
            shotsPenalty = 1,
            pointsReward = 10,
            requiresDiceRollPartner = true
        ),
        QuitoChallenge(
            id = "az_18",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "¿Qué canción te da pena admitir que cantas a todo pulmón cuando estás solo/a en la ducha?",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "az_19",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "Canta 10 segundos del coro de la última canción que escuchaste en tu celular sin música.",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "az_20",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "Si tuvieras que elegir a alguien de la mesa para sobrevivir una noche en {ZONA} sin dinero, ¿a quién eliges y por qué?",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "az_21",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "Muestra los últimos 3 emojis que usaste y cuenta con quién los enviaste.",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "az_22",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.SUAVE,
            targetGender = ChallengeTargetGender.FEMENINO,
            prompt = "¿Cuál fue la excusa más creativa que usaste para escapar de una cita aburrida?",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "az_23",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.SUAVE,
            targetGender = ChallengeTargetGender.MASCULINO,
            prompt = "Haz tu mejor pose de modelo mientras la mesa cuenta hasta 8 con flash encendido.",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "az_24",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "Tira los dados para ver qué jugador sale: ambos deben chocar las copas y decir un cumplido sincero al instante.",
            shotsPenalty = 1,
            pointsReward = 10,
            requiresDiceRollPartner = true
        ),
        QuitoChallenge(
            id = "az_25",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "¿Quién de aquí sería el peor compañero o compañera para guardar un secreto de una {FIESTA}?",
            shotsPenalty = 1,
            pointsReward = 10
        ),

        // =====================================================
        // CARTA VERDE — INTERMEDIO / ADULTOS (25 CARTAS: 13 PREGUNTAS, 12 RETOS • 2 SHOTS)
        // =====================================================
        QuitoChallenge(
            id = "ve_1",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "¿Alguna vez saliste o te besaste con alguien solo por despecho o por haber tomado de más?",
            promptFemale = "¿Alguna vez saliste o te besaste con alguien solo por despecho o por haber tomado de más? ¿Te arrepentiste?",
            promptMale = "¿Alguna vez saliste o te besaste con alguien solo por despecho o por haber tomado de más? ¿Te arrepentiste?",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "ve_2",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "¿Con qué ex o 'casi algo' volverías a caer hoy mismo si te escribe '¿estás libre?' a las 2 AM?",
            promptFemale = "¿Con qué ex o 'casi algo' volverías a caer hoy mismo si te escribe '¿estás despierta?' a las 2 AM?",
            promptMale = "¿Con qué ex o 'casi algo' volverías a caer hoy mismo si te escribe '¿estás despierto?' a las 2 AM?",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "ve_3",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Escribe '¿A qué hora nos vemos hoy?' al chat de tu crush o último match y déjalo sin borrar 5 minutos.",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "ve_4",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Señala sin miedo a la persona de esta mesa que crees que mejor besa y explica por qué.",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "ve_5",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Tira los dados para ver qué jugador sale: solo esa persona podrá mirar tus últimas 5 fotos de la galería.",
            shotsPenalty = 2,
            pointsReward = 15,
            requiresDiceRollPartner = true
        ),
        QuitoChallenge(
            id = "ve_6",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            targetGender = ChallengeTargetGender.FEMENINO,
            prompt = "¿Alguna vez te atrajo el novio o ex de una amiga cercana? Cuenta la verdad sin filtros.",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "ve_7",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            targetGender = ChallengeTargetGender.MASCULINO,
            prompt = "¿Alguna vez te atrajo la novia o ex de un {AMIGO} cercano? Cuenta la verdad sin filtros.",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "ve_8",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Tira los dados para elegir jugador: mantén contacto visual intenso a menos de medio metro solo con esa persona durante 20 segundos sin reírte.",
            shotsPenalty = 2,
            pointsReward = 15,
            requiresDiceRollPartner = true
        ),
        QuitoChallenge(
            id = "ve_9",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "¿Qué es lo más atrevido que hiciste en una {FIESTA} por {ZONA} y casi nadie sabe?",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "ve_10",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Tira los dados: dile al oído un piropo atrevido y seductor solo al jugador que salga en los dados hasta que se sonroje.",
            shotsPenalty = 2,
            pointsReward = 15,
            requiresDiceRollPartner = true
        ),
        QuitoChallenge(
            id = "ve_11",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "¿Alguna vez regresaste con tu ex después de jurarles a tus amigos 'nunca más vuelvo'?",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "ve_12",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Tira los dados para saber con quién: intercambia una prenda (chaqueta, gorra o camisa) solo con el jugador que salga por 3 turnos.",
            shotsPenalty = 2,
            pointsReward = 15,
            requiresDiceRollPartner = true
        ),
        QuitoChallenge(
            id = "ve_13",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            targetGender = ChallengeTargetGender.FEMENINO,
            prompt = "¿Cuál es el mensaje más directo o atrevido que le enviaste a un chico cuando querías verlo esa misma noche?",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "ve_14",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            targetGender = ChallengeTargetGender.MASCULINO,
            prompt = "¿Cuál es el mensaje más directo o atrevido que le enviaste a una chica cuando querías verla esa misma noche?",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "ve_15",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Muestra en voz alta tu último historial de búsqueda de Instagram o TikTok sin borrar nada.",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "ve_16",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "¿Has stalkeado a alguien con una cuenta falsa? Cuenta a quién y qué descubriste.",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "ve_17",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Tira los dados para elegir jugador: dale un masaje de hombros de 15 segundos solo a esa persona.",
            shotsPenalty = 2,
            pointsReward = 15,
            requiresDiceRollPartner = true
        ),
        QuitoChallenge(
            id = "ve_18",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "¿Cuál ha sido la mentira más grande que dijiste para justificar a dónde fuiste una noche de {FIESTA}?",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "ve_19",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Dale like a una foto de hace más de un año de la persona que el grupo elija en tu Instagram.",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "ve_20",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            targetGender = ChallengeTargetGender.FEMENINO,
            prompt = "¿Has tenido un 'amigo con derechos' del que nadie en tu círculo sospechaba? Cuenta cómo empezó.",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "ve_21",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            targetGender = ChallengeTargetGender.MASCULINO,
            prompt = "¿Alguna vez saliste con dos chicas en la misma semana sin que ninguna se enterara? Confiesa qué pasó.",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "ve_22",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Tira los dados para asignar pareja: baila pegado/a durante 15 segundos al ritmo de la canción que ponga el grupo.",
            shotsPenalty = 2,
            pointsReward = 15,
            requiresDiceRollPartner = true
        ),
        QuitoChallenge(
            id = "ve_23",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "¿Qué es lo primero que miras en las historias de alguien cuando quieres saber si ya está saliendo con otra persona?",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "ve_24",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Lee en voz alta el último chat archivado que tengas en WhatsApp (al menos los últimos 3 mensajes).",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "ve_25",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Tira los dados para elegir jugador: responde una pregunta secreta al oído que esa persona te haga sin mentir.",
            shotsPenalty = 2,
            pointsReward = 15,
            requiresDiceRollPartner = true
        ),

        // =====================================================
        // CARTA ROJA — PICANTE +18 EXTREMO (30 CARTAS: 12 PREGUNTAS, 18 RETOS • 3-4 SHOTS)
        // =====================================================
        QuitoChallenge(
            id = "ro_1",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Tira los dados para elegir jugador: dale un beso apasionado de 7 segundos en el cuello o comisura solo a quien salga.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            requiresDiceRollPartner = true
        ),
        QuitoChallenge(
            id = "ro_2",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Quítate dos prendas (camisa/top, chaqueta, cinturón o zapatos) y quédate así por 4 turnos seguidos.",
            promptFemale = "Quítate dos prendas (top/chaqueta, accesorios, cinturón o zapatos) y quédate así por 4 turnos seguidos.",
            promptMale = "Quítate dos prendas (camisa/camiseta, chaqueta, cinturón o zapatos) y quédate así por 4 turnos seguidos.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "ro_3",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Tira los dados para ver qué número de jugador sale. Body {TRAGO}: pon sal o limón en la clavícula o muñeca de esa persona y tómate el {TRAGO} de ahí.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            requiresDiceRollPartner = true
        ),
        QuitoChallenge(
            id = "ro_4",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Tira los dados: el jugador que salga será tu pareja. Siéntate en sus piernas o abrázalo/a muy cerca durante todo el próximo turno.",
            promptFemale = "Tira los dados: el jugador que salga será tu pareja. Siéntate en sus piernas de forma coqueta durante todo el próximo turno.",
            promptMale = "Tira los dados: la persona que salga será tu pareja. Quédate pegado/a espalda con pecho o siéntense muy juntos durante todo el próximo turno.",
            shotsPenalty = 3,
            pointsReward = 30,
            isAdult18 = true,
            requiresDiceRollPartner = true
        ),
        QuitoChallenge(
            id = "ro_5",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Confiesa con total sinceridad: de las personas presentes, ¿con quién te irías hoy a pasar la noche y qué harían primero?",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            requiresPartnerSelection = true
        ),
        QuitoChallenge(
            id = "ro_6",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Tira los dados para asignar pareja: pásale un cubo de hielo desde el cuello hasta el abdomen sobre la piel solo a esa persona.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            requiresDiceRollPartner = true
        ),
        QuitoChallenge(
            id = "ro_7",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Escoge a UN miembro del grupo y muéstrale en privado tu foto +18 o nude propio más atrevido (sin capturas ni terceros).",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            requiresPartnerSelection = true
        ),
        QuitoChallenge(
            id = "ro_8",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Confiesa tu fetiche o fantasía íntima más intensa que casi nadie de esta mesa conoce.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "ro_9",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Tira los dados para elegir jugador al azar: dale un baile sensual de 15 segundos solo a esa persona.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            requiresDiceRollPartner = true
        ),
        QuitoChallenge(
            id = "ro_10",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Envía un mensaje picante diciendo '¿Todavía estás despierto/a para vernos ahorita?' a tu último match o ex-algo y muestra la pantalla.",
            promptFemale = "Envía un mensaje picante diciendo '¿Todavía estás despierto para vernos ahorita?' a tu último match o ex y muestra la pantalla.",
            promptMale = "Envía un mensaje picante diciendo '¿Todavía estás despierta para vernos ahorita?' a tu último match o ex y muestra la pantalla.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "ro_11",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "¿Cuál ha sido el lugar más arriesgado, público o prohibido donde tuviste sexo o casi te descubren?",
            shotsPenalty = 3,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "ro_12",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Tira los dados para ver qué jugador te toca. Recrea junto a esa persona una pose atrevida +18 durante 5 segundos.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            requiresDiceRollPartner = true
        ),
        QuitoChallenge(
            id = "ro_13",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Tira los dados para elegir jugador: muéstrale solo a esa persona en privado tu carpeta oculta o chat más caliente por 8 segundos.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            requiresDiceRollPartner = true
        ),
        QuitoChallenge(
            id = "ro_14",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            targetGender = ChallengeTargetGender.FEMENINO,
            prompt = "Califica del 1 al 10 tu mejor noche íntima: ¿qué fue lo que más te gustó que te hicieran y cuánto aguante prefieres?",
            shotsPenalty = 3,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "ro_15",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            targetGender = ChallengeTargetGender.MASCULINO,
            prompt = "Califica del 1 al 10 tu mejor noche íntima: ¿qué postura es tu favorita y qué te vuelve loco en la cama?",
            shotsPenalty = 3,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "ro_16",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Escoge a un miembro del grupo para que te marque un beso o escriba una palabra atrevida en tu cuello o brazo.",
            shotsPenalty = 3,
            pointsReward = 30,
            isAdult18 = true,
            requiresPartnerSelection = true
        ),
        QuitoChallenge(
            id = "ro_17",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            targetGender = ChallengeTargetGender.FEMENINO,
            prompt = "¿Qué parte de tu cuerpo o prenda interior usas cuando quieres provocar sin decir una palabra?",
            shotsPenalty = 3,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "ro_18",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            targetGender = ChallengeTargetGender.MASCULINO,
            prompt = "¿Has enviado nudes o audios subidos de tono después de medianoche? Cuenta la reacción más intensa que recibiste.",
            shotsPenalty = 3,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "ro_19",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Tira los dados para elegir jugador: véndate los ojos 10 segundos y adivina qué parte de esa persona tocas (mano, cuello o mejilla).",
            shotsPenalty = 3,
            pointsReward = 30,
            isAdult18 = true,
            requiresDiceRollPartner = true
        ),
        QuitoChallenge(
            id = "ro_20",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "¿Has tenido un trío o una propuesta seria para hacerlo? Cuenta hasta dónde llegó o con quién lo harías.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "ro_21",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Tira los dados para ver quién sale: susúrrale al oído exactamente qué le harías si estuvieran solos en una habitación.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            requiresDiceRollPartner = true
        ),
        QuitoChallenge(
            id = "ro_22",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "¿Cuál ha sido la noche más salvaje de sexo después de una {FIESTA} que todavía recuerdas con lujo de detalles?",
            shotsPenalty = 3,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "ro_23",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Tira los dados para elegir pareja: bésense en los labios durante 4 segundos o tómense ambos la mitad de los {TRAGOS} de castigo.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            requiresDiceRollPartner = true
        ),
        QuitoChallenge(
            id = "ro_24",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            targetGender = ChallengeTargetGender.FEMENINO,
            prompt = "¿Qué es lo que más te enciende en los preliminares y casi nadie sabe hacer bien?",
            shotsPenalty = 3,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "ro_25",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            targetGender = ChallengeTargetGender.MASCULINO,
            prompt = "¿Cuál fue la ocasión en que más rápido terminaste o te pusiste nervioso en la cama? Cuenta la historia real.",
            shotsPenalty = 3,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "ro_26",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Deja que el jugador de tu izquierda revise qué aplicación o página +18 abriste por última vez en tu navegador.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "ro_27",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Tira los dados para asignar pareja: pasa un pedazo de fruta o dulce de boca en boca con esa persona sin usar las manos.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            requiresDiceRollPartner = true
        ),
        QuitoChallenge(
            id = "ro_28",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "De esta mesa, ¿quién crees que tiene más experiencia en la cama y quién es pura bulla?",
            shotsPenalty = 3,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "ro_29",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Haz una llamada o nota de voz coqueta de 8 segundos a alguien fuera de la mesa diciendo que no puedes dejar de pensar en esa persona.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "ro_30",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Tira los dados para elegir jugador: dale una mordida suave en el cuello o el lóbulo de la oreja durante 3 segundos.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            requiresDiceRollPartner = true
        )
    )
}
