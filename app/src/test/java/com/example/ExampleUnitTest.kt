package com.example

import com.example.audio.NocturnalAudioSynthesizer
import com.example.data.CouplesContentCatalog
import com.example.data.GitHubRepoSlugParser
import com.example.data.GitHubUpdateChecker
import com.example.data.QuitoContentCatalog
import com.example.data.RegionalCatalog
import com.example.data.RegionalStyleId
import com.example.data.UpdateCheckResult
import com.example.data.model.ChallengeDeckSelector
import com.example.data.model.ChallengeIntensity
import com.example.data.model.ChallengePartnerSelector
import com.example.data.model.ChallengePointsCalculator
import com.example.data.model.ChallengeTargetGender
import com.example.data.model.ChallengeType
import com.example.data.model.ConsentAgreement
import com.example.data.model.CouplesCardScope
import com.example.data.model.CouplesFocus
import com.example.data.model.GameMode
import com.example.data.model.NameGenderDetector
import com.example.data.model.Player
import com.example.data.model.PlayerGender
import com.example.data.model.PunishmentRouletteCatalog
import com.example.data.model.PunishmentRouletteGeometry
import com.example.data.model.QuitoRanks
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.ServerSocket
import kotlin.concurrent.thread

class ExampleUnitTest {

    @Test
    fun catalogHasAllThreeDecksGenderTargetsAndDicePartnerChallenges() {
        assertEquals(120, QuitoContentCatalog.challenges.size)
        assertEquals(120, QuitoContentCatalog.challenges.map { it.id }.toSet().size)
        ChallengeIntensity.entries.forEach { intensity ->
            val list = QuitoContentCatalog.challenges.filter { it.intensity == intensity }
            assertEquals("Expected exact count for $intensity", 40, list.size)
            assertEquals("Expected balanced 20 PREGUNTA in $intensity", 20, list.count { it.type == ChallengeType.PREGUNTA })
            assertEquals("Expected balanced 20 RETO in $intensity", 20, list.count { it.type == ChallengeType.RETO })
            assertTrue(
                "Expected female-targeted card in $intensity",
                list.any { it.targetGender == ChallengeTargetGender.FEMENINO }
            )
            assertTrue(
                "Expected male-targeted card in $intensity",
                list.any { it.targetGender == ChallengeTargetGender.MASCULINO }
            )
            list.forEach { card ->
                val lowerPrompt = card.prompt.lowercase()
                assertFalse("Unexpected permiso wording in ${card.id}", "permiso previo" in lowerPrompt)
                assertFalse("Unexpected mutuo acuerdo wording in ${card.id}", "mutuo acuerdo" in lowerPrompt)
                assertFalse("Unexpected consentido wording in ${card.id}", "consentido" in lowerPrompt)
                when (intensity) {
                    ChallengeIntensity.SUAVE -> assertEquals(1, card.shotsPenalty)
                    ChallengeIntensity.INTERMEDIO -> assertEquals(2, card.shotsPenalty)
                    ChallengeIntensity.PICANTE_18 -> assertTrue(card.shotsPenalty in 3..4 && card.isAdult18)
                }
            }
        }
        val dicePartnerCards = QuitoContentCatalog.challenges.filter { it.requiresDiceRollPartner }
        assertTrue("Expected at least 10 dice-partner cards", dicePartnerCards.size >= 10)
        val paradiseCard = QuitoContentCatalog.challenges.firstOrNull { it.id == "ro_31" }
        assertTrue(
            "Expected El Paraíso +18 dice-partner card",
            paradiseCard != null &&
                paradiseCard.intensity == ChallengeIntensity.PICANTE_18 &&
                paradiseCard.requiresDiceRollPartner &&
                paradiseCard.isAdult18 &&
                "paraíso" in paradiseCard.prompt.lowercase()
        )
    }

