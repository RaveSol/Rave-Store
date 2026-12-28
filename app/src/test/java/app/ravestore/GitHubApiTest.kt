package app.ravestore

import org.junit.Assert.assertEquals
import org.junit.Test

class GitHubApiTest {
    @Test
    fun assetSizeReadsOwnRow() {
        val html =
            """<a href="/o/r/releases/download/v1/app.apk">app.apk</a>""" +
                """<span>12.5 MB</span>""" +
                """<a href="/o/r/releases/download/v1/other.apk">other</a>""" +
                """<span>99 MB</span>"""
        val linkEnd = html.indexOf("</a>")
        assertEquals(
            (12.5 * 1024 * 1024).toLong(),
            GitHubApi.assetSizeAfter(html, linkEnd)
        )
    }

    @Test
    fun assetSizeNeverStealsNextRow() {
        // First asset has no printed size; the next asset's size
        // must not be attributed to it.
        val html =
            """<a href="/o/r/releases/download/v1/app.apk">app.apk</a>""" +
                """<span>—</span>""" +
                """<a href="/o/r/releases/download/v1/other.apk">other</a>""" +
                """<span>99 MB</span>"""
        val linkEnd = html.indexOf("</a>")
        assertEquals(0L, GitHubApi.assetSizeAfter(html, linkEnd))
    }

    @Test
    fun assetSizeUnits() {
        assertEquals(
            2048L,
            GitHubApi.assetSizeAfter("<span>2 KB</span>", 0)
        )
        assertEquals(
            512L,
            GitHubApi.assetSizeAfter("<span>512 B</span>", 0)
        )
        assertEquals(0L, GitHubApi.assetSizeAfter("<span>—</span>", 0))
    }
}
