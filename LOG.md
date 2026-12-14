# Development history

## 13 December 2026 — 0.1.4 dictation recovery

Rule is: fix failures inside their owner. Isolate native speech from the editor and keep one save and transcription route. See README ownership tree and RULES. Prior Fold failure immediately after Pause appeared was not reproducible on the emulator. No phone log available. Inspected Android Messenger lifecycle https://developer.android.com/develop/background-work/services/bound-services and native crash reports https://github.com/microsoft/onnxruntime/issues/27282 and https://github.com/microsoft/onnxruntime/issues/27884 . Rebuilt the native binding against runtime 1.25.1 to replace 1.23.2. Bundled notices. Preparation and finishing have watchdogs. Silence has no timer.

Emulator observed signed upgrade with draft retained, normal, narrow and short windows, pause, resume and cold reopen. Debug permission refusal left typing available. Terminating only the debug speech worker retained the editor process and text, reported interruption and allowed manual restart. Separate synthetic PCM transcription ran twice and misheard a correction as past tense. No live microphone accuracy evidence. Three JVM cases ran, lint reported nine warnings and no errors. Release 186423821 bytes, no Internet permission, SHA256 a86d19c2444ce81a072d4dbb55bb61d1d66ca0efd918dc2d3c5c26bec2623e71. No off-device draft restoration. Physical phone trial outstanding.

## 13 December 2026 — Offline Android trial 0.1.3

Rule is: an installed companion adapts to the actual available area on ordinary and folding Android phones. Local typing and speech must work without credentials. Google Docs remains separate.

Inspected the official Moonshine Android transcription example and library source, Android multi-window and audio sharing guidance, live transcript and explicit send patterns from the existing W2 plan. Used Android AudioRecord plus a separate bounded decoder queue to release the microphone on pause and flush the tail. Source references https://github.com/moonshine-ai/moonshine/blob/main/docs/examples.md and https://developer.android.com/media/platform/sharing-audio-input and https://developer.android.com/develop/ui/views/layout/support-multi-window-mode.

ARM64 API 36 emulator only. Generated short audio produced partial and final text on two runs. The correction phrase came back in past tense. A vocabulary hint did not reliably resolve that issue and was removed. No correction commands executed. Initial recording stayed open in silence until paused after 39 seconds. Version 1 draft survived force-stop and signed update to 2. Two drafts were reopened. Version 3 retained prior writing. After finding a hidden editor in a short window, tested typing with keyboard in 1584×1300, 920×1450 and 1080×2340 emulator layouts. No actual fold hinge, hardware microphone, long session, real model connection or cloud write tested.

Three unit tests completed. Lint had zero errors and seven warnings about dependency updates, ChromeOS, backup configuration and the bundled licence. APK signature, alignment and eight model hashes checked. APK 171318874 bytes, SHA-256 4ffb2486a4b197a4109a91a8a5f984da43f7b75fdfbbf161f834a50d78cfa0ab. Keep the current installer under Install in the Drive mirror. No cloud backup for draft text in this trial.

## 13 December 2026 — Delivery check

Rule is: verify remote availability before announcing an update. The synced folder was empty online during upload. Confirmed one installer online at 177.8 MB as displayed by Drive and compared the local synced file byte-for-byte against the release. A Drive link alone cannot resolve Samsung Auto Blocker. Proposed owner-only Play internal testing in TODO. No enrollment, credentials or app changes made.

## 13 December 2026 — GitHub distribution

References inspected before implementation. Firefox Android sends users to an external distribution page for updates https://support.mozilla.org/en-US/kb/update-latest-version-firefox-android . Use the same handoff with GitHub's stable latest URL https://docs.github.com/en/repositories/releasing-projects-on-github/linking-to-releases and explicit dialog dismissal https://developer.android.com/develop/ui/compose/components/dialog . Preserve the same signing identity for a potential Play move https://developer.android.com/studio/publish/app-signing . No signing key transfer authorized.

0.1.5 emulator saw a retained draft after update, visible installed version, keyboard dismissal, Cancel and back, and a disabled Updates button during recording. Inspected normal, narrow and short windows. Short dialog scrolls. Narrow header hides the title instead of clipping it. Chrome first launch handled browser handoff on the emulator, no authenticated mobile download or absent-browser test. No permissions added. W2 long dictation, phone upgrade and automatic comparison remain open.

Verified 0.1.5 was latest on private GitHub with one APK matching local SHA-256 and size. Emulator stayed in listening mode for over a minute with no audio, then returned to the draft on pause. No automatic update detection. Prepared a test-only six-tab partial Docs response. Validated unique nested IDs, repeated titles and UTF-16 offsets during generation. No actual Docs request, targeting implementation or live reconciliation test yet.

## 13 December 2026 — Provider preparation

Recorded project and series selection per conversation and optional book. Configured a single-model OpenRouter preset with provider data collection denied and zero retention requested. Catalogue checks only. Android credential entry and live model comparison pending. No manuscript or diagnostic text sent.

## 13 December 2026 — Key storage 0.1.6

