package books.companion

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

// Walks every screen on an emulator and saves one picture of each, in the order walked.
// Rule is: no real key and no Google sign-in. Screens that need sign-in are shown signed out or empty,
// and a project gets its Docs through DocumentAccess.addDoc instead.
// Rule is: every step starts from a fresh launch, so one step that fails or closes the app never stops the rest.
// A step that fails is recorded and photographed; the test fails at the end.
class WalkEveryScreenTest {
    @get:Rule val rule = createEmptyComposeRule()
    private val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
    private val problems = mutableListOf<String>()
    private val folder = "/data/local/tmp/screens"
    private var count = 0
    private var scenario: ActivityScenario<MainActivity>? = null

    private fun launch() {
        scenario?.let { runCatching { it.close() } }
        scenario = ActivityScenario.launch(MainActivity::class.java)
        rule.waitForIdle()
    }

    private fun shot(name: String) {
        rule.waitForIdle()
        Thread.sleep(700)
        count += 1
        device.executeShellCommand("screencap -p %s/%02d-%s.png".format(folder, count, name))
    }

    private fun back() {
        device.pressBack()
        rule.waitForIdle()
    }

    private fun step(name: String, block: () -> Unit) {
        try {
            launch()
            block()
        } catch (e: Throwable) {
            problems += name + ": " + (e.message ?: e.javaClass.simpleName).take(240)
            runCatching { shot("$name-FAILED") }
        }
    }

    private fun tap(text: String) { rule.onNodeWithText(text).performClick() }

    private fun type(label: String, text: String) {
        rule.onNode(hasSetTextAction() and hasText(label)).performTextInput(text)
    }

    // The arrow at the left of every full-screen page's top bar.
    private fun goBack() { rule.onNodeWithContentDescription("Back").performClick() }

    // The project name in the header ends with a small arrow; the message box also says "Writer Manager".
    private fun openProject() { rule.onNodeWithText("▾", substring = true).performClick() }

    // The drawer keeps its own Settings button off screen, so pick the one that is on screen.
    private fun openSettings() {
        rule.onAllNodesWithContentDescription("Settings")
            .filter(SemanticsMatcher("is on screen") { it.positionInWindow.x >= 0f })
            .onFirst().performClick()
    }

    // Gives the open chat a new project holding two Docs, with no Google sign-in.
    private fun seed() {
        openProject()
        type("New project name", "Test project " + System.currentTimeMillis())
        tap("Create")
        goBack()
        requireNotNull(scenario).onActivity { activity ->
            val documents = ViewModelProvider(activity)[DocumentAccess::class.java]
            documents.addDoc(documents.projectId, ProjectDoc("testdoc000000001", "Book Draft$TEST_SUFFIX"), "test-owner")
            documents.addDoc(documents.projectId, ProjectDoc("testdoc000000002", "Notes$TEST_SUFFIX"), "test-owner")
        }
        rule.waitForIdle()
    }

    @After fun closeApp() { scenario?.let { runCatching { it.close() } } }

    @Test fun walk() {
        device.executeShellCommand("mkdir -p $folder")
        device.executeShellCommand("rm -f $folder/*.png")

        step("chat-empty") { shot("chat-empty") }

        step("drawer") {
            rule.onNodeWithContentDescription("Chats").performClick()
            shot("drawer-empty")
        }

        step("model-menu") {
            rule.onNodeWithContentDescription("Switch model").performClick()
            shot("model-menu")
        }

        step("project-none") {
            openProject()
            shot("project-none")
            type("New project name", "Test project")
            shot("project-name-typed")
            tap("Create")
            shot("project-created")
        }

        step("add-doc") {
            openProject()
            tap("Add a Doc")
            shot("add-doc")
            type("Name of the new Doc", "Chapter notes")
            shot("add-doc-named")
        }

        step("project-with-docs") {
            seed()
            shot("chat-doc-bar")
            openProject()
            shot("project-with-docs")
        }

        step("doc-dropdown") {
            seed()
            rule.onNodeWithTag("dropdown:Doc").performClick()
            shot("doc-dropdown")
        }

        step("send-dialog") {
            seed()
            rule.onNode(hasContentDescription("Message")).performTextInput("A short test line.")
            tap("Send to Doc")
            shot("send-dialog")
        }

        step("send-chat") {
            rule.onNode(hasContentDescription("Message")).performTextInput("A short test line.")
            rule.onNodeWithContentDescription("Send").performClick()
            shot("send-chat-no-key")
        }

        step("settings") {
            openSettings()
            shot("settings")
            tap("Dark mode")
            shot("settings-dark")
            tap("Dark mode")
        }

        step("connections") {
            openSettings()
            tap("Connections")
            shot("connections")
            tap("OpenRouter")
            shot("openrouter")
            back()
            tap("Local")
            shot("local-empty")
            tap("Add connection")
            shot("local-new")
        }

        step("updates") {
            openSettings()
            tap("Updates")
            Thread.sleep(4000)
            shot("updates")
        }

        assertTrue("Steps that failed:\n" + problems.joinToString("\n"), problems.isEmpty())
    }
}
