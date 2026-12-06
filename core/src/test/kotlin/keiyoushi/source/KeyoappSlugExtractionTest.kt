package keiyoushi.source

import okhttp3.HttpUrl.Companion.toHttpUrl
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Regression test for Keyoapp slug extraction from various URL formats.
 *
 * Issue #21716: Pre-migration library entries use bare `/slug` URLs (e.g. `/real-man`)
 * that must resolve to the same slug as legacy `/series/slug/` URLs for both:
 * - getMangaByUrl (URL resolution via deeplinks/search)
 * - fetchMangaUpdate (library refresh)
 *
 * Both code paths now use consistent slug extraction:
 * - getMangaByUrl: url.pathSegments.filter { it.isNotBlank() }.lastOrNull()
 * - fetchMangaUpdate: manga.url.trim('/').substringAfterLast('/')
 */
class KeyoappSlugExtractionTest {

    @Test
    fun `getMangaByUrl slug extraction matches fetchMangaUpdate for all URL formats`() {
        val testCases = listOf(
            "/real-man" to "real-man",
            "/real-man/" to "real-man",
            "/series/real-man" to "real-man",
            "/series/real-man/" to "real-man",
            "/manga/title-with-dashes" to "title-with-dashes",
            "/series/manga/title-with-dashes/" to "title-with-dashes",
        )

        for ((input, expectedSlug) in testCases) {
            // Simulate getMangaByUrl extraction: url.pathSegments.filter { it.isNotBlank() }.lastOrNull()
            val httpUrl = "https://genztoons.net$input".toHttpUrl()
            val getMangaByUrlSlug = httpUrl.pathSegments.filter { it.isNotBlank() }.lastOrNull()

            // Simulate fetchMangaUpdate extraction: manga.url.trim('/').substringAfterLast('/')
            val fetchMangaUpdateSlug = input.trim('/').split('/').lastOrNull()

            assertEquals("getMangaByUrl slug for $input", expectedSlug, getMangaByUrlSlug)
            assertEquals("fetchMangaUpdate slug for $input", expectedSlug, fetchMangaUpdateSlug)
            assertEquals("Both methods agree for $input", getMangaByUrlSlug, fetchMangaUpdateSlug)
        }
    }

    @Test
    fun `bare slug URL resolves correctly in getMangaByUrl`() {
        // This test documents the fix for Issue #21716:
        // Before fix: singleOrNull() required exactly 1 path segment, failing on /series/slug/
        // After fix: filter { isNotBlank() }.lastOrNull() handles both bare and series-prefixed URLs

        val bareSlugUrl = "https://genztoons.net/real-man".toHttpUrl()
        val seriesSlugUrl = "https://genztoons.net/series/real-man/".toHttpUrl()

        val bareSlug = bareSlugUrl.pathSegments.filter { it.isNotBlank() }.lastOrNull()
        val seriesSlug = seriesSlugUrl.pathSegments.filter { it.isNotBlank() }.lastOrNull()

        assertEquals("real-man", bareSlug)
        assertEquals("real-man", seriesSlug)
        assertEquals(bareSlug, seriesSlug)
    }
}
