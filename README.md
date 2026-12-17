# Writer Companion

Installed Android dictation and chat companion for split screen with Google Docs. Separate conversations with offline speech and explicit hosted or private sends. Existing Writer is independent. Working copy: My Drive/GitHub/writer-companion, with its git history; GitHub builds it. A chat can belong to a project that holds Google Docs. The chat model never sees a document. Dictated or typed text can be sent to a Doc, and this build writes only to Docs whose title ends with “ — app test”.

## Install and update

Open https://github.com/stjohnbuilds/writer-companion/releases/latest. Choose Writer-Companion.apk under Assets on an ARM64 Android phone running Android 10 or later. Install or update in place. Do not uninstall to update, since local drafts would be lost. Choose Updates on 0.1.7 or Settings → Updates from 0.1.8. When a newer version is available tap Update. The app downloads the signed package and asks Android to install it. Android may require installation permission for this source. Grant microphone access when starting dictation. Stop dictation releases the microphone and finishes the latest words. Speech appends at the end of the active draft. Review before copying. Save important work separately in Drive.

The app uses its own Android sandbox, a private notebook.db database and a model extracted under noBackupFilesDir. No recording is deliberately stored. No credentials ship in the installer. First use requires room for the 188 MB installer, the application and roughly 143 MB of extracted model files. Drafts do not automatically follow a phone change.

## Build

Use JDK 21 and Android SDK 36. Set ANDROID_HOME. Install macOS CMake and Android NDK 28.2.13676358. Run ./build-speech.sh once and after dependency changes. Run ./fetch-model.sh to fetch and verify the eight English speech assets, then ./gradlew testDebugUnitTest lintRelease assembleRelease. Release requires the existing private signing material under Library/Application Support/WriterCompanion/Signing on the build Mac. Keep secrets out of the checkout and mirror. Never regenerate a different key for an update. Raise the default version code for each delivered update and verify with apksigner. Before replacing an installer run ./verify-release.sh with the previous APK as its argument. This checks the offline permission list, version increase, key, alignment, dependency versions and tests. Review the size and perform the device checks in RULES. Current signer SHA-256 8c3d2ae241eb1227f329fdbdf093b6ec22856c834c8800db38888abbb22820c6.

GitHub builds the app on Linux (ubuntu-latest); the speech build and model scripts run on macOS or Linux. Every push to main runs .github/workflows/build.yml: it builds the speech library and fetches the model (both cached), runs the unit tests, builds the release package, prints the test count, and uploads nothing. A release is published only by the manual Run workflow button on main. That job needs the repository secrets SIGNING_P12_BASE64 (the base64 text of the signing key file) and SIGNING_PASSWORD (its password, no newline). It writes them to the same place the Gradle file reads, signs, checks the signer certificate and the package, publishes a non-draft latest release tagged v plus the version name with exactly one asset named Writer-Companion.apk (the Update button needs that name), and deletes the key files. Rule is: the secrets are never printed, echoed or copied anywhere else. Every push to main also runs a screen walk: an emulator on GitHub installs the debug build, a UI test (app/src/androidTest) opens every screen with no real key and no Google sign-in, and one picture per screen is kept for three days as the screens artifact of the run. Debug builds allow screenshots; release builds block them only while a key is being typed. The debug build for the emulator is built with -Pabi=x86_64 and has no speech library. Raise the default build number in app/build.gradle before each release, because a release tag cannot repeat. publish-release.sh stays as the manual route.

For the debug-only AudioCheck activity supply a synthetic, harmless, mono 16 kHz signed little-endian 16-bit PCM clip in app/src/debug/assets/check.pcm. It logs only the test transcription. No test clip or diagnostic activity ships in release. The app shell uses Kotlin and Compose. Speech.kt is the offline engine and recorder. Drafts.kt serializes local saves. MainActivity.kt adapts to remaining width and height with the keyboard open. Model and library licence in app/src/main/res/raw/moonshine_license.txt.

## Ownership tree and growth plan

