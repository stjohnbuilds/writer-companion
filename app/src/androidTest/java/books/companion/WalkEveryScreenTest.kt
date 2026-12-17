package books.companion

import android.app.Application
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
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

    private fun openProjectMenu() { rule.onNodeWithTag("project-title").performClick() }

    // Makes a project from the chat title and returns to the chat.
    private fun newProject(name: String) {
        openProjectMenu()
        tap("New project…")
        type("Project title", name)
        tap("Create project")
    }

    // Gives the open chat a new project holding two Docs, with no Google sign-in.
    private fun seed(project: String = "Test project " + System.currentTimeMillis(),
                     first: String = "Book Draft", second: String = "Notes") {
        newProject(project)
        // Each seeded Doc is new to the app, so no chapter is remembered for it and the chapter list loads from scratch.
        val tag = System.currentTimeMillis()
        requireNotNull(scenario).onActivity { activity ->
            val documents = ViewModelProvider(activity)[DocumentAccess::class.java]
            documents.addDoc(documents.projectId, ProjectDoc("testdoc${tag}a", first + TEST_SUFFIX), "test-owner")
            documents.addDoc(documents.projectId, ProjectDoc("testdoc${tag}b", second + TEST_SUFFIX), "test-owner")
        }
        rule.waitForIdle()
    }

    private fun typeMessage(text: String) {
        val box = rule.onNode(hasContentDescription("Message"))
        box.performTextClearance()
        box.performTextInput(text)
    }

    private fun docs(action: DocumentAccess.() -> Unit) {
        requireNotNull(scenario).onActivity { action(ViewModelProvider(it)[DocumentAccess::class.java]) }
        rule.waitForIdle()
    }

    @After fun closeApp() { scenario?.let { runCatching { it.close() } } }

    @Test fun walk() {
        device.executeShellCommand("mkdir -p $folder")
        device.executeShellCommand("rm -f $folder/*.png")

        step("chat-empty") { shot("chat-empty-get-started") }

        step("dictation") {
            rule.onNodeWithContentDescription("Dictate").performClick()
            device.wait(Until.findObject(By.res("com.android.permissioncontroller:id/permission_deny_button")), 8000)
            shot("dictation-permission-prompt")
            device.findObject(By.res("com.android.permissioncontroller:id/permission_deny_button"))?.click()
            rule.waitForIdle()
            shot("dictation-permission-denied")
        }

        step("drawer") {
            rule.onNodeWithContentDescription("Chats").performClick()
            shot("drawer-empty")
        }

        step("model-menu") {
            rule.onNodeWithTag("model-title").performClick()
            shot("model-menu")
        }

        step("project-menu-none") {
            openProjectMenu()
            shot("project-menu-none")
            tap("New project…")
            shot("new-project")
            type("Project title", "Test project")
            shot("new-project-typed")
            tap("Create project")
            shot("chat-with-project")
        }

        step("add-doc") {
            newProject("Add doc project " + System.currentTimeMillis())
            openProjectMenu()
            tap("Docs in this project…")
            shot("docs-empty")
            tap("Add a Doc")
            shot("add-doc")
            type("Title of the new Doc", "Chapter notes")
            shot("add-doc-typed")
            back()
            shot("add-doc-keyboard-closed")
            tap("Choose folder and make Doc")
            Thread.sleep(2500)
            shot("add-doc-google-error")
        }

        step("project-with-docs") {
            seed()
            shot("chat-doc-bar")
            openProjectMenu()
            shot("project-menu")
            tap("Docs in this project…")
            shot("docs-list")
            rule.onNodeWithContentDescription("Options for Notes$TEST_SUFFIX").performClick()
            shot("docs-row-menu-default-doc")
            back()
            rule.onNodeWithContentDescription("Options for Book Draft$TEST_SUFFIX").performClick()
            shot("docs-row-menu-other-doc")
            tap("Remove")
            shot("docs-remove-confirm")
        }

        step("doc-dropdown") {
            seed()
            rule.onNodeWithTag("dropdown:Doc").performClick()
            shot("doc-menu")
        }

        step("send-page") {
            seed()
            typeMessage("A short test line.")
            tap("Send to Doc")
            Thread.sleep(2500)
            shot("send-page-google-error")
            docs { walkChapters(listOf(Part("t.1", "Chapter 1"), Part("t.2", "Chapter 2"), Part("t.3", "Chapter 3"))) }
            shot("send-page-chapters-loaded")
            rule.onNodeWithTag("dropdown:Chapter").performClick()
            shot("send-page-chapter-menu")
            tap("Chapter 2")
            shot("send-page-chapter-picked")
            docs { walkBusy(true) }
            shot("send-page-working")
            docs { walkBusy(false) }
            docs { walkSent("A short test line.") }
            shot("send-page-sent")
            tap("Remove sent text")
            shot("send-page-remove-confirm")
            tap("Cancel")
            docs { walkRemoved() }
            shot("send-page-after-remove")
            docs { walkSent("A short test line.") }
            tap("Done")
            shot("chat-after-send-same-words")
        }

        step("long-names") {
            seed("The Winter of the Seventh Moon Notebook", "Notes", "Chapter eleven draft with all the edits.")
            shot("chat-long-names")
            typeMessage("A short test line.")
            tap("Send to Doc")
            Thread.sleep(2500)
            shot("send-page-long-name")
            goBack()
            openProjectMenu()
            tap("Docs in this project…")
            shot("docs-long-names")
        }

        step("send-chat") {
            typeMessage("A short test line.")
            rule.onNodeWithContentDescription("Send").performClick()
            shot("send-chat-no-key")
        }

        step("settings") {
            rule.onNodeWithContentDescription("Settings").performClick()
            shot("settings")
            tap("Dark mode")
            shot("settings-dark")
            tap("Dark mode")
        }

        step("connections") {
            rule.onNodeWithContentDescription("Settings").performClick()
            tap("Connect a model")
            shot("connect-a-model")
            tap("OpenRouter")
            shot("openrouter")
            back()
            tap("Local")
            shot("local-empty")
            tap("Add connection")
            shot("local-new")
        }

        step("updates") {
            rule.onNodeWithContentDescription("Settings").performClick()
            tap("Updates")
            Thread.sleep(4000)
            shot("updates-live-check")
            for (state in listOf("current", "offered", "loading", "failed")) {
                requireNotNull(scenario).onActivity { ViewModelProvider(it)[Updates::class.java].walkState(state) }
                rule.waitForIdle()
                shot("updates-$state")
            }
        }

        step("drawer-with-chats") {
            val app = InstrumentationRegistry.getInstrumentation().targetContext.applicationContext as Application
            val db = Notebook(app)
            listOf("Opening scene for chapter two", "Names for the harbour town", "A quieter ending for the storm").forEach { title ->
                val chat = Draft()
                val turn = db.submit(Exchange(title, "", "test-model", "test-account"), chat)
                db.complete(chat.id, turn.seq, "A short test reply.")
            }
            launch()
            rule.onNodeWithContentDescription("Chats").performClick()
            shot("drawer-with-chats")
            rule.onNodeWithText("Names for the harbour town").performTouchInput { longClick() }
            shot("chat-row-menu")
            tap("Rename")
            shot("chat-rename")
            tap("Cancel")
            rule.onNodeWithText("Names for the harbour town").performTouchInput { longClick() }
            tap("Delete")
            shot("chat-delete-confirm")
        }

        step("dark-mode-send") {
            try {
                requireNotNull(scenario).onActivity { ViewModelProvider(it)[Writer::class.java].changeTheme(true) }
                rule.waitForIdle()
                seed()
                shot("dark-chat")
                typeMessage("A short test line.")
                tap("Send to Doc")
                Thread.sleep(2500)
                shot("dark-send-page-error")
                docs { walkChapters(listOf(Part("t.1", "Chapter 1"), Part("t.2", "Chapter 2"))) }
                docs { walkSent("A short test line.") }
                shot("dark-send-page-sent")
            } finally {
                runCatching { requireNotNull(scenario).onActivity { ViewModelProvider(it)[Writer::class.java].changeTheme(false) } }
            }
        }

        step("large-text") {
            try {
                device.executeShellCommand("settings put system font_scale 1.3")
                launch()
                rule.onNodeWithContentDescription("Chats").performClick()
                tap("New chat")
                shot("large-text-get-started")
                seed()
                typeMessage("A short test line.")
                shot("large-text-chat-doc-bar")
                tap("Send to Doc")
                Thread.sleep(2500)
                shot("large-text-send-page-error")
                docs { walkChapters(listOf(Part("t.1", "Chapter 1"), Part("t.2", "Chapter 2"))) }
                docs { walkSent("A short test line.") }
                shot("large-text-send-page-sent")
            } finally {
                device.executeShellCommand("settings put system font_scale 1.0")
            }
        }

        step("long-lists") {
            val app = InstrumentationRegistry.getInstrumentation().targetContext.applicationContext as Application
            val db = Notebook(app)
            repeat(25) { i ->
                val chat = Draft()
                val turn = db.submit(Exchange("Chat number ${i + 1} about the harbour town", "", "test-model", "test-account"), chat)
                db.complete(chat.id, turn.seq, "A short test reply.")
            }
            launch()
            seed()
            docs {
                for (i in 3..25) addDoc(projectId, ProjectDoc("testdoc%015d".format(i), "Chapter notes number $i$TEST_SUFFIX"), "test-owner")
            }
            openProjectMenu()
            tap("Docs in this project…")
            shot("docs-list-25")
            goBack()
            typeMessage("A short test line.")
            tap("Send to Doc")
            Thread.sleep(2500)
            docs { walkChapters((1..35).map { Part("t.$it", "Chapter $it") }) }
            rule.onNodeWithTag("dropdown:Chapter").performClick()
            shot("chapter-menu-35")
        }

        step("long-drawer") {
            rule.onNodeWithContentDescription("Chats").performClick()
            shot("drawer-25-chats")
        }

        step("key-saved") {
            rule.onNodeWithContentDescription("Settings").performClick()
            tap("Connect a model")
            tap("OpenRouter")
            type("Your OpenRouter key", "sk-or-v1-" + "0123456789abcdef".repeat(4))
            shot("openrouter-key-typed")
            tap("Save key")
            Thread.sleep(1500)
            shot("openrouter-key-saved")
        }

        step("after-key") {
            shot("chat-after-key")
            rule.onNodeWithContentDescription("Settings").performClick()
            shot("settings-connected")
            tap("Connect a model")
            shot("connect-a-model-connected")
            tap("OpenRouter")
            tap("Remove key")
            shot("openrouter-remove-confirm")
        }

        assertTrue("Steps that failed:\n" + problems.joinToString("\n"), problems.isEmpty())
    }
}
