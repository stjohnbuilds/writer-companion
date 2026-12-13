# Development history

## 13 December 2026 — Offline Android trial 0.1.3

Rule is: an installed companion adapts to the actual available area on ordinary and folding Android phones. Local typing and speech must work without credentials. Google Docs remains separate.

Inspected the official Moonshine Android transcription example and library source, Android multi-window and audio sharing guidance, live transcript and explicit send patterns from the existing W2 plan. Used Android AudioRecord plus a separate bounded decoder queue to release the microphone on pause and flush the tail. Source references https://github.com/moonshine-ai/moonshine/blob/main/docs/examples.md and https://developer.android.com/media/platform/sharing-audio-input and https://developer.android.com/develop/ui/views/layout/support-multi-window-mode.

ARM64 API 36 emulator only. Generated short audio produced partial and final text on two runs. The correction phrase came back in past tense. A vocabulary hint did not reliably resolve that issue and was removed. No correction commands executed. Initial recording stayed open in silence until paused after 39 seconds. Version 1 draft survived force-stop and signed update to 2. Two drafts were reopened. Version 3 retained prior writing. After finding a hidden editor in a short window, tested typing with keyboard in 1584×1300, 920×1450 and 1080×2340 emulator layouts. No actual fold hinge, hardware microphone, long session, real model connection or cloud write tested.

Three unit tests completed. Lint had zero errors and seven warnings about dependency updates, ChromeOS, backup configuration and the bundled licence. APK signature, alignment and eight model hashes checked. APK 171318874 bytes, SHA-256 4ffb2486a4b197a4109a91a8a5f984da43f7b75fdfbbf161f834a50d78cfa0ab. Keep the current installer under Install in the Drive mirror. No cloud backup for draft text in this trial.