    @Test
    fun nameGenderDetectorRecognizesAndFormatsSpanishNamesAccurately() {
        assertEquals(PlayerGender.FEMENINO, NameGenderDetector.detect("Camila"))
        assertEquals(PlayerGender.FEMENINO, NameGenderDetector.detect("Sofía"))
        assertEquals(PlayerGender.FEMENINO, NameGenderDetector.detect("Belén"))
        assertEquals(PlayerGender.FEMENINO, NameGenderDetector.detect("Andrea"))
        assertEquals(PlayerGender.MASCULINO, NameGenderDetector.detect("Mateo"))
        assertEquals(PlayerGender.MASCULINO, NameGenderDetector.detect("Sebastián"))
        assertEquals(PlayerGender.MASCULINO, NameGenderDetector.detect("Luca"))
        assertEquals(PlayerGender.MASCULINO, NameGenderDetector.detect("Franklin"))
        assertEquals(PlayerGender.NEUTRO, NameGenderDetector.detect("Alex"))

        assertEquals("Juan Carlos", NameGenderDetector.formatDisplayName("  juan   carlos  "))
        assertEquals("Camila", NameGenderDetector.formatDisplayName("camila"))
    }

    @Test
    fun weightedPartnerSelectorStronglyPrefersOppositeGender() {
        val camila = Player(id = "1", name = "Camila", avatarEmoji = "🔥", gender = PlayerGender.FEMENINO)
        val sofia = Player(id = "2", name = "Sofía", avatarEmoji = "💘", gender = PlayerGender.FEMENINO)
        val diego = Player(id = "3", name = "Diego", avatarEmoji = "🎲", gender = PlayerGender.MASCULINO)
        val otherPlayers = listOf(diego, camila, sofia)

        var femalePicks = 0
        for (step in 0 until 100) {
            val roll = (step + 0.5) / 100.0
            val chosen = ChallengePartnerSelector.pickWeightedPartner(
                activeGender = PlayerGender.MASCULINO,
                otherPlayers = otherPlayers,
                randomRoll = roll
            )
            if (chosen?.gender == PlayerGender.FEMENINO) {
                femalePicks++
            }
        }
        assertEquals(75, femalePicks)

        val orderedForMale = ChallengePartnerSelector.orderPartnersForDisplay(
            activeGender = PlayerGender.MASCULINO,
            otherPlayers = otherPlayers
        )
        assertEquals(PlayerGender.FEMENINO, orderedForMale.first().gender)
        assertEquals(PlayerGender.MASCULINO, orderedForMale.last().gender)
    }