One Android application, one signed package, one draft store. The tree follows responsibility, not one module per feature. Revisit only when dependencies or tests show a real boundary. Keep product rules independent of device-specific code.

    app/src/main/java/books/companion/
      MainActivity.kt          Android permission and window lifecycle, rendering and user gestures
      ModelSettings.kt         private key entry, replacement and confirmed removal
      KeyVault.kt              Android Keystore AES-GCM and atomic private ciphertext file
      Updates.kt               in-app download progress and Android installer handoff
      ReleaseSource.kt         version, allowed hosts, size, digest, app and certificate checks
      Drafts.kt                Writer state owner, current input, speech completion and send lifecycle
      Composer.kt              bounded message box, recording and send controls
      ChatDrawer.kt            New chat, recent chats, rename and delete by press and hold, Settings
      ChatShell.kt             the chat's top bar (menu, project, model, Settings) and the get-started steps
      Settings.kt              chat model menu, theme and navigation controls
      GoogleDocuments.kt       the one owner of chat, project and Doc links: jobs, permission step, results
      DocsScreens.kt           the Docs screens: Doc bar in the chat, send screen, New project, Docs list, Add a Doc
      Pages.kt                 the full-screen page frame (top bar, Back), the saved screen path and its router
      Projects.kt              projects, their Docs and one default each; stored as JSON, no database change
      Marks.kt                 the four text colours, the step 1 and step 2 text readers, the append request builder and its read-back check
      DocsGateway.kt           Doc reads, making a Doc in a chosen folder, guarded append and guarded undo
      LocalProfile.kt          private HTTPS address validation and model discovery
      OpenRouter.kt            model profiles, context limit and validated stream
      Notebook.kt              private SQLite records and schema migrations
      speech/
        SpeechSession.kt       one link from Writer to speech, session lifetime and failure reporting
        SpeechService.kt       one private recording job in a separate Android process
        Speech.kt              AudioRecord capture, bounded queue, local decoder and partial-line assembly
    app/src/test/              deterministic behaviour and failure cases
    app/src/debug/             synthetic speech fixture only, excluded from release
    fetch-model.sh             pinned speech assets with checksums
    build-speech.sh            reproducible speech dependency build, no runtime downloads

Speech events move through one path. The UI requests permission. Writer captures the starting draft and asks one session to start. Only the private service owns the microphone and decoder. Each hypothesis replaces the current spoken span, never earlier typed text. Writer is the only component allowed to save. Stop drains queued speech before unlocking the editor. Process loss ends the session, keeps received text, reports the stage and permits an explicit retry. The service cannot edit the database or contact Google. The separate process is a fault boundary, not a security sandbox.

### Reserved responsibilities, not yet implemented

- Conversation owns mode, explicit Send, immutable input and current book. Quick, Normal and Deep change context depth only. Permissions are reset separately.
- Interpretation receives bounded material, proposes intent and exact source spans. No model credentials or raw API calls in the UI. No generated prose or destructive action on an approximate match.
- Library owns a single index of authorized sources and stable positions. Separate shared universe, series, individual book, act, chapter and scene. Record time, status and origin. Retrieve candidates in code, rank ambiguous meaning with the model and require evidence. A re-read alone cannot write.
- Editing owns validation, authorship, preview, apply receipt and guarded inverse. Only its Google gateway may write to selected documents. Re-read after uncertain outcomes. Do not duplicate the manuscript locally as an editable master.
- Plot and continuity reuse the same library and action gate. Preserve approval history, invalidate affected references on change, and surface conflicts before changing related documents.
- Backup and release verify copies and in-place upgrades independently of the interactive writing flow. A new device needs a restore path. Application updates alone do not transfer records.


## Public release runbook

Rule is: release only on request. Keep personal names, local paths, correspondence, credentials and account details out of all commits and binaries. Use a GitHub noreply address. Review every file and generated archive. The app contacts GitHub only after the user requests an update. Network permission does not authorize sending any draft.

