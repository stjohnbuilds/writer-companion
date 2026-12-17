package books.companion

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.lifecycle.ViewModelProvider
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

// Walks every screen on an emulator and saves one picture of each, in the order walked.
// Rule is: no real key and no Google sign-in. Screens that need sign-in are shown signed out or empty,
// and a project gets its Docs through DocumentAccess.addDoc instead.
// A step that fails is recorded and photographed, and the walk goes on; the test fails at the end.
class WalkEveryScreenTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()
    private val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
    private val problems = mutableListOf<String>()
    private val folder = "/data/local/tmp/screens"
    private var count = 0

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

    private fun dialogOpen() = rule.onAllNodes(isDialog()).fetchSemanticsNodes().isNotEmpty()

    private fun step(name: String, block: () -> Unit) {
        try {
            block()
        } catch (e: Throwable) {
            problems += name + ": " + (e.message ?: e.javaClass.simpleName).take(240)
            shot("$name-FAILED")
            var tries = 0
            while (dialogOpen() && tries < 4) { back(); tries += 1 }
        }
    }

    private fun tap(text: String) { rule.onNodeWithText(text).performClick() }

    @Test fun walk() {
        device.executeShellCommand("mkdir -p $folder")
        device.executeShellCommand("rm -f $folder/*.png")
        shot("chat-empty")

        step("drawer") {
            rule.onNodeWithContentDescription("Chats").performClick()
            shot("drawer-empty")
            back()
        }

        step("model-menu") {
            rule.onNodeWithContentDescription("Switch model").performClick()
            shot("model-menu")
            back()
        }

        step("project") {
            rule.onNodeWithText("Writer Manager", substring = true).performClick()
            shot("project-none")
            rule.onNodeWithText("New project name").performTextInput("Test project")
            tap("Create")
            shot("project-created")
        }

        step("add-doc") {
            tap("Add a Doc")
            shot("add-doc")
            rule.onNodeWithText("Name of the new Doc").performTextInput("Chapter notes")
            shot("add-doc-named")
            tap("Cancel")
        }

        step("project-docs") {
            rule.activityRule.scenario.onActivity { activity ->
                val documents = ViewModelProvider(activity)[DocumentAccess::class.java]
                documents.addDoc(documents.projectId, ProjectDoc("testdoc000000001", "Book Draft$TEST_SUFFIX"), "test-owner")
                documents.addDoc(documents.projectId, ProjectDoc("testdoc000000002", "Notes$TEST_SUFFIX"), "test-owner")
            }
            shot("project-with-docs")
            tap("Close")
        }

        step("doc-dropdown") {
            shot("chat-doc-bar")
            rule.onNodeWithTag("dropdown:Doc").performClick()
            shot("doc-dropdown")
            rule.onNodeWithText("Notes$TEST_SUFFIX").performClick()
            shot("doc-chosen")
        }

        step("send-dialog") {
            rule.onNode(hasContentDescription("Message")).performTextInput("A short test line.")
            tap("Send to Doc")
            shot("send-dialog")
            tap("Cancel")
        }

        step("send-confirm") {
            rule.onNodeWithContentDescription("Send").performClick()
            shot("send-confirm")
            back()
        }

        step("settings") {
            rule.onNodeWithContentDescription("Settings").performClick()
            shot("settings")
        }

        step("connections") {
            tap("Connections")
            shot("connections")
            tap("OpenRouter")
            shot("openrouter")
            back()
            tap("Local")
            shot("local-empty")
            back()
            back()
        }

        step("updates") {
            tap("Updates")
            Thread.sleep(4000)
            shot("updates")
            back()
        }

        step("dark-mode") {
            tap("Dark mode")
            shot("settings-dark")
            tap("Dark mode")
        }

        step("settings-close") { back() }

        assertTrue("Steps that failed:\n" + problems.joinToString("\n"), problems.isEmpty())
    }
}
