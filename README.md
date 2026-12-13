# Writer Companion

Private installed Android dictation and chat companion for split screen with Google Docs. First stage is offline speech and editable local drafts. Existing Writer is independent. Code at ~/Dev/writer-companion. No manuscript access in this stage.

## Install and update

Open My Drive → GitHub → writer-companion → Install → Writer Companion.apk on an ARM64 Android phone running Android 10 or later. Install or update in place. Do not uninstall to update, since local drafts would be lost. This private build has no network permission. Grant microphone access when starting dictation. Pause releases the microphone and finishes the latest words. Speech appends at the end of the active draft. Review before copying. Save important work separately in Drive.

The app uses its own Android sandbox, a private notebook.db database and a model extracted under noBackupFilesDir. No recording is deliberately stored. The app contains no model credentials or cloud authorization. First use requires room for the 186 MB installer, the application and roughly 143 MB of extracted model files. Drafts do not automatically follow a phone change.

## Build

Use JDK 21 and Android SDK 36. Set ANDROID_HOME. Install macOS CMake and Android NDK 28.2.13676358. Run ./build-speech.sh once and after dependency changes. Run ./fetch-model.sh to fetch and verify the eight English speech assets, then ./gradlew testDebugUnitTest lintRelease assembleRelease. Release requires the existing private signing material under Library/Application Support/WriterCompanion/Signing on the build Mac. Keep secrets out of the checkout and mirror. Never regenerate a different key for an update. Raise the default version code for each delivered update and verify with apksigner. Before replacing an installer run ./verify-release.sh with the previous APK as its argument. This checks the offline permission list, version increase, key, alignment, dependency versions and tests. Review the size and perform the device checks in RULES. Current signer SHA-256 8c3d2ae241eb1227f329fdbdf093b6ec22856c834c8800db38888abbb22820c6.

For the debug-only AudioCheck activity supply a synthetic, harmless, mono 16 kHz signed little-endian 16-bit PCM clip in app/src/debug/assets/check.pcm. It logs only the test transcription. No test clip or diagnostic activity ships in release. The app shell uses Kotlin and Compose. Speech.kt is the offline engine and recorder. Drafts.kt serializes local saves. MainActivity.kt adapts to remaining width and height with the keyboard open. Model and library licence in app/src/main/res/raw/moonshine_license.txt.

## Ownership tree and growth plan

One Android application, one signed package, one draft store. The tree follows responsibility, not one module per feature. Revisit only when dependencies or tests show a real boundary. Keep product rules independent of device-specific code.

    app/src/main/java/books/companion/
      MainActivity.kt          Android permission and window lifecycle, rendering and user gestures
      Drafts.kt                Writer state owner, selection, edit and undo, ordered persistence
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
