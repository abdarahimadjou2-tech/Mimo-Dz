package com.example

import com.example.model.AdPlacement
import com.example.model.AdSettings
import com.example.model.AdminRoleRecord
import com.example.model.AlgerianData
import com.example.model.SponsoredAd
import com.example.model.SupervisorActivityLog
import com.example.util.ImageCompressionPreset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
}


