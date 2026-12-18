package com.openshorts

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class IaLogicTest {

    @Test
    fun prefersSmallDerivative() {
        assertEquals(
            "film_512kb.mp4",
            IaApi.pickPlayable(listOf("film.mp4", "film_512kb.mp4", "film_edit.mp4"))
        )
    }

    @Test
    fun fallsBackToFirstMp4() {
        assertEquals("film.mp4", IaApi.pickPlayable(listOf("film.ogv", "film.mp4", "other.mp4")))
    }

    @Test
    fun ignoresNonVideoFiles() {
        assertNull(IaApi.pickPlayable(listOf("film.ogv", "meta.xml", "thumbs/1.jpg")))
    }

    @Test
    fun keepsSubfoldersAndEncodesSpaces() {
        assertEquals(
            "https://archive.org/download/abc/dir/a%20b.mp4",
            IaApi.appendEncodedPath("https://archive.org/download/abc", "dir/a b.mp4")
        )
    }
}
