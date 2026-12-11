package com.morozco.presentation.searchhome

import androidx.compose.ui.text.font.FontWeight
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BoldPrefixTest {
    @Test
    fun theTypedPrefixIsBoldIgnoringCase() {
        val text = boldPrefix("Cat dance", "cat")

        assertEquals("Cat dance", text.text)
        val bold = text.spanStyles.single()
        assertEquals(0 to 3, bold.start to bold.end)
        assertEquals(FontWeight.ExtraBold, bold.item.fontWeight)
    }

    @Test
    fun suggestionsThatDoNotStartWithTheQueryStayPlain() {
        val text = boldPrefix("kitten", "cat")

        assertEquals("kitten", text.text)
        assertTrue(text.spanStyles.isEmpty())
    }
}
