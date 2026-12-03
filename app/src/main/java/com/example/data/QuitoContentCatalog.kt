package com.example.data

import com.example.data.model.ChallengeIntensity
import com.example.data.model.ChallengeTargetGender
import com.example.data.model.ChallengeType
import com.example.data.model.QuitoChallenge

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
        // CARTA AZUL — SUAVE (1 SHOT)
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
            prompt = "Manda un audio al último grupo de WhatsApp diciendo: '¡Ya pues, hoy se sale en Quito sí o sí!'",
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
            prompt = "Habla tus próximos dos turnos con acento exagerado de Cumbayá diciendo 'o sea, qué denso' en cada frase.",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "az_6",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "¿Qué es lo más extraño que has comido de madrugada después de una fiesta?",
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
            promptFemale = "¿Alguna vez fingiste estar dormida en el bus o en el carro para no saludar a alguien?",
            promptMale = "¿Alguna vez fingiste estar dormido en el bus o en el carro para no saludar a alguien?",
            shotsPenalty = 1,
            pointsReward = 10
        ),
        QuitoChallenge(
            id = "az_9",
            type = ChallengeType.PREGUNTA,
            intensity = ChallengeIntensity.SUAVE,
            prompt = "De quienes están aquí, ¿quién exagera más sus historias cuando sale de fiesta?",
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
            prompt = "¿Qué es lo primero que te fijas en una chica cuando la conoces en una fiesta y qué te desanima al instante?",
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

        // =====================================================
        // CARTA VERDE — INTERMEDIO / ADULTOS (2 SHOTS)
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
            prompt = "¿Con qué ex o 'casi algo' volverías a caer hoy mismo si te escribe '¿despierta/o?' a las 2 AM?",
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
            prompt = "¿Alguna vez te atrajo la novia o ex de un amigo cercano? Cuenta la verdad sin filtros.",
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
            prompt = "¿Qué es lo más atrevido que hiciste en una fiesta en La Foch o Cumbayá y casi nadie sabe?",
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

        // =====================================================
        // CARTA ROJA — PICANTE +18 EXTREMO (RETO O 3-4 SHOTS)
        // =====================================================
        QuitoChallenge(
            id = "ro_1",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Tira los dados para elegir jugador: con mutuo acuerdo, dale un beso apasionado de 7 segundos en el cuello o comisura solo a quien salga.",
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
            prompt = "Tira los dados para ver qué número de jugador sale. Body shot consentido: pon sal o limón en la clavícula o muñeca de esa persona y tómate el shot de ahí.",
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
            prompt = "Tira los dados para asignar pareja: con permiso previo, pásale un cubo de hielo desde el cuello hasta el abdomen sobre la piel solo a esa persona.",
            shotsPenalty = 4,
            pointsReward = 30,
            isAdult18 = true,
            requiresDiceRollPartner = true
        ),
        QuitoChallenge(
            id = "ro_7",
            type = ChallengeType.RETO,
            intensity = ChallengeIntensity.PICANTE_18,
            prompt = "Escoge a UN miembro del grupo de tu confianza y muéstrale en privado tu foto +18 o nude propio más atrevido (sin capturas ni terceros).",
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
            prompt = "Tira los dados para elegir jugador al azar: dale un baile sensual de 15 segundos solo a esa persona (con permiso previo).",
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
            prompt = "Tira los dados para ver qué jugador te toca. Con mutuo acuerdo, recrea junto a esa persona una pose atrevida +18 durante 5 segundos.",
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
            prompt = "Escoge a un miembro del grupo (con permiso previo) para que te marque un beso o escriba una palabra atrevida en tu cuello o brazo.",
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
        )
    )
}