    @Test
    fun consentAgreementRequiresAllFourConfirmationsAndBlocksMinors() {
        assertFalse(ConsentAgreement().isComplete)
        assertFalse(
            ConsentAgreement(
                allPlayersOver18 = true,
                termsAccepted = true,
                mutualConsentConfirmed = true
            ).isComplete
        )
        assertTrue(
            ConsentAgreement(
                allPlayersOver18 = true,
                termsAccepted = true,
                privacyPolicyAccepted = true,
                mutualConsentConfirmed = true
            ).isComplete
        )
        assertFalse(
            ConsentAgreement(
                allPlayersOver18 = true,
                termsAccepted = true,
                privacyPolicyAccepted = true,
                mutualConsentConfirmed = true,
                isMinorBlocked = true
            ).isComplete
        )

        val minorYear = ConsentAgreement(birthYearInput = "2012")
        assertTrue(minorYear.isUnderageBirthYear(referenceYear = 2026))
        assertFalse(minorYear.isAdultBirthYear(referenceYear = 2026))

        val adultYear = ConsentAgreement(birthYearInput = "1998")
        assertFalse(adultYear.isUnderageBirthYear(referenceYear = 2026))
        assertTrue(adultYear.isAdultBirthYear(referenceYear = 2026))

        // Exact calendar date boundary test: reference date = 2026-06-15
        val refCal = java.util.Calendar.getInstance().apply {
            clear()
            set(2026, java.util.Calendar.JUNE, 15, 12, 0, 0)
        }

        // Born 2008-06-16 -> still 17 years old on 2026-06-15 (must be blocked!)
        val turns18Tomorrow = ConsentAgreement(
            birthDayInput = "16",
            birthMonthInput = "06",
            birthYearInput = "2008"
        )
        assertEquals(17, turns18Tomorrow.exactAgeYears(refCal))
        assertTrue(turns18Tomorrow.isUnderageBirthDate(refCal))
        assertFalse(turns18Tomorrow.isAdultBirthDate(refCal))

        // Born 2008-06-15 -> turns 18 today (allowed)
        val turns18Today = ConsentAgreement(
            birthDayInput = "15",
            birthMonthInput = "06",
            birthYearInput = "2008"
        )
        assertEquals(18, turns18Today.exactAgeYears(refCal))
        assertFalse(turns18Today.isUnderageBirthDate(refCal))
        assertTrue(turns18Today.isAdultBirthDate(refCal))

        // Leap year validation: 29/02/2004 valid (age 22), 29/02/2003 invalid
        val leapAdult = ConsentAgreement(birthDayInput = "29", birthMonthInput = "02", birthYearInput = "2004")
        assertEquals(22, leapAdult.exactAgeYears(refCal))
        assertTrue(leapAdult.isAdultBirthDate(refCal))

        val nonLeapInvalid = ConsentAgreement(birthDayInput = "29", birthMonthInput = "02", birthYearInput = "2003")
        assertEquals(null, nonLeapInvalid.exactAgeYears(refCal))
        assertFalse(nonLeapInvalid.isAdultBirthDate(refCal))
        assertFalse(nonLeapInvalid.isUnderageBirthDate(refCal))

        // Invalid day/month & future date within same year rejected
        val invalidFeb31 = ConsentAgreement(birthDayInput = "31", birthMonthInput = "02", birthYearInput = "2000")
        assertEquals(null, invalidFeb31.exactAgeYears(refCal))

        val futureInRefYear = ConsentAgreement(birthDayInput = "20", birthMonthInput = "06", birthYearInput = "2026")
        assertEquals(null, futureInRefYear.exactAgeYears(refCal))

        // Persistent 24h minor lockout window blocks completion until expired
        val nowMs = 1_700_000_000_000L
        val lockedAgreement = ConsentAgreement(
            allPlayersOver18 = true,
            termsAccepted = true,
            privacyPolicyAccepted = true,
            mutualConsentConfirmed = true,
            minorLockUntilEpochMillis = nowMs + ConsentAgreement.MINOR_LOCK_DURATION_MS
        )
        assertTrue(lockedAgreement.isEffectivelyMinorBlocked(nowMs + 1_000L))
        assertFalse(lockedAgreement.isEffectivelyMinorBlocked(nowMs + ConsentAgreement.MINOR_LOCK_DURATION_MS + 1L))
    }

    @Test
    fun quitoRanksProgressCorrectly() {
        assertEquals("Recién Llegado", QuitoRanks.getRankTitle(0))
        assertEquals("Alma de la Fiesta", QuitoRanks.getRankTitle(75))
        assertEquals("Leyenda de la Noche", QuitoRanks.getRankTitle(185))
    }

    @Test
    fun githubRepoParserNormalizesUrlsAndComparesVersions() {
        assertEquals("franklin/Pacto-Nocturno", GitHubRepoSlugParser.normalize("franklin/Pacto-Nocturno"))
        assertEquals("franklin/Pacto-Nocturno", GitHubRepoSlugParser.normalize("https://github.com/franklin/Pacto-Nocturno.git"))
        assertEquals("", GitHubRepoSlugParser.normalize("invalid"))

        assertTrue(GitHubRepoSlugParser.isNewerVersion("v1.1.0", "1.0"))
        assertTrue(GitHubRepoSlugParser.isNewerVersion("2.0", "1.9.5"))
        assertFalse(GitHubRepoSlugParser.isNewerVersion("v1.0.0", "1.0"))
        assertFalse(GitHubRepoSlugParser.isNewerVersion("0.9.9", "1.0"))
    }

