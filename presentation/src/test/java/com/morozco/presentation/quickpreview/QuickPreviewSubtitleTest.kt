package com.morozco.presentation.quickpreview

import com.morozco.core.model.GifUser
import com.morozco.core.model.Image
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class QuickPreviewSubtitleTest {
    private fun gif(
        username: String? = null,
        user: GifUser? = null,
        rating: String? = null,
    ) = Image(type = "gif", id = "1", url = "", title = "", username = username, user = user, rating = rating)

    @Test
    fun creatorAndRating() {
        assertEquals("@studios · PG", quickPreviewSubtitle(gif(user = GifUser(username = "studios"), rating = "pg")))
    }

    @Test
    fun fallsBackToTheTopLevelUsername() {
        assertEquals("@studios", quickPreviewSubtitle(gif(username = "studios", rating = "")))
    }

    @Test
    fun ratingAlone() {
        assertEquals("PG-13", quickPreviewSubtitle(gif(username = " ", rating = "pg-13")))
    }

    @Test
    fun nothingKnownMeansNoSubtitle() {
        assertNull(quickPreviewSubtitle(gif()))
    }
}
