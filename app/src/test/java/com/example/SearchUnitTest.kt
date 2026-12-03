package com.example

import com.example.viewmodel.SearchViewModel
import org.junit.Assert.assertEquals
import org.junit.Test

class SearchUnitTest {

    @Test
    fun normalizeForSearch_normalizesArabicAlefTaaMarbutaAndHarakat() {
        assertEquals("امينه", SearchViewModel.normalizeForSearch("أمينة"))
        assertEquals("احمد", SearchViewModel.normalizeForSearch("أحمد"))
        assertEquals("اسلاميه", SearchViewModel.normalizeForSearch("إِسْلَامِيَّة"))
        assertEquals("مستوي 3as", SearchViewModel.normalizeForSearch("  مستوى   3AS  "))
        assertEquals("dz-4829", SearchViewModel.normalizeForSearch("DZ-4829"))
    }
}
