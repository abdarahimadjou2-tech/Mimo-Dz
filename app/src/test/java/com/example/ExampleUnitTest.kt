package com.example

import com.example.model.AlgerianData
import org.junit.Assert.assertEquals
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
}