    @Test
    fun challengePointsCalculatorScalesBalancedMatchLengthForAllGoals() {
        val goals = listOf(60, 100, 150, 180)
        goals.forEach { goal ->
            val suaveQ = ChallengePointsCalculator.pointsFor(ChallengeIntensity.SUAVE, ChallengeType.PREGUNTA, goal)
            val suaveR = ChallengePointsCalculator.pointsFor(ChallengeIntensity.SUAVE, ChallengeType.RETO, goal)
            val interQ = ChallengePointsCalculator.pointsFor(ChallengeIntensity.INTERMEDIO, ChallengeType.PREGUNTA, goal)
            val interR = ChallengePointsCalculator.pointsFor(ChallengeIntensity.INTERMEDIO, ChallengeType.RETO, goal)
            val picQ = ChallengePointsCalculator.pointsFor(ChallengeIntensity.PICANTE_18, ChallengeType.PREGUNTA, goal)
            val picR = ChallengePointsCalculator.pointsFor(ChallengeIntensity.PICANTE_18, ChallengeType.RETO, goal)

            assertTrue(suaveQ < suaveR)
            assertTrue(suaveR < interQ || suaveR == interQ)
            assertTrue(interQ < interR)
            assertTrue(interR < picQ)
            assertTrue(picQ < picR)

            // Every card type & intensity should reach the goal in roughly 5 to 11 completed turns
            listOf(suaveQ, suaveR, interQ, interR, picQ, picR).forEach { pts ->
                val turnsNeeded = kotlin.math.ceil(goal.toDouble() / pts.toDouble()).toInt()
                assertTrue(
                    "Expected $turnsNeeded turns for pts=$pts at goal=$goal to be between 4 and 11",
                    turnsNeeded in 4..11
                )
            }
        }

        assertEquals(6 to 7, ChallengePointsCalculator.pointsRangeForDeck(ChallengeIntensity.SUAVE, 60))
        assertEquals(17 to 20, ChallengePointsCalculator.pointsRangeForDeck(ChallengeIntensity.PICANTE_18, 100))
        assertEquals(31 to 37, ChallengePointsCalculator.pointsRangeForDeck(ChallengeIntensity.PICANTE_18, 180))
    }

    @Test
    fun regionalCatalogResolvesGpsLocationsAndInterpolatesAll80CardsCleanly() {
        assertEquals(
            RegionalStyleId.QUITO,
            RegionalCatalog.resolveFromLocation(-0.1807, -78.4678, city = "Quito", countryCode = "EC", countryName = "Ecuador").profile.id
        )
        assertEquals(
            RegionalStyleId.GUAYAQUIL,
            RegionalCatalog.resolveFromLocation(-2.1709, -79.9223, city = "Guayaquil", countryCode = "EC", countryName = "Ecuador").profile.id
        )
        assertEquals(
            RegionalStyleId.COLOMBIA,
            RegionalCatalog.resolveFromLocation(6.2442, -75.5812, city = "Medellín", countryCode = "CO", countryName = "Colombia").profile.id
        )
        assertEquals(
            RegionalStyleId.MEXICO,
            RegionalCatalog.resolveFromLocation(19.4326, -99.1332, city = "Ciudad de México", countryCode = "MX", countryName = "México").profile.id
        )
        assertEquals(
            RegionalStyleId.PERU,
            RegionalCatalog.resolveFromLocation(-12.0464, -77.0428, city = "Lima", countryCode = "PE", countryName = "Perú").profile.id
        )
        assertEquals(
            RegionalStyleId.ARGENTINA,
            RegionalCatalog.resolveFromLocation(-34.6037, -58.3816, city = "Buenos Aires", countryCode = "AR", countryName = "Argentina").profile.id
        )
        assertEquals(
            RegionalStyleId.CHILE,
            RegionalCatalog.resolveFromLocation(-33.4489, -70.6693, city = "Santiago", countryCode = "CL", countryName = "Chile").profile.id
        )
        assertEquals(
            RegionalStyleId.ESPANA,
            RegionalCatalog.resolveFromLocation(40.4168, -3.7038, city = "Madrid", countryCode = "ES", countryName = "España").profile.id
        )
        assertEquals(
            RegionalStyleId.GLOBAL,
            RegionalCatalog.resolveFromLocation(48.8566, 2.3522, city = "Paris", countryCode = "FR", countryName = "France").profile.id
        )

        RegionalCatalog.allProfiles.forEach { profile ->
            assertEquals("Expected fixed Pacto Nocturno title in ${profile.id}", "Pacto Nocturno", profile.displayTitle)
            assertEquals("Expected fixed PACTO NOCTURNO short title in ${profile.id}", "PACTO NOCTURNO", profile.shortTitle)
            assertTrue("Expected styleBadge in ${profile.id}", profile.styleBadge.isNotBlank())
            assertTrue("Expected editionTag in ${profile.id}", profile.editionTag.isNotBlank())
            QuitoContentCatalog.challenges.forEach { card ->
                PlayerGender.entries.forEach { gender ->
                    val rendered = card.promptFor(gender, profile)
                    assertFalse("Unreplaced placeholder in ${card.id} for ${profile.id}: $rendered", "{" in rendered || "}" in rendered)
                    assertTrue(rendered.isNotBlank())
                }
            }
        }
        // Verify regional slang still adapts distinctly per country/city
        val mexico = RegionalCatalog.profileFor(RegionalStyleId.MEXICO)
        val colombia = RegionalCatalog.profileFor(RegionalStyleId.COLOMBIA)
        val argentina = RegionalCatalog.profileFor(RegionalStyleId.ARGENTINA)
        val quito = RegionalCatalog.profileFor(RegionalStyleId.QUITO)
        val espana = RegionalCatalog.profileFor(RegionalStyleId.ESPANA)
        assertTrue(mexico.partyWord != colombia.partyWord)
        assertTrue(argentina.friendTerm != quito.friendTerm)
        assertTrue(colombia.partyZone != mexico.partyZone)
        assertTrue(espana.drinkWordPlural != mexico.drinkWordPlural)
    }

