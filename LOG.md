# Development history

## 16 December 2026 — Screen walk no longer fails on download limits

Rule is: the screen walk keeps its own saved copy of the libraries it downloads and saves it only after a walk that passed. It needs test libraries the build job never fetches, and fetching them again on every push made the public library site refuse with "too many requests", so the walk failed at random and then passed on a re-run. If the site still refuses, the walk waits two minutes and tries once more.

## 16 December 2026 — Layout pass, round 7

Rule is: while dictating, the screen says in words what each control does, and Send waits until dictation has stopped so stopping, cancelling and sending cannot be confused. A status word means one thing across the app: Active for the connection in use, Saved for one that is stored but not in use, Not set up for none; Saved is never described as Connected because it has not been tested.

## 16 December 2026 — Layout pass, round 6

Rule is: an error says what happened and what to do next, in plain words. A reply that did not arrive says so and offers Try again, which sends the last question again through the same path as the send arrow, so the connect-a-model check still applies. Clearing a conversation names the conversation first.

## 16 December 2026 — Layout pass, round 5

Rule is: anything that deletes or removes asks in the same kind of dialog, with Cancel and a red Remove. The key page offers Open openrouter.ai and Paste so a first-time user is not stuck without a key. The row of the Doc chip and the send button keeps its width when the button changes to Sent.

## 16 December 2026 — Layout pass, round 4

Rule is: the biggest button never does the destructive thing. On the saved page Done is the main button and removing the sent text is quiet and asks first. Words already sent to a Doc cannot be sent again until they change or are removed. Outlined buttons carry the accent colour so they do not look switched off.

## 16 December 2026 — Layout pass, stage 3b

Rule is: one thing has one name. Setting up a model is called “Connect a model” in the steps, Settings, the snackbar and the rows. A problem from Google reads in plain words and is shown with a warning icon; it is cleared when the screen that asked for it closes. The Doc choice is a one-line chip, and Send to Doc is a lighter button than the composer’s send arrow.

## 16 December 2026 — Layout pass, stage 3

Rule is: wording on the connection screens is plain and says what costs money. Connections gives one line per connection with Local under Advanced, and the OpenRouter page says where to get a key and that OpenRouter charges for use. Problems that pass (a failed save, a message that could not load) now show as a snackbar with one action instead of a text button in the layout.

## 16 December 2026 — Layout pass, stage 2

Rule is: every screen after the chat is a full screen, and the chat follows Material 3. The chat now has a standard top bar, a project drop-down and a model drop-down in the title, a real Settings icon, and three plain steps on an empty chat. The drawer lists New chat first and lets a chat be renamed or deleted (a deleted chat is removed from the phone after a confirmation). The chat database moved to version 4 to hold chat names. Project, Docs and Add a Doc are separate screens, and the main button on each stays above the keyboard.

## 16 December 2026 — Projects, Docs and the cleaning slot

Rule is: replace the old owner in place. The fixed blue and red sample, its saved link and its undo record are gone; one guarded append and one guarded undo replace them, so there is no second write path.

Added projects (a list of Docs and one default each, stored as JSON beside the existing per-chat settings, no database change), a tappable title, a Doc drop-down and a send dialog. Then cut the feature down to chats, projects and each project’s Docs: one Add a Doc flow (pick an existing Doc, or name a new one and choose its Drive folder), no second place to manage Docs, standard drop-downs. Final text colours and the step 2 tag reader are in. This build writes only to Docs titled “ — app test”.

Checked through the Google Docs connector on a test copy of the draft: both append cases, read-back of words and colours, and exact undo. GitHub then compiled it and ran the unit tests on a Linux runner: 28 of 28 passed. Not run: nothing ran on a phone. Found while testing: inserting only a leading line break left the original paragraph-end character recoloured after undo, so the inserted text ends with its own line break. An audit of the notes against the code listed several done claims the code does not back; they are in the top section of TODO.md.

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

## 13 December 2026 — short private excerpts
Rule is: compare with an independently recorded intended outcome. Isolated text evaluation matched 101 of 115. Repeated errors included keeping withdrawn words, omitting a label and confusing audit requests with discussion. One cutoff. No inference about full chapters, the local runtime or device configuration. Study only, no app release.

