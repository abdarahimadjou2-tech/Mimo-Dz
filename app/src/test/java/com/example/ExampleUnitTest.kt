package com.example

import com.example.data.CommunityGeneralPostsSeedData
import com.example.data.CommunityPostsSeedData
import com.example.data.CommunitySeedPersonas
import com.example.data.CommunitySeeder
import com.example.focus.StudyFocusManager
import com.example.focus.StudyFocusState
import com.example.model.AdPlacement
import com.example.model.AdSettings
import com.example.model.AdminRoleRecord
import com.example.model.AlgerianData
import com.example.model.Post
import com.example.model.SponsoredAd
import com.example.model.SupervisorActivityLog
import com.example.teacher.BacMathCurriculum
import com.example.teacher.BacStream
import com.example.teacher.BacSubject
import com.example.util.DeviceIdentityHelper
import com.example.util.ImageCompressionPreset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun wilayas_containsAll58InOrder() {
        assertEquals(58, AlgerianData.wilayas.size)
        assertEquals("01 أدرار", AlgerianData.wilayas.first().displayName)
        assertEquals("58 المنيعة", AlgerianData.wilayas.last().displayName)
        assertEquals((1..58).toList(), AlgerianData.wilayas.map { it.code })
    }

    @Test
    fun streams_hiddenForMiddleSchool_andShownForSecondary() {
        listOf("1AM", "2AM", "3AM", "4AM").forEach { level ->
            assertTrue(AlgerianData.streamsForLevel(level).isEmpty())
        }
        assertEquals(2, AlgerianData.streamsForLevel("1AS").size)
        assertEquals(6, AlgerianData.streamsForLevel("2AS").size)
        assertEquals(6, AlgerianData.streamsForLevel("3AS").size)
    }

    @Test
    fun cohortKey_mapsCorrectly() {
        assertEquals("3AS_SCI", AlgerianData.cohortKeyForStudent("3AS", "علوم تجريبية"))
        assertEquals("1AS_LIT", AlgerianData.cohortKeyForStudent("1AS", "جذع مشترك آداب"))
        assertEquals("4AM", AlgerianData.cohortKeyForStudent("4AM", ""))
        assertEquals("GENERAL", AlgerianData.GENERAL_COHORT_KEY)
        assertTrue(AlgerianData.cohortLabel(AlgerianData.GENERAL_COHORT_KEY).contains("العامة"))
    }

    @Test
    fun post_allImages_handlesLegacyAndMultiImages() {
        val emptyPost = Post(id = "p0")
        assertTrue(emptyPost.allImages().isEmpty())

        val singleLegacy = Post(id = "p1", imageBase64 = "imgA")
        assertEquals(listOf("imgA"), singleLegacy.allImages())

        val multiWithPrimary = Post(
            id = "p2",
            imageBase64 = "imgA",
            imageListBase64 = listOf("imgA", "imgB", "imgC", "imgD")
        )
        assertEquals(listOf("imgA", "imgB", "imgC", "imgD"), multiWithPrimary.allImages())

        val multiOnlyList = Post(
            id = "p3",
            imageBase64 = "",
            imageListBase64 = listOf("imgX", "imgY")
        )
        assertEquals(listOf("imgX", "imgY"), multiOnlyList.allImages())
    }

    @Test
    fun sponsoredAd_placementsAndOptionalUrl_workCorrectly() {
        val displayOnlyAll = SponsoredAd(
            title = "حملة تعليمية",
            description = "عرض مباشر",
            advertiserName = "MIMO",
            targetUrl = "",
            placement = AdPlacement.ALL.name
        )
        assertFalse(displayOnlyAll.hasTargetUrl)
        assertTrue(displayOnlyAll.supportsPlacement(AdPlacement.FEED_NATIVE))
        assertTrue(displayOnlyAll.supportsPlacement(AdPlacement.BOTTOM_BANNER))
        assertTrue(displayOnlyAll.supportsPlacement(AdPlacement.INTERSTITIAL))

        val interstitialWithUrl = SponsoredAd(
            title = "دورة",
            description = "وصف",
            advertiserName = "أكاديمية",
            targetUrl = "https://example.com",
            placement = AdPlacement.INTERSTITIAL.name
        )
        assertTrue(interstitialWithUrl.hasTargetUrl)
        assertTrue(interstitialWithUrl.supportsPlacement(AdPlacement.INTERSTITIAL))
        assertFalse(interstitialWithUrl.supportsPlacement(AdPlacement.BOTTOM_BANNER))

        val settings = AdSettings()
        assertTrue(settings.interstitialEnabled)
        assertTrue(settings.interstitialCooldownSeconds >= 5L)
        assertTrue(settings.bannerRotateSeconds >= 3L)
        assertTrue(settings.admobEnabled)
        assertTrue(settings.admobBannerEnabled)
        assertTrue(settings.admobInterstitialEnabled)
        assertTrue(settings.admobNativeEnabled)
        assertEquals("ca-app-pub-7577161318472863/6617170695", AdSettings.DEFAULT_ADMOB_BANNER_UNIT_ID)
        assertEquals("ca-app-pub-7577161318472863/2540701020", AdSettings.DEFAULT_ADMOB_INTERSTITIAL_UNIT_ID)
        assertEquals("ca-app-pub-7577161318472863/8698915260", AdSettings.DEFAULT_ADMOB_NATIVE_UNIT_ID)
        assertEquals(AdSettings.DEFAULT_ADMOB_BANNER_UNIT_ID, settings.effectiveBannerUnitId())
        assertEquals(AdSettings.DEFAULT_ADMOB_INTERSTITIAL_UNIT_ID, settings.effectiveInterstitialUnitId())
        assertEquals(AdSettings.DEFAULT_ADMOB_NATIVE_UNIT_ID, settings.effectiveNativeUnitId())

        val invalidIdSettings = AdSettings(
            admobBannerUnitId = "invalid-id",
            admobInterstitialUnitId = "",
            admobNativeUnitId = "bad"
        )
        assertFalse(AdSettings.isValidAdMobUnitId("invalid-id"))
        assertTrue(AdSettings.isValidAdMobUnitId("ca-app-pub-7577161318472863/8698915260"))
        assertEquals(AdSettings.DEFAULT_ADMOB_BANNER_UNIT_ID, invalidIdSettings.effectiveBannerUnitId())
        assertEquals(AdSettings.DEFAULT_ADMOB_INTERSTITIAL_UNIT_ID, invalidIdSettings.effectiveInterstitialUnitId())
        assertEquals(AdSettings.DEFAULT_ADMOB_NATIVE_UNIT_ID, invalidIdSettings.effectiveNativeUnitId())
    }

    @Test
    fun compressionPresets_andSupervisorModels_haveExpectedDefaults() {
        assertTrue(ImageCompressionPreset.BALANCED.maxDimension > ImageCompressionPreset.HIGH_SAVING.maxDimension)
        assertTrue(ImageCompressionPreset.BALANCED.targetBytes > ImageCompressionPreset.HIGH_SAVING.targetBytes)
        assertTrue(ImageCompressionPreset.MULTI_LIGHT.targetBytes < ImageCompressionPreset.HIGH_SAVING.targetBytes)
        assertTrue(ImageCompressionPreset.MULTI_LIGHT.maxDimension <= ImageCompressionPreset.BALANCED.maxDimension)
        val sup = AdminRoleRecord(uid = "u1", fullName = "مشرف تجريبي", active = true)
        assertTrue(sup.active)
        val log = SupervisorActivityLog(actorUid = "u1", actionType = "تعليق حساب")
        assertEquals("SUPERVISOR", log.actorRole)
    }

    @Test
    fun adSettings_upgradeLegacySettings_replacesOldTestIdsAutomatically() {
        val legacyDoc = AdSettings(
            interstitialCooldownSeconds = 45L,
            bannerRotateSeconds = 12L,
            admobEnabled = false,
            admobBannerEnabled = false,
            admobInterstitialEnabled = false,
            admobNativeEnabled = false,
            admobBannerUnitId = AdSettings.TEST_ADMOB_BANNER_UNIT_ID,
            admobInterstitialUnitId = AdSettings.TEST_ADMOB_INTERSTITIAL_UNIT_ID,
            admobNativeUnitId = ""
        )
        val upgradedLegacy = AdSettings.upgradeLegacySettings(legacyDoc, hasNativeField = false)
        assertTrue(upgradedLegacy.admobEnabled)
        assertTrue(upgradedLegacy.admobBannerEnabled)
        assertTrue(upgradedLegacy.admobInterstitialEnabled)
        assertTrue(upgradedLegacy.admobNativeEnabled)
        assertEquals(AdSettings.DEFAULT_ADMOB_BANNER_UNIT_ID, upgradedLegacy.admobBannerUnitId)
        assertEquals(AdSettings.DEFAULT_ADMOB_INTERSTITIAL_UNIT_ID, upgradedLegacy.admobInterstitialUnitId)
        assertEquals(AdSettings.DEFAULT_ADMOB_NATIVE_UNIT_ID, upgradedLegacy.admobNativeUnitId)
        assertEquals(45L, upgradedLegacy.interstitialCooldownSeconds)
        assertEquals(12L, upgradedLegacy.bannerRotateSeconds)

        val explicitV2TestOverride = AdSettings(
            admobEnabled = true,
            admobBannerUnitId = AdSettings.TEST_ADMOB_BANNER_UNIT_ID,
            admobInterstitialUnitId = AdSettings.TEST_ADMOB_INTERSTITIAL_UNIT_ID,
            admobNativeUnitId = ""
        )
        val normalizedV2 = AdSettings.upgradeLegacySettings(explicitV2TestOverride, hasNativeField = true)
        assertEquals(AdSettings.TEST_ADMOB_BANNER_UNIT_ID, normalizedV2.admobBannerUnitId)
        assertEquals(AdSettings.TEST_ADMOB_INTERSTITIAL_UNIT_ID, normalizedV2.admobInterstitialUnitId)
        assertEquals(AdSettings.DEFAULT_ADMOB_NATIVE_UNIT_ID, normalizedV2.admobNativeUnitId)
    }

    @Test
    fun communitySeedData_coversGeneralFeedAllCohortsWilayasAndPaginatedChats() {
        val validIdRegex = Regex("^[a-zA-Z0-9_\\-]+$")
        val allCohortIds = AlgerianData.allChatCohorts.map { it.id }.toSet()

        assertEquals(42, CommunitySeedPersonas.personas.size)
        assertEquals(42, CommunitySeedPersonas.personas.map { it.uid }.toSet().size)
        assertEquals(42, CommunitySeedPersonas.personas.map { it.shortId }.toSet().size)
        CommunitySeedPersonas.personas.forEach { persona ->
            assertTrue(persona.uid.startsWith("dz_comm_"))
            assertTrue(validIdRegex.matches(persona.uid))
            assertTrue(validIdRegex.matches(persona.shortId))
            assertTrue(persona.wilayaCode in 1..58)
        }

        val allPosts = CommunitySeeder.allSeedPosts
        assertEquals(151, allPosts.size)
        assertEquals(151, allPosts.map { it.id }.toSet().size)

        val generalPosts = allPosts.filter { it.cohortKey == AlgerianData.GENERAL_COHORT_KEY }
        assertEquals(30, generalPosts.size)

        val cohortPostKeys = allPosts.map { it.cohortKey }.toSet()
        assertTrue(cohortPostKeys.containsAll(allCohortIds))
        assertTrue(AlgerianData.GENERAL_COHORT_KEY in cohortPostKeys)
        assertEquals((1..58).toSet(), allPosts.map { it.wilayaCode }.toSet())

        // Verify v1 60 posts stayed untouched in ID/wilaya coverage
        assertEquals(60, CommunityPostsSeedData.posts.size)
        assertEquals((1..58).toSet(), CommunityPostsSeedData.posts.map { it.wilayaCode }.toSet())

        allPosts.forEach { post ->
            assertTrue(post.id.startsWith("dz_post_"))
            assertTrue(validIdRegex.matches(post.id))
            assertTrue(post.authorUid in CommunitySeedPersonas.byUid)
            assertTrue(post.comment1AuthorUid in CommunitySeedPersonas.byUid)
            assertTrue(post.comment2AuthorUid in CommunitySeedPersonas.byUid)
            val c3 = if (post.comment3Text.isNotBlank()) {
                post.comment3AuthorUid to post.comment3Text
            } else {
                CommunityGeneralPostsSeedData.legacyThirdComment(post.id)
            }
            assertTrue("Missing 3rd comment for ${post.id}", c3 != null)
            assertTrue(c3!!.first in CommunitySeedPersonas.byUid)
            assertTrue(c3.second.isNotBlank())
            assertTrue(post.likesCount > 0L)
            assertTrue(post.content.length in 1..4000)
        }

        val cohortMessages = CommunitySeeder.allCohortMessages
        assertEquals(18 * 22, cohortMessages.size)
        assertEquals(cohortMessages.size, cohortMessages.map { it.id }.toSet().size)
        assertEquals(allCohortIds, cohortMessages.map { it.cohortId }.toSet())
        allCohortIds.forEach { cid ->
            assertTrue("Cohort $cid should exceed initial 20-message page",
                cohortMessages.count { it.cohortId == cid } >= 21)
        }

        val teacherMessages = CommunitySeeder.allTeacherGroupMessages
        assertEquals(AlgerianData.subjects.size * 2 * 21, teacherMessages.size)
        assertEquals(teacherMessages.size, teacherMessages.map { it.id }.toSet().size)
        val expectedTeacherGroups = AlgerianData.subjects.flatMap { s ->
            listOf(
                "TG_${AlgerianData.subjectAsciiCode(s)}_CEM",
                "TG_${AlgerianData.subjectAsciiCode(s)}_SEC"
            )
        }.toSet()
        assertEquals(expectedTeacherGroups, teacherMessages.map { it.cohortId }.toSet())

        (cohortMessages + teacherMessages).forEach { msg ->
            assertTrue(validIdRegex.matches(msg.id))
            assertTrue(validIdRegex.matches(msg.cohortId))
            assertTrue(msg.authorUid in CommunitySeedPersonas.byUid)
            assertTrue(msg.content.length in 1..1500)
        }
    }

    @Test
    fun deviceIdentityHelper_hashDeviceId_isDeterministicAlphanumericAndUnique() {
        val idRegex = Regex("^[a-f0-9]{64}$")
        val h1a = DeviceIdentityHelper.hashDeviceId("device-android-id-alpha-123")
        val h1b = DeviceIdentityHelper.hashDeviceId("device-android-id-alpha-123")
        val h2 = DeviceIdentityHelper.hashDeviceId("device-android-id-beta-456")

        assertEquals(h1a, h1b)
        assertNotEquals(h1a, h2)
        assertTrue(idRegex.matches(h1a))
        assertTrue(idRegex.matches(h2))
    }

    @Test
    fun studyFocus_evaluateBlockDecision_protectsAllowedAndSafetyApps() {
        val ownPkg = "com.mimodz.app"
        val allowed = setOf(ownPkg, "com.google.android.calculator")
        val systemSafe = setOf("com.google.android.apps.nexuslauncher", "com.google.android.inputmethod.latin")

        // Own app & whitelisted study app must never be blocked
        assertFalse(StudyFocusManager.evaluateBlockDecision(ownPkg, ownPkg, allowed, systemSafe))
        assertFalse(StudyFocusManager.evaluateBlockDecision("com.google.android.calculator", ownPkg, allowed, systemSafe))

        // Safety essentials (dialer, settings, launcher, keyboard) must never be blocked
        assertFalse(StudyFocusManager.evaluateBlockDecision("com.android.settings", ownPkg, allowed, systemSafe))
        assertFalse(StudyFocusManager.evaluateBlockDecision("com.google.android.dialer", ownPkg, allowed, systemSafe))
        assertFalse(StudyFocusManager.evaluateBlockDecision("com.google.android.apps.nexuslauncher", ownPkg, allowed, systemSafe))

        // Distracting non-whitelisted apps must be blocked
        assertTrue(StudyFocusManager.evaluateBlockDecision("com.instagram.android", ownPkg, allowed, systemSafe))
        assertTrue(StudyFocusManager.evaluateBlockDecision("com.zhiliaoapp.musically", ownPkg, allowed, systemSafe))

        // Timer state expiry check
        val runningState = StudyFocusState(isActive = true, endAtMs = 10_000L, durationMinutes = 25)
        assertTrue(runningState.isCurrentlyRunning(nowMs = 5_000L))
        assertEquals(5_000L, runningState.remainingMillis(nowMs = 5_000L))
        assertFalse(runningState.isCurrentlyRunning(nowMs = 10_000L))
        assertEquals(0L, runningState.remainingMillis(nowMs = 10_000L))
    }

    @Test
    fun mimoTeacher_bacMathCurriculum_isCompleteAndConsistent() {
        val units = BacMathCurriculum.mathUnits
        assertEquals(10, units.size)
        assertEquals(10, units.map { it.id }.toSet().size)

        val lessonIds = units.flatMap { it.lessons }.map { it.id }
        val exerciseIds = units.flatMap { it.exercises }.map { it.id }
        val quizIds = units.flatMap { it.quizzes }.map { it.id }
        val formulaIds = units.flatMap { it.formulas }.map { it.id }

        assertEquals("Duplicate lesson IDs", lessonIds.size, lessonIds.toSet().size)
        assertEquals("Duplicate exercise IDs", exerciseIds.size, exerciseIds.toSet().size)
        assertEquals("Duplicate quiz IDs", quizIds.size, quizIds.toSet().size)
        assertEquals("Duplicate formula IDs", formulaIds.size, formulaIds.toSet().size)

        val global = BacMathCurriculum.subjectGlobalStats(BacSubject.MATH)
        assertTrue("Expected >= 50 lessons, got ${global.lessonCount}", global.lessonCount >= 50)
        assertTrue("Expected >= 100 exercises, got ${global.exerciseCount}", global.exerciseCount >= 100)
        assertTrue("Expected >= 200 quizzes, got ${global.quizCount}", global.quizCount >= 200)
        assertTrue("Expected >= 90 formulas, got ${global.formulaCount}", global.formulaCount >= 90)

        // Check bounds for all lesson mini checks
        units.flatMap { it.lessons }.forEach { step ->
            if (step.checkOptions.isNotEmpty()) {
                assertTrue(
                    "Invalid checkCorrectIndex for ${step.id}",
                    step.checkCorrectIndex in step.checkOptions.indices
                )
            }
        }

        // Check bounds for all quizzes
        units.flatMap { it.quizzes }.forEach { q ->
            assertTrue("Too few options for ${q.id}", q.options.size >= 2)
            assertTrue("Invalid correctIndex for ${q.id}", q.correctIndex in q.options.indices)
            assertTrue("Blank explanation for ${q.id}", q.explanation.isNotBlank())
        }

        // Every BAC stream must have rich curriculum, daily quiz, and next lesson
        BacStream.entries.forEach { stream ->
            val stats = BacMathCurriculum.statsFor(stream)
            assertTrue("Too few units for $stream: ${stats.unitCount}", stats.unitCount >= 4)
            assertTrue("Too few lessons for $stream: ${stats.lessonCount}", stats.lessonCount >= 20)
            assertTrue("Too few exercises for $stream: ${stats.exerciseCount}", stats.exerciseCount >= 25)
            assertTrue("Too few quizzes for $stream: ${stats.quizCount}", stats.quizCount >= 60)
            assertTrue("Too few formulas for $stream: ${stats.formulaCount}", stats.formulaCount >= 25)
            assertTrue("No daily quiz for $stream", BacMathCurriculum.dailyQuizFor(stream) != null)
            assertTrue("No next lesson for $stream", BacMathCurriculum.nextRecommendedLesson(stream, emptySet()) != null)
            assertTrue("Blueprint missing for $stream", stream.examBlueprintAr.isNotBlank())
        }

        // Mistake review lookup check
        val wrongSample = BacMathCurriculum.wrongQuizzesFor(BacStream.GEST, setOf("gf_q1", "gf_q5"))
        assertEquals(2, wrongSample.size)

        // Search smoke check
        assertTrue(BacMathCurriculum.searchAll("موافر", BacStream.SCI).units.isNotEmpty())
        assertTrue(BacMathCurriculum.searchAll("الموافقات", BacStream.PHILO).units.isNotEmpty())
        assertTrue(BacMathCurriculum.searchAll("المرونة", BacStream.GEST).units.isNotEmpty())
        assertTrue(BacMathCurriculum.searchAll("المميز", BacStream.LANG).units.isNotEmpty())
    }

    @Test
    fun mimoTeacher_histGeoCurriculum_isCompleteAndConsistent() {
        val histUnits = BacMathCurriculum.historyUnits
        val geoUnits = BacMathCurriculum.geographyUnits
        assertEquals(5, histUnits.size)
        assertEquals(5, geoUnits.size)
        assertTrue(histUnits.all { it.subject == BacSubject.HISTORY })
        assertTrue(geoUnits.all { it.subject == BacSubject.GEOGRAPHY })

        val hgUnits = histUnits + geoUnits
        assertEquals(10, hgUnits.size)

        val allUnits = BacMathCurriculum.allUnits
        assertEquals(62, allUnits.size)
        assertEquals("Duplicate unit IDs across all 13 subjects", 62, allUnits.map { it.id }.toSet().size)
        assertEquals(13, BacSubject.entries.size)
        BacSubject.entries.forEach { subj ->
            val subjUnits = BacMathCurriculum.allUnitsFor(subj)
            assertTrue("Subject $subj must have units", subjUnits.isNotEmpty())
            assertTrue("Subject $subj must have all units matching subject", subjUnits.all { it.subject == subj })
            val stats = BacMathCurriculum.subjectGlobalStats(subj)
            assertTrue("Subject $subj missing lessons (${stats.lessonCount})", stats.lessonCount >= 3)
            assertTrue("Subject $subj missing exercises (${stats.exerciseCount})", stats.exerciseCount >= 2)
            assertTrue("Subject $subj missing quizzes (${stats.quizCount})", stats.quizCount >= 3)
            assertTrue("Subject $subj missing formulas (${stats.formulaCount})", stats.formulaCount >= 3)
            subjUnits.flatMap { it.lessons }.forEach { step ->
                if (step.checkOptions.isNotEmpty()) {
                    assertTrue("Invalid checkCorrectIndex for ${step.id}", step.checkCorrectIndex in step.checkOptions.indices)
                }
            }
            subjUnits.flatMap { it.quizzes }.forEach { q ->
                assertTrue("Too few options for ${q.id}", q.options.size >= 2)
                assertTrue("Invalid correctIndex for ${q.id}", q.correctIndex in q.options.indices)
                assertTrue("Blank explanation for ${q.id}", q.explanation.isNotBlank())
            }
            BacStream.entries.forEach { st ->
                assertTrue("No daily quiz for $subj / $st", BacMathCurriculum.dailyQuizFor(subj, st) != null)
                assertTrue("No next lesson for $subj / $st", BacMathCurriculum.nextRecommendedLesson(subj, st, emptySet()) != null)
            }
        }

        val allLessonIds = allUnits.flatMap { it.lessons }.map { it.id }
        val allExerciseIds = allUnits.flatMap { it.exercises }.map { it.id }
        val allQuizIds = allUnits.flatMap { it.quizzes }.map { it.id }
        val allFormulaIds = allUnits.flatMap { it.formulas }.map { it.id }

        assertEquals("Duplicate lesson IDs across subjects", allLessonIds.size, allLessonIds.toSet().size)
        assertEquals("Duplicate exercise IDs across subjects", allExerciseIds.size, allExerciseIds.toSet().size)
        assertEquals("Duplicate quiz IDs across subjects", allQuizIds.size, allQuizIds.toSet().size)
        assertEquals("Duplicate formula IDs across subjects", allFormulaIds.size, allFormulaIds.toSet().size)

        val histStats = BacMathCurriculum.subjectGlobalStats(BacSubject.HISTORY)
        val geoStats = BacMathCurriculum.subjectGlobalStats(BacSubject.GEOGRAPHY)
        assertTrue("Expected >= 20 History lessons, got ${histStats.lessonCount}", histStats.lessonCount >= 20)
        assertTrue("Expected >= 20 Geography lessons, got ${geoStats.lessonCount}", geoStats.lessonCount >= 20)
        assertTrue("Expected >= 100 total Hist+Geo quizzes", histStats.quizCount + geoStats.quizCount >= 100)
        assertTrue("Expected >= 70 total Hist+Geo formulas", histStats.formulaCount + geoStats.formulaCount >= 70)

        hgUnits.flatMap { it.lessons }.forEach { step ->
            if (step.checkOptions.isNotEmpty()) {
                assertTrue("Invalid checkCorrectIndex for ${step.id}", step.checkCorrectIndex in step.checkOptions.indices)
            }
        }
        hgUnits.flatMap { it.quizzes }.forEach { q ->
            assertTrue("Too few options for ${q.id}", q.options.size >= 2)
            assertTrue("Invalid correctIndex for ${q.id}", q.correctIndex in q.options.indices)
            assertTrue("Blank explanation for ${q.id}", q.explanation.isNotBlank())
        }

        // Stream coefficients & blueprints for History & Geography separately
        listOf(BacSubject.HISTORY, BacSubject.GEOGRAPHY).forEach { subj ->
            assertEquals(4, BacStream.PHILO.coefficientFor(subj))
            assertEquals(4, BacStream.GEST.coefficientFor(subj))
            assertEquals(2, BacStream.SCI.coefficientFor(subj))
            assertEquals(2, BacStream.MATH.coefficientFor(subj))
            BacStream.entries.forEach { stream ->
                val stats = BacMathCurriculum.statsFor(subj, stream)
                assertEquals(5, stats.unitCount)
                assertTrue(BacMathCurriculum.dailyQuizFor(subj, stream) != null)
                assertTrue(BacMathCurriculum.nextRecommendedLesson(subj, stream, emptySet()) != null)
                assertTrue(stream.examBlueprintFor(subj).isNotBlank())
                assertTrue(stream.coachTipFor(subj).isNotBlank())
            }
        }

        // Arabic diacritics-insensitive search checks for separated History & Geography
        assertTrue(BacMathCurriculum.searchAll("الصومام", BacSubject.HISTORY, BacStream.SCI).units.isNotEmpty())
        assertTrue(BacMathCurriculum.searchAll("الباردة", BacSubject.HISTORY, BacStream.PHILO).units.isNotEmpty())
        assertTrue(BacMathCurriculum.searchAll("فلسطين", BacSubject.HISTORY, BacStream.SCI).units.isNotEmpty())
        assertTrue(BacMathCurriculum.searchAll("أوسلو", BacSubject.HISTORY, BacStream.PHILO).formulas.isNotEmpty())
        assertTrue(BacMathCurriculum.searchAll("بترول", BacSubject.GEOGRAPHY, BacStream.GEST).formulas.isNotEmpty())
        assertTrue(BacMathCurriculum.searchAll("البرازيل", BacSubject.GEOGRAPHY, BacStream.LANG).units.isNotEmpty())
        assertTrue(BacMathCurriculum.searchAll("هرمز", BacSubject.GEOGRAPHY, BacStream.SCI).formulas.isNotEmpty())
        assertTrue(BacMathCurriculum.searchAll("ماستريخت", BacSubject.GEOGRAPHY, BacStream.GEST).formulas.isNotEmpty())
    }

    @Test
    fun mimoPaperMath_andCoachEngine_workProperly() {
        // Test paper math splitting on independent pipe-separated formulas (not absolute value bars)
        val split = com.example.ui.screens.mimo_teacher.splitIndependentFormulas("f(x) = |x - 1|  |  g(x) = (x+1)/x")
        assertEquals(2, split.size)
        assertTrue(split[0].contains("|x - 1|"))

        // Test fraction, limit, radical, power, and subscript AST nodes
        val fracNodes = com.example.ui.screens.mimo_teacher.parsePaperMath("Z = (1 + i√3) / (1 + i)")
        assertTrue(fracNodes.any { it is com.example.ui.screens.mimo_teacher.PaperMathNode.Fraction })

        val limNodes = com.example.ui.screens.mimo_teacher.parsePaperMath("lim(x→0) (eˣ - 1)/x = 1")
        assertTrue(limNodes.any { it is com.example.ui.screens.mimo_teacher.PaperMathNode.Limit })
        assertTrue(limNodes.any { it is com.example.ui.screens.mimo_teacher.PaperMathNode.Fraction })

        val subNodes = com.example.ui.screens.mimo_teacher.parsePaperMath("z_A = 1 + i")
        assertTrue(subNodes.any { it is com.example.ui.screens.mimo_teacher.PaperMathNode.Subscript })

        val powNodes = com.example.ui.screens.mimo_teacher.parsePaperMath("e^(2x)")
        assertTrue(powNodes.any { it is com.example.ui.screens.mimo_teacher.PaperMathNode.Power })

        val intNodes = com.example.ui.screens.mimo_teacher.parsePaperMath("∫_0^1 x dx")
        assertTrue(intNodes.any { it is com.example.ui.screens.mimo_teacher.PaperMathNode.Integral })

        // Mixed unicode subscript + explicit caret superscript on integral: ∫₀^(π/2)
        val mixedInt = com.example.ui.screens.mimo_teacher.parsePaperMath("∫₀^(π/2) cos²(x) dx")
        val intNode = mixedInt.firstOrNull { it is com.example.ui.screens.mimo_teacher.PaperMathNode.Integral }
            as? com.example.ui.screens.mimo_teacher.PaperMathNode.Integral
        assertTrue("Expected Integral node", intNode != null)
        assertTrue("Expected non-empty lower bound", intNode!!.lower.isNotEmpty())
        assertTrue("Expected Fraction upper bound π/2", intNode.upper.any { it is com.example.ui.screens.mimo_teacher.PaperMathNode.Fraction })

        // Vector arrow notation: AB⃗ and u⃗
        val vecNodes = com.example.ui.screens.mimo_teacher.parsePaperMath("(AB⃗, AC⃗) = π/2")
        assertTrue(vecNodes.any { it is com.example.ui.screens.mimo_teacher.PaperMathNode.Fraction })
        val groupInner = (vecNodes.firstOrNull { it is com.example.ui.screens.mimo_teacher.PaperMathNode.Group }
            as? com.example.ui.screens.mimo_teacher.PaperMathNode.Group)?.inner.orEmpty()
        assertTrue(groupInner.count { it is com.example.ui.screens.mimo_teacher.PaperMathNode.Vector } == 2)

        // Bracketed fraction & shorthand limit & dot multiplication normalized to ×
        val bracketFrac = com.example.ui.screens.mimo_teacher.parsePaperMath("[(x²+4x − x²) / (√(x²+4x) + x)]")
        val outerBracket = bracketFrac.firstOrNull { it is com.example.ui.screens.mimo_teacher.PaperMathNode.Group }
            as? com.example.ui.screens.mimo_teacher.PaperMathNode.Group
        assertTrue(outerBracket != null && outerBracket.inner.any { it is com.example.ui.screens.mimo_teacher.PaperMathNode.Fraction })

        val normShort = com.example.ui.screens.mimo_teacher.normalizePaperMathText("a·eˣ => a ∈ ℂ*")
        assertTrue(normShort.contains("×"))
        assertTrue(normShort.contains("⇒"))
        assertTrue("ℂ* must keep asterisk", normShort.contains("ℂ*"))

        val shortLim = com.example.ui.screens.mimo_teacher.parsePaperMath("lim(+∞) x·e⁻ˣ")
        assertTrue(shortLim.any { it is com.example.ui.screens.mimo_teacher.PaperMathNode.Limit })

        // Trailing period must stay outside fraction denominator
        val trailDot = com.example.ui.screens.mimo_teacher.parsePaperMath("1/2.")
        assertEquals(2, trailDot.size)
        assertTrue(trailDot[0] is com.example.ui.screens.mimo_teacher.PaperMathNode.Fraction)
        assertEquals(".", (trailDot[1] as com.example.ui.screens.mimo_teacher.PaperMathNode.TextRun).text)

        // Date strings must never collapse into fractions
        val dateNodes = com.example.ui.screens.mimo_teacher.parsePaperMath("1954/11/01")
        assertFalse(dateNodes.any { it is com.example.ui.screens.mimo_teacher.PaperMathNode.Fraction })

        // Mixed Arabic + math sentence splits cleanly without trapping Arabic question mark inside math
        val segs = com.example.ui.screens.mimo_teacher.tokenizeMixedArabicMath("ما هي قيمة lim(x→+∞) (3x³ − 5x + 1) / (6x³ + 2)؟")
        assertTrue(segs.first().isArabic)
        assertTrue(segs.any { !it.isArabic && it.text.contains("lim(x→+∞)") })
        assertTrue(segs.last().isArabic && segs.last().text.contains("؟"))

        // Structured zero-scramble layout separates RTL Arabic prose from complex LTR equations
        val structured = com.example.ui.screens.mimo_teacher.extractStructuredMathLines("ما هي قيمة lim(x→+∞) (3x³ − 5x + 1) / (6x³ + 2)؟")
        assertTrue(structured.any { it is com.example.ui.screens.mimo_teacher.StructuredMathLine.Prose })
        assertTrue(structured.any { it is com.example.ui.screens.mimo_teacher.StructuredMathLine.Equation })

        // Simple inline math sentence stays as ONE smooth RTL Prose line (never scrambled!)
        val simpleProse = com.example.ui.screens.mimo_teacher.extractStructuredMathLines("الدالة الأسية معرّفة على ℝ وموجبة دوماً eˣ > 0.")
        assertEquals(1, simpleProse.size)
        assertTrue(simpleProse[0] is com.example.ui.screens.mimo_teacher.StructuredMathLine.Prose)

        // Full /20 suggested Algerian BAC exam papers cover ALL 6 streams across ALL 13 subjects
        val fullExams = com.example.teacher.BacMathOfficialExams.fullExams
        assertEquals(31, fullExams.size)
        assertEquals(31, fullExams.map { it.id }.toSet().size)
        assertEquals(7, fullExams.count { it.subject == BacSubject.MATH })
        assertEquals(3, fullExams.count { it.subject == BacSubject.HISTORY })
        assertEquals(3, fullExams.count { it.subject == BacSubject.GEOGRAPHY })
        assertEquals(2, fullExams.count { it.subject == BacSubject.PHYSICS })
        assertEquals(2, fullExams.count { it.subject == BacSubject.NATURAL_SCI })
        assertEquals(2, fullExams.count { it.subject == BacSubject.ARABIC })
        assertEquals(2, fullExams.count { it.subject == BacSubject.PHILOSOPHY })
        assertEquals(2, fullExams.count { it.subject == BacSubject.ISLAMIC })
        assertEquals(1, fullExams.count { it.subject == BacSubject.FRENCH })
        assertEquals(1, fullExams.count { it.subject == BacSubject.ENGLISH })
        assertEquals(2, fullExams.count { it.subject == BacSubject.GESTION_ECO })
        assertEquals(2, fullExams.count { it.subject == BacSubject.TECHNOLOGY })
        assertEquals(2, fullExams.count { it.subject == BacSubject.THIRD_LANG })
        BacStream.entries.forEach { st ->
            BacSubject.entries.forEach { subj ->
                val streamExams = com.example.teacher.BacMathOfficialExams.fullExamsFor(subj, st)
                assertTrue("No full suggested BAC exam for $subj / $st", streamExams.isNotEmpty())
            }
        }
        fullExams.forEach { exam ->
            assertEquals("Full exam total mismatch in ${exam.id}", 20.0, exam.totalPoints.toDouble(), 0.01)
            assertTrue("Missing golden ideas in ${exam.id}", exam.goldenIdeas.isNotEmpty())
            assertTrue("Invalid duration in ${exam.id}", exam.durationMinutes >= 120)
            exam.exercises.forEach { paper ->
                val sumPts = paper.parts.flatMap { it.questions }.sumOf { it.points.toDouble() }
                assertEquals("Point sum mismatch in ${paper.id}", paper.totalPoints.toDouble(), sumPts, 0.01)
            }
            if (exam.subject == BacSubject.MATH && (exam.stream == BacStream.PHILO || exam.stream == BacStream.LANG)) {
                val combinedText = exam.exercises.flatMap { ex ->
                    listOf(ex.title, ex.intro, ex.gradingTip) + ex.parts.flatMap { p ->
                        listOf(p.label, p.intro, p.introFormula) + p.questions.flatMap { q ->
                            listOf(q.prompt, q.formula, q.correctionText, q.correctionFormula)
                        }
                    }
                }.joinToString(" ")
                assertFalse("Literary exam ${exam.id} must not include eˣ", combinedText.contains("eˣ"))
                assertFalse("Literary exam ${exam.id} must not include ln(", combinedText.contains("ln("))
                assertFalse("Literary exam ${exam.id} must not include ℂ", combinedText.contains("ℂ"))
            }
        }

        // Test personalized MIMO coach always includes student's name
        val coach = com.example.ui.screens.mimo_teacher.MimoCoachEngine
        assertEquals("أحمد", coach.friendlyName("أحمد بن علي"))
        assertEquals("بطل", coach.friendlyName("   "))
        assertTrue(coach.greeting("سارة", BacSubject.MATH, true, 3, 9).contains("سارة"))
        assertTrue(coach.quizCorrect("أمين", 3, true, 0).contains("أمين"))
        assertTrue(coach.quizWrong("مريم", true, 1).contains("مريم"))
        assertTrue(coach.quizVerdict("ياسين", 100).contains("ياسين"))
        assertTrue(coach.tapPepTalk("نور", BacSubject.MATH, 2).second.contains("نور"))
        BacSubject.entries.forEach { subj ->
            assertTrue("Greeting missing name for $subj", coach.greeting("ياسمين", subj, true, 2, 10).contains("ياسمين"))
            assertTrue("Pep talk missing name for $subj", coach.tapPepTalk("ياسمين", subj, 1).second.contains("ياسمين"))
        }
    }
}