    @Test
    fun githubUpdateCheckerDetectsUpdatesFromBranchGradleFallback() {
        val gradleSample = """
            versionCode = System.getenv("APP_VERSION_CODE")?.toIntOrNull() ?: 4
            versionName = System.getenv("APP_VERSION_NAME")?.takeIf { it.isNotBlank() } ?: "1.4"
        """.trimIndent()
        assertEquals("1.4", GitHubRepoSlugParser.extractVersionNameFromGradle(gradleSample))
        assertEquals(4, GitHubRepoSlugParser.extractVersionCodeFromGradle(gradleSample))
        assertEquals(7, GitHubRepoSlugParser.extractBuildNumber("Notas de prueba [build:7]"))
        assertEquals("franklin/Pacto-Nocturno", GitHubRepoSlugParser.normalize("franklin/Pacto Nocturno"))

        // End-to-end fallback when GitHub Releases/Tags return 404 and branch main has bumped versionName + Pacto-Nocturno.apk
        val server = ServerSocket(0)
        val serverThread = thread(start = true) {
            repeat(8) {
                runCatching {
                    server.accept().use { socket ->
                        val reader = BufferedReader(InputStreamReader(socket.getInputStream()))
                        val requestLine = reader.readLine().orEmpty()
                        while (true) {
                            val line = reader.readLine()
                            if (line.isNullOrEmpty()) break
                        }
                        val (status, body) = when {
                            "/app/build.gradle.kts" in requestLine -> "200 OK" to gradleSample
                            "/Pacto-Nocturno.apk" in requestLine -> "200 OK" to ""
                            else -> "404 Not Found" to """{"message":"Not Found"}"""
                        }
                        val out = socket.getOutputStream()
                        val bytes = body.toByteArray()
                        val headers = "HTTP/1.1 $status\r\nContent-Length: ${bytes.size}\r\nConnection: close\r\n\r\n"
                        out.write(headers.toByteArray())
                        if (!requestLine.startsWith("HEAD") && bytes.isNotEmpty()) {
                            out.write(bytes)
                        }
                        out.flush()
                    }
                }
            }
        }

        try {
            val baseUrl = "http://127.0.0.1:${server.localPort}"
            val localChecker = GitHubUpdateChecker(
                apiBaseUrl = baseUrl,
                rawBaseUrl = baseUrl,
                webBaseUrl = "https://github.com"
            )
            val fallbackRes = runBlocking {
                localChecker.checkLatestRelease(
                    rawRepoSlug = "franklin/Pacto-Nocturno",
                    currentVersionName = "1.3",
                    currentVersionCode = 3
                )
            } as? UpdateCheckResult.UpdateAvailable
            assertTrue("Expected UpdateAvailable from branch fallback, got $fallbackRes", fallbackRes != null)
            assertEquals("v1.4", fallbackRes!!.release.tagName)
            assertEquals("https://github.com/franklin/Pacto-Nocturno/raw/main/Pacto-Nocturno.apk", fallbackRes.release.apkDownloadUrl)
        } finally {
            runCatching { server.close() }
            serverThread.join(1500)
        }
    }