## 13 December 2026 — private evidence review
Reorganised private study CSVs by stable ID and verified lossless reconstruction of prior fields. Retrospective named withdrawal check flagged five misses from one case. Limited evidence, no app changes. See private assessment for source links, design and open checks.

## 13 December 2026 — isolated reliability study
Compared contextFor history boundaries and long reply completion. Checked speech candidates offline and tested structural validation on deliberately corrupted plans. Correct accounting alone cannot detect wrong locations or incorrect exclusions. Private assessment records repeatable inputs and separate outcomes. No production changes, device test or manuscript edits.

## 13 December 2026 — follow-up design
Reviewed routing misses. Prepared separate questions and expected results. Checked scripted colour ranges only. Live model, speech and document verification remain open.

## 13 December 2026 — connection feasibility
Reviewed explicit selection and model-scoped history. Upstream server documentation supports a capacity check on compatible versions. Installed endpoint and chip speed unverified. Added optional busy-only routing research to the open plan. Storage and app behaviour unchanged.

## 13 December 2026 — third diagnostic results
Archived separate inputs, references and observations privately. Live hosted tests only. No production change or manuscript access.

## 13 December 2026 — hosted planning tests
Saved a private comparison and timed rehearsal. Simulated full history exceeds current contextFor behaviour. Rechecked existing failure mapping. No production or document changes.

## 13 December 2026 — reliability planning
Compared private evidence and published methods. Recorded controlled comparisons and acceptance checks in TODO. Hosted endpoint lists structured responses. Actual support on target devices and quality improvements remain untested. No application changes.

## 13 December 2026 — readiness gates
Hosted fictional trials exposed large proposed exclusions on repetitive prose. Standalone reviewer also rejected valid edits. Confirmed records and transcript protection remain separate from live document integration. No phone update.

## 13 December 2026 — fresh transcript study
Rule is: treat missing dialogue and incomplete plans as unsafe even in short turns. Compare source selections before any document operation. Fresh hosted tests recorded 14 of 18 exact revised plans and 10 of 18 original. One revised proposal omitted wanted dialogue. Offline quote checks cannot protect unpunctuated speech. Detailed evidence and continuing roadmap in the private evaluation archive. No phone build or document edits.

## 13 December 2026 — dialogue and spoken corrections
Rule is: preserve possible character speech and require a recoverable original. A speaker reminder alone made little difference in 76 unpunctuated fictional trials. After excluding a disputed example, independent checks held 11 unwanted cuts but let only 2 of 16 correct removals proceed. Avoid making this a mandatory review. Next compare explicit quote and removal cues. No app or manuscript changes.

## 13 December 2026 — source protection and recovery
Rule is: retain a recoverable transcript and require evidence for every removal. Paired speech markers worked on controlled copies, but combined extraction proposed three unsafe removals in 20 stress cases. Simulated recovery checked revision conflicts and interruptions. Generated audio on desktop showed word boundary errors. No phone or manuscript changes. Ordinary whole-message labels remain incomplete. Evidence in private round seven.

## 13 December 2026 — private lexicon review
Rule is: a frequent form is a clue, never proof of intent. Separate personal formatting cues, intentional words and book spellings. Reviewed available archived author rows and stored scoped clues at the end of the private starting instructions. In 16 fresh constructed comparisons, specific rules matched 14 intended choices versus 10 without them. A literal word was still flagged incorrectly. No automatic substitutions or app changes. Full-turn evidence and physical speech remain open.

## 13 December 2026 — real transcript replay
Rule is: distinguish local source coverage from hosted excerpts. Twenty archived messages were replayed locally. Matched excerpts yielded 17 complete revised answers versus 14 original on the first attempt. The conservative check held work on all revised turns. A separate explicit classification missed dialogue. Follow-up showed a context sensitivity. Private archive includes test labels, observations, limitations and retry costs. Real writes remain disabled.

## 13 December 2026 — stopping at a question
Rule is: do not require a speaker tag. Keep an unresolved question and its original location intact. A focused text test with preceding context identified 18 of 19 cases. Harder comparisons and ten new cases exposed ambiguity and wrong assignments. Eight pending records survived a simulated interrupted transaction and reopen. No phone or document changes. Evidence is in the private archive.

## 13 December 2026 — spoken switch
Rule is: a spoken aside must not stop the microphone or abandon text. Paired story break and back to story cues separated all eight short scripted asides under both prompts. The opening cue was recognized in eight generated clips. Unmarked speech remains ambiguous. Research only, with no installed change.

