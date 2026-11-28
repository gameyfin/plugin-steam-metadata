package org.gameyfin.plugins.metadata.steam

import org.junit.jupiter.api.Test
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SteamStorePageTest {
    @Test
    fun `extracts franchise names and release date from the same page`() {
        val metadata = parseSteamStorePage("""
            <div class="release_date"><div class="date">10 Oct, 2007</div></div>
            <div class="details_block">
                <b>Developer:</b> <a>Valve</a><br>
                <b>Publisher:</b> <a>Valve</a><br>
                <b>Franchise:</b> <a>Half-Life</a>, <a>Portal</a>, <a>Portal</a><br>
                <b>Title:</b> <a>The Orange Box</a>
            </div>
            <a href="/franchise/unrelated">Unrelated recommendation</a>
        """)
        assertEquals(setOf("Half-Life", "Portal"), metadata.series)
        assertEquals(Instant.parse("2007-10-10T00:00:00Z"), metadata.release)
    }

    @Test
    fun `does not infer a franchise from unlabelled links or other company fields`() {
        val metadata = parseSteamStorePage("""
            <div class="details_block"><b>Developer:</b> <a>Valve</a><br>
            <b>Publisher:</b> <a>Valve</a></div>
            <a href="/franchise/portal">Portal</a>
        """)
        assertNull(metadata.series)
        assertNull(metadata.release)
    }

    @Test
    fun `extracts series without a release date and stops at the next label`() {
        val metadata = parseSteamStorePage("""
            <div class="details_block"><strong> Franchise: </strong> <a>Portal</a>
                <b>Publisher:</b> <a>Valve</a><br></div>
        """)
        assertEquals(setOf("Portal"), metadata.series)
        assertNull(metadata.release)
    }

    @Test
    fun `missing franchise links and an age gate leave metadata unavailable`() {
        assertNull(parseSteamStorePage("<div class='details_block'><b>Franchise:</b><br></div>").series)
        assertEquals(SteamStorePageMetadata(), parseSteamStorePage("<form id='agecheck_form'>Enter your age</form>"))
    }
}