    @Test
    fun punishmentRouletteCatalogAndGeometryAreAccurate() {
        val options = PunishmentRouletteCatalog.options
        assertEquals(8, options.size)
        assertEquals(8, options.map { it.id }.toSet().size)

        RegionalCatalog.allProfiles.forEach { profile ->
            options.forEach { opt ->
                val title = opt.resolvedTitle(profile)
                val desc = opt.resolvedDescription(profile)
                assertTrue(opt.wheelShortLabel.isNotBlank())
                assertTrue(opt.wheelEmoji.isNotBlank())
                assertTrue(title.isNotBlank())
                assertTrue(desc.isNotBlank())
                assertFalse("Unreplaced placeholder in ${opt.id} title: $title", "{" in title || "}" in title)
                assertFalse("Unreplaced placeholder in ${opt.id} desc: $desc", "{" in desc || "}" in desc)
            }
        }

        val count = options.size
        var currentAngle = 17.5f
        for (targetIndex in 0 until count) {
            val cwTarget = PunishmentRouletteGeometry.computeTargetRotation(
                currentRotation = currentAngle,
                targetSliceIndex = targetIndex,
                sliceCount = count,
                clockwise = true,
                extraFullSpins = 5,
                subSliceFraction = 0.5f
            )
            assertTrue(cwTarget > currentAngle + 360f * 4f)
            assertEquals(
                "Clockwise landing index mismatch for target=$targetIndex",
                targetIndex,
                PunishmentRouletteGeometry.sliceIndexAtTopPointer(cwTarget, count)
            )

            val ccwTarget = PunishmentRouletteGeometry.computeTargetRotation(
                currentRotation = cwTarget,
                targetSliceIndex = targetIndex,
                sliceCount = count,
                clockwise = false,
                extraFullSpins = 4,
                subSliceFraction = 0.35f
            )
            assertTrue(ccwTarget < cwTarget - 360f * 3f)
            assertEquals(
                "Counter-clockwise landing index mismatch for target=$targetIndex",
                targetIndex,
                PunishmentRouletteGeometry.sliceIndexAtTopPointer(ccwTarget, count)
            )
            currentAngle = ccwTarget
        }
    }

    @Test
    fun picante18DeckMaintainsStrict5050ProbabilityAcrossRepeatedDraws() {
        PlayerGender.entries.forEach { gender ->
            val usedIds = mutableSetOf<String>()
            var questionCount = 0
            var dareCount = 0
            val totalDraws = 100
            for (step in 0 until totalDraws) {
                val roll = (step + 0.5) / totalDraws.toDouble()
                val drawn = ChallengeDeckSelector.pickChallenge(
                    intensity = ChallengeIntensity.PICANTE_18,
                    activeGender = gender,
                    allChallenges = QuitoContentCatalog.challenges,
                    usedCardIds = usedIds,
                    typeRoll = roll,
                    itemPicker = { it.firstOrNull() }
                )
                assertEquals(ChallengeIntensity.PICANTE_18, drawn.intensity)
                when (drawn.type) {
                    ChallengeType.PREGUNTA -> questionCount++
                    ChallengeType.RETO -> dareCount++
                }
            }
            assertEquals("Expected 50% questions for $gender", 50, questionCount)
            assertEquals("Expected 50% extreme dares for $gender", 50, dareCount)
        }
    }

