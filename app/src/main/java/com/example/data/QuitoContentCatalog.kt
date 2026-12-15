package com.example.data

import com.example.data.model.ChallengeIntensity
import com.example.data.model.ChallengeTargetGender
import com.example.data.model.ChallengeType
import com.example.data.model.QuitoChallenge

/**
 * Catálogo estático de las 120 cartas oficiales de **Pacto Nocturno** (Modo Fiesta).
 *
 * Distribución equilibrada y validada por pruebas unitarias (`ExampleUnitTest`):
 * - **Azul (`SUAVE`)**: 40 cartas (20 preguntas, 20 retos) · 1 shot.
 * - **Verde (`INTERMEDIO`)**: 40 cartas (20 preguntas, 20 retos) · 2 shots.
 * - **Roja (`PICANTE_18`)**: 40 cartas (20 preguntas, 20 retos extremos) · 3 a 4 shots (`isAdult18 = true`).
 *
 * Mantenimiento al agregar o editar cartas:
 * 1. Usar únicamente los marcadores soportados por [com.example.data.model.QuitoChallenge.promptFor]:
 *    `{ZONA}`, `{AUDIO_SALIDA}`, `{ACENTO}`, `{FIESTA}`, `{AMIGO}`, `{TRAGO}`, `{TRAGOS}`.
 *    Cualquier `{llave}` desconocida hará fallar las pruebas de interpolación regional.
 * 2. Respetar los conteos esperados (40 / 40 / 40 = 120) o actualizar las pruebas unitarias junto al texto de la UI.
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
        // CARTA AZUL — SUAVE (40 CARTAS: 20 PREGUNTAS, 20 RETOS • 1 SHOT)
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
        QuitoChallenge(
            id = "az_26",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "¿Cuál ha sido la mentira más creativa que inventaste en casa o con tu pareja para escaparte a una {FIESTA} en {ZONA}?",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "az_27",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "Enseña el último sticker que enviaste por WhatsApp y represéntalo durante 8 segundos sin usar palabras.",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "az_28",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "Si alguien abriera tu carpeta de 'Borradores' en TikTok o Instagram ahora mismo, ¿qué video te daría más vergüenza explicar?",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "az_29",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "Convence en 15 segundos al jugador de tu izquierda de ir contigo hoy a {ZONA} usando {ACENTO}.",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "az_30",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.SUAVE,
            targetGender = ChallengeTargetGender.FEMENINO,
            prompt = "¿Qué frase típica dice un chico cuando intenta hacerse el interesante en una {FIESTA} que a ti te da risa al instante?",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "az_31",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.SUAVE,
            targetGender = ChallengeTargetGender.MASCULINO,
            prompt = "¿Cuál fue la mayor locura o gasto innecesario que hiciste por quedar bien en una cita que no pasó de ahí?",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "az_32",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "Tira los dados para elegir jugador: tú y ese {AMIGO} deben chocar las palmas y decir al mismo tiempo su defecto más gracioso cuando toman.",
            shotsPenalty = 1,
            pointsReward = 10,
            requiresDiceRollPartner = true
        ),
        QuitoChallenge(
            id = "az_33",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "Manda un mensaje a un amigo fuera de la mesa (sin chats privados) que solo diga: 'Mañana tenemos que hablar serio de lo que pasó...'",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "az_34",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "De toda la mesa, ¿quién desaparecería primero de una {FIESTA} para irse con alguien sin avisarle a nadie?",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "az_35",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "Actúa en cámara lenta cómo caminas y tratas de disimular cuando ya llevas varios {TRAGOS} encima.",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "az_36",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.SUAVE,
            targetGender = ChallengeTargetGender.FEMENINO,
            prompt = "Cuenta en 15 segundos la historia más absurda de una cita en la que supiste antes del minuto cinco que tenías que escapar.",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "az_37",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.SUAVE,
            targetGender = ChallengeTargetGender.MASCULINO,
            prompt = "Abre tu celular y muestra o lee el último meme, reel o audio gracioso que guardaste o reenviaste hoy.",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "az_38",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "Cambia de silla con el jugador que tenga menos puntos en este momento y brinda diciendo en voz alta: '{AUDIO_SALIDA}'",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "az_39",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "¿Qué manía o costumbre rara tienes al volver tarde de una {FIESTA} que nadie de esta mesa se imagina?",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "az_40",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "Tira los dados para elegir jugador: hagan un duelo de miradas serias de 12 segundos; el primero en reír o parpadear paga 1 {TRAGO}.",
            shotsPenalty = 1,
            pointsReward = 10,
            requiresDiceRollPartner = true
        ),

        // =====================================================
        // CARTA VERDE — PICARDÍA / TENSIÓN ADULTA (40 CARTAS: 20 PREGUNTAS, 20 RETOS • 2 SHOTS)
        // =====================================================
        QuitoChallenge(
            id = "ve_1",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "De quienes están sentados en esta mesa, ¿con quién sientes más tensión o química escondida cuando llevan un par de {TRAGOS}?",
            promptFemale = "De quienes están sentados en esta mesa, ¿con quién sientes más tensión o química escondida cuando llevas un par de {TRAGOS}?",
            promptMale = "De quienes están sentados en esta mesa, ¿con quién sientes más tensión o química escondida cuando llevas un par de {TRAGOS}?",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "ve_2",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "¿Con qué ex o 'casi algo' volverías a caer hoy mismo en la cama si te escribe '¿estás libre?' a las 2 AM? Di iniciales o una pista obvia.",
            promptFemale = "¿Con qué ex o 'casi algo' volverías a caer hoy mismo en la cama si te escribe '¿estás despierta?' a las 2 AM? Di iniciales o una pista obvia.",
            promptMale = "¿Con qué ex o 'casi algo' volverías a caer hoy mismo en la cama si te escribe '¿estás despierto?' a las 2 AM? Di iniciales o una pista obvia.",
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
            prompt = "Sin diplomacia: señala a la persona de esta mesa que crees que mejor besa y confiesa a quién le aceptarías un beso robado esta noche.",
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
            prompt = "Confiesa sin filtros: ¿qué es lo más prohibido o atrevido que hiciste en una {FIESTA} (o con el ex de una amiga) que hasta hoy casi nadie sabe?",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "ve_7",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            targetGender = ChallengeTargetGender.MASCULINO,
            prompt = "Confiesa sin filtros: ¿qué es lo más prohibido o atrevido que pasó entre tú y alguien de tu círculo de amigos que juraron llevarse a la tumba?",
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
            prompt = "Si tuvieras que besar ahora mismo a alguien de la mesa para salvarte de 4 {TRAGOS}, ¿a quién elegirías primero y qué tipo de beso sería?",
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
            prompt = "¿Cuál fue el beso o faje más arriesgado que tuviste a escondidas en un baño, carro o balcón de {ZONA} y quién casi los descubre?",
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
            prompt = "¿Qué caricia, mirada o detalle físico de un chico te enciende de inmediato en la cama y cuál es la mayor red flag que igual te atrae?",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "ve_14",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            targetGender = ChallengeTargetGender.MASCULINO,
            prompt = "¿Qué mirada, prenda o mensaje nocturno de una chica te vuelve loco al instante y qué parte del cuerpo te cuesta más resistir?",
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
            prompt = "¿Cuál es el mensaje, nota de voz o foto subida de tono más comprometedora que enviaste pasada la medianoche? Cuenta qué respondieron.",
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
            prompt = "Si tu último encuentro o ex estuviera aquí escuchando, ¿qué secreto tuyo en la intimidad jamás querrías que contara frente a la mesa?",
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
            prompt = "¿Tuviste un 'amigo con derechos' o aventura secreta con alguien que nadie sospechaba? Cuenta cómo empezó y dónde terminó el primer beso.",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "ve_21",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            targetGender = ChallengeTargetGender.MASCULINO,
            prompt = "¿Alguna vez saliste con dos personas en menos de 24 horas o tuviste un encuentro secreto después de una {FIESTA}? Confiesa sin censura.",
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
            prompt = "¿Cuál es tu fantasía más tentadora en un carro, piscina o balcón de {ZONA} que todavía te mueres por cumplir con alguien?",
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
        QuitoChallenge(
            id = "ve_26",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "¿Quién de esta mesa tiene cara de inocente pero sospechas que es la persona más atrevida cuando se apagan las luces? Señálala y explica por qué.",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "ve_27",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "¿Cuál fue la mayor locura por celos, orgullo o despecho que cometiste después de una {FIESTA} pasada de {TRAGOS}?",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "ve_28",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Tira los dados para elegir jugador: pasa suavemente tus dedos por su mandíbula o cuello y dile al oído qué te atrae de esa persona.",
            shotsPenalty = 2,
            pointsReward = 15,
            requiresDiceRollPartner = true
        ),
        QuitoChallenge(
            id = "ve_29",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Muéstrale a la mesa la última persona con la que compartiste ubicación de madrugada o con quien hablaste después de las 2 AM.",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "ve_30",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            targetGender = ChallengeTargetGender.FEMENINO,
            prompt = "¿Qué parte del cuerpo de un chico te llama primero la atención en secreto cuando bailan pegados en una {FIESTA}?",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "ve_31",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            targetGender = ChallengeTargetGender.MASCULINO,
            prompt = "¿Alguna vez quedaste con dos chicas diferentes la misma noche? Confiesa cómo salió la jugada y si te descubrieron.",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "ve_32",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Tira los dados para elegir jugador: acércate a 10 centímetros de su boca durante 10 segundos y susúrrale un secreto tuyo que casi nadie sepa.",
            shotsPenalty = 2,
            pointsReward = 15,
            requiresDiceRollPartner = true
        ),
        QuitoChallenge(
            id = "ve_33",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "¿Con qué persona de tu círculo cercano sentiste tanta tensión sexual que un par de {TRAGOS} más habrían terminado en beso?",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "ve_34",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Responde sin rodeos la pregunta picante más directa que invente el jugador de tu derecha en este momento.",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "ve_35",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Tira los dados para elegir jugador: dale un beso lento en la mejilla bien pegado a la comisura de los labios durante 4 segundos.",
            shotsPenalty = 2,
            pointsReward = 15,
            requiresDiceRollPartner = true
        ),
        QuitoChallenge(
            id = "ve_36",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Sin filtros: si hoy se fueran todos excepto tú y una persona más de esta mesa, ¿con quién te quedarías hasta el amanecer y por qué?",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "ve_37",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Baila 15 segundos de forma provocativa manteniendo la mirada fija en la persona de la mesa que más curiosidad te despierta.",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "ve_38",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Revisa tus mensajes directos de Instagram y di en voz alta las iniciales de la última persona que te respondió una foto con fuego o corazón.",
            shotsPenalty = 2,
            pointsReward = 15
        ),
        QuitoChallenge(
            id = "ve_39",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Tira los dados para elegir jugador: siéntate pegado/a hombro con hombro a esa persona y deja su mano sobre tu muslo hasta tu próximo turno.",
            shotsPenalty = 2,
            pointsReward = 15,
            requiresDiceRollPartner = true
        ),
        QuitoChallenge(
            id = "ve_40",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.INTERMEDIO,
            prompt = "Confiesa frente a todos un beso prohibido o encuentro secreto que pasó después de salir de {ZONA} y nunca habías contado.",
            shotsPenalty = 2,
            pointsReward = 15
        ),

        // =====================================================
        // CARTA ROJA — PICANTE +18 EXTREMO (40 CARTAS: 20 PREGUNTAS, 20 RETOS • 3-4 SHOTS)
        // =====================================================
        QuitoChallenge(
            id = "ro_1",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Tira los dados para elegir pareja: dale un beso lento y apasionado de 10 segundos en el cuello o en la comisura de los labios sin apartarte hasta terminar.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            requiresDiceRollPartner = true
        ),
        QuitoChallenge(
            id = "ro_2",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Striptease express: quítate dos prendas principales (camisa/top, pantalón/falda o accesorio) con un baile sensual y quédate así 4 turnos seguidos.",
            promptFemale = "Striptease express: quítate dos prendas (top/blusa, falda/pantalón o chaqueta) de forma provocativa y quédate así 4 turnos seguidos.",
            promptMale = "Striptease express: quítate la camisa/camiseta y una prenda más (pantalón, cinturón o zapatos) con baile lento y quédate así 4 turnos.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "ro_3",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Body {TRAGO} sin manos: tira los dados para elegir pareja, pon sal o crema en su cuello, clavícula o abdomen bajo y tómate el {TRAGO} directo de su piel.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            requiresDiceRollPartner = true
        ),
        QuitoChallenge(
            id = "ro_4",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Tira los dados: quien salga será tu pareja. Siéntate a horcajadas en sus piernas o quédate pegado/a cuerpo a cuerpo con sus manos en tu cintura todo el próximo turno.",
            promptFemale = "Tira los dados: el jugador que salga será tu pareja. Siéntate a horcajadas en sus piernas de forma bien provocativa durante todo el próximo turno.",
            promptMale = "Tira los dados: la persona que salga será tu pareja. Quédate pegado/a cuerpo con cuerpo con tus manos en su cintura durante todo el próximo turno.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            requiresDiceRollPartner = true
        ),
        QuitoChallenge(
            id = "ro_5",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Sin filtros: de las personas presentes en esta mesa, ¿con quién te irías a la cama hoy mismo y qué es lo primero que le harías al cerrar la puerta?",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            requiresPartnerSelection = true
        ),
        QuitoChallenge(
            id = "ro_6",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Tira los dados para asignar pareja: recorre con un cubo de hielo en tu boca desde su cuello y clavícula hasta el abdomen bajo.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            requiresDiceRollPartner = true
        ),
        QuitoChallenge(
            id = "ro_7",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Escoge a UN jugador de la mesa y muéstrale en privado tu foto o video +18 propio más ardiente de tu galería (cero capturas).",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            requiresPartnerSelection = true
        ),
        QuitoChallenge(
            id = "ro_8",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Confiesa sin censura tu fetiche, rol o fantasía sexual más atrevida que todavía no te animas a pedir en la cama.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "ro_9",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Tira los dados para elegir pareja: dale un lap dance / baile erótico bien pegado durante 20 segundos sin que esa persona pueda moverse ni tocar.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            requiresDiceRollPartner = true
        ),
        QuitoChallenge(
            id = "ro_10",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Envía ya mismo a tu último match o ex-algo un mensaje diciendo: 'Tengo ganas de repetir lo de la última vez hoy en la noche, ¿estás libre?' y muestra la pantalla.",
            promptFemale = "Envía ya mismo a tu último match o ex un mensaje diciendo: 'Tengo ganas de repetir lo de la última vez hoy en la noche, ¿estás libre?' y muestra la pantalla.",
            promptMale = "Envía ya mismo a tu último match o ex un mensaje diciendo: 'Tengo ganas de repetir lo de la última vez hoy en la noche, ¿estás libre?' y muestra la pantalla.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "ro_11",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "¿Cuál ha sido el lugar más arriesgado, público o prohibido donde tuviste sexo? Cuenta si alguien casi los descubre en pleno acto.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "ro_12",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Tira los dados para ver quién sale: recreen en el centro una pose sexual intensa (con ropa) moviéndose al ritmo del grupo durante 8 segundos.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            requiresDiceRollPartner = true
        ),
        QuitoChallenge(
            id = "ro_13",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Tira los dados para elegir jugador: déjale revisar en privado tu chat más caliente o carpeta oculta durante 10 segundos sin quitar el teléfono.",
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
            prompt = "Sé 100% honesta: ¿qué es lo más sucio o atrevido que te han hecho en la cama que te hizo perder el control, y qué postura te hace llegar más rápido?",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "ro_15",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            targetGender = ChallengeTargetGender.MASCULINO,
            prompt = "Sin mentir: ¿qué postura te vuelve loco en la cama, cuál es tu récord en una sola noche y qué te encanta escuchar mientras lo hacen?",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "ro_16",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Escoge a quien más te atraiga de la mesa para que te chupe o muerda suavemente el cuello durante 5 segundos dejándote su marca.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            requiresPartnerSelection = true
        ),
        QuitoChallenge(
            id = "ro_17",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            targetGender = ChallengeTargetGender.FEMENINO,
            prompt = "¿Alguna vez saliste sin ropa interior a propósito para provocar a alguien, o tuviste sexo la misma noche que conociste a esa persona? Cuenta cómo terminó.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "ro_18",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            targetGender = ChallengeTargetGender.MASCULINO,
            prompt = "¿Qué es lo más caliente que hiciste después de recibir un nude pasada la medianoche, y con quién de tus contactos repetirías hoy sin pensarlo?",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "ro_19",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Tira los dados para elegir pareja: véndate los ojos 12 segundos y, guiado/a solo por tus manos y labios en su cuello o torso, adivina qué parte tocas.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            requiresDiceRollPartner = true
        ),
        QuitoChallenge(
            id = "ro_20",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "¿Has hecho un trío o te han propuesto uno? Confiesa hasta dónde llegó la experiencia o qué rol te prendería probar primero.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "ro_21",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Tira los dados para ver quién sale: acércate a milímetros de su boca y susúrrale al oído con voz sensual la fantasía sexual exacta que le harías esta noche.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            requiresDiceRollPartner = true
        ),
        QuitoChallenge(
            id = "ro_22",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Cuenta sin censura la noche de sexo más salvaje que tuviste después de una {FIESTA}: ¿dónde fue y qué la hizo inolvidable?",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "ro_23",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Tira los dados para elegir pareja: dense un beso apasionado con lengua de 6 segundos en los labios, o ambos toman 2 {TRAGOS} seguidos cada uno.",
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
            prompt = "Sin rodeos: ¿prefieres el sexo lento y sensual o intenso y dominante? Confiesa qué toque o zona exacta de tu cuerpo te enciende al instante.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "ro_25",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            targetGender = ChallengeTargetGender.MASCULINO,
            prompt = "¿Cuál fue tu momento más comprometedor en pleno acto sexual (terminar demasiado rápido, calambre o que alguien entrara)? Cuenta la historia real.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "ro_26",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Deja que el jugador de tu derecha revise tu historial reciente de páginas +18 o tu última búsqueda picante y la lea en voz alta.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "ro_27",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Tira los dados para asignar pareja: pasa un cubo de hielo o fruta directo de boca en boca con esa persona rozando los labios y sin usar las manos.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            requiresDiceRollPartner = true
        ),
        QuitoChallenge(
            id = "ro_28",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "De esta mesa, ¿quién crees que es el más salvaje en la cama y a quién le aceptarías un 'vamos a mi cuarto' ahora mismo?",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "ro_29",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Manda una nota de voz de 10 segundos con voz agitada y sensual a un contacto fuera de la mesa diciendo: 'No sabes lo que te haría si estuvieras aquí ahora mismo'.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "ro_30",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Tira los dados para elegir pareja: dale besos húmedos subiendo desde el cuello hasta el lóbulo de la oreja con una mordida suave al final durante 5 segundos.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            requiresDiceRollPartner = true
        ),
        QuitoChallenge(
            id = "ro_31",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "El Paraíso (+18): tira los dados para elegir pareja. Ambos deben ir 5 minutos a solas a un cuarto o espacio privado donde todo es permitido entre los dos, o toman 4 {TRAGOS} cada uno.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            requiresDiceRollPartner = true
        ),
        QuitoChallenge(
            id = "ro_32",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Verdad sin censura: ¿cuál fue el encuentro sexual más rápido o impulsivo que tuviste (en un carro, baño o balcón) y qué lo encendió?",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "ro_33",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Si esta noche no hubiera consecuencias mañana, ¿a qué persona de esta mesa desnudarías primero y qué parte de su cuerpo besarías sin prisa?",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            requiresPartnerSelection = true
        ),
        QuitoChallenge(
            id = "ro_34",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            targetGender = ChallengeTargetGender.FEMENINO,
            prompt = "Confiesa sin filtros: ¿qué ritmo, caricia o toque exacto en el sexo previo o oral te hace perder por completo el control?",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "ro_35",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            targetGender = ChallengeTargetGender.MASCULINO,
            prompt = "Sé 100% honesto: ¿cuál es tu fantasía más ardiente con lencería, tacones o un encuentro improvisado justo al volver de una {FIESTA}?",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "ro_36",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "¿Tuviste sexo o sexting intenso con alguien que jamás admitirías frente a tu grupo? Cuenta el detalle más picante sin revelar el nombre.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "ro_37",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Si tuvieras que elegir una noche sin frenos en {ZONA}: ¿repites con tu ex más fogoso o estrenas cama con alguien de esta mesa? Explica qué harían.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "ro_38",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            targetGender = ChallengeTargetGender.FEMENINO,
            prompt = "¿Qué frase sucia o mandato dicho al oído en la cama te prende de cero a cien al instante aunque frente al grupo te hagas la inocente?",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "ro_39",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.PICANTE_18,
            targetGender = ChallengeTargetGender.MASCULINO,
            prompt = "¿Alguna vez recibiste o enviaste una foto o video +18 justo antes de entrar a trabajar o a una reunión familiar? Cuenta cómo reaccionaste.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true
        ),
        QuitoChallenge(
            id = "ro_40",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "El Pacto del Silencio (+18): tira los dados para elegir pareja. Acérquense a centímetros, bésense el cuello por turnos durante 10 segundos y susúrrense qué se harían si la mesa se vaciara ahora, o ambos toman 4 {TRAGOS}.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            requiresDiceRollPartner = true
        )
    )
}