1. Read RULES and current TODO. Build as above after increasing buildNumber. Run ./verify-release.sh with the previous signed APK. Check the app ID, permissions, certificate and version in the release. Confirm public repository and access to the original key without sharing it.
2. Test that exact build over the previous version with a synthetic draft. Check permission denial, recording, loss and retry, small layouts, Updates and cancellation. Record the tested SHA-256. Commit and push reviewed code to main.
3. Run ./publish-release.sh TESTED_SHA256 'Short changes' with authenticated GitHub CLI. A draft remains private until the remote file digest matches. If interrupted, inspect the draft by tag, verify the digest and resume without creating duplicate versions. Never replace a published tag with different bytes.
4. Verify latest and size online. Keep only the latest active installer asset after successful upgrade. Keep release history in Git. Replace the single Drive backup after verification. Distinguish web verification from phone testing.
5. Play migration is optional. Before enrolling verify the original signing key backup. Supply that same signing identity to Play with explicit authorization, keep the same package, increase the version, test an in-place update and retained drafts before retiring this route. Replace the Updates action at its single entry point.

### Conversation and model boundary

Future book-aware chat selects project, optional book, source permissions, current location and revision. Assemble shared writing rules, project rules, eligible extracts and current request on each turn. A new selection must never silently reuse unrelated text. Only use linked books when explicitly requested and permitted. Keep cloud versus local visible. Switching a profile changes address, model, protected credential and capability budget, never manuscript authority. A cloud request must respect the user's approval for the specific material. No automatic rerouting. OpenRouter endpoint https://openrouter.ai/api/v1 with @preset/writer-companion. Confirm the expected Qwen model and privacy choices before sending. Keep instructions in the application. The preset and key are independent. No provider connection ships in 0.1.5.


## Chat

Open the top-left menu for New chat and Recent chats; press and hold a chat to rename or delete it. Settings is the gear at top right and a row in the drawer. The model name under the project name is a menu for hosted models. Settings → Connect a model opens separate OpenRouter and Local screens. Type or dictate. Stop to review, cancel to restore the text from before recording, or tap the arrow to finish capture and request a reply. Confirm the first cloud send after changing model or key. Test with a harmless greeting before sending writing. The chat model never sees a Doc and cannot change files; its system prompt says so. Only the app writes to a Doc, and only the cleaning steps’ output, through Send to Doc. Protect unpublished material according to the service terms.

The current input survives interruption in the existing private database. No draft browser. Each chat has its own input. The latest 100 exchanges per chat are displayed. Clear conversation removes that chat’s messages on this phone after confirmation. A request uses at most eight consecutive prior exchanges with the same route and key session, capped at 16000 characters. Replacing the key or changing the route never forwards other routes' history. Do not paste keys into the chat. No automatic retries. A stopped or interrupted request may already have incurred usage. Incomplete replies are temporary and never sent as history.

Each deliberate Send saves the submitted text and clears only its own input in one transaction. Keep typing or dictating while a reply arrives. New messages wait in order. A running request uses only earlier completed messages in the same chat and credential scope. Stop reply interrupts generation independently of the microphone. Stop or failure holds subsequent requests in that chat as unsent. Interrupted messages remain visible and can be returned to an empty composer with Edit message. Nothing automatically replays after restart. These are chat requests only. No document editing or attachment uploads.

## Connections

The model menu under the project name is the only place to choose a hosted model. Open Settings → Connect a model → OpenRouter for the key, and to switch back to OpenRouter from Local. Existing keys stay in their original encrypted file. Local has an encrypted list of named profiles, separate context and one selected model, so the arrow disappears when Local is active. Switching connections requires explicit selection. No automatic fallback.

Use a private OpenAI-compatible HTTPS endpoint with a certificate trusted by Android. Enter the root URL or /v1, the local server key if required, and an exact model ID. Find models queries /v1/models without sending chat. Save connection stores the details without proving reachability. Choose Use Local and send a harmless test. Edit requires re-entry of an existing local key so changing the address cannot forward the saved key. Local chat expects a streamed /v1/chat/completions response identifying the requested model. No plain HTTP, redirects, automatic VPN activation or network switching. On launch the app removes its cached installer only when the same package is already installed at that version or later.

