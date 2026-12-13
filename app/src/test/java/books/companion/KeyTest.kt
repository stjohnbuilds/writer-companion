package books.companion

import org.junit.Assert.*
import org.junit.Test

class KeyTest {
    @Test fun rejectIncompleteOrMaskedCredentials() {
        val sample = "sk-or-v1-" + "a0".repeat(32)
        assertTrue(validKey(sample))
        for (wrong in listOf("", sample.dropLast(1), sample + "a", sample.replace('0', '•'), "Bearer $sample"))
            assertFalse(validKey(wrong))
    }
}