## 13 December 2026 — missing switch cues
Rule is: a classification alone cannot authorize removal. The model treated six damaged pairs as complete. An offline boundary check held all twelve damaged pairs and allowed four clear pairs. No app or manuscript changes.

## 13 December 2026 — consolidated evaluation
Rule is: preserve submitted words independently of any preview. A second reader still allowed three false removals in nine unmarked literal cases. A record update inferred from dialogue corrupted later answers in a simulation. Keep confirmed changes separate from story text and verify every excluded span. 400 hosted calls and offline storage checks support a simulated preview only. No change to the phone, document path or production records. Physical-device recovery and document verification remain open.

## 13 December 2026 — ordered scene replay
Rule is: anchor every correction independently. A single read-through can touch distant passages. Preserve all intervening text and keep an immutable source when a decision conflicts or runs out of room. Five scene groups tested against a read-only reference, 24 selected excerpts per method and 101 total hosted calls with follow-ups. Seven conflicting proposals and four incomplete first attempts. No writing to existing documents, no installed change. Full chapter continuity, live placement and recovery remain unverified.

## 13 December 2026 — extended history audit
Rule is: keep formatting cues separate from the following prose, protect mixed fragments and treat overlapping passages as location candidates only. Compared two message streams against nine draft snapshots. 181 of 203 initial excerpt decisions were structurally complete and smaller retries recovered 19. A second reviewer also misclassified a formatting cue followed by prose. A targeted check helped on known failures but retained an instruction. The private trace and results are archived. End-to-end chapter reconstruction and live editing remain unproven. No app changes.

## 14 December 2026 — blank chapter reconstruction
Rule is: never let an overlapping destination prevent other selected text from remaining available. Five empty chapters and 315 chronological messages were replayed. First-run and offline recovery drafts were frozen before comparison. Of 395 checkable longer units, 122 and 318 respectively were intact. Additional attempts preserved more source but left omissions, repetitions and instructions. Median first-run model time for 400–600 words was 31 seconds. Keep document writes blocked pending placement and latency checks. No production or manuscript change.

## 14 December 2026 — revision gap audit
Rule is: preserve independently placed sections and reconcile every unresolved source fragment before an edit can count as complete. Offline audit traced 30 large wording differences to 24 placement and six undecided cases. A supplied nearby phrase improved short location trials. Both controlled reviewers missed a dialogue deletion. Full sequential placement, device speech and remote readback remain untested with these cues. Private evidence in the existing evaluation archive. No app changes.

## 14 December 2026 — selective review pilot
Rule is: keep possible planning notes separate from prose and commands. Three review methods tested on twelve examples with three repeats. Separate categories retained the note but raised two extra flags. No installation or full reconstruction.

## 14 December 2026 — placement comparison
Rule is: score placement and preservation separately. Fixed-decision reconstruction reproduced all intermediate baseline states. Resolving overlapping matches recovered ten target lines between surrounding references. Reference-assisted cue simulation reached nineteen. Further blind testing needed before integration. No device or manuscript changes.

## 14 December 2026 — retake boundaries
Rule is: limit unsent retakes to the current message and separately identify any saved range. Restricted restart tests improved. Basic screening alone missed ten of fifteen seeded errors. Dialogue, flag volume and live routing need further work. Text study only.

## 14 December 2026 — word changes and review
Rule is: verify source wording independently from saved edit permission. Literal comparison caught all twelve controlled changes. Recorded review replay still allowed a bad deletion without a range check. No real writes.

## 14 December 2026 — intentional corrections
Rule is: record review limits separately from incorrect alerts. Single-word trial distinguished unchanged, marked and silent variants in 36 cases. No formatting, rollback or device workflow tested.

## 14 December 2026 — context and recovery
Rule is: retain source wording and verify marked corrections separately. Short context trial identified twelve planted errors. Four forced cutoffs triggered focused retries. One damaged passage passed a separate repeated check. Research only.

## 14 December 2026 — long correction trials
Rule is: verify corrections against original source positions and reject stale changes. Whole route with recovery found 31 of 39 seeded errors. Smaller sections found nine of ten on longest subset. Seven interrupted parts recovered. Preview only, no device writes.

