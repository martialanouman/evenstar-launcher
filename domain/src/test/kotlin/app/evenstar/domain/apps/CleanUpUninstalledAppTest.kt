package app.evenstar.domain.apps

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class CleanUpUninstalledAppTest {
    @Test
    fun `cleanup calls every cleaner with package name`() = runTest {
        val removed = mutableListOf<String>()

        CleanUpUninstalledApp(
            PackageCleaner { removed += "events:$it" },
            PackageCleaner { removed += "favorites:$it" }
        )("pkg.a")

        assertEquals(listOf("events:pkg.a", "favorites:pkg.a"), removed)
    }
}