Model opens a secure dialog bound to the activity. Only KeyVault handles an app-private, non-backed-up file protected by Android Keystore AES-GCM. Save reads back before reporting local success. Existing release signing and offline permission checks retained. Tested synthetic entry and saved status across process restart, invalid replacement, cancellation, confirmed removal and upgrade with a draft on the emulator. Inspected normal and narrow main screen, secure form via accessibility bounds. Real credential, physical keyboard and live requests not tested. See TODO for references.

Synthetic replacement confirmed locally and in short-window accessibility state. Draft intact on returning to passport dimensions. The OpenRouter catalogue listed Qwen4 35B A3B, Kimi K3 and Claude. Preset only specifies Qwen. Quick model selection is planned separately. Price markers refer to billing, since local models also process tokens.
Private latest release v0.1.6 verified against signed APK, 186456589 bytes, SHA256 1de4e074322e724731225bc42aed51237957ce40a813449e4b401c565c5c7144. Physical phone check pending.

## 13 December 2026 — 0.1.7 direct updates

Rule is: no browser handoff on update checks. New app checks a public release only on request and verifies a fixed package, SHA-256, version and installed signing certificate before Android handles consent. Earlier distribution files withdrawn. Map source paths during native compilation and reject local path markers in release archives. Emulated install over 0.1.6, microphone start and pause and failed lookup before release. No device-level consent verified yet. Preserve app signing identity and keep unpublished keys outside the tree.

Public latest v0.1.7 verified by signed-out metadata and download response. Writer-Companion.apk is 186489977 bytes, SHA256 5f6d08698ec1e972d484142b92d487da1d57fc5adfab54e75038d284046cbb63. Matched local Drive installer. Remote Drive sync unverified. The original browser-based version needs one manual upgrade.

Rule is: when changing networks, keep the same verified local service and preserve unsent text. Recorded LAN and tailnet failover checks in TODO. No automatic resend or cloud fallback. No network switching implemented in this release.

Android emulator with the new updater built at version code 6 fetched public 0.1.7 in-app, displayed progress, reached Android source permission, returned to Update, installed and reopened with the test draft intact. Updates then reported current. This simulation exercises the new updater, which was absent in the original 0.1.6. Physical device installation and recovery from denied permission remain unverified.

## 13 December 2026 — 0.1.8 single conversation

Rule is: keep speech and typed input in the same bounded composer. Preserve the original light palette and icon. Reviewed the mobile reference and https://developer.android.com/develop/ui/compose/components/switch for a saved Settings toggle. Fixed the hidden caret under a short keyboard window with native line limits. Writer owns input through reply completion. Notebook migration adds exchanges without deleting existing input. Key changes reset consent and context. Only explicit sends reach the selected OpenRouter route.

Checked ten unit tests, signing, alignment, permissions and package scan. Installed over 0.1.7 on an emulator with existing input. Checked recording start, cancellation, model and theme persistence, missing key, update error and retry. Inspected tall, narrow and wide windows. Separate disposable mock provider verified streaming, interruption, retry and conversation restart. Real paid provider response, account-specific preset behaviour, physical keyboard and Fold testing remain open.

Public latest v0.1.8 verified without sign-in, 186522745 bytes. SHA256 cb5adc59e9c805bf3117b347dd5df0fffeda760fe6b8a71cc59757844123bdad. Replaced local Drive installer, remote Drive sync unverified. Retired the previous installer asset.

## 13 December 2026 — Chat follow-up plan

Rule is: a reply must never own the next input. Short phone trial confirmed hosted reply and compact dictation. Traced shared input lifecycle and recorded the open delivery order in TODO. No build or deployment in this planning step.

## 13 December 2026 — Ordered requests and project chats

Rule is: keep submitted instructions distinct from the editable message and account for each correction across document revisions. Updated the open roadmap after inspecting the latest handover and mobile navigation references. Library has 75 numbered checks, with 67 labelled real and 8 invented, differing from the stated split. No production documents or app behaviour changed.

## 13 December 2026 — 0.1.9 chat drawer and follow-ups

Rule is: save each input in its originating chat. Only the matching answer can update a sent row. Notebook v3 assigns existing conversation rows to the latest input and indexes by chat and sequence. Writer runs explicit requests in order. No automatic restart after interruption. Existing key management is reached through Connections. No changes to speech recognition or signing identity.

Verified signed upgrade from 0.1.8 with unsent input, normal and narrow layout, drawer settings and recording on the emulator. Separate disposable test provider verified synthetic v2 migration, three ordered sends with fourth input preserved across chat changes, stop during recording and forced restart without replay. Real hosted follow-ups on a Fold remain unverified.

Public latest v0.1.9 verified without sign-in, 186571897 bytes. SHA256 2e7c4a1f9b458a2fc0dcfbee4ea5db5c17d11a44129e78e8b667fcbdda962216. Replaced local Drive installer, remote Drive sync unverified. Retired previous installer asset.

## 13 December 2026 — 0.1.10 provider navigation, stopping and cache

