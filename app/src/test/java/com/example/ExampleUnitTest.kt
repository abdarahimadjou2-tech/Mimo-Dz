package com.example

import com.example.model.AdPlacement
import com.example.model.AdSettings
import com.example.model.AlgerianData
import com.example.model.SponsoredAd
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
        assertEquals(AdSettings.DEFAULT_ADMOB_BANNER_UNIT_ID, settings.effectiveBannerUnitId())
        assertEquals(AdSettings.DEFAULT_ADMOB_INTERSTITIAL_UNIT_ID, settings.effectiveInterstitialUnitId())

        val invalidIdSettings = AdSettings(
            admobBannerUnitId = "invalid-id",
            admobInterstitialUnitId = ""
        )
        assertFalse(AdSettings.isValidAdMobUnitId("invalid-id"))
        assertTrue(AdSettings.isValidAdMobUnitId("ca-app-pub-1234567890123456/1234567890"))
        assertEquals(AdSettings.DEFAULT_ADMOB_BANNER_UNIT_ID, invalidIdSettings.effectiveBannerUnitId())
        assertEquals(AdSettings.DEFAULT_ADMOB_INTERSTITIAL_UNIT_ID, invalidIdSettings.effectiveInterstitialUnitId())
    }
}

