# Writer Companion

Private installed Android dictation and chat companion for split screen with Google Docs. First stage is offline speech and editable local drafts. Existing Writer is independent. Code at ~/Dev/writer-companion. No manuscript access in this stage.

## Install and update

Open My Drive → GitHub → writer-companion → Install → Writer Companion.apk on an ARM64 Android phone running Android 10 or later. Install or update in place. Do not uninstall to update, since local drafts would be lost. This private build has no network permission. Grant microphone access when starting dictation. Pause releases the microphone and finishes the latest words. Speech appends at the end of the active draft. Review before copying. Save important work separately in Drive.

The app uses its own Android sandbox, a private notebook.db database and a model extracted under noBackupFilesDir. No recording is deliberately stored. The app contains no model credentials or cloud authorization. First use requires room for the 171 MB installer, the application and roughly 143 MB of extracted model files. Drafts do not automatically follow a phone change.

## Build

Use JDK 21 and Android SDK 36. Set ANDROID_HOME. Run ./fetch-model.sh to fetch and verify the eight English speech assets, then ./gradlew testDebugUnitTest lintRelease assembleRelease. Release requires the existing private signing material under Library/Application Support/WriterCompanion/Signing on the build Mac. Keep secrets out of the checkout and mirror. Never regenerate a different key for an update. Raise the default version code for each delivered update and verify with apksigner. Current signer SHA-256 8c3d2ae241eb1227f329fdbdf093b6ec22856c834c8800db38888abbb22820c6.

For the debug-only AudioCheck activity supply a synthetic, harmless, mono 16 kHz signed little-endian 16-bit PCM clip in app/src/debug/assets/check.pcm. It logs only the test transcription. No test clip or diagnostic activity ships in release. The app shell uses Kotlin and Compose. Speech.kt is the offline engine and recorder. Drafts.kt serializes local saves. MainActivity.kt adapts to remaining width and height with the keyboard open. Model and library licence in app/src/main/res/raw/moonshine_license.txt.
