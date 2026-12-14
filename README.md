# Writer Companion

Installed Android dictation and chat companion for split screen with Google Docs. Separate conversations with offline speech and explicit hosted or private sends. Existing Writer is independent. Code at ~/Dev/writer-companion. An explicitly selected document can be previewed on the phone. Chat cannot read or change it.

## Install and update

Open https://github.com/stjohnbuilds/writer-companion/releases/latest. Choose Writer-Companion.apk under Assets on an ARM64 Android phone running Android 10 or later. Install or update in place. Do not uninstall to update, since local drafts would be lost. Choose Updates on 0.1.7 or Settings → Updates from 0.1.8. When a newer version is available tap Update. The app downloads the signed package and asks Android to install it. Android may require installation permission for this source. Grant microphone access when starting dictation. Stop dictation releases the microphone and finishes the latest words. Speech appends at the end of the active draft. Review before copying. Save important work separately in Drive.

The app uses its own Android sandbox, a private notebook.db database and a model extracted under noBackupFilesDir. No recording is deliberately stored. No credentials ship in the installer. First use requires room for the 188 MB installer, the application and roughly 143 MB of extracted model files. Drafts do not automatically follow a phone change.

## Build

Use JDK 21 and Android SDK 36. Set ANDROID_HOME. Install macOS CMake and Android NDK 28.2.13676358. Run ./build-speech.sh once and after dependency changes. Run ./fetch-model.sh to fetch and verify the eight English speech assets, then ./gradlew testDebugUnitTest lintRelease assembleRelease. Release requires the existing private signing material under Library/Application Support/WriterCompanion/Signing on the build Mac. Keep secrets out of the checkout and mirror. Never regenerate a different key for an update. Raise the default version code for each delivered update and verify with apksigner. Before replacing an installer run ./verify-release.sh with the previous APK as its argument. This checks the offline permission list, version increase, key, alignment, dependency versions and tests. Review the size and perform the device checks in RULES. Current signer SHA-256 8c3d2ae241eb1227f329fdbdf093b6ec22856c834c8800db38888abbb22820c6.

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
      ChatDrawer.kt            new chat and recent chat selection
      Settings.kt              chat model menu, theme and navigation controls
      GoogleDocuments.kt       per-chat selection, permission flow and preview
      DocsGateway.kt           document reads and isolated formatting test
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


## Chat on 0.1.9

Open the top-left menu for New chat and Recent chats. Settings lives at top right in the drawer and the conversation. The separate arrow beside it switches hosted models. Connections opens separate OpenRouter and Local screens. Type or dictate. Stop to review, cancel to restore the text from before recording, or tap the arrow to finish capture and request a reply. Confirm the first cloud send after changing model or key. Test with a harmless greeting before sending writing. There is no document access. Protect unpublished material according to the service terms.

The current input survives interruption in the existing private database. No draft browser. Each chat has its own input. The latest 100 exchanges per chat are displayed. Clear conversation removes that chat’s messages on this phone after confirmation. A request uses at most eight consecutive prior exchanges with the same route and key session, capped at 16000 characters. Replacing the key or changing the route never forwards other routes' history. Do not paste keys into the chat. No automatic retries. A stopped or interrupted request may already have incurred usage. Incomplete replies are temporary and never sent as history.

Each deliberate Send saves the submitted text and clears only its own input in one transaction. Keep typing or dictating while a reply arrives. New messages wait in order. A running request uses only earlier completed messages in the same chat and credential scope. Stop reply interrupts generation independently of the microphone. Stop or failure holds subsequent requests in that chat as unsent. Interrupted messages remain visible and can be returned to an empty composer with Edit message. Nothing automatically replays after restart. These are chat requests only. No document editing or attachment uploads.

## 0.1.13 connections

Tap the arrow beside Settings for a hosted model. Open Settings → Connections → OpenRouter for the key and model choices. Existing keys stay in their original encrypted file. Local has an encrypted list of named profiles, separate context and one selected model, so the arrow disappears when Local is active. Switching connections requires explicit selection. No automatic fallback.

Use a private OpenAI-compatible HTTPS endpoint with a certificate trusted by Android. Enter the root URL or /v1, the local server key if required, and an exact model ID. Find models queries /v1/models without sending chat. Save connection stores the details without proving reachability. Choose Use Local and send a harmless test. Edit requires re-entry of an existing local key so changing the address cannot forward the saved key. Local chat expects a streamed /v1/chat/completions response identifying the requested model. No plain HTTP, redirects, automatic VPN activation or network switching. On launch the app removes its cached installer only when the same package is already installed at that version or later.

Settings → Connections → Google Docs offers a single selected file per chat. Choose document previews the opening of each tab. Refresh after external edits. Only phones retaining an unfinished sample from 0.1.11 offer Send to test Doc above the composer. Stop dictation first, review the entire input and confirm Send to Google Docs. The ordinary arrow still sends to chat. This one-time check skips the chat model and adds a fixed bracketed note after the exact input. Reuse the original empty file, write to the visible first tab and check both colours automatically. Done removes the local sample link. Remove sample text checks the verified revision. No new sample files are created.

Each chat displays up to 100 exchanges. A request includes up to eight recent completed exchanges within 16,000 characters, stopping at a model or account change. No automatic summaries. Add each private address separately under Local and use the dropdown to switch manually.
