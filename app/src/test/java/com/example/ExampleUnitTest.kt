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
}