## 14 December 2026 — long-message safety workflow
Rule is: count reconstruction, integrity, held edits and missing answers separately. Thirty-nine archived source turns received paired simulated events. Whole and focused extraction had frequent cutoffs. A merged sentence made direct cuts unsafe. Exact eight-word anchors were unique at all sampled locations. Independent recording and live document verification are still open. Private evaluation archive contains test inputs, separate keys and observations.

## 14 December 2026 — command isolation
Rule is: separate understanding of a command from locating the text to remove.
All 18 previously incomplete cue cases completed under isolated classification. Two exact commands only. No change to depth or app behaviour.

## 14 December 2026 — sentence boundaries and recovery
Rule is: a completed interpretation does not establish a safe deletion. Compare exact word ranges, preserve uncertainty and verify neighboring text and revision before replacing saved writing. Wider context made three unsafe proposals in 39. Majority agreement held 12 with no wrong cuts observed. Six of 12 generated recordings supported a named cut preview. Local insertion, rollback, restart and manual-edit protection passed controlled trials. The earlier recall key contradicted three recorded decisions. Keep the original and audited scores. Private evidence in the existing handover under Dictation/Boundary safeguards. No Android or live document changes. Independent and device checks remain open.

## 14 December 2026 — disputed cuts
Rule is: preserve all disputed text. Of 39 controlled edits, two matching readings selected 27 correctly, with 8 last-sentence and 4 second-take decisions pending. In a sensitivity simulation on those 12, matching a single proposal by start position alone picked a damaging range on 5 of 72 deliberately offset positions (each shift from minus three to plus three words except zero). No timing was measured. A pause alone cannot authorize removal. Existing archive verified before redundant report cleanup. No new release evidence.

## 14 December 2026 — controlled precision checks
Rule is: preserve source and hold ambiguous cuts. On nearby excerpts 39/39 familiar targets fell to 34/42 new pairs. Historical word sequences with manufactured commands scored 29/58 unpunctuated, 46/58 with punctuation. These are controlled targets, not verified original intentions. Explicit repeated words gave 57/58 in full text with one ambiguous hold. No live speech evidence. The previous missing memory records were deliberate faults. Restoring the conditions reproduced all 27 expected lookups.
Local punctuation-aware insertion moved 312/315 to 315/315 on supplied locations. Different spoken anchors placed 314 with one hold. All 81 long inputs placed. No final manuscript access. Revision experiments that displaced prior text were rejected. Exact location checks stay separate from automatic overlap handling. Research data in existing private archive under Dictation/Precision checks. No release or installed change.

Rule is: reserve newer writing before adapting selection rules. Captured 114 visible entries after the earlier cutoff into the existing private archive. Separated 47 writer inputs from 67 responses and events. No live edits or new scores.

## 14 December 2026 — long message checks
Rule is: restrict edits to the current unquoted range and verify the entire retained source. The old check held all 113 cases when a closed quotation preceded the command. The revised explicit command matched 113 and protected 113 literal controls. Generic requests with contextual model selection matched 60, held 38, left extra words 10, lost words 4 and selected a different range once. No automatic permission for those proposals. All 904 injected output faults were blocked locally. Five simulated chapter sequences with exact supplied targets are not a historical replay. Keep the session open. Private evidence in the existing archive under Dictation/Long message checks.

Rule is: a word describing a sound inside narration must survive intact. The author confirmed one occurrence. Saved classification and local reconstruction agreed. Eight synthetic comparisons retained the literal sentence while removing only an independently named phrase. No live document inspection, app change or increase in test depth.

## 14 December 2026 — corrected source loss counts
Rule is: preserve exact wanted positions, even when output grew. The corrected original audit has 60 correct, 38 held, 10 damaging and 5 residue cases. Repeating incomplete requests changed these to 68, 28, 12 and 5. Reject automatic retry application. An independent local simulation verified rejection, stale inputs and reopening. Generated pause tests located 11 of 16 exact target strings at both 450 and 950 milliseconds. Actual phone verification outstanding. Private evidence in the existing handover under Dictation/Deletion audit.

