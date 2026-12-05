package com.lechixy.resiscik

import com.lechixy.resiscik.data.releases.GitHubRelease
import com.lechixy.resiscik.data.releases.compareVersions
import com.lechixy.resiscik.data.releases.newestRelease
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReleaseVersionTest {
    @Test
    fun comparesVersions() {
        assertEquals(0, compareVersions("v1.0", "1.0.0"))
        assertTrue(compareVersions("1.2.0", "1.10.0")!! < 0)
        assertTrue(compareVersions("1.0.0-beta", "1.0.0")!! < 0)
        assertNull(compareVersions("latest", "1.0"))
    }

    @Test
    fun findsNewerStableRelease() {
        val releases = listOf(
            GitHubRelease("v1.0"),
            GitHubRelease("v1.1"),
            GitHubRelease("v1.2-beta", prerelease = true),
        )
        assertEquals("v1.1", newestRelease(releases, "1.0")?.tagName)
        assertNull(newestRelease(releases, "1.1"))
        assertEquals("v1.2-beta", newestRelease(releases, "1.1-beta")?.tagName)
    }
}
