package books.companion

import org.junit.Assert.*
import org.junit.Test

class ProjectsTest {
    private val a = ProjectDoc("docAAAAAAAA", "Draft — app test")
    private val b = ProjectDoc("docBBBBBBBB", "Notes — app test")

    @Test fun firstDocBecomesTheDefault() {
        val project = Project("p", "Test").withDoc(a).withDoc(b)
        assertEquals(listOf(a, b), project.docs)
        assertEquals(a.id, project.defaultId)
        assertEquals(b.id, project.withDefault(b.id).defaultId)
        assertEquals(a.id, project.withDefault("missing").defaultId)
        // adding the same Doc again only renames it
        assertEquals(listOf(a.copy(name = "Renamed"), b), project.withDoc(a.copy(name = "Renamed")).docs)
    }

    @Test fun theDocPickedOrMadeLastBecomesTheDefault() {
        val project = Project("p", "Test").withNewDefault(a).withNewDefault(b)
        assertEquals(listOf(a, b), project.docs)
        assertEquals(b, project.defaultDoc())
        assertEquals(a, project.withDefault(a.id).defaultDoc())
        assertNull(Project("p", "Empty").defaultDoc())
    }

    @Test fun newDocTitlesCarryTheTestSuffixOnce() {
        assertEquals("Draft$TEST_SUFFIX", newDocTitle("  Draft "))
        assertEquals("Draft$TEST_SUFFIX", newDocTitle("Draft$TEST_SUFFIX"))
        assertNull(newDocTitle("   "))
        assertNull(newDocTitle(TEST_SUFFIX))
        assertNull(newDocTitle("x".repeat(151)))
        assertNull(newDocTitle("bad\u0007name"))
    }

    @Test fun removingTheDefaultPromotesAnother() {
        val project = Project("p", "Test").withDoc(a).withDoc(b)
        assertEquals(b.id, project.without(a.id).defaultId)
        assertEquals(a.id, project.without(b.id).defaultId)
        assertEquals("", project.without(a.id).without(b.id).defaultId)
    }

    @Test fun storeRoundTripsAndNeverGuesses() {
        val list = listOf(Project("p", "Test").withDoc(a).withDoc(b).withDefault(b.id), Project("q", "Second"))
        assertEquals(list, projectsFromJson(projectsToJson(list)))
        assertTrue(projectsFromJson("").isEmpty())
        assertTrue(projectsFromJson("not json").isEmpty())
        val broken = """[{"id":"p","name":"Test","default":"nope","docs":[
            {"id":"docAAAAAAAA","name":"One"},{"id":"../x","name":"Bad"},{"id":"docAAAAAAAA","name":"Again"}]},
            {"id":"","name":"No id","docs":[]},{"id":"z","name":"  ","docs":[]}]"""
        val loaded = projectsFromJson(broken)
        assertEquals(1, loaded.size)
        assertEquals(listOf(ProjectDoc("docAAAAAAAA", "One")), loaded[0].docs)
        assertEquals("docAAAAAAAA", loaded[0].defaultId)
    }

    @Test fun projectNames() {
        assertEquals("Book test", cleanProjectName("  Book test "))
        assertNull(cleanProjectName("   "))
        assertNull(cleanProjectName("x".repeat(81)))
        assertNull(cleanProjectName("bad\u0007name"))
    }
}