## 14 December 2026 — diagnostic speech comparison
Rule is: distinguish a valid edit request from its exact range. Of 48 simulated requests, 7 proposed cuts touched wanted words. Punctuation still permitted 4. Requiring recognizer line agreement permitted none of the 7, but only 18 exact target matches remained, 6 uncertain and 24 held. Reviewing intent separately with line agreement still permitted 1 wrong cut across 16 fictional controls, with 13 incomplete intent responses on those controls. Repeating the target aloud yielded 24 exact, 20 held, 4 uncertain, 0 wrong cuts and 0 partial across 48 clips. A neighbouring word in a repeated range can still match exactly while extending beyond intent. Source and results remain separate under Dictation/Speech boundary comparison in the existing private handover. No phone, document or shipped change.

## 14 December 2026 — command and dialogue diagnostics
Rule is: do not trade false cuts for unusable controls. In 113 paired contexts, hiding the editing cue and retrying cutoffs reduced false command labels on framed fiction from 64 to 12, but genuine command recognition fell from 82 to 50. Neither method qualifies. 674 requests including retries, two refused. Reconstructed preview rejected all 339 mismatched display simulations while allowing 113 unchanged. Explicit quotes recognized in 31 of 32 synthesized clips, remaining clip held. No accidental complete cue in 327 distinct historical texts after removing 35 overlaps. Keep the phone and books unchanged. Evidence in the existing private handover under Dictation/Command and dialogue checks. No real speech or end-to-end approval.

## 14 December 2026 — paired clue experiment
Rule is: a uniquely matching phrase can still be the wrong place. Compare both sides and hold competing near matches. On 303 historical replay locations with two simulated operations each, a clear three-word preceding clue located 559 of 606. Paired clues located 606. The six plus four word variant tolerated a single simulated word error and held duplicate, rival, stale and two-error controls. These are constructed placement checks with supplied intent, not live recognition or independent session results. Private evidence under Dictation/Placement with paired clues. Skip recording collection as directed.

## 14 December 2026 — revision instruction checks
Rule is: count the entire request and ordered result. Short informal directives located 27/60 then 26/60. Cued directives located 10/60 twice. The second run included 11 service refusals. Local paired search found 243/243 direct locations in separate snapshots but failed to distinguish trailing vetoes. The permission subset still produced 9 unsafe proposals in 12 unmarked readings. Exact bounded scripts worked on 113 long bodies. An end marker failed when a change of mind came before it. No live writes. Evidence stored in the existing private archive under Dictation/Revision instruction checks, with separate inputs, answer keys and results.

## 14 December 2026 — combined safeguards
Rule is: retained original text and exact command targeting are separate checks. In 113 previously studied long turns, two matching proposals produced 55 exact cuts, two residues, 56 holds and zero observed unwanted cuts. Resolving disagreements with another selection produced 77 exact but ten destructive proposals. Do not authorize that fallback. Explicit controlled sequence matched 113 stored states. On 302 distinct archived contexts the offline integrity check intercepted injected damage. Two permission checks still allowed 3 of 150 non-authorizations. Similar examples gave 7/8 on the labelled test subset with or without retrieval. Store results and hashes in Dictation/Combined safeguards inside the existing private handover. No installed changes or live book edits.

## 14 December 2026 — withdrawal and dialogue permission
Rule is: the existing check resumes at eight-minute intervals, skips active batches and follows only open reliability rows. Personal recordings are excluded. Reproduced all 113 historical agreement outcomes. Intersecting proposed cuts lost wanted words on three turns, all 600–999 words. Even a shared ending lost text twice. For 96 distinct synthetic short excerpts, two instruction sets plus 16 retries used 208 calls costing about $0.038. The revised prompt raised genuine orders recognised from 33 to 41 of 48 and unsafe proposals from 9 to 17 of 48. Agreement still proposed six unwanted actions. One incomplete result remained. Neither change is approved. Scores reproduced from stored replies. Evidence in Dictation/Permission and cut comparison within the existing private archive. No actual edits, release, phone trial or change in acceptance depth.

## 14 December 2026 — targeted corrections
Rule is: repeated failures need a concrete change before another batch. Verified the existing eight-minute schedule and saved this rule. Tested one proposed change on six shared failures, six protected controls and twelve paired real orders in synthetic text. Rejected for four new unsafe proposals. Stored evidence under Permission and cut comparison in the existing private archive. 27 calls including three retries cost about $0.007. No application or manuscript edits.

