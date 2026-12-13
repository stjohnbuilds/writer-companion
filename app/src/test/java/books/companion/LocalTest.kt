package books.companion

import org.junit.Assert.*
import org.junit.Test

class LocalTest {
    @Test fun privateAddressesOnly() {
        assertEquals("https://example.test.ts.net/v1", privateBase("https://example.test.ts.net/"))
        assertEquals("https://192.168.1.2:8001/v1", privateBase("https://192.168.1.2:8001/v1/"))
        for (bad in listOf("http://example.local", "https://example.org", "https://test.ts.net.example.org",
            "https://user@example.local", "https://10.0.0.1?key=x", "https://example.local/admin",
            "https://100.128.0.1/v1", "https://example.local:0"))
            assertNull(privateBase(bad))
    }
    @Test fun localConfigAndPayload() {
        val base = "https://example.test.ts.net/v1"
        val saved = LocalProfile.parse(LocalProfile(base, "sample", "").encode())
        assertEquals(base, saved.base)
        assertThrows(IllegalArgumentException::class.java) { LocalProfile(base,"sample","sk-or-example") }
        val body = requestBody(Route.Local, emptyList(), "Check", saved.model)
        assertEquals("sample", body.getString("model"))
        assertFalse(body.has("preset"))
        assertFalse(body.has("provider"))
    }
}