Rule is: give deliberate cancellation precedence over errors from closing a stream. Separate connection management from the model shortcut. Use the navigation pattern in https://developer.android.com/design/ui/mobile/guides/patterns/settings with matching button and destination names. Settings now opens explicit Connections and Updates buttons. ModelSettings owns two encrypted configurations. ChatTransport shares streaming, isolates addresses and keys, and never redirects. Cache cleanup checks installer package and version before removal under the same lock as replacement.

Checked 13 unit tests, archive, permissions, signature and alignment. Inspected normal and narrow layouts, confirmed a synthetic saved key persisted and checked a private profile with a dummy host. Tested disappearance of the model selector in Local. Disposable debug fixture closed a simulated request with an error before and after a token, verified user stop versus real failure display, and verified cached installer deletion on launch. Physical phone, actual private HTTPS, discovery, local streaming and LAN handoff remain unverified.

Verified signed in-place upgrade over 0.1.9 with retained input. Public latest v0.1.10 available without sign-in, 186604665 bytes. SHA256 44597e4215668cdca8dda8decd05da3c9f20367c1dd9db25f45c7c15a26a8f69. Replaced local Drive installer, remote Drive sync unverified. Retired previous installer asset.

## 13 December 2026 — 0.1.11
Added selected document preview and isolated formatting test through GoogleDocuments and DocsGateway. Added named private connections through ModelSettings and existing vault. Unit tests, lint, archive, signature and upgrade checks ran. Synthetic emulator retained composer text, accepted microphone retry after denial and stopped recording. Checked normal and narrow connection controls via accessibility and confirmed manual selection survived restart. Google flow returned on cancellation after a network error. Real account, formatting, device audio and private service still require live checks.

Verified signed in-place upgrade over 0.1.10 with retained input. Public latest v0.1.11 available without sign-in, 188120999 bytes. SHA256 0cb4c34e6a53bd429cd37f6bd6f06b8de4dbc3fa872724277bf5a3955d3a6ed7. Replaced local Drive installer, remote Drive sync unverified. Retired previous installer asset.

Reviewed the updated workflow and session workload. Kept private reference data outside the release and recorded follow-up checks.

## 13 December 2026 — 0.1.12
The phone created an empty document. Tab metadata belongs under tabProperties, confirmed against the discovery schema. Updated the common reader and corrected synthetic fixtures. Removed sample creation and manual checks. Recover only a saved original empty sample on explicit retry with revision guard and automatic readback. Single shared nib geometry with centered slit and adaptive launcher. Verified unit tests, lint, signature, package and emulator upgrade retaining input. Inspected launcher and header, checked normal and narrow retry and skip with synthetic preferences. Live account and colour check pending.

## 13 December 2026 — 0.1.13
Combined the unpublished intermediate patch with an explicit send of reviewed composer text to the previously created sample. Normal chat remains separate. Verified upgrade from 0.1.11, retained input and Settings footer at normal and narrow widths. Synthetic sample preferences exercised review, resize, cancellation and Google network failure. Unit tests covered nested tabs and 2,000 words including Unicode and a paragraph break. Signed-in testing still needed.

Verified public latest v0.1.13 and direct download path, 188137947 bytes. SHA256 0fa4943e49d32a7ffb27444cb8eadf110b8d334770377bdcf9854e355865aafa. Retired previous installer. Local Drive copy matches, remote installer sync unverified.

## 13 December 2026 — menu candidate and feasibility gate
Reproduced misplaced platform menu in the right split pane. Moved hosting into the same bounded chat layout, below the arrow. Settings owns model items and Writer still owns selection. Checked signed 0.1.14 candidate over 0.1.13, tall, right and lower split panes, restart, keyboard and dismissal. Release remains bundled with future changes. The current public build is 0.1.13. A hosted synthetic interpretation trial chose a clear temporary destination correctly but guessed an ambiguous target and mishandled a withdrawn sentence. Keep writes gated.

## 13 December 2026 — hosted interpretation study

Rule is: test natural mixed speech before enabling writes. Synthetic, isolated requests exercised the configured hosted model outside the app. No speech recognition, credentials in fixtures, live book access or changes to runtime code. Five requests per method and scenario. On 66 short cases the baseline matched 267/330 and revised instructions 279/330. Incorrect guesses on 35 ambiguous targets fell from ten to zero. Offline checks rejected 24 of the 51 revised failures and missed 27. An informal return after a temporary insert repeatedly failed even with more reply space. At the longest tested length all five full rewrites cut off, while numbered selections matched four times. Keep the active destination distinct from a side trip. Preserve source spans and check every action, including rereads and dialogue. Evidence, limitations, scoring and repeat instructions are in section K of the private handover. Recheck W6 and W8 before a separate simulation. No release.

Rule is: separate private chat evidence, provisional intent and measured outcomes. The private handover contains the repeatable synthetic study, source captures and date-separated development and evaluation tables. Only selected excerpts have provisional labels. No historical file versions were captured. No private examples were run through a hosted model. A conflicting test format invalidates the exceptions-only comparison.