## 14 December 2026 — source and revision checks
Rule is: separate experimental failures from the installed sample. In the simulation, checking only before processing missed a later manual edit. Conditional writes protected all 113 replay messages. Only a revision check also rejected changes after text was restored. Lengths 474–2482 words, 38/41/34 by band. These were existing replay inputs with controlled interleavings, including 81 historical contexts. The installed sample already sends the revision. No live check. A separate offline comparison composed 58 stored proposals across 33 messages with exact red bracket and blue source roles and reversible offsets. Six messages with no stored change were outside this check. Meaning and real colours remain unverified. Separate command fields still allowed six of twelve prohibited actions, so reject. 33 short synthetic calls including one retry cost about $0.006. Stored procedures, inputs, keys and results in Source and revision checks in the private handover. No new release evidence.

## 14 December 2026 — dialogue and follow-up edits across sends
Rule is: do not trust current text alone to establish authority. Local tests held command-like text across open quotations, including divided markers. Missing markers were unsafe on all 12 probes. Reused 302 message contexts, 221 under 400 words and 40/28/13 in the longer bands. The first scoring fixture expected an extra space, corrected against the original source positions. Two short grammar alternatives used 73 calls including retries, about $0.0174 in reported cost. Each used 32 cases with 28 distinct supplied tails. Neither variant is safe. Local transaction checks on 113 controlled replay messages preserved the submitted source and held stale, superseded, dependent or wrong-book actions. Controls applied once across reopens. Predecessors were supplied. Archived separate inputs, expected results, observations and scripts under Dictation/Across sends. No app changes, recordings or live writes.

## 14 December 2026 — follow-up corrections and placement
Rule is: distinguish text recognition, consent and placement. Repeated spoken instructions alone were unsafe on identical fictional twins. Binding a supplied separate decision to the preview and destination protected all 1469 adverse variants of 113 reused messages. Full dependency checks avoided the 245 unsafe outcomes of direct-parent checking across 35 simulated triples. Replaying unmatched edges between uniquely ordered rereads kept 343 previously intact reference lines and recovered three more. Only one new line was verified between neighbours. Archived scripts, linked sources, inputs, answers and results under Dictation/Follow-up and placement checks. Offline diagnostics only, no new release depth or changes to software or manuscripts.

## 14 December 2026 — chapter edges and context retrieval
Rule is: distinguish local word matching from correct placement. Ordered recovery and special handling of a repeated opening moved the diagnostic from 14 to 17 between neighbours out of 24. Only one turn triggered the alternative. No automatic placement. Context routing used 25 calls including one retry on 24 short excerpts, about $0.0023. One unnecessary lookup, no missed references under provisional labels. No installed or live document changes. Archived methods, separate labels and scores in Dictation/Chapter edge and history.

## 14 December 2026 — insertion and read-only references
Rule is: protect saved text independently of where new text belongs. Isolated comparison exposed two historical contexts where a simulated insert replaced saved ranges. Explicit positioning preserved both. Command separation remains untested on these inputs. Read-only retrieval used 47 attempts including 9 HTTP refusals and 2 length stops, 36 completed answers, about $0.0062 reported. Separate inputs, keys, scripts and observations verified in Dictation/Opening repeats and prior requests. No live app, phone or manuscript changes.

## 14 December 2026 — inline placement and quotation boundaries
Rule is: never allow a speech guess to authorize an edit. Controlled inline placement retained both sides on 301/310 proposals, nine held. Broader dialogue controls rejected relying on either a verb or context alone. Short synthetic probes used 26 attempts including two retries, $0.0046 reported. Archived separate cases and observations under Dictation/Inline placement and quotation boundaries. No live writes or release changes.

## 14 December 2026 — clarification and compound dictation
Rule is: ask only about an ambiguous range and retain the rest intact. The complete controlled mixed turn placed 60/62 before clarification. A longer clue helped both disputed sources in simulation. Location alone still allowed other valid-looking continuations. 24 short routing requests used substituted topics, about $0.0015 reported. Verified original entries and separate new inputs, expected and observed results in Dictation/Clarifications and compound turns. No phone or manuscript changes.

## 14 December 2026 — section and topic checks
Rule is: use immutable source spans for each withdrawal and reject incomplete transfers. Earlier mixed controls remained unchanged. Controlled location and transfer results still depend on the supplied cues. Narrow glossary guard needs fresh verification. 30 short synthetic calls, 29 completed, about $0.0031. Verified separate cases, labels, results and inventory in Dictation/Section safety and topic ambiguity. No live edits or app changes.