    @Test
    fun couplesCatalogAndRouletteAreCompleteAndCoupleExclusive() {
        assertEquals(90, CouplesContentCatalog.challenges.size)
        assertEquals(90, CouplesContentCatalog.challenges.map { it.id }.toSet().size)

        ChallengeIntensity.entries.forEach { intensity ->
            val list = CouplesContentCatalog.challenges.filter { it.intensity == intensity }
            assertEquals("Expected 30 couples cards for $intensity", 30, list.size)
            assertEquals(15, list.count { it.type == ChallengeType.PREGUNTA })
            assertEquals(15, list.count { it.type == ChallengeType.RETO })

            // Verify equal representation across Universal, Pre-Pareja, and Pareja Estable
            CouplesCardScope.entries.forEach { scope ->
                val scoped = list.filter { it.couplesScope == scope }
                assertEquals("Expected 10 cards in $intensity for scope $scope", 10, scoped.size)
                assertEquals(5, scoped.count { it.type == ChallengeType.PREGUNTA })
                assertEquals(5, scoped.count { it.type == ChallengeType.RETO })
            }

            list.forEach { card ->
                assertFalse("Couples card ${card.id} should not require dice partner roll", card.requiresDiceRollPartner)
                val lowerPrompt = card.prompt.lowercase()
                assertFalse("Unexpected group wording in ${card.id}", "esta mesa" in lowerPrompt)
                assertFalse("Unexpected permiso wording in ${card.id}", "permiso previo" in lowerPrompt)
                assertFalse("Unexpected mutuo acuerdo wording in ${card.id}", "mutuo acuerdo" in lowerPrompt)
                assertFalse("Unexpected consentido wording in ${card.id}", "consentido" in lowerPrompt)

                RegionalCatalog.allProfiles.forEach { profile ->
                    PlayerGender.entries.forEach { gender ->
                        val rendered = card.promptFor(gender, profile, partnerName = "Valentina")
                        assertFalse("Unreplaced placeholder in ${card.id}: $rendered", "{" in rendered || "}" in rendered)
                        assertTrue(rendered.isNotBlank())
                    }
                }
            }
        }

        // Verify filtered pools per CouplesFocus remain balanced
        assertEquals(90, CouplesContentCatalog.challengesFor(CouplesFocus.MIXTO).size)
        assertEquals(60, CouplesContentCatalog.challengesFor(CouplesFocus.CONOCIENDOSE).size)
        assertEquals(60, CouplesContentCatalog.challengesFor(CouplesFocus.YA_PAREJA).size)
        CouplesFocus.entries.forEach { focus ->
            val filtered = CouplesContentCatalog.challengesFor(focus)
            val expectedPerIntensity = if (focus == CouplesFocus.MIXTO) 30 else 20
            ChallengeIntensity.entries.forEach { intensity ->
                val subset = filtered.filter { it.intensity == intensity }
                assertEquals(expectedPerIntensity, subset.size)
                assertEquals(expectedPerIntensity / 2, subset.count { it.type == ChallengeType.PREGUNTA })
                assertEquals(expectedPerIntensity / 2, subset.count { it.type == ChallengeType.RETO })
            }

            // Strict 50/50 check for Couples +18 deck in every CouplesFocus
            val usedCouples = mutableSetOf<String>()
            var qCount = 0
            var rCount = 0
            for (step in 0 until 60) {
                val roll = (step + 0.5) / 60.0
                val drawn = ChallengeDeckSelector.pickChallenge(
                    intensity = ChallengeIntensity.PICANTE_18,
                    activeGender = PlayerGender.FEMENINO,
                    allChallenges = filtered,
                    usedCardIds = usedCouples,
                    typeRoll = roll,
                    itemPicker = { it.firstOrNull() }
                )
                if (drawn.type == ChallengeType.PREGUNTA) qCount++ else rCount++
            }
            assertEquals("Expected 30 questions for $focus", 30, qCount)
            assertEquals("Expected 30 dares for $focus", 30, rCount)
        }

        val couplesRoulette = PunishmentRouletteCatalog.optionsFor(GameMode.PAREJAS)
        assertEquals(8, couplesRoulette.size)
        assertEquals(8, couplesRoulette.map { it.id }.toSet().size)
        RegionalCatalog.allProfiles.forEach { profile ->
            couplesRoulette.forEach { opt ->
                val title = opt.resolvedTitle(profile, partnerName = "Mateo")
                val desc = opt.resolvedDescription(profile, partnerName = "Mateo")
                assertFalse("Unreplaced placeholder in couples roulette ${opt.id} title", "{" in title || "}" in title)
                assertFalse("Unreplaced placeholder in couples roulette ${opt.id} desc", "{" in desc || "}" in desc)
                assertTrue(title.isNotBlank() && desc.isNotBlank())
            }
        }
    }