Projects and Docs. The Docs feature does three things: chats, projects, and each project’s Docs with one default. Rule is: every control lives in one place, and every drop-down is a standard Material 3 drop-down.
- Tap the project name at the top. Its menu is the only place to choose a project for this chat, make a new one, or open the project's Docs (make one the default, remove one, add one). Connections no longer has a Google Docs page.
- A project holds a list of Docs and one default. A chat in a project writes to the project’s default Doc. The drop-down above the composer changes which Doc the project writes to, and the Doc chosen becomes the default.
- Add a Doc, one flow with two ways in. Pick an existing Doc: Google’s picker opens, and the Doc picked becomes the default. Or make a new Doc: type its name, then Google’s picker opens so the author browses to the Drive folder it goes in and picks it. A Doc is never made without a chosen folder and there is no default folder. The new Doc becomes the default.
- The app can only see a Doc after it has been picked there once, or when the app made it, so a Doc made elsewhere is invisible until picked.
- Removing a Doc from a project never touches Drive. Taking a chat out of its project never touches the project.

Send to Doc. Review the words in the composer, tap Send to Doc, choose the chapter (load the chapters once) and tap Send. The words go in one new paragraph at the end of that tab, in one revision-guarded request, then are read back and checked word for word and colour for colour. Remove sent text deletes exactly that paragraph, and only while the Doc has not changed since. This build refuses any Doc whose title does not end with “ — app test”, and names a new Doc that way. The ordinary arrow still sends to chat only and skips the Doc.

## Cleaning steps and text colours

Rule is: text in a manuscript Doc is marked only by plain text colour, never by suggested edits. The colours are final and live in one place, Marks.kt.

- The author’s own dictated words: dark blue 12338c, the colour already used in the draft’s headings.
- Step 1’s changes and additions, written in [square brackets]: purple 8E5BD6.
- Step 2’s suggested additions and swaps: bright pink E0559B.
- Step 2’s suggested cuts: faded pink F4A6C8 with a line through them. The original words stay.

Step 1, the cleaner. Wired, and empty today: the pass-through returns the dictation unchanged. The slot is DocumentAccess.cleaner, type Cleaner in Marks.kt.
- Receives one string: the raw dictation exactly as it is in the composer when Send is confirmed, trimmed at both ends. Nothing else: no chat history and no text from the Doc.
- Returns one string: the story text. Rule is: words the cleaner changed or added are wrapped in [square brackets]; everything outside brackets is the author’s words in the author’s order. The cleaner never moves text. An unclosed [ is treated as plain text.
- The app turns each bracket pair into a purple piece and everything else into a dark blue piece (piecesFromCleaned), then writes them. If the cleaner throws, nothing is written.
- It runs on a background thread, so it may call a server. It has no timeout of its own yet; the cleaner must bound itself.

Step 2, the proofreader. Rule is: it runs only on a finished scene, only when the author asks, never while dictating. Not wired to a Doc yet; its text reader is built and tested so it can be added at one entry point.
- Returns the scene text with suggestions written as tags: {--cut--} for a cut, {++add++} for an addition, and {~~old~>new~~} for a swap. Step 1’s [brackets] may stay in the text and keep their purple. A tag with no closing part stays plain text. Tags do not nest.
- piecesFromProofread turns the tags into colours: a cut is faded pink with a line through it, an addition is bright pink, and a swap is the old words as a cut followed by the new words as an addition. It never deletes or rewrites the author’s words.
- Not built: sending a finished scene back into the Doc with these colours. Writing a scene needs a replace-in-place path that does not exist yet, because the append path only adds new words.

Re-read rule. When the author reads a line back word for word, step 1’s purple marks on that line are cleared. Not coded. Open: whether the brackets themselves go as well as the purple colour.

Each chat displays up to 100 exchanges. A request includes up to eight recent completed exchanges within 16,000 characters, stopping at a model or account change. No automatic summaries. Add each private address separately under Local and use the dropdown to switch manually.