## 14 December 2026 — source grounding and marked suggestions
Rule is: preserve a partial reread as a possible correction. Earlier context recovered one additional line between landmarks with no old fragments removed. Exact neighbourhood score unchanged. The short-clause veto regressed with context. Verified separate inputs, labels, output and controls under Dictation/Prior text and placement evidence. 45 calls including one length retry, 44 completed, approximately $0.0074. No document or app changes.

## 14 December 2026 — chronology of revision gaps
Rule is: evaluate neighbouring wording as well as sequence. Five of six unresolved lines were already on the wrong side at first placement. Reject blanket moves and the revised glossary prompt. One held transition improved order for two lines without demonstrating exact placement. Verified separate inputs, answer keys, replay and grades under Dictation/Timeline and intervening text. 16 short repeated glossary calls completed, about $0.0016. No new depth, app changes or document writes.

## 14 December 2026 — unresolved source and selective preview
Rule is: retain every unplaced fragment. Two tightly bounded previews restored three known lines. Numeric selection and automatic trims remain unsuitable. Verified separate results and source links in Dictation/Unplaced source reconciliation. 29 short calls, two length cutoffs, about $0.0069. No live changes or new depth.

## 14 December 2026 — conflict and saved state
Rule is: compare the complete current state at the final step. Checked local recovery across 63 ranges and 36 prior messages. An isolated order signal found two difficult lines but flagged every planted deliberate return. No app changes, model calls or live tests. Verified the separate inputs and results in Dictation/Conflicts and recovered previews.

## 14 December 2026 — reporting continuity
Rule is: retain the full scorecard between reports. Restored the feature roster and historical testing depths. Corrected the mixed recovery denominator and separated previously compared experiments. Reporting only. No added tests, software changes or release.

## 14 December 2026 — combined isolated preview
Rule is: verify improvements together and reject a higher total if it costs established lines. Both preview orders agreed. Rejected a misplaced echo and a destructive alignment. 26 short synthetic classifications, two timeouts at output limit, about $0.0044. Verified separate inputs and scores in Dictation/Joint preview and return intent. No app changes, manuscript changes or new depth.

## 14 December 2026 — second take safety
Rule is: a cue that selects the wrong words must never authorize itself. Reproduced 113 frozen controls. Two short prompts on 16 excerpts each cost about $0.00465 total. Stopped both before expansion. Verified separate inputs, answers and results in Dictation/Second take boundaries. Reused evidence. No added depth, production or manuscript changes.

## 14 December 2026 — historical cue visibility
Rule is: retain the complete scorecard and shorten surrounding explanations. Compared 23 existing excerpts with source messages using their archived IDs and the two frozen scores. No new calls or changes to the installed app.

## 14 December 2026 — authorship controls
Rule is: retain immutable source positions separately from proposed edits. Verified prior scores and independent comparisons against 302 assembled previews. 62 short calls, four output limits, about $0.00922. Verified separate inputs, outcomes and keys under Dictation/Authorship and repeated references. No live edits, release or additional evidence blocks.

## 14 December 2026 — generated quote comparison and source trace
Rule is: retain failures and data splits. Verified 128 synthetic transcriptions, 113 original and 113 quoted controlled withdrawals, and 315 previous states. No paid calls, installations, personal audio or live documents. Verified separate questions and outcomes under Dictation/Quote markers and later retakes. The historical total is an estimate from distinct recorded charges. No added depth.

## 14 December 2026 — displacement audit
Rule is: reject improved totals when a previous join breaks. Traced disappearing material and replayed all 315 stored controls. Rejected automatic movement and broad warnings. Verified independent test definitions and outcomes under Dictation/Displacement and skipped passages. No service calls, app changes, manuscript writes or additional depth.

## 14 December 2026 — held rereads
Rule is: separate location evidence from authority. Replayed four conditional histories. Rejected automatic clearance. Verified separate records in Dictation/Held rereads and incomplete echoes. No service calls, production changes or additional depth.

## 14 December 2026 — readback holds and clarification
Rule is: distinguish a pause from a successful revision. Verified separate inputs, keys and outcomes under Dictation/Readback holds and clarification. The wider detector added a pause, so it remains diagnostic. Verified supplied clarification after local reopen in 25 contexts. No paid inference, app or document changes or new depth.

