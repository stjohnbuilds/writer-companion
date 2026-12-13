package books.companion

import org.junit.Assert.*
import org.junit.Test

class UpdatesTest {
    @Test fun versionOrder() {
        assertTrue(newerVersion("0.1.10", "0.1.9"))
        assertTrue(newerVersion("0.2.0", "0.1.9"))
        assertFalse(newerVersion("0.1.7", "0.1.7"))
        assertFalse(newerVersion("0.1.6", "0.1.7"))
    }
    @Test fun ignoresUnsafeVersions() {
        listOf("", "../x", "1.2", "0.1.8-beta").forEach { value ->
            assertThrows(IllegalArgumentException::class.java) { newerVersion(value,"0.1.7") }
        }
    }
}