    @Test
    fun nocturnalAudioSynthesizerGeneratesDistinctBoundedWaveformsForAllDiceAndCardActions() {
        val waveforms = linkedMapOf(
            "dice_start_table" to NocturnalAudioSynthesizer.synthesizeMysticDiceStart(isPartnerDice = false),
            "dice_start_partner" to NocturnalAudioSynthesizer.synthesizeMysticDiceStart(isPartnerDice = true),
            "dice_tick_0" to NocturnalAudioSynthesizer.synthesizeMysticDiceTick(stepSeed = 0, isPartnerDice = false),
            "dice_tick_partner" to NocturnalAudioSynthesizer.synthesizeMysticDiceTick(stepSeed = 2, isPartnerDice = true),
            "dice_land_single" to NocturnalAudioSynthesizer.synthesizeMysticDiceLand(isPartnerDice = false, allPlayersReady = false),
            "dice_land_all_ready" to NocturnalAudioSynthesizer.synthesizeMysticDiceLand(isPartnerDice = false, allPlayersReady = true),
            "dice_land_partner" to NocturnalAudioSynthesizer.synthesizeMysticDiceLand(isPartnerDice = true, allPlayersReady = true),
            "dice_cleared" to NocturnalAudioSynthesizer.synthesizeDiceCleared(),
            "shuffle_suave" to NocturnalAudioSynthesizer.synthesizeDeckShuffle(ChallengeIntensity.SUAVE, isCouplesMode = false),
            "shuffle_intermedio" to NocturnalAudioSynthesizer.synthesizeDeckShuffle(ChallengeIntensity.INTERMEDIO, isCouplesMode = false),
            "shuffle_picante" to NocturnalAudioSynthesizer.synthesizeDeckShuffle(ChallengeIntensity.PICANTE_18, isCouplesMode = false),
            "shuffle_parejas" to NocturnalAudioSynthesizer.synthesizeDeckShuffle(ChallengeIntensity.SUAVE, isCouplesMode = true),
            "reveal_suave_q" to NocturnalAudioSynthesizer.synthesizeMysticMildReveal(isDare = false, isCouplesMode = false),
            "reveal_suave_r" to NocturnalAudioSynthesizer.synthesizeMysticMildReveal(isDare = true, isCouplesMode = false),
            "reveal_inter_r" to NocturnalAudioSynthesizer.synthesizeMysticIntermediateReveal(isDare = true, isCouplesMode = false),
            "reveal_18_q" to NocturnalAudioSynthesizer.synthesizeExtreme18QuestionSting(isCouplesMode = false),
            "reveal_18_r" to NocturnalAudioSynthesizer.synthesizeExtreme18Sting(),
            "devil_laugh" to NocturnalAudioSynthesizer.synthesizeDevilLaugh(),
            "partner_bond" to NocturnalAudioSynthesizer.synthesizePartnerBond(),
            "card_complete_18" to NocturnalAudioSynthesizer.synthesizeSuccessArpeggio(ChallengeIntensity.PICANTE_18, isCouplesMode = false),
            "shots_taken" to NocturnalAudioSynthesizer.synthesizeShotsThud(shotsCount = 3),
            "turn_skipped" to NocturnalAudioSynthesizer.synthesizeTurnSkipped(),
            "roulette_open" to NocturnalAudioSynthesizer.synthesizeRouletteOpen(),
            "roulette_tick" to NocturnalAudioSynthesizer.synthesizeRouletteTick(),
            "roulette_land" to NocturnalAudioSynthesizer.synthesizePunishmentLanded(),
            "victory" to NocturnalAudioSynthesizer.synthesizeVictoryFanfare(),
            "menu_tap" to NocturnalAudioSynthesizer.synthesizeMenuTap()
        )

        waveforms.forEach { (name, samples) ->
            assertTrue("Expected non-empty PCM buffer for $name", samples.size >= 800)
            val peak = samples.maxOf { kotlin.math.abs(it.toInt()) }
            assertTrue("Expected audible peak for $name, got $peak", peak in 1200..Short.MAX_VALUE.toInt())
        }

        // Verify card reveal and dice phases produce genuinely distinct acoustic signatures
        assertFalse(waveforms.getValue("reveal_18_q").contentEquals(waveforms.getValue("reveal_inter_r")))
        assertFalse(waveforms.getValue("reveal_18_r").contentEquals(waveforms.getValue("reveal_18_q")))
        assertFalse(waveforms.getValue("dice_land_partner").contentEquals(waveforms.getValue("dice_land_single")))
        assertFalse(waveforms.getValue("shuffle_picante").contentEquals(waveforms.getValue("shuffle_suave")))
    }
}