## 14 December 2026 — next turns and quoted targets
Rule is: separate command safety, location and approval. The first historical baseline already intervened in one case. Replaced it with the verified pre-intervention control before scoring. Verified split inputs, answers, results and dependencies in Dictation/Next turns and quoted targets. Rejected blanket pauses and automatic quote deletion. No model spend, production changes or additional depth.

## 14 December 2026 — incomplete speech and protected recovery
Rule is: a higher comparison count must not hide a missing ending or reintroduced hold. Verified separate inputs, answers and results under Dictation/Incomplete speech and protected recovery. 24 hosted diagnostic calls on the same 12 short contexts cost US$0.00280716 with restricted zero-retention routing. Verified five original controls and one conditional chapter. No additional depth, app changes or document writes.

## 14 December 2026 — source holds and later retakes
Rule is: later placement must obey updated protection decisions. Reproduced all five earlier histories and verified source decisions, independent keys and outcomes in Dictation/Source holds and later retakes. Corrected preliminary support-only count to 63 from actual source membership. No additional calls, releases, app changes or new evidence depth.

## 14 December 2026 — reversible records and excluded speech
Rule is: keep new and displaced words recoverable independently. Verified separate questions, reference keys, records, timing and grades under Dictation/Reversible records and excluded speech. Two restricted zero-retention batches of 24 short requests each cost US$0.00682272 total. No live edits, releases or added depth. Do not infer final intent from similarity to the later manuscript.

## 14 December 2026 — adjacent speech and explicit boundaries
Rule is: keep disputed speech available and separate simulated labels from confirmed intent. Verified separate source inputs, answers and results under Dictation/Adjacent speech and explicit boundaries. Three restricted zero-retention batches of 17, three and 18 short requests cost US$0.01170294 in total. Rejected routine grouping and loose retrieval. No release, added depth or live changes.

## 14 December 2026 — quoted speech and evidence origin
Rule is: inspect what supports a label and preserve both intended text and the original observations. Verified separate inputs, keys, responses, timings and evidence checks under Dictation/Quoted speech and evidence origin. Five restricted zero-retention batches of 18, 18, 24, 24 and 24 short requests cost US$0.02018052 total. No new depth, application changes, release or live edits.

## 14 December 2026 — interrupted source placement
Rule is: preserve matched passages and regenerate conditional previews only against current source. Verified private inputs, keys and outcomes under Dictation/Interrupted source placement. Reused all 315 states offline. No spending, added depth, automatic permission, application change or release.

## 14 December 2026 — placement controls and overlapping retakes
Rule is: distinguish a location suggestion from permission to relocate previously placed words. Verified inputs, answer keys, observations and attempts privately under Dictation/Placement controls and overlapping retakes. First batch 13 calls, then three attempted including two refusals. Reported cost US$0.00485844. No new depth, device changes, release or live edits.

## 14 December 2026 — overlapping choice and evidence integrity
Rule is: audit every exclusion against saved source positions, including a competing version inside a fragment. Verified archive questions, keys and observations under Dictation/Overlapping choice and evidence integrity. Completed ten previously unsent inputs, with no denied requests retried. Three further groups of 20 short synthetic requests. Total reported US$0.00719886. No live edits, app changes, release or added depth.

## 14 December 2026 — nested retake recovery
Rule is: keep the original recoverable even when a later reading matches a reference. Verified separate inputs, answers, timings and results in Dictation/Nested retake recovery. One conditional recovery, no automatic permission. Of 34 short invented requests, 28 finished, five reached the limit and one was refused. Stopped the changed method. Reported US$0.00899796. No depth gain, app change, release or live document edit.

## 14 December 2026 — excluded endings and mixed speech protection
Rule is: verify original order separately from later placement. Verified isolated scripts, separate inputs, answers and observations under Dictation/Excluded endings and mixed speech protection. Checked all remaining excluded-source differences, rejected automatic joining, and checked literal coverage independently of mixed direction parsing. Reused generated transcripts only. No charge, new depth, live edits, app changes or release.

## 14 December 2026 — mixed reply scope and marked delivery
Rule is: preserve the whole pending request and recheck every marked word in its final position. Archived separate inputs, replies, keys, scripts and results under Dictation/Mixed reply scope and marked delivery. Rejected automatic mixed removal. Simulated chapter readback exposed colour loss invisible in plain text. No charge, live changes, release or new depth.
