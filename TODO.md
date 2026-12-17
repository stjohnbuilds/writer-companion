## 16 December 2026 — Projects and Docs slot · open
Rule is: the first app write path is proven only on a test copy, never on the real manuscript. Every item below says whether it was run or only written.
- DONE — test copy of the real draft of the second book, made in Google Drive with the title ending “ — app test” and filed in Author Dashboard under that book’s manuscript/drafts folder, which was created because it is the first draft file for that book. The copy is a snapshot taken 16 December at 22:04. The real draft was only read for the copy; its last revision is older than the copy.
- DONE — write path proven through the Google Docs connector, not through the app. The test copy accepted the exact request shapes the app now builds: one insert at the end of a chapter tab plus a style reset, a paragraph-style reset and one colour update per piece, guarded by the revision. Both cases were run, with a last paragraph that has text (chapter 13 tab) and with an empty last paragraph (chapter 5 tab). Read-back showed the right words and all four colours, and nothing else changed. A guarded delete of exactly the added range then restored both tabs. Chapter 5 is identical to before. Chapter 13 has the same text and styles; one paragraph is now reported as two runs of equal style. The first attempt, which inserted only a leading line break, left the original paragraph-end character recoloured after undo. That is why the new text now ends with its own line break.
- DONE, not compiled and not run — written in the Drive checkout: Projects.kt (projects, Docs, default, new-default rule, new Doc title), Marks.kt (four final colours, step 1 and step 2 text readers, request builder, read-back check), DocsGateway.kt (guarded append and undo, and the request that makes a Doc in a chosen folder), GoogleDocuments.kt (one owner of chat, project and Doc links, one job type for every Google step), DocsScreens.kt (Doc bar, send dialog, project dialog), MainActivity.kt (tappable title, Doc bar), ModelSettings.kt (the Google Docs page is removed from Connections). Tests: DocsTest.kt rewritten, ProjectsTest.kt new. Treat all of it as unchecked until compiled.
- DONE — the Docs feature is reduced to chats, projects, and each project’s Docs with one default. Rule is: one place for every control. The title opens the only project dialog. The Doc drop-down above the composer is the only way to change the default. The Settings page, the per-chat Doc override, the single-file link, Refresh preview, Open and Unlink are gone.
- DONE, not run — one Add a Doc flow: pick an existing Doc, or name a new Doc and then choose its Drive folder in Google’s picker. The new or picked Doc becomes the default.
- OPEN, unverified — the new-Doc flow needs three things Google’s pages do not state, so it is proven only by running it on the phone. (1) The picker shows folders when the type filter is the folder type and folder selection is on; the library has a folder-selection setting, the page does not say how folders are browsed. (2) With the file-only scope, a Doc made inside a picked folder is allowed. (3) The app can read and write a Doc it made itself. If (1) or (2) fails, the dialog shows a plain message and nothing is made. A wider Google permission would be a decision for the author; do not widen the scope without a yes.
- OPEN — final colours given (dark blue 12338c, purple 8E5BD6, bright pink E0559B, faded pink F4A6C8 with a line through). Constants and tests match them. Change them in Marks.kt only.
- DONE, not yet run — GitHub builds the app: .github/workflows/build.yml compiles and runs the unit tests on every push to main, and publishes a signed release only from the manual Run workflow button, using two repository secrets. The release job has not been run. The speech library is now built on Linux by GitHub, so it is not byte-identical to the one built on the Mac; the phone speech check after the first installed release covers that. First push build on 16 December (Linux runner): the Docs work compiles, 28 unit tests ran and 28 passed. The app has not been installed or run on a phone.
- DONE — compile and unit tests: GitHub ran them (28 of 28 passed). The working copy is the Drive folder My Drive/GitHub/writer-companion, now with its git history and matching main; the older local copy was removed on 16 December with the author’s yes (Rule 2), after everything tracked was confirmed pushed. The Mac-built speech library was kept in app/libs here (git-ignored) as a fallback until the Linux-built one is checked on the phone.
- needs the author’s yes — build and install on the phone, then prove the app: tap the title, create a test project, Add a Doc, make a new Doc named like the test copy and choose the book’s drafts folder, or pick the existing test copy in the picker; confirm it shows as default; type a line, Send to Doc, choose a chapter, Send, then Remove sent text. The test copy already exists in the book’s manuscript/drafts folder. Only after that is the app itself proven.
- DONE, not compiled — model choice has one place, the header drop-down; the three model buttons on the OpenRouter page are gone and Use OpenRouter stays only as the way back from Local (the header arrow hides while Local is active). Local keeps its rows and the duplicate drop-down is gone. The bare dollar sign on model names is gone; the group heading says “OpenRouter · paid”. README, RULES and the chat system prompt now say the same thing: the chat model cannot see or change a Doc, only the app writes cleaned text, through the guarded append.
- IN PROGRESS — Material 3 layout pass, in stages; each stage is pushed to main, GitHub compiles, runs the tests and walks every screen, and the pictures are reviewed before the next stage. Stage 1 (done and reviewed): Settings, Connections, Updates, Send as full screens with system Back. Stage 2 (written, waiting for its run): top bar with menu, project drop-down, model drop-down and gear; get-started steps on an empty chat; drawer with New chat first, rename and delete by press and hold; snackbar when sending with no key; Docs, New project and Add a Doc as their own screens with the main button pinned above the keyboard; send screen loads chapters by itself and keeps Send at the bottom; review fixes from stage 1 (one back route per screen, readable disabled outlines, version under Updates, page-coloured system bars). Stage 3 (written, waiting for its run): Connections has one plain line per connection with Local under Advanced, the OpenRouter page says where to get a key and that it costs money, passing problems show as a snackbar with one action, and the send screen no longer says it is loading under an error. Stage 3b (written, waiting for its run): one name for setting up a model (“Connect a model”, rows read Not set up or Connected), a plain Google error shown with a warning icon, a one-line Doc chip with a check on the current Doc and Add a Doc at its foot, a lighter Send to Doc button, same-size step circles, a reason under a greyed step, delete names the chat, the press-and-hold hint goes away once used, visible progress tracks and disabled outlines, and a changed composer placeholder. The screen walk now also photographs the microphone prompt and refusal, chapters loaded and picked, the sent result, the Docs menu on a non-default Doc and its Remove confirmation, a long Doc selected, and the key typed and saved. Not shown on the emulator: listening and live words (no speech engine on x86), Google’s own account step, update states beyond the live check. Round 4 (written, waiting for its run): the saved page makes Done the main button, Remove sent text is quiet and asks first naming the chapter, the saved line names the chapter in plain words, Send to Doc stays off for words already sent, outlined buttons use the accent colour, one chapter field everywhere, Try again sits under the Google error, Settings shows Connected or Not set up, the microphone refusal offers Open settings, same left edge for text buttons, Doc chip and Send to Doc share one height. The walk now also photographs the sent and removed states, working state, dark mode, update results (stubbed), 25 chats, 25 Docs, 35 chapters, text at 1.3 size, and the state after a key is saved. Round 5 (written, waiting for its run): removing a key or connection is a dialog with Cancel and a red Remove, as are removing a Doc and removing sent text; the OpenRouter key page has Open openrouter.ai and Paste; Try again has an icon and underline; the Sent state keeps the Doc row from shifting; the chapter field says Choose a chapter once the list is loaded; brighter secondary text in dark mode. The walk also photographs a failed send, the remembered-chapter state, a chat with messages, a 360 dp wide phone, a filled-in Local connection, and the new chat after a key is saved. Not shown: a reply that is still arriving and a failed reply from a wrong key (they need a live model). Round 6 (checked, all confirmed): an unanswered question says in plain words that the reply did not arrive and offers Try again and Edit message; Clear conversation names the chat and has a red Clear; one Try again look everywhere including updates; a saved Local connection shows labelled lines without the added /v1 and says Use this connection; long Doc names are cut in the middle; the default Doc is listed first. The walk also photographs listening, a reply still arriving, the Clear confirm, the app reopened with its draft, and the dark Sent state (the listening and arriving states are stubbed). Round 7 (built and passing on GitHub; its pictures have not been checked, and polish rounds are paused to save usage, so the next step is only to look at them if work resumes): while dictating, a line says what the square and X do and Send stays dim until dictation stops; the pressed chat row is highlighted and the menu names it; one set of status words (Active, Saved, Not set up) and Settings names the connection in use; a Writing… word shows while a reply arrives; Clear this chat? has the name in the body; the chapter field says how many chapters there are; Try again with no model asks to connect first instead of copying the question into the box. The walk also photographs listening with no words yet, a wrong-key line, the Remove connection confirm, a long chat and the chapter menu scrolled to the bottom. Then: report the app clean to the Dictation Bot. Kept on purpose: dark mode is an opt-in switch; the Doc write guard (titles ending in the test suffix) stays until it is lifted deliberately; model descriptions are not written until real wording is chosen. Nothing is built on the Mac and no release is made without asking first.
- OPEN — step 1 cleaner: set DocumentAccess.cleaner. It has no timeout of its own. Step 2’s text reader is built; wiring it needs a replace-in-place path that does not exist. The re-read clearing of purple marks is described in README only and not coded.
- OPEN — a project holds Docs only. The optional book and series scope in the checklist item Book scope is still not built, so that item stays open.
- OPEN — claims in these notes that the code does not back, found by an audit on 16 December: the 13 December item for Docs said the sample was written to a newly created file, but nothing creates files and the saved sample link was never written (the sample path is now retired); the DONE item for the version dialog says it shows a private release link, but the in-app updater replaced that; the DONE item for drafts says copy and confirmed deletion, but only deletion exists; the step 1 checklist item lists tests for typing, stop, rotation and process loss that exist only as emulator runs; the one-use sample “retired its own access” only forgot the local link and revoked nothing at Google; app/src/test/resources/docs/nested-book.json has the wrong tab shape and no test loads it; README said the code is at ~/Dev/writer-companion while the Drive folder held a second copy; fixed, the Drive folder is the working copy.

## 13 December 2026 — Google Docs first · open
Rule is: keep hosted chat available. Defer automatic network switching. No manuscript writes or model access to selected documents during the first integration.
- DONE — reviewed W3, selected-file backup precedent and signing registration. Read Google's Android picker at https://developers.google.com/workspace/drive/picker/guides/desktop-mobile-picker and tab and revision guidance below. Use one selected native document. Confirm cancellation, account and scope, nested chapters and permission loss. Recheck W3.
- 80% — add Google Docs to Connections. Preview chosen tabs read-only. Write only fixed synthetic text to a newly created test file. Verify exact words, styles, ID, revision, preservation, no repeated action and guarded undo. Check installed phone separately. Recheck W3.
- 90% — follow https://docs.openwebui.com/getting-started/quick-start/connect-a-provider/ for add, edit, list and explicit use. Replace dark filled navigation with rounded purple outlines. Preserve existing local profile and encrypted keys. Support multiple named endpoints, explicit choice, scroll, cancellation and removal. Manual network and Tailscale first, no silent fallback. Check restart, long lists and narrow screens. Recheck W4.
- DONE — signed upgrade over 0.1.10 on emulator. Two synthetic connections, narrow selection and restart checked. Google access interrupted by emulator network. Recheck W3.
- OPEN — physical selected file and new sample test, live private address and long list check. Recheck W3 and W4.
- OPEN — later consider a per-request research model and bounded session summary. Keep source text, explicit corrections and rules separate. Test over thousands of messages, including model boundaries and repeated excerpts before permitting any edits. Keep the plan open for review.

## 13 December 2026 — 0.1.9 · open
Rule is: keep only New chat, Recent chats and top-right Settings in the drawer. The message box and speech remain available during replies.
- DONE — inspected Android drawer screenshots and documented chat controls below. Tested drawer, chat migration, message order, independent microphone and reply stop, inactive conversations, restart and retained input on an emulator. Simulated network replies. No live token use in development.
- OPEN — physical phone check, then local connection details, Google Docs proof and a project selector when projects are connected. No image tools or empty actions. Recheck W3–W5.
- OPEN — correction reconciliation for document actions at W8. The chat queue orders messages only and cannot change an in-flight answer.

## 13 December 2026 — Current delivery checklist · open

Rule is: show one conversation at a time with a compact composer, a top-left chat drawer, a tappable project title and top-right Settings. Keep Google Docs as the manuscript. This order supersedes earlier next-step labels. Before each step inspect the existing owners and professional references. After each step recheck README, RULES and the corresponding W1–W10 goals before continuing. Keep this plan open for review.

- [x] Baseline — installed 0.1.8, hosted Qwen reply, live dictation and bounded composer reported on phone. In-app update path exercised. Local hosting and document access remain separate.
- [x] 0.1.9, step 1 · Compose during replies (W5). Composer currently hides the input and microphone, Writer rejects edits and recording, Conversation reads active input as the sent question and Notebook clears it at completion. Separate immutable submitted text from the next input in Writer and Notebook. Save both before transport. Complete only the matching turn. Keep input, microphone and cursor available. Distinguish stop recording from stop reply. Review https://code.visualstudio.com/docs/chat/chat-overview for separate compose, steer and stop behaviour. Queue only deliberately submitted messages in order. Use the correction checks below. No silent concurrent charges. Preserve original context, mark incomplete answers, never overwrite a follow-up with a failed request. Test typing, dictation, stop, late results, error, rotation, process loss and simultaneous completion. Verify no duplicate send or document action. Recheck W5.
- [ ] Chat order implemented, document checks open · Ordered follow-ups. Give each send an immutable ID, order, chat, model, book, original transcript and destination. Save every instruction and its outcome, including superseded and unresolved items, independently of the rolling chat window. Stop reply and stop recording are separate actions. Map corrections to specific earlier instructions, retain unrelated items and ask on ambiguity. Before committing, check for newer sends and invalidate stale plans. A new instruction arriving during a write waits for reconciliation. Test three fast sends, a fourth correction, duplicate taps, delayed callbacks, stop, crash and restart. No automatic replay of uncertain requests. Recheck W5/W8.
- [x] 0.1.9, step 3 · Connections (W4). Keep Connections, Dark mode and Updates, with the model shortcut in the chat header. Reuse encrypted key entry under OpenRouter. Add Local when functional. Verify navigation, no key re-entry on upgrade, route isolation and narrow layouts. Retest signing and update from 0.1.8. Recheck W4.
- [ ] Local model connection (W4). Verify Mac endpoint and model, compare the same cases to hosted results, then test both Wi-Fi networks, mobile and Tailscale. No silent cloud fallback, interrupted edit replay or lost input. Recheck W4.
- [x] Chat drawer (W5). Migrate existing messages and current input into one initial chat. Add New chat and recent chats, selected row highlighted, no permanent sidebar. Top-right Settings remains available inside the drawer. Tap a chat to close the drawer, Back or outside tap dismisses without switching. Preserve input, scroll, active job and target per chat. Keep delayed replies in their originating chat. Check long titles, empty list, keyboard, accessible labels, both themes and narrow and unfolded windows. Inspected light/dark and overlay screenshots at https://developer.android.com/develop/ui/compose/components/drawer and message controls at https://code.visualstudio.com/docs/chat/chat-overview (documentation only). Recheck W5.
- [ ] Google Docs proof (W3). Verify Android consent and selected-file scope. Open a disposable nested chapter document, read the right tab, insert blue source words and a red square-bracketed note, read back and undo. Reject stale revisions and ambiguous tabs. Simulate lost acknowledgement. Recheck W3.
- [ ] Book scope (W1/W7). Tap the title to select a project and optional book for each chat. Persist scope per chat, never reassign queued edits or reuse unrelated history. Support general chat without a book. Map global rules, series lore, completed read-only books, current manuscript, plot and notes. Support standalones. Verify no cross-book leakage, stale or revoked sources. Recheck W7.
- [ ] Writer Manager (W6). Separate read-back, prose, correction and note. Preserve source spans, jump by spoken phrase and return after a one-off note. Test scratch that, dialogue, ambiguous matches and unchanged authorship against the 75 handover cases and new holdouts. Recheck W6.
- [ ] Plot and worldbuilding (W7). Retrieve named chapters or relevant passages, distinguish approved canon from options and spoilers, show sources, verify missing and conflicting evidence. Test multi-chapter coverage and explicit plot approval. Recheck W7.
- [ ] Guarded editing and recovery (W8/W9). Verify exact target, revision, colours and brackets, duplicate prevention, manual edits, undo and separate multi-file outcomes. Check handoff, end-session Drive archive and restore into a copy. No live manuscript writes before approval. Recheck W8/W9.
- [ ] Physical trials (W2/W10). Run long Fold sessions, pauses, split screen, keyboard, restart, offline recovery, privacy and in-place updates. Record remaining limitations. Recheck goals and request confirmation before archiving.

### Checks shared by every stage

Rule is: requests may include multiple instructions. Match each to an outcome or an explicit question. With a new correction before a write, change only the intended pending step. Serialize writes per document across chats. Record the operation before dispatch, require the matching Docs revision, and read back before acknowledging. After a lost response, reconcile first. After a confirmed write, target a new correction only against verified unchanged text. Never assume stopping a reply reverses a write. Test one note plus one prose insertion and a correction before, during and after dispatch, a concurrent manual edit and an unrelated book switch. Reference https://developers.google.com/workspace/docs/api/reference/rest/v1/documents/batchUpdate. Recheck W3/W8.

Rule is: use the updated 12 principles and 76 cases. Keep examples out of permanent prompts. Preserve whole dictation and all unresolved instructions. Add only relevant adjacent paragraphs, location, selected plot beats, glossary and approved facts with sources. Use bounded passes for larger requests and reconcile every instruction before writing. Verify against long dictation, multiple corrections, conflicting or missing sources and cross-book tests. Prioritize exact author wording in blue and generated notes in red square brackets. Keep plotting, proofing, editing, dictation and worldbuilding permissions separate. Recheck W6/W7.

## 13 December 2026 — One conversation · open
Rule is: protect unsent text silently. No manuscript store, new-chat navigation, project controls, placeholder actions or permanent recording labels. Use Settings for the selected paid route, key and Updates. Preserve older records in place without exposing a browser.
- DONE — inspected the supplied mobile chat reference (header, compact transcript, voice and send controls), Android menu conventions https://developer.android.com/develop/ui/compose/components/menus and existing key, update, storage and speech owners. Compare rendered normal and short windows before delivery. Recheck W4/W5.
- DONE in code — explicit OpenRouter Send with bounded same-route context, reply streaming, stop and error recovery. Check https://openrouter.ai/docs/guides/features/presets and https://openrouter.ai/docs/api/reference/streaming. Verify no secrets in logs or automatic submissions. Recheck W4.
- DONE — replace full editor with one bottom composer, independent scrolling, five or six lines subject to height, speech cancel and stop, Settings, saved selection and keyboard handling. Check migration, pause, interrupted send and restart. Recheck W5.
- DONE — installed over 0.1.7 and verified published release. DONE — live hosted reply reported on phone. Recheck README.

## 13 December 2026 — Connection settings · after live reply check
Rule is: keep Model, Connections, Dark mode and Updates in Settings. Open a separate Connections page for OpenRouter and, when functional, Local. Move the existing key controls there without duplicating storage or adding chat controls. Verify back navigation, retained selection and key, narrow windows and no transmission on selection. Recheck README and W4 before continuing.

## 13 December 2026 — Direct Android updates · open

Rule is: one public source and release location. No private information, user quotations, personal commit details, embedded build paths or credentials. Preserve package name and signing identity. Do not publish an installer before checking the final archive. Verify anonymous availability.
- DONE — inspected existing header and browser shortcut, Play's explicit Update action https://support.google.com/googleplay/answer/113412 and Signal certificate check https://signal.org/android/apk/ plus Android PackageManager installation permissions and FileProvider. Recheck README.
- DONE — public 0.1.7 and emulated upgrade with draft retained. Replace external link with check, version and size, explicit Update, cancellable download, signature and hash check, Android consent, recovery from permission denial, offline, cancel or corrupted file. Follow up on physical device for window resize, cancellation, denial and error paths. One last manual install for the older version. Recheck goals.
- DONE — confirmed upgrade reported, then resume connection and composer. No automatic submission. Recheck goals before closing.

## 13 December 2026 — Next after key setup · open

Rule is: ship device storage first. The active next job is a real conversation with an independently scrolling composer, without any implicit transmission. Keep this plan open for review.
1. IN PROGRESS — W4 connection. Recheck README, the preset and the selected provider. Retrieve the protected key only for the HTTPS request. Require a deliberate test action, use a harmless fixed prompt, verify the model and response, reject redirects and suppress raw errors. Verify offline, missing credit, revoked credential, provider restrictions, cancellation, timeouts and cold restart. No document or microphone input in the connection test. Recheck source goals.
   - OPEN — use Settings for model selection. Use a dollar sign with an accessible paid label for metered routes, Local for the home Mac and explicit unknown pricing for unverified rates. One OpenRouter credential can serve different model IDs. Reserve @preset/writer-companion for Qwen only. For Kimi K3 and Claude choose explicit verified routes with equivalent privacy controls. Keep direct connections and their credentials isolated. No fallback, charge or transmission on selection. Verify actual returned identity, billing mode, context limits and provider changes before resending history. Recheck goals.
2. IN PROGRESS — W5 chat. Reference the supplied phone screenshot and Claude mobile controls. Single conversation, title shows current context, top right opens settings for model and updates. Keep conversation visible and independently scrollable. Bottom composer grows until five lines on passport screens or six on tall screens, and at most about one third of available height including controls. On short screens use approximately 90% type, slimmer margins, accessible touch targets and adjust for the keyboard. Test recording waveform, cancel, pause, resume, explicit arrow send, stop reply, history, draft recovery and reading position on cover, split, passport, unfolded and landscape sizes. Add attachment control when file selection is functional. No empty bottom navigation. Recheck source goals.
3. OPEN — project and book choice for each chat, then W3 disposable Docs checks. Verify account access and file isolation before testing a blue insertion and a red bracketed note. Keep rereading separate from editing. Recheck source goals.
4. OPEN — local provider after hosted trial. Compare equivalent actions with no silent cloud fallback. Verify retention of selected book, rules and draft, then recheck source goals before continuing W6–W10.

## 13 December 2026 — Key storage first · open

Rule is: deliver one small update for protected key storage before chat or networking. Preserve offline behaviour. No model calls in 0.1.6.
- DONE — read README, shared W4/W5 and existing permissions. Inspected Open WebUI connection settings https://docs.openwebui.com/getting-started/quick-start/connect-a-provider/starting-with-openai/ and Android Keystore https://developer.android.com/privacy-and-security/keystore . Follow an explicit masked field and Save, fixed provider and no editable URL. Recheck goals.
- DONE with synthetic key on emulator — Model entry on normal, narrow and short layouts. Mask input, never reveal a saved value, distinguish saved from connected. Verify cancel, back, invalid input, replacement, cold restart, removal and draft upgrade with a synthetic key. Recheck goals.
- NEXT — retain one speech path. Move dictation to an independently scrollable bottom composer capped at about one third of available height. Leave chat scroll and reading position alone. Verify long dictation, keyboard, split screen, pause and recovery. Inspected Claude mobile input placement https://support.claude.com/en/articles/11101966-using-voice-mode-on-claude-mobile-apps . Recheck goals.
- OPEN — explicit OpenRouter test and chat, selected Google Docs integration, project scope, safe edits, local model and recovery. No automatic submission. Recheck goals at each step and ask before closing.

## 13 December 2026 — Project-aware chats and model selection · open

Rule is: each conversation owns one selected project and an optional book. A series can be selected on its own. Standalone projects need no series. The writing rules, selection, sources and action checks belong to the app across provider changes. Keep service credentials separate and outside Git.
- DONE — observed OpenRouter preset @preset/writer-companion for qwen/qwen4-35b-a3b. Requested no data collection and zero retention. Catalogue shows eligible zero-retention routes. No live inference tested. Recheck README.
- OPEN — add a protected connection screen for OpenRouter first. Confirm consent before sending sample text. Test a synthetic prompt with no Drive material, denied access, missing credits, retention restrictions and timeouts. Test the local profile later with its own address, credentials, model identifier and context budget. Never fall back to cloud on local failure. Recheck source goals.
- OPEN — test project picker and scope on new, resumed and switched chats. Confirm series-only context uses shared material, book context includes authorized series sources plus the selected book, and unrelated projects cannot leak through search, history, caches or summaries. Preserve original chat when moving to another project. Recheck goals.
- OPEN — repeat the same synthetic actions across both models. Refuse ambiguous location or unsupported response. Preserve original wording and red bracketed additions. Recheck W3 and W4 access gates and ask before closing.

## 13 December 2026 — Private updates · open

Rule is: use GitHub Releases first and preserve the option to migrate to Play with the existing signing key, application ID and increasing version codes. No change to manuscript access. Actual Fold startup and short dictation confirmed by owner. Longer W2 trial remains open.

- DONE — read the app tree, toolbar and save gate, GitHub stable latest link, Firefox Android update handoff and Material dialog guidance. Follow external account handling and explicit confirmation. No distribution secrets or installation permission on device. Recheck README.
- DONE — one header action and dismissible dialog showing the installed version and a private release link. Verify opening, back, no handler, offline guidance, blocked while recording or saving, normal and small windows, draft through upgrade. No automatic version comparison in this path. Recheck source goals.
- DONE — published 0.1.5 privately and verified latest tag, hash and size. OPEN — authenticated mobile download on device. Recheck source goals.
- OPEN — automatic comparison needs a limited read-only GitHub identity or Play. Never embed a permanent access token. Confirm separate account grants before provisioning. Recheck source goals.
- NEXT — prepare W3 disposable document checks and W4 endpoint discovery. No live integration until the recording trial and access checks. Recheck goals and ask before closing.

## 13 December 2026 — W2 startup failure · open

Rule is: resolve the failure after microphone start, preserve typing and existing work, and avoid accumulating parallel fixes. The original model library links to an affected runtime version. Exact device exit reason unavailable. Recheck README and RULES at each stage.
- DONE — map the app tree, inspect engine and recording lifecycle, research Android processor compatibility and compare handover evidence.
- DONE — replace the affected native dependency, separate capture lifetime from editor lifetime and test speech interruption and explicit recovery. Recheck source goals.
- DONE — installed over 0.1.3 on the emulator and checked draft, permissions, speech process and signature. Replaced the installer in the local Drive mirror.
- DONE — owner confirmed Fold startup and first words. Extended pause checks remain open. Recheck source goals.
- PROPOSED — use Google Play internal testing for updates, independently of Docs. A Drive shortcut alone leaves the sync dependency and Samsung installation restriction in place. Recheck source goals before each step.
  1. Confirm owner approval and existing account status before any enrollment or key transfer. Verify the original signing key backup and preserve the installed application ID. No new signing identity. Recheck README.
  2. Build a higher-version Android App Bundle, check compressed size and signing, restrict delivery to the owner's test account. Document a repeatable release command with limited permissions and explicit release approval. Verify access from that account. Recheck README.
  3. Verify Play updates an existing install with a synthetic draft, with device protections enabled. Test a second release and Play's in-app update prompt. Verify cancellation, interrupted download, restart and unchanged drafts. Keep open until confirmed. Recheck README.

## 13 December 2026 — Open speech trial

Rule is: test real phone dictation before connecting services. The shared acceptance plan is W1–W10 in the Author Dashboard handover. This checkout owns the independent installed companion only.
- DONE — Android build, offline model, editable local drafts, copy and confirmed deletion, private signing, adaptive layouts and emulator install-over. See LOG for limits. Recheck README and RULES.
- IN PROGRESS — W2 physical phone trial. Recheck source goals. Compare the recorder and speech engines using the same script, names and pauses of 2 to 120 seconds. Run 30 minutes with Docs focus, folding, calls, denied permission, manual changes, previous draft and last-word checks. Measure heat, battery and omissions. Test the actual speaker before picking a model. No destructive correction based on an approximate match.
- OPEN — verify a recoverable signing key backup with the account holder before relying on another build computer. Keep the key out of source control. Verify a signed update and separately test draft recovery before switching phones. Recheck source goals.
- IN PROGRESS — W1 reviewed four handover files and compared the planning kit. There are 72 tests, with 64 marked real and 8 invented, differing from the manifest. Do not treat examples as global rules. Pending original artifacts, unavailable sources and colour handling after explicit approval. Preserve markings until decided.
- OPEN — add tests for isolation of unrelated worlds, shared lore without copying, book exceptions, chapter-specific spoilers, conflict with an older summary, superseded or rejected options and plot updates after approval. Map existing status terms without rewriting sources. Verify guided planning from series through chapter packet, decision history, actual manuscript and scene state, then continuity audit. Recheck goals.
- OPEN after W2 — W3 separate Google authorization and disposable multi-tab tests. W4 private host identity, model identifier and provider contract, no public endpoint. Keep tokens and document permissions outside language output. Verify loss of connectivity and unclear outcomes. Recheck source goals.
- OPEN later — W5–W10 chat, navigation, retrieval, writing safeguards, verified Drive recovery and device tests. No production writes before separate approval. Recheck source goals and ask before closure.

## 13 December 2026 — W3 preparation only

Rule is: keep nested chapter tests separate from production Google access. Read https://developers.google.com/workspace/docs/api/how-tos/tabs and https://developers.google.com/workspace/docs/api/reference/rest/v1/documents/batchUpdate before implementing. Verify a synthetic nested book with two identical chapter titles, Unicode, pre-existing styling, a suggested edit and empty chapter. A title alone cannot select an ambiguous tab. Preserve tab and revision, and refuse replay against another revision. Recheck shared W2 and W3 goals before live integration.

## 13 December 2026 — Local Qwen across networks · planned

Rule is: keep one selected Mac and model when moving between networks. Prefer a verified home connection when available, then try the same host via Tailscale. Dictation and local saving must continue independently. Never switch to a paid service or send a draft to an unverified address.

1. OPEN — verify the Mac service, port, authentication and a stable server identity for both routes. Use authenticated TLS or equivalent verification before sending credentials or writing. A Wi-Fi name, a familiar private IP or an active VPN alone cannot identify the Mac. If direct access cannot be verified, use only the verified tailnet route. Test a second router with the same address and a different server. Recheck README and W4.
2. OPEN — on local selection, foreground return or Android network change, cancel stale probes, debounce rapid changes and check reachability without manuscript data. Prefer verified LAN, then the configured tailnet host. Do not interrupt a working request for a better route. Offer Connect Tailscale only on failure, retry after consent, and offer to open Tailscale if direct activation is unavailable. Show Mac unavailable if neither route works. No periodic background polling or disabling another VPN. Verify against https://tailscale.com/docs/reference/device-connectivity and https://github.com/tailscale/tailscale-android/blob/main/android/src/main/AndroidManifest.xml at implementation. Recheck W4.
3. OPEN — test both Wi-Fi networks, mobile data, return home, another VPN, permission denial, missing or stopped Tailscale, sleeping Mac and delayed recovery on the Fold. Switch while recording and during a reply. Preserve drafts and partial responses, require explicit retry for interrupted sends and check document state before retrying an edit. Verify restart and zero external provider calls. Recheck README and W4 before moving on.

## 13 December 2026 — 0.1.10 bundled fixes · open
Rule is: Connections must list OpenRouter and Local separately. Preserve hosted key access. A stopped stream must report cancellation even when the network read fails. Remove an installed or older cached package after launch, never a pending newer one.
- DONE — traced Settings, KeyVault, Writer cancellation, streaming disconnect and ReleaseSource cache. Compared the connection hierarchy and address and key fields in https://docs.openwebui.com/getting-started/quick-start/connect-a-provider/starting-with-openai/ with https://unsloth.ai/docs/models and https://tailscale.com/docs/features/tailscale-serve. Recheck README and W4.
- DONE in code — separate provider selection from configuration. Check edit, cancel, remove, secure storage, local model listing, route isolation and no automatic cloud switch. Check narrow window, Back, keyboard and reopening. Recheck W4.
- DONE on emulator — test stop before first token, while streaming and on error. Check next input and queued text. Exercise cache cleanup and signed upgrade over 0.1.9. Recheck W5/W10.

## 13 December 2026 — session audit follow-up · open

Rule is: keep the private source material in one existing archive outside the repository. Use synthetic scenarios in public tests. At each step recheck README and the corresponding roadmap goals before moving on.

- DONE — consolidate the private audit with the latest handover. Verify five entries and a single Drive item. The 76 numbered scenarios are requirements, not completed app tests.
- OPEN — W3 verify the new document on a signed-in device, then read-only selection, cancellation, changed access and guarded undo. Recheck W3.
- OPEN — W5–W7 bind each chat to explicit book and series files. Keep current speech intact, load the glossary, rules, nearby text, pending decisions and recent replies. Test repeated lines, changed tab names, wrong book, switch and resume. Recheck W5–W7.
- OPEN — W8 run mixed dictation and retakes in preview. Preserve source spans, replace only the targeted take, check every command including across long segments, distinguish asides, and mark every generated word. Compare against all private cases before live writing. Recheck W8.
- OPEN — W8–W9 verify one change at a time on disposable documents, concurrent edits, word-level readback, tally, undo, recovery, independent missed-instruction review and session close. Recheck W8–W9.
- OPEN — separate plotting, world, editing and proof permissions. Test approved and rejected ideas, chapter framing, conflicting sources, exact formatting and scoped research. Check long session costs against measured usage before choosing automatic routing. Recheck W10.

## 13 December 2026 — 0.1.12 · open
Rule is: the normal Google Docs screen should choose a document. Offer one explained recovery action for an unfinished sample only. Use https://developers.google.com/workspace/docs/api/how-tos/tabs for nested properties and first-tab targeting. Use the single-file selection pattern at https://developers.google.com/workspace/drive/picker/guides/desktop-mobile-picker. Check activation, cancellation, rotation, retry without duplication, readback, conflict refusal and short windows. Recheck W3.
- 85% — fix the shared parser and tests. Resume only the known blank file on explicit request. No extra files. Verify the exact text and colours before reporting success. Recheck W3.
- DONE — follow the centered mask guidance at https://developer.android.com/develop/ui/compose/system/icon_design_adaptive for the existing cream nib on plum. Verify installed header and launcher. Recheck the source goals.

## 13 December 2026 — combined phone test · open
Rule is: next phone test is speech into the existing empty sample only. Keep normal sends unchanged. Use https://developer.android.com/design/ui/mobile/guides/patterns/settings for adjacent navigation rows and a separate toggle. Follow the explicit select and edit sequence in https://support.google.com/docs/answer/7068618 and existing composer and Docs authorization. Keep a visible version footer.
- 85% — review the exact stopped transcript before one deliberate test send. Check cancellation, account, document identity, blank content, revision, duplicate sends, full text and colour readback, retained input, short displays and reopening. Recheck W3.
- OPEN — after verification, test the smaller model against the private scenarios with mixed speech, long corrections and repeat takes. Never grant unchecked write access. Recheck W8.

## 13 December 2026 — ongoing memory and review plan
- DONE — publish 0.1.13 as a single upgrade from 0.1.11. Phone verification remains open. Keep previous test plans as history only.
- OPEN — W6–W8 summarize every chat independently with source references, last processed message and a separate unresolved list. Keep current input whole. Trigger glossary review on unfamiliar repeated terms and spelling corrections. Require scope and confirmation before propagating a name. Restrict genre-specific formatting by book. Verify across model changes, unrelated series and corrections spanning segments. Recheck source goals.
- OPEN — W8 copy review in roughly 300-word sections. Protect dialogue and voice. Only suggest mechanical corrections using native suggestion mode and a checked revision. Verify accept, reject and untouched dialogue against disposable documents. Recheck source goals. References https://developers.google.com/workspace/docs/api/reference/rest/v1/documents/batchUpdate and https://github.com/unslothai/unsloth/pull/13562.

## 13 December 2026 — hosted model menu · open
Rule is: open directly below the model arrow within the active chat pane. Compare https://developer.android.com/develop/ui/compose/components/menu and the existing Compose button and menu. Keep selection, back, keyboard, tap outside, active marks, account boundaries and local hiding. Check tall, short, wide, shifted split-screen, resize while open and restart. Recheck chat source goals.
- DONE — reproduced on the right side of split screen. Checked the in-pane menu under the arrow on the emulator, selection after restart, outside dismissal, Back, keyboard and both split orientations. Physical verification pending with next bundled release. Recheck W5.

## 13 December 2026 — Writing feasibility gate · open
Rule is: a chat retains its chosen book. One normal send should handle a mixed lookup and dictation, one-off earlier insertion and resumption. Do not ask for reconnection, sample buttons or per-paragraph approval. Ask only on ambiguity. Keep deliberate authorisation at initial link or permission loss. Do not treat matching speech recognition text as proof of what was spoken.
- DONE — phone reported the sample sentence and bracketed note appeared. The one-use test only forgot its saved link on the phone; it revoked nothing at Google, because no revoke call exists in the code. This is separate from a persistent chat destination.
- OPEN — before further product work compare the selected runtime on synthetic mixed requests and representative private examples locally. Check instructions and target selection separately. Fail closed on ambiguities, missed commands or invented wording. Recheck W6 and W8.
- OPEN — persist per-chat book and resume anchor independently of temporary destinations. Preserve scope through queue and restart. Separate correction of uncommitted text from replacement of existing prose. Validate with repeat sends and rereads before enabling any live changes. Recheck W3, W5 and W8.

## 13 December 2026 — repeatability study · open
Rule is: measure repeated behaviour on the configured hosted model first. Use synthetic material only. Keep live documents untouched. Count missing actions, false edits, confused targets, inconclusive responses, failures and false alarms separately. Separate baseline, proposed correction, unseen prompts and decision. Recheck W6/W8.
- DONE — confirm route, funding limit and access. Prepare scored scenarios covering the private case categories with clear and informal spoken variants. Recheck source goals.
- DONE — repeat each test, review recurrent errors, compare mitigations and holdouts. Record limits and results, including failures. Recheck source goals.
- DONE — preserve private source transcripts with ordered IDs and separate development and evaluation files. Keep synthetic results separate. Score no live text without independent labels. Recheck source goals.
- OPEN — finish excerpt labels and remove overlapping takes across splits. Require a verified prior state for historical placement or label the reconstruction. Compare repeated failures on the same context before testing one change per variant. Recheck W6/W8. Keep plan open.
- DONE — consolidate private instructions and study data under one writing guide. Keep source kits in place and link them. Treat hand-edited chapters as style references until the matching spoken input is established. Recheck W6 and W8.

## 13 December 2026 — restricted excerpt study
Rule is: limit private tests to approved excerpts. Check no training, strict zero retention, no logging, no fallback and a capped temporary credential. Keep intended outcome and evidence separate from model predictions. Keep all text and results private.
- DONE — tested 23 short excerpts five times each. Saved per-excerpt outcomes, evidence and raw replies in the private archive. Credential revoked. No document operations. Recheck W6/W8.
- OPEN — evaluate fresh longer turns and actual placement only when supported by prior text and position. Exclude seen examples from new holdout claims. Recheck W6/W8.

## 13 December 2026 — independent scoring and feasibility
Rule is: keep source inputs, expected outcomes and observations separate by stable ID. Use only necessary source excerpts for inference. Treat prior study logs as private evidence, never as model input.
- DONE — checked row and ID preservation, study limits, retrospective check and overlap. See private assessment. Recheck W6/W8.
- OPEN — test context, source spans, return locations and optional clarifications separately on simulated documents before live edits. Recheck W3/W6/W8. No model training or product change approved by this review.

## 13 December 2026 — dictation reliability
Rule is: preserve every original turn and account for every passage. Treat generated prose, silent loss and incorrect placement as separate critical failures. A missed retake has lower priority.
- DONE — isolated direction, long passage, history and speech diagnostics. Private assessment records test limits. No device change.
- OPEN — compare reply limits and internal segmentation without shortening the recording. Verify late retakes, omissions and return points. Recheck W6/W8.
- OPEN — test selective semantic review, optional voice cues and project memory in sequence. Verify false activation, delays, recovery and project isolation. Recheck W6/W8 before each stage.
- OPEN — verify simulated placement, revision conflicts, readback and recovery before disposable file trials. Recheck W3/W6/W8 and ask before closure.

## 13 December 2026 — correction during processing
Rule is: every send must preserve source wording, visibly distinguish even one editorial word and account for skipped passages. A later correction takes priority over unfinished work.
- DONE — reviewed lookup and discussion outcomes and prepared fictional comparison cases. Offline scoring checks only.
- OPEN — compare processing time and completion under different reply limits and section sizes. Verify quoted commands, glossary persistence, two successive turns and manual edits before the first reply. Recheck W3/W6/W8.

## 13 December 2026 — shared local capacity and optional paid routing
Rule is: storage stays independent of inference. Local sends must never leave for hosted processing without explicit prior consent. Keep local as default. A separate capped test credential may persist between authorised diagnostic batches. Never include credentials in the project.
- OPEN — inspect installed Studio support later. Compare idle versus simultaneous use, warm versus cold start and a slow network. Check owner-only aggregate /metrics or /slots?fail_on_no_slot=1 status without retaining other sessions or sending writing. Measure queue delay and time to usable output. Verify observed capacity against actual work. Recheck source goals and W6/W8.
- OPEN — plan a default-off busy-only preference in Connections with disclosure of paid processing, minimum necessary context, a visible active route, manual choice and a local-only override. Check before dispatch. Distinguish unknown, offline, denied, cold start and busy. Missing permission or missing metrics never implies paid consent. Use repeated capacity signals and measured thresholds, reassess before next turn and return when stable. Never retry an in-flight edit on another provider. Verify explicit consent scope, hosted privacy requirements, costs, failure recovery, persistence and cancellation. No changes to Drive, NAS or credentials on the phone. Recheck W6/W8.
- OPEN — retain book state and return point across route changes with existing account isolation. Review ModelSettings, Drafts, contextFor and ChatTransport before implementation. Check rapid sends, subsequent correction, network change, reopening and no duplicate writes. Ask before closure.
References inspected for feasibility only
https://github.com/unslothai/unsloth/pull/13354
https://github.com/ggml-org/llama.cpp/blob/master/tools/server/README.md

## 13 December 2026 — third diagnostic
- DONE — recorded 183 synthetic requests. Increased reply allowance reduced cutoffs. One insertion lost a neighbouring word. Simulated stale write checks only.
- OPEN — isolate section size with reasoning enabled and measure time to a usable checked edit. Verify both text coverage and authorship. Recheck W6/W8.

## 13 December 2026 — plotting and service status
- DONE — hosted plotting comparison, separate practice and test material, timed guided outline and first reasoning-enabled split replay. No training or product changes.
- OPEN — verify independent question selection and correction handling under actual phone history limits. Keep proposals separate from decisions, check contradictions and compute act positions deterministically. Recheck W6/W8.
- OPEN — distinguish an exhausted balance, a key budget, temporary capacity and an offline device. Inspect error metadata before giving advice. Preserve unsent work and never retry an uncertain write automatically. Verify errors including streamed responses. Recheck W6/W8.
Reference https://openrouter.ai/docs/api/reference/limits

## 13 December 2026 — writing reliability plan · open
Rule is: keep one chat. Use shared authorship and privacy rules on every turn. Load only relevant task instructions, confirmed decisions and source evidence. Mixed turns can contain prose, corrections, notes and lookups. Discussion and brainstorming alone never authorize a document change. Retain original input until verified and recoverable. This plan does not enable live writes.

1. OPEN — W6/W8 source protection. Compare free-form edits against selecting immutable source ranges. Prefer ranges. Cover all words once, including excluded material with reasons. Keep suggestions and individual added or substituted words red in square brackets, author words blue. Separate punctuation from spelling changes. No raw model output in author prose. Check every proposed edit for loss, insertion, duplication, order and anchor. Review meaning of exclusions independently. Hold conflicting changes, retain input and let writing continue. Verify injected errors, single lost words, stale revisions, retries and unmarked additions. Recheck README, RULES and W3/W8.
2. OPEN — W8 long and mixed turns. Replay the same cases with reasoning on. First compare existing output to a strict typed plan with identical budget and model. Then compare whole turn, focused calls per edit and sentence-aligned windows carrying read-only context plus a whole-turn reconciliation. Separate current scene from temporary targets. Do not commit early if later speech might retract it. Interleave a correction with processing of the previous turn. Measure full-turn accuracy, invalid replies, cutoffs, median and slowest tenth to usable edit, backlog and cost separately. Test hosted and local support independently. Recheck README, RULES and W4/W8.
3. OPEN — W8 correction intent. Compare natural speech alone, one to three relevant practice examples, then optional explicit cues. Use only unrelated practice records. Preserve quoted speech. Test speaker corrections, repeated dialogue, restarts, named withdrawals and ambiguous jumps. Score wrongful deletion above missed withdrawal. Ask only about unresolved spans. Verify on real phone speech separately. Recheck README, RULES and W2/W8.
4. OPEN — W5/W6 memory. Compare current history, summary alone and scoped confirmed facts plus summary. Persist current place, return stack, outstanding instructions and superseded choices separately. Distinguish tentative suggestions from confirmed facts. Test correction at 10/30/80 turns and long-session checkpoints, restart, switching projects and consent boundaries between providers. Recheck README, RULES and W5/W6.
5. OPEN — W6/W7 world references. Start with glossary, exact search and chapter maps. Compare meaning-based and combined search on paraphrases. Retrieve source excerpts with book, tab, revision and anchor. Check freshness before answering. Keep genre patterns scoped. Give models identical evidence and rate retrieval separately from answer quality. Verify missing, conflicting, similar and stale references. Recheck README, RULES and W5–W7.
6. OPEN — W3/W8 promotion. Keep training, held-out inputs, expected outcomes and observations separate. Freeze unseen sessions. Require no silent loss, unmarked additions, wrong destinations or stale overwrites in the release suite. Track interruptions so refusing everything cannot pass. Verify a disposable document with readback of content and formatting, undo, interrupted writes and manual changes. Recheck all source goals. Ask before closure.

Research references
https://aclanthology.org/D19-1510/ — source tagging versus rewriting.
https://openrouter.ai/docs/guides/features/structured-outputs — enforce response shape where supported.
https://www.anthropic.com/engineering/building-effective-agents — focused steps and checks.
https://www.anthropic.com/engineering/effective-context-engineering-for-ai-agents — compact history plus durable notes.
https://www.anthropic.com/research/contextual-retrieval — combine exact and semantic search.
https://developers.google.com/workspace/docs/api/reference/rest/v1/documents/batchUpdate — revision preconditions.
https://developers.google.com/workspace/docs/api/how-tos/format-text — style ranges.

## 13 December 2026 — dictation readiness gates • open
Rule is: a preliminary reading may organise a mixed turn. The final editor always gets the untouched full transcript when using that method. Never discard text using an intermediate summary. Store confirmed facts and unresolved requests separately from older summaries. Preserve ambiguous speech and do not silently replace a common word with a glossary match.
- DONE — isolated hosted comparisons of whole, first reader plus editor and fixed sections. Added simulated recognition, independent review, recall and correction tests. See the private evaluation roadmap and observed results. No live writes.
- OPEN 1 — prove source protection offline. Build independent coverage, revision, location, provenance and removal checks. Reject unsafe operations and hold unexplained exclusions. Test a missing connector, a wrong anchor, long repetitions and an interrupted answer. Recheck W3/W6/W8.
- OPEN 2 — compare selective verification against full review on fresh unseen turns. Require a decision on every request. Verify 500-word turns, late retractions, intentional repeat, mixed lookup and a correction of a pending turn. Score delay, interruptions and risk separately. Recheck W2/W6/W8.
- OPEN 3 — test durable approved records plus summaries across real sequential histories. Verify corrections, open tasks, source links and book isolation after restart and provider changes. Recheck W5/W6/W7.
- OPEN 4 — only after offline gates, enable preview on synthetic content. Verify voice, narrow phone, work queue and local performance. Then test a disposable document, explicit target, styles, stale revisions, undo and recovery. No manuscript rollout without approval. Recheck W2–W9. Ask before closing.

## 13 December 2026 — fresh transcript comparison • open
Rule is: score silent sentence loss, wrong placement and unmarked additions separately from cleanup. Preserve the untouched source because later rereading cannot recover missing prose.
- DONE — audit prior reviewer decisions against the original key.
- DONE — compare frozen instructions on new passages, inspect missed sentences and ordinary recognition errors. Recheck W2/W6/W8.
- OPEN — rerun the combined suite after choosing protections, including unsegmented speech, mixed edits and recovery. Recheck W2/W6/W8 before any live trial.

## 13 December 2026 — dialogue and spoken corrections • open
Rule is: report the number of distinct passages and word ranges separately from repeated attempts, because short probes cannot establish reliability on long speech.
- DONE — audit earlier lengths and exclusions.
- DONE — compare attributed speech and actual corrections with and without surrounding prose. Count unwanted deletions separately. Recheck W2/W6/W8.
- OPEN — verify recovery and selective review on fresh mixed messages before the combined rerun. Recheck W2/W6/W8.

## 13 December 2026 — source protection experiments • open
Rule is: continue approved evaluation batches without waiting for routine confirmation. Keep the original text recoverable and report uncertainty separately from successful changes.
- DONE — compare spoken quote boundaries, last-sentence and named cuts against earlier matched transcripts. Verify independent target text. Recheck W2/W6/W8.
- DONE — test omissions, ambiguous matches, failed replies, stale revisions and restart offline. Recheck W3/W6/W8.
- 50% — mixed challenge completed. Fresh independent ordinary examples remain. Verify speed and holds separately. Recheck W2/W6/W8.
- DONE — compare generated audio on the same speech assets. Count damaged cue words and transcript errors separately. Verify real speech later. Recheck W2/W6/W8.
- OPEN — continue real transcript labelling, score recoverable preview of ordinary turns against independent expectations, rerun the full set only after the deletion strategy meets safety goals. Recheck W2/W6/W8.

## 13 December 2026 — personal speech patterns • open
Rule is: keep personal speech clues separate from fictional spellings. Retain original wording. Require context for every proposed correction because a sound-alike can be intentional. Do not infer accent or a cause from text alone.
- DONE — review available transcripts and existing references for repeated forms. Record evidence and gaps.
- DONE — evaluate context clues against literal uses, speech commands and ambiguous examples. Recheck W2/W6/W8.
- OPEN — check the private lexicon on fresh turns and integrate only after recovery and false changes are verified. Recheck W2/W6/W8.

## 13 December 2026 — real transcript replay • open
Rule is: compare matched turns with private inputs isolated from the answer key. Count uncertainty, skipped work and proposed losses separately. Do not treat a recovered message as proof of exact original speech.
- DONE — label archived messages before seeing experimental results. Check boundaries and completeness. Recheck W2/W6/W8.
- DONE — compare previous and combined decisions, verify reconstructed previews and retain uncertain removals. Recheck W2/W6/W8 before memory work.
- OPEN — preserve nearby speaker cues and leave uncertain cleanup in recoverable text. Verify earlier edits and full private turns with grounded labels before memory work. Recheck W2/W6/W8. Keep plan open.

## 13 December 2026 — questions at the end of a turn • open
Rule is: the writer can stop at a question without explaining who asked it. Preserve the source, destination and order when the next words have not arrived. A later answer must never overwrite a manual change.
- DONE — compare previous context, no punctuation, and one or two following sentences. Recheck W2/W6/W8.
- DONE — simulated pending text recovery on resume, correction and chapter switch. Count held cases separately from wrong decisions. Recheck W2/W6/W8 before the next stage.
- OPEN — locate questions within complete turns, preserve unclear endings when the next message changes subject, measure actual interruptions and recheck W2/W6/W8.

## 13 December 2026 — spoken switch • open
Rule is: support a short explicit cue to speak to the assistant during narration. Preserve the source and never stop recording or discard the remainder after an unmatched cue.
- DONE — compare cue recognition with saved message collisions and test switching back. Recheck W2/W6/W8.
- OPEN — validate the proposed paired switch on new unsegmented speech and the actual device. Preserve unmarked material, including literal mentions of cues. Recheck W2/W6/W8.

## 13 December 2026 — missing switch cues • open
Rule is: verify both boundaries before separating an aside. Preserve literal dialogue and retain unresolved text when a cue is missing.
- DONE — test 24 short unpunctuated cases, including literal speech and missing cues.
- OPEN — verify repeated asides on independent longer turns and actual device speech. Recheck W2/W6/W8.

## 13 December 2026 — consolidated evaluation • open
Rule is: run approved research through to a decision without stopping for routine checkpoints. Keep real manuscript edits disabled until the safety and device checks are proven.
- DONE — replay mixed, repeated switches and retained prose on longer inputs. Verify misheard boundaries, late corrections and interrupted responses. Recheck W2/W6/W8.
- DONE — measure memory from sequential updates across two books. Verify resets, corrections, suggestions, task completion and source withdrawal. Recheck W5/W6/W7.
- DONE — combine costs, errors and limitations. Separate model results from actual app and device evidence. Recheck W2–W9 and keep plan open for review.
- OPEN — preview only with recoverable source, pending edits and explicit book updates. Verify independent long turns, literal commands, interruptions and device timing before a disposable document test. Recheck W2–W9.

## 13 December 2026 — ordered scene replay · open
Rule is: evaluate successive takes in source order, check against a separate read-only snapshot and distinguish later changes from lost writing. Never infer a whole-scene replacement from a partial reread.
- DONE — identify five recurring scenes and preserve time, order, gaps and source references. Recheck W6/W8.
- DONE — compare three preview treatments and review interrupted and conflicting proposals. Recheck W2/W6/W8.
- DONE — verify constrained classifications and file the findings. Keep untested document changes disabled. Recheck W3/W8.

## 13 December 2026 — extended history audit · open
Rule is: validate both conversation sources before diagnosing an omission. Distinguish exact overlap, inferred intent, structured response completion and actual document behaviour.
- DONE — capture recent author turns, reconcile display previews and project order, trace nine reference tabs and record uncertainty. Recheck W3/W6/W8.
- DONE — rank earlier passages on earlier data alone and stress with noisy inputs. Check weak matches separately. Recheck W6/W8.
- DONE — test decisions on relevant excerpts, count incomplete responses, run independent meaning checks and retry unresolved passages. Check dialogue, formatting and unwanted deletions. Recheck W2/W6/W8.
- DONE — archive the separate evidence and keep real writes blocked. Recheck W3/W8.

## 14 December 2026 — blank chapter reconstruction · open
Rule is: replay all selected session turns in order from an empty draft. Keep reference wording and earlier answers outside the replay. Preserve source positions, incomplete work and every intermediate version for review.
- DONE — replay five chapters, including long messages, interruptions and successive retakes. Verify completeness and source integrity. Recheck W2/W6/W8.
- DONE — freeze drafts before comparing them with separate references. Distinguish missed wording, duplicate text, misplacement, recognition differences and uncertain edits. Recheck W3/W6/W8.
- DONE — record cost, limits and results in the private archive. Keep real changes disabled. Recheck W3/W8.
- OPEN — separate overlapping edit locations, preserve every unresolved fragment visibly and recheck on fresh work. Recheck W3/W6/W8.

## 14 December 2026 — missing text investigation · open
Rule is: trace whole and partial omissions independently of order. Separate spoken cue effects from placement failures and test deterministic coverage before considering a second paid review.
- DONE — inspect all 77 differences and cluster by turn, then compare explicit cues with original wording. Verify against saved drafts. Recheck W2/W6/W8.
- DONE — measure retrospective coverage and controlled reviewer false alarms. Live false alarm rate unknown. Recheck W3/W8.
- OPEN — test independent placement and reconciliation on a temporary draft, rerun whole chapters with and without cues, then fresh speech. Keep automatic writes disabled. Recheck W3/W6/W8.

## 14 December 2026 — selective review · open
Rule is: separate location failures from uncertainty about retaining writing. Review only ambiguous fragments. Preserve uncertain text and never let a reviewer silently remove it.
- DONE — compare short and expanded context on flagged passages and controls. Measure false dismissal and unnecessary alerts. Recheck W2/W6/W8.
- OPEN — test grouped review on unseen flags and verify actual placement independently. Recheck W2/W6/W8.

## 14 December 2026 — placement comparison · open
Rule is: compare changes separately and together from the same source decisions. Count lost existing text, ordering and duplicates alongside recovery, without writing to live files.
- DONE — reproduce the baseline and compare alternatives across the five chapters. Recheck W2/W6/W8.
- OPEN — evaluate gap detection and independent overlap handling without reference assistance, with fresh spoken locations and live sequential decisions. Recheck W2/W6/W8.

## 14 December 2026 — retake boundaries · open
Rule is: distinguish the latest sentence, latest unsent take, prior saved take and ambiguous scope. Check silent errors as well as explicit uncertainty. Preserve all source versions.
- DONE — compare fresh retakes and deliberate ambiguity. Check flag coverage against separate expected results. Recheck W2/W6/W8.
- OPEN — check routing and disputed omissions on fresh mixed speech. Keep prior work protected and recheck W2/W6/W8.

## 14 December 2026 — wording and review · open
Rule is: never let context or a review decision silently turn a proposed change into author wording. Check substitutions separately from omitted material.
- DONE — verify review durations, replay combined checks and test contextual substitutions on fresh examples. Recheck W2/W6/W8.
- OPEN — test explicit saved ranges and substitutions on new mixed dictations. Recheck W2/W6/W8.

## 14 December 2026 — intentional changes · open
Rule is: distinguish labelled suggestions from silent edits. Record actual held examples and test the distinction on historical material without modifying originals.
- DONE — inspect recorded reasons and verify separately marked changes. Recheck W2/W6/W8.
- OPEN — verify suggestion provenance, on-device appearance, recovery and readback against manual changes. Recheck W3/W8.

## 14 December 2026 — context and recovery · open
Rule is: evaluate recognition repairs from context separately from checking marked edits. Distinguish a cut-off reply from an uncertain edit and measure unnecessary interruption.
- DONE — run paired correction and retry trials. Recheck W2/W6/W8.
- OPEN — test full mixed messages with noisy speech and limited surrounding context. Recheck W2/W6/W8.

## 14 December 2026 — long correction trials · open
Rule is: measure routine cleanup against a 90% goal. Track unintended deletions and invented writing separately, even if the overall target is met. Mark suggestions by exact original location and verify recovery units.
- DONE — test on mixed long transcripts with known substitutions. Recheck W2/W6/W8.
- OPEN — check unintended suggestions and correction recall on fresh long speech. Verify saved revisions and live recovery separately. Recheck W2/W6/W8.

## 14 December 2026 — critical failure scorecard · open
Rule is: separate missed writing from safe holds, unmarked additions from visible suggestions, and coverage from success. Prioritize lost writing and unmarked generation.
- DONE — check real replay losses and exercise new blinded mixed retakes, protected dialogue and injected output errors. Recheck W2/W6/W8.
- DONE — report misses with denominators, evidence levels and device limitations. Recheck W3/W8.

## 14 December 2026 — writing reliability workflow · open
Rule is: preserve the writer's prose first. Never silently accept new wording, discard an unrelated sentence or apply changes outside an identified destination. An extra take is cleanup. A missing sentence is a critical fault. Measure false blocks independently. Never count an unfinished turn as a success.

Source goals: README, RULES and open roadmap W2 through W9. Ground every rerun in the current versions. Keep the phone build and live books unchanged during evaluation. Store source material, expected outcomes and observed results separately in the existing private archive. No identifiers, source excerpts or keys in the repository.

### Measurement
Rule is: freeze the method, scoring and data split before each run. Assign a permanent ID to each case. Keep variants of a passage, old retakes and both sides of a conversation in the same split. Keep at least one book or session wholly unseen for acceptance. The answer key, subsequent corrections, final document and assistant replies stay outside model input. Record model, route, settings, elapsed time, cost, attempts and hashes. Check remaining test allowance before each batch. No automatic purchases. Count distinct inputs separately from repeats.
- Use the same five 20-point evidence blocks on every feature. Award a block only after completing its stated trial with inspectable outcomes on the method being scored. Failed tests earn evidence, never success. Mark missing blocks open. Preserve historical observations separately after changing behaviour.
- A: controlled comparisons with at least 12 distinct situations, including correct controls, using full messages for future acceptance. B: 30 or more distinct historical message contexts scored across at least three chapters, reporting mixed real and injected examples separately. C: held-out sequential replay across five complete chapter sessions, with fresh decisions, no answer cues, scoring original and explicit speech separately. D: live speech on a phone through a temporary destination, including split screen, manual edits, failure and recovery. E: independent repeat on unseen material, a different book and a long session. Normal track A–E totals 100. Critical track repeats A–E on a separate adversarial set, up to 200. Never equate depth with probability of success. Small historical pilots are context only. Do not inflate with repeated calls.
- Every new acceptance run separates 400–599, 600–999, and 1,000+ spoken words, including at least one 1,500+ example. Report shorter diagnostics outside these bands. Record misses / eligible trials and separate stale targets, unplaced text, holds, timeouts, duplicate entries and unnecessary questions. Count only verified intended outcomes as successful. For output comparisons also report per-line and per-turn losses. Hold uncertain historical intent for review. Preserve the toughest failures as regression cases and use fresh material to judge the next version.
- Critical release goals: 99–100% marked authored additions, >95% sentence retention in revisions. Check every confirmed silent loss and every unmarked addition before expanding. Proposed engineering goals for other critical safeguards: no silent unsafe writes, at least 99% of damaged proposals intercepted, and zero unsafe changes after retries or undo. No critical sign-off until normal and adversarial tracks complete. High priorities >90% each, both overall and by length. Normal track complete. Report occasional extra versions, missed cuts and duplicates without prioritising them above safety. For interruptions report helpful and unnecessary holds out of valid edits separately.
- Separate statistically informative sample size from breadth. For critical rare events use at least 300 independently sourced opportunities before relying on a 99% claim. Clustered variants and repeats cannot substitute. If material is insufficient report that limit. Never turn a small perfect run into a population claim.

### Ordered work
1. DONE for initial diagnostic only — inspect known losses, conflicting edits, dialogue, noisy boundaries and where checks fail. Reproduce prior scores, isolate the specific turn and confirm original text survives. Recheck W2/W6/W8.
2. OPEN — protect original words. Separate saved text and unsent speech. Review one disputed range at a time. Build the proposal from source positions and separately marked suggestions. Keep attributed dialogue, repetition and unresolved speech recoverable. Reject stale or partial proposals. Test clean and distorted commands, quote marker loss, merged sentences, mixed commands and cross-boundary cuts. Check both damage caught and unnecessary holds. Recheck W2/W6/W8.
3. OPEN — solve placement. Compare independent overlap handling, exact spoke-aloud locations and free speech on paired sessions. Use unique locations or preserve as pending. Test jumps, return position, earlier chapters, complete replacement and several consecutive takes. Verify correct paragraph, neighbouring lines, sequence and surviving manual changes. Recheck W3/W6/W8.
4. OPEN — compare the simplest safe path with an independent review of disputed removals. Run cold sequential replays through the actual proposed pipeline. Retry only incomplete units with neighbouring context. Verify on unseen long sessions and deliberately corrupted outputs. Measure delay and failures, then rerun existing faults before accepting any change. Do not add a permanent external reviewer without evidence of benefit. Recheck W2/W6/W8.
5. OPEN — verify correction quality and book memory. Check ordinary words, proper names, marked suggestions, glossary approval, lookup evidence, plot decisions, revisions, recall after 10/30/80 turns, restart, project isolation and switching models. Recheck W5/W6/W7.
6. OPEN — run on-device preview and temporary Docs tests. Measure Send to verified text under consecutive dictations and interruptions. Compare hosted and Mac routes. Check account, book, tab, formatting, revision conflicts, network loss, repeated delivery, restore and undo. Verify readback after manual edits. Keep authored manuscripts read-only until explicit pilot approval. Recheck W2/W3/W4/W8/W9.
7. OPEN — re-run the full workflow on the selected release, publish a concise scorecard with concrete failure examples and any required device checks. Get approval before closing or archiving the plan. Recheck README and W2–W9.

## 14 December 2026 — command isolation
Rule is: separate understanding of a command from locating the text to remove.
- DONE — recheck 18 cutoff cases with isolated explicit instructions. Recheck W2/W6/W8.
- OPEN — validate uncertain sentence boundaries without relying on correct punctuation. Preserve unresolved cuts.

## 14 December 2026 — continuous safety checks · open
Rule is: generalise the correction policy before release, keep device behaviour unchanged during evaluation, and count incomplete decisions as unresolved.
- DONE for diagnostics only — test unsegmented speech, transcript-only commands and multi-turn edits. Check protected ranges, accidental deletion, conflicting callbacks, restarts, recall and adverse cases against separate keys. Recheck W2/W6/W8.
- DONE — distinguish research evidence from real phone and unseen-session verification. Recheck W3/W8.
- OPEN — compare speech timings and surrounding language with exact ranges on fresh recordings, including missing quote cues. Preserve disputed words and block stale writes. Test sequential sessions without answer cues and confirm on a disposable document before release. Recheck W2/W3/W6/W8.

- OPEN — show a single in-chat scorecard with all priorities, actual correct, missed, pending, unsafe and depth counts. Keep raw evaluation data in the existing private archive. No loose report copies. Compare spoken pauses against independent evidence before allowing a cut. Recheck W2/W6/W8.

## 14 December 2026 — source-bound proposals · open
Rule is: apply named edits only to a unique matching range in the active take. Never allow guessing to erase writing. Exact destination tests do not certify free revisions.
- DONE for research — compare old and fresh contexts, punctuation, explicit ranges, placement, readback simulations and restarts. Recheck W2/W6/W8.
- OPEN — verify actual phone recognition with a private start-over cue in realistic speech. Test dialogue indistinguishable from a command and a repeated target. Capture the expected correction separately. Recheck W2/W6 before any device pilot.
- OPEN — five untouched session sequences with initial and final states, independent book repeat, disposable document recovery and adversarial repeats. Preserve existing depth requirements. Recheck W3/W8/W9. No automatic deletion release.

- OPEN — keep the 47 later Act 1 inputs separate for independent tests. Identify by timestamp because visible row numbers shifted. Keep previous, latest, misses, goal, depth and verdict in each scorecard. Recheck W2/W6.

## 14 December 2026 — full message controls
Rule is: distinguish copied, verified edits from guessed intent. Only a unique named target in the current take can qualify for the automatic path. Preserve unresolved writing and the original transcript.
- DONE — controlled and historical-context checks of the narrow named method, literal markers, source retention, supplied location and local recovery. A and B only. Additional stress runs are diagnostic. Recheck W2/W6/W8.
- DONE — record the confirmed literal sound in the private answer key. Preserve the entire sentence. Rechecked the original turn and eight paired controls.
- OPEN — compare remaining ambiguous withdrawals on recorded speech, five independent chronological chapters, a second book, explicit and free indications, real device recovery and separate adversarial repeats. The 47 recent turns have now been used for diagnosis. No manuscript or deployment approval inferred. Recheck W2/W3/W6/W8.

## 14 December 2026 — deletion audit · open
Rule is: score missing source positions before surplus text. Counts of words alone conceal losses. Keep revision-bound proposals reversible. Retrying must never itself authorize a removal.
- DONE — recheck 113 controlled turns, 565 scorer controls, 24 truncated requests, 47 later inputs and 48 short computer-voice recordings. No extra release depth for reruns.
- OPEN — measure the phone's own transcript and the writer's speech on the same repeated take with and without pauses. Verify real speech before relying on cues, use disposable documents only, recheck W2/W6/W8. Do not release automatic inferred cuts.

## 14 December 2026 — speech boundaries · open
Rule is: never authorize a cut solely from a repeated phrase, punctuation, or a second opinion. Keep intact original text when uncertain. Never count an incomplete review as successful recognition.
- DONE — compare 48 original simulated clips, 48 newly spoken named variants and 16 framed dialogue controls. Repeat stress on 113 long inputs. Diagnostic only.
- OPEN — SpokenLines.update currently joins lines into text. Preserve final line identities alongside the editable transcript in a private prototype, invalidate affected boundaries on manual changes, and verify after stop, reopen and interrupted sending. Test uncertain dialogue with genuine voice and a disposable destination. Recheck W2/W6/W8 before proceeding. No release.

## 14 December 2026 — command and dialogue comparison · open
Rule is: a plausible edit cue is insufficient authority to remove prose. Keep explicit quote boundaries, preserve unresolved text and invalidate any proposal after manual changes. Reconstruct the complete preview on acceptance.
- DONE — diagnostic paired role tests, withheld cue and single retry, preview mismatch controls and short alternate speech cues. No new acceptance depth. No live changes.
- OPEN — capture actual phone transcripts with the same paired quoted and intended cues, with and without a pause. Confirm physical line boundaries survive from SpokenLines.update through the session. Use a disposable destination only. Hold implicit cuts. Recheck W2/W6/W8 and keep the five independent sessions and second book separate.

## 14 December 2026 — scope update and placement
Rule is: skip personal voice collection. Earlier requests for recordings are superseded. Leave live speech unverified and continue independent work. Use the private paired clue simulation only for proposed locations. Preserve text on ambiguity.
- DONE — compare single, paired and error-tolerant locations in five stored chapter replays and verify ordered output. No release depth added.
- OPEN — independently test extracting the operation and clues from mixed prose, stale edits, multiple plausible targets and returns on unseen material. Recheck W3/W6/W8. No release or manual audio task.

## 14 December 2026 — location and instruction checks · open
Rule is: finding a passage never grants permission to change it. Keep requests to defer, trailing dialogue and changes of mind separate from matching. No automatic cut or manuscript release. Personal recordings remain skipped.
- DONE — compare two prompts on 140 short cases each, separate permission check on 72, location alternatives and bounded long-message simulations. Recheck W2/W3/W6/W8. Do not count short repetitions toward full-session evidence.
- OPEN — evaluate the complete request including trailing speech, return jumps, multiple revisions, independent chapters, separate book, and temporary document recovery. Retain unknowns and failures on the scorecard.

## 14 December 2026 — combined safeguards · open
Rule is: do not convert a held case to success or use repeated variants as independent evidence. Keep ambiguous speech recoverable. Continue to exclude personal recordings at the owner's direction.
- DONE — compare similar examples, glossary cues, two readers, further dispute review, strict retakes, permission classification, database restart and full-text integrity. Five simulated chapter states from a second book are not five historical writing sessions.
- OPEN — independent chronological inputs and before/after references are needed for the remaining historical replay and unseen book levels. Keep live testing separate. Preserve the full original evidence denominators and do not automatically act on inferred cuts. Recheck W2/W3/W5/W6/W8 before any pilot.

## 14 December 2026 — reliability checks every eight minutes · open
Rule is: stay on the measurement and ordered work sections above. Older plans for personal recordings are superseded. Check current evidence before every action. Keep diagnostic improvements separate from release criteria. Recheck README and W2/W3/W5/W6/W8 before changing tasks.
- DONE — verify one active eight-minute check for this conversation and begin immediately. No parallel duplicate work. No new application code or release.
- DONE — replay agreement against three less restrictive withdrawal rules on the same 113 controlled messages. All three lost wanted text. Preserve ambiguous edits.
- DONE for diagnosis — compare intent on matched dialogue and genuine orders with and without spoken boundaries. Keep originals, answer keys, replies and outcomes separate.

### Current comparison within the safety rows
Rule is: diagnostic runs do not replace historical depth. The same cases compare methods. Misses here count wanted actions withheld or prohibited actions proposed. Incomplete decisions are separate. Target prior consent and zero unintended changes. No method below is ready for automatic use.

|Critical check|Previous|Alternative|Misses or holds in alternative|New depth|Verdict|
|---|---|---|---|---|---|
|Exact withdrawals on controlled long turns|55/113|60/113 narrower overlap|3 unwanted cuts, 4 partial, 46 held|0 added / 200|Reject|
|Protect story and cancellations in short requests|39/48|30/48 revised instructions|17 unsafe proposals, 1 unfinished|0 added / 200|Reject|
|Protect story if both readings agree|39/48|41/48|6 unsafe proposals, 1 unfinished|0 added / 200|Reject|
|Recognise actual orders in the matched short requests|33/48|41/48 revised, 29/48 agreement|7 and 19 held respectively|0 added / 100|Open|

- OPEN — W2/W6/W8 dialogue safety. Compare the same direct order with and without a late speaker attribution, cancellation or reported speech. Keep identical wording on both sides of each marker comparison. Vary surrounding story and command order independently. Test using the complete following sentence and an explicit quote boundary in separate arms. Score unauthorized proposals, missed real requests and incomplete answers separately. Never resolve permission from a matching location alone. Preserve ambiguous text. Recheck source goals.
- OPEN — all other rows retain their existing denominators. Keep scope to the ordered work above. No personal recordings or installed changes. No additional evidence points for short trials or alternate prompts on the same messages.

## 14 December 2026 — targeted corrections before larger tests · open
Rule is: diagnose from saved evidence, change one thing, compare failures and controls, then expand only a promising approach. Keep unresolved outcomes separate.
- DONE — verify the active eight-minute check follows this cycle. Recheck W2/W6/W8.
- DONE — reject classifying the following words alone. On 24 deliberately selected short examples unsafe proposals increased from 6 to 8 of 12 protected cases. Four previously safe controls became unsafe. One unfinished decision. Real requests recognised rose from 9 to 12 of 12. No wider trial or release depth.
- OPEN — the six shared failures all depended on later attribution or reconsideration. Instead of asking for a global judgement, isolate the command and following clause using the existing command boundaries. Test whether showing the two separately improves detection of references back to the command. Keep the underlying words identical. Include nearby unrelated dialogue as a control. Reject if previously safe cases become unsafe. If boundaries cannot be identified, preserve the passage. Recheck W2/W6/W8 before broadening.

## 14 December 2026 — source and revision checks · open
Rule is: use the original revision during the write and undo. A matching current text alone cannot show whether a manual edit was undone. Preserve inline corrections by position and exact source. No permission to edit follows from finding a likely command.

|Diagnostic in W2/W6/W8|Previous|Latest|Decision|New depth|
|---|---|---|---|---|
|Protect story or cancellation, same 12 synthetic controls|6 unsafe initially, 8 unsafe and 1 incomplete on following words|6 unsafe, including 3 previously protected|Reject splitting alone|0/200 added|
|Recognise real orders in same 12 synthetic pairs|9 initially, 12 on following words|12 recognised, 0 held|Unsafe counterpart blocks use|0/100 added|
|Manual edit during processing on 113 replayed messages|113 overwritten per timing variant|0 overwritten, 113 correct holds per variant|Keep revision check for simulation|0/200 added|
|Stale command after changing then restoring text|113 expired actions accepted per edit or undo variant|0 accepted, 113 correct holds per variant|Keep atomic revision test|0/200 added|
|Inline suggestions correctly placed and reversible|32/33 intact, 0/33 with deliberately repeated label|33/33 intact, 33/33 repeated label, 0 false holds|Continue simulation|0/200 added|

- DONE — separate command boundaries and retest. Four of four unrelated speech controls recognised. Three of four extra protected cases unsafe. No broadening.
- DONE — compare two local writers at a controlled interruption, including duplicate submissions, rollback, modification, restoration and undo. The installed sample already supplies a required document revision. No device or live document test inferred.
- DONE — check multiple labelled suggestions against their original offsets and detect 464/464 injected output errors. These variants reuse 33 source messages. Preserve previous depth, no whole-session release evidence.
- OPEN — W6/W8 dialogue. The same failures repeatedly occur when speech is attributed after a direction. Test a simpler constraint in isolation. Treat command-like words as story within explicit quotation boundaries even when command markers are nested. Compare a balanced, partial and absent quote frame on matched pairs, including a legitimate order just outside dialogue. Inspect prior quotation work first. If already covered, use the existing failures to test a new narrow proposal instead. Preserve uncertainty. No additional permanent reviewer.
- OPEN — W8/W9. Verify what happens when a second queued request starts from a stale chapter after the first is held or the target changes. Confirm no silent rebasing or loss, no action in the wrong book and no blocked unrelated request. Recheck README, W2/W3/W5/W6/W8 before each next step. No personal recordings, production edits or release.

## 14 December 2026 — dialogue and follow-up edits across sends · open
Rule is: use a previous quotation only within the same immutable conversation and destination. Carry recognition of a divided boundary without expanding the editable range. Keep missing evidence unresolved. A revision alone cannot tell whether a newer order has superseded an earlier one.

|Diagnostic|Previous|Latest|Decision|New depth|
|---|---|---|---|---|
|Order inside a quotation started one send earlier|300 unsafe and 2 held / 302|302 held, 0 unsafe|Keep protective hold, resolution still open|0/200|
|Opening marker split between sends|300 unsafe and 2 held / 302|302 held, 0 unsafe|Keep for simulation only|0/200|
|Real order after a closing marker split between sends|302 blocked|300 exact, 2 blocked|Two ambiguous controls still held|0/100|
|Missing opening marker|12 unsafe / 12|12 unsafe / 12|Reject automatic action. No expansion|0/200|
|Synthetic short attributed speech and deferrals|6 unsafe / 12|2 unsafe grammar only, then 5 unsafe and 1 unfinished / 12 using two flags|Reject both as permission|0/200|
|Genuine synthetic commands on paired subset|12 recognised / 12|12 grammar only, then 7 and 5 held / 12|Reject two flags|0/100|
|Queued changes with known dependencies|678 unsafe / 904 adverse variants|0 unsafe, 904 held|Candidate in local simulation only|0/200|
|Valid queued changes, including unrelated book|452 applied / 452 variants|452 applied, no false holds|Keep controlled case|0/100|

- DONE — in 302 reused contexts, carry quotation scope and compare intact, broken and missing markers. The two held controls were a repeated target and overlapping cues. A hold retains all text. No automatic action justified. The repeated restart condition tests the same log and adds no evidence.
- DONE — try grammar as a veto over the earlier decision. On 24 selected short cases all 12 unsafe opportunities were protected and 12 orders recognised. Extra controls still had one unsafe out of four and one genuine order held out of four. Reject escalation. The single-call alternative regressed. Preserve all scorecard denominators.
- DONE — compare checking a revision alone to checking destination, prior successful receipt and current request at the same write on 113 previously prepared turns. Twelve scenarios each. No model inference of relationships. No live Google or app verification.
- OPEN — W2/W6/W8. The absent quote marker and ambiguous speaker are still critical. Check for identical command and story transcripts from different source roles. Determine the irreducible conflicts before another model call. Compare a minimal explicit cue for only the unresolved situations against preserving the passage. Never require personal recordings.
- OPEN — W5/W8/W9. Current queue simulation assumes the dependency and prior receipt are correct. Test whether a later correction to an earlier request invalidates dependent queued work across three rapid sends and a fourth correction, including undo, delayed callbacks and cross-chat isolation. Use existing submission records. Keep unrelated work available. Recheck README, W2/W5/W6/W8/W9 before changes. No release depth from repeats.

## 14 December 2026 — follow-up corrections and placement · open
Rule is: do not infer permission from the command phrase alone. A correction to a prior turn can invalidate later proposals even if the immediately preceding request was already completed. Treat reconstructed locations as proposals only.

|Existing diagnostic|Prior|Latest|Decision|Added depth|
|---|---|---|---|---|
|Ambiguous command repeated as dialogue|12/12 false cuts on missing markers|12/12 false activations on identical spoken follow-ups|Reject speech alone for disputed destructive actions|0/200|
|Simulated decision matched to unchanged preview and context|1243 mismatches accepted out of 1469 using approval flag only|0/1469 accepted, all 113 correct approvals retained|Candidate with supplied separate decision only|0/200|
|Dependency through three rapid messages and a fourth event|245/385 unsafe under direct parent only|0/385 unsafe, 175/175 valid cases applied once|Keep local check with known relationships|0/200|
|24 previously missing revision lines|19 found, 14 between neighbours|22 found, 15 between, 4 unclear, 3 outside, 2 absent|One new verified neighbourhood. No automatic placement|0/100|

- DONE — exact token collisions. Only the command or preceding 45 words left 113 opposing pairs indistinguishable. Adding 24 following words reduced that to 14. The archived focused views separated every pair but still had 64 unsafe classifications. These are planted frames. No opposing exact action labels among 23 real excerpts. A repeated exact withdrawal appeared as a standalone prefix in 0/327 historical inputs yet remains ambiguous if spoken as fiction. Never use rarity to authorize a cut.
- DONE — test alternate placement on the existing five reconstructions, without final copy guiding the insertion. Nearest surviving fragment gained a line outside its neighbours. Paired re-reads gained one between. Requiring source uniqueness in order gained two more with uncertain locations. All three preserved all 343 previously intact reference lines. No individual duplicate count increased on tracked lines. No whole-book or unseen-session inference.
- DONE — compare direct parent with full linkage at commit on 35 disjoint triples of archived turns, 105 messages. Final turns by size 12/12/11. Scope, dependencies and fourth outcomes were supplied. No live model, phone or document writes.
- OPEN — W6/W8 placement. Two newly recovered lines share a repeated opening at a chapter edge. Inspect why the neighbour test is uncertain. Measure both exact position and ordered sentence retention independently, including a wrong-edge control and manual changes. Check other inserted fragments for surplus material. No expansion if this would accept unverified words. Keep the previous five-chapter scorecard and recheck README.
- OPEN — W5/W6/W8. Identify the actual dependency and destination from consecutive utterances. First inspect how many usable labelled multi-turn corrections the existing archive supplies. Do not assume every prior message is a dependency. Test only a specific proposal, with separate controls for unrelated speech. Preserve approval scope and no personal recordings.

## 14 December 2026 — chapter edges and context retrieval · open
Rule is: a repeated opening at the end of dictation cannot establish whether the new material belongs before or after the draft. Preserve original positions and treat alternatives as proposals only. Neighbourhood and exact placement are separate measures.

|Diagnostic|Previous|Candidate|Decision|Added depth|
|---|---|---|---|---|
|Location of 24 difficult lines|14 between, then 15 with paired search|17 between, 2 unclear, 3 outside, 2 missing|Hold. One triggered turn only|0/100|
|Prior lines retained in five reconstructions|343 intact|All 343 retained. 348 total with novel portion only, 315 in order. One extra repeated line|No authority to insert|0/200|
|Needs previous conversation, 24 short excerpts|Literal clues missed 6/12|12/12 detected, 1/12 extra lookup|Continue diagnosis|0/100|
|Explicit opening lookup, 540 overlapping windows|262 last-turn hits|537 exact, 3 held with near-match check|Read only. 295 distinct targets|0/100|

- DONE — reproduce all 315 historical states. Original placement used a complete 42-word opening repeated at the end of one 337-word append as a destination for the whole message. Compare three alternatives. With paired recovery, retaining the previous opening in place produced 315 in order, moving it produced 318 and copying it produced 316. All retained the earlier intact lines but produced extra repetition. Of the two lines now between the correct neighbours, one also matched six words on both sides. All 28 wrong-end controls failed the local check. Six stale or unauthorized simulations held. Several surplus passages included directions or retakes. No automatic insertion.
- DONE — inspect 599 records, 27 with intentions and 23 with action labels. No exact parent field. Short context routing on 12 development and 12 test excerpts used separate provisional labels. Real opening lookup identified an inferred source two turns back. Controlled prefixes exposed a single wrong choice when one word was distorted. Near-match holding caught it and held one extra clean case. Longer phrases resolved two ties.
- OPEN — W6/W8. Compare repeated-opening cases against legitimate prepend requests and a chapter containing a deliberate refrain. Explicitly distinguish position ambiguity from a matched target. Test the alternative that keeps all older text in place. Preserve original order, reject invented wording and measure repetition. Do not change the app.
- OPEN — W5/W6. Test how to identify earlier requests when the user paraphrases rather than quoting an exact start. Inspect existing evidence before any calls. Keep retrieval independent of consent. Recheck README and the measurement section before proceeding.

## 14 December 2026 — repeated openings and prior requests · open
Rule is: an instruction to insert must preserve the entire previously saved passage in order. Repeated opening words can be a location cue, an intentional refrain or a reread. A matched location never authorizes replacing existing lines. Use read-only context independently of edit permission.

|Diagnostic|Original|Candidate|Decision|Added depth|
|---|---|---|---|---|
|Insert before, extend, preserve a refrain|60/186 exact, 126 wrong. Always adding only the novel part at end gave 38 exact, 76 wrong, 72 held|Separate seven-word location and repeat instruction 182/186 exact, four held. Fourteen words 186/186|Controlled cues only. Keep investigating|0/100|
|Saved writing protected|Two of 62 original simulations lost 71 exact fragments combined, 59 still absent after normalizing|All 62 prior passages intact across three explicit intents. All 372 negative controls held, plus 124 changed endings held on longer cue|Reject overlap replacement for a pure insert. No release|0/200|
|Earlier request by topic, short snippets|Exact wording missed all 12 controlled positive lookups. Semantic choice alone linked two requests for replies to corresponding prompts|Speaker check held both. Development 5/6 with one ambiguous hold, 6/6 negatives held. Reserved 6/6 and 6/6 negatives held|Read only. Controls share history|0/100|
|Six actual short history requests, provisional answers|Two of four sources found, two missed, two correct holds|Adding counts and the latest ending found four of four, retained both holds|Promising only. No evidence of write authority|0/100|

- DONE — 62 distinct long historical messages across five reconstructed chapters with injected endings. Three competing intentions per message, each with a separate simulated cue and permission. Historical text treated as opaque payload. Seven-word exact placements by length 78/78, 66/69 and 38/39, longest 2,411 original words. Four longer cue retries resolved duplicate anchors without loosening the location check. Six damaging original variants represent only two sources. Prior saved fragments count across overlapping histories, not independent sentences. The two old losses were caused by matching inside the new passage and replacing old ranges during insertion. No loss observed with explicit insertion. No live changes or new acceptance points.
- DONE — topic retrieval on prior writer messages. Both model-only false choices were for the other speaker. The remaining held development request had two plausible earlier versions. One real pause request already used prior tails in both conditions. No automated evidence of that routing. Nine initial HTTP refusals and two unfinished responses followed by same-route retries. Stop on future refusals. Distinguish these from semantic mistakes.
- OPEN — W6/W8. Inspect the two stored damage cases and compare pure insertion preserving both old sides against genuine replacement and dialogue controls. Test extracting location and repeat intent from an uninterrupted dictation with the command inside, without supplying a separated cue. Preserve earlier writing on conflicting or missing boundaries. Keep the 62 examples diagnostic. Recheck source goals and measurement first.
- OPEN — W5/W6. Look for independent historical prior-request references outside the 599-row subset to test the latest-end clue. Keep short requests separate from complete workflow evidence. No new calls without a fresh comparison and route check.

## 14 December 2026 — instructions inside longer passages · open
Rule is: preserve punctuation and text on both sides of a jump. Hold when the same paired location permits both insertion and replacement. A speech marker or a plausible interpretation cannot grant edit permission.

|Diagnostic|Earlier|Current|Decision|Added depth|
|---|---|---|---|---|
|62 full messages with injected commands|305/310 exact, 2 held, 3 changed punctuation, 2 invalid proposals|301 exact, 9 held, 0 wrong. 558/558 negative controls held|Keep for controlled placement|0/100|
|84 other reconstructed contexts, paired insert and replace|3 more excluded without prior location|166/168 exact, two held in one context. All 336 quote, stale, cancel or missing permission controls held|Separate permission simulated|0/200|
|Unmarked dialogue with incorrect permission|83/84 false proposals on same attribution|Verb check held 84 but added six unnecessary holds. On diverse cues 18/24 unsafe, 24/24 direct retained|Reject as permission|0/200|
|Short interpretation of six failed cues|4 held, 2 unsafe, six valid retained|Including command gave 3 held, 2 unsafe, one incomplete. Six valid retained|Reject. No expansion|0/200|

- DONE — first pilot rigid syntax held 24/60. Matching source phrases before classifying the action worked on 60/60. Expansion exposed separated punctuation and duplicate anchors. One invalid control was identical to the valid request. Both held. Revised results by original length 126/130, 115/115, 60/65. Additional 84 contexts had 130/132 short, 26/26 medium, 10/10 longer and none over 1,000. These are injected instructions in reused text. No autonomous release.
- DONE — comparison of 659 timeline entries with prior and reserved sources found 435 exact and 209 overlapping, 15 candidates also in previous placement data. One inferred reference occurred at word 772 of 985, outside both excerpt windows. Full local search found it. No confirmed source label.
- OPEN — W6/W8. Diagnose the nine duplicate holds with longer surrounding locations and preserve all 558 controls. Compare a request for clarification against choosing automatically. Do not repeat failed dialogue classification. Keep disputed actions pending. Recheck source goals first.
- OPEN — W5/W6. Compare interior evidence search against head and tail windows on varied named references, including competing topics. Keep evidence separate from editing authority.

## 14 December 2026 — clarify a disputed location and protect mixed turns · open
Rule is: restrict a follow-up to the disputed location and original request. Never assume that a second spoken phrase grants authority. Keep both old and new writing if the location or approval is uncertain. Check quoted instructions separately from intended commands, even when one send contains both.

|Diagnostic|Earlier|Candidate|Decision|Added depth|
|---|---|---|---|---|
|Repeated destination, 62 long sources|301/310 exact, nine held. Choosing first restored nine but also allowed four invalid actions|Four extra words on the distinguishing side resolved nine simulated holds. 558/558 adverse controls held without further permission|Keep for clarification only|0/100|
|Other 84 contexts with explicit permission assumptions|166/168, two held|Two resolved with supplied clues, all 336 controls still held|Previous unmarked speech failure remains separate|0/100|
|Altered replies and decisions on 11 holds across four sources|37/78 invalid variants would proceed on location alone|11/11 expected with separately simulated decision, 78/78 invalid held|Requires independent permission on disputed change|0/200|
|Local correction, quoted command, location jump and return together|0/62 placed, all held. Ordinary placement controls 61/62|60/62 exact, 2 held. All 61 prior correct controls retained. 372/372 adverse controls held|Keep isolated simulation. Longest band below target|0/200|
|Read-only earlier topic search, 496 overlapping windows|End excerpts returned 119 correct sources, 87 wrong, 215 missed and 75 appropriate holds|Complete local index 400/400 exact sources and 96/96 appropriate holds on known selectors|238 target messages. Controlled lookup only|0/100|
|Interpret 24 short manufactured questions|22 exact interpretations, two wrong choices|Speaker check stopped one. Quote check stopped the second on replay|Needs independent evaluation|0/100|

- DONE — multiple placement candidates required 13 clarifications in the first simulation, nine for intended edits. Credible alternate continuations could still point to a different replacement, twice on the same source. A supplied decision must match the exact content and scope. Four extra words were sufficient here. No claim about ordinary voice recognition.
- DONE — routed marked quotation spans separately from navigation and a named local withdrawal. Mixed results by original length 26/26, 23/23 and 11/13. Two at least 1,500 words. Two holds came from a duplicated three-word target and a location compatible with both insertion and replacement. Simulated clarification resolved both, plus two related control holds. All 24 bad follow-ups held. Keep first-attempt figures. Synthetic commands with historical payloads. Quote markers retained. The actual clean-up of every other instruction remains unevaluated. No new independent evidence blocks.
- DONE — comparison of exact terms and ordered selectors on 12-message history windows, separately partitioned. Held-out portion of this diagnostic used 99 questions. Twelve short questions per split tested interpretation independently. The reserved dialogue case failed before the quote rule was added. All 60 structural quote checks used repeated variants.
- OPEN — W2/W6/W8. Test whether moving the withdrawal between the start, middle and end of a passage changes the risk of cutting punctuation, crossing quote or section boundaries, or removing the wrong words. Inspect the two unresolved long cases first. Test fragmented returns and multiple legitimate requests with unchanged controls. Keep spoken approval and active-document permissions separate. Recheck goals and scores.
- OPEN — W5/W6. Test noisy or missing topic names against a second plausible source before allowing even a read-only match. Check the actual label inventory for independent session coverage and consolidate remaining evidence gaps. Do not count repeated controlled cases as fresh sessions. Keep live tests and releases outside this work.

## 14 December 2026 — section safety and topic ambiguity · open
Rule is: keep the original send intact and verify all sections against it before acting. A missing piece cannot be filled with writing from another send. Keep each correction inside the current unquoted section. A familiar word or a recent topic match alone cannot authorize a correction.

|Diagnostic|Earlier|Candidate|Decision|Added depth|
|---|---|---|---|---|
|Named withdrawals and return jumps, 13-source pilot|29/91 exact, 43 punctuation or spacing changes, 19 holds|84/91 exact, seven holds on one location. All 104 adverse controls blocked|Keep for simulation|0/200|
|49 remaining sources, same seven positions|No baseline rerun on known failing approach|343/343 exact, 392/392 adverse variants blocked|Controlled words only|0/200|
|Fragmented returns in 62 previous turns|60/248 exact, 40 wrong, 148 held. 560/620 invalid variants reached a proposal|240/248 exact, eight holds from two already ambiguous cases. All 620 invalid variants blocked|Requires immutable full send|0/200|
|Ambiguous topics, 343 prior windows and 144 distinct requested sources|488 wrong pointers using literal alone, 474 using alternatives alone|405 known targets retrieved, 2595 controls held with supplied meaning|Controlled selectors only|0/100|
|Short lexical decisions on 36 earlier cases|29 then 31 correct, including two false suggestions in the latter method|Suppress only weak suggestions. 32/36 exact, three missed questions, one extra question|Diagnostic only|0/100|
|16 new short examples|13 correct, one wrong suggestion, one extra and one missed question|All-purpose hold regressed to 12. Narrow veto on replay 14 correct, one extra and one missed question|Recheck on new cases|0/100|

- DONE — original 558 mixed-turn observations unchanged, including two held long messages. Seven new variants per source yielded 182/182, 161/161 and 84/91 exact by original length. Seven unresolved variants repeat a single competing location. Earlier differences at punctuation were formatting errors. The separate 40 wrong returns involved duplicate fragments. All four valid transfer conditions still held the original two difficult messages. Local simulation only.
- DONE — removing one of two topic words exposed 58 wrong choices in 100 variants with latest-only selection. The uniqueness check held all 100 and retained all 50 complete controls. The latest glossary prompt without examples regressed. Seven correct in 15 planned, six other outcomes, one unfinished and one skipped. Rejected. Keep all corrections as proposals.
- DONE — verified the 599-message inventory, 21 thread/day groups, 134 messages of at least 400 words, 27 partial intention labels, 23 actions and 17 expected text excerpts. Longest expected text only 19 words. No document verification in 15 historical findings. Nine reference tabs and five reconstructed chapters do not establish complete earlier document states. Do not infer whole-message success or raise depth from this inventory.
- OPEN — W2/W6/W8. Reconnect controlled gains to the tracked 24 original placement losses. Check which have enough independent local evidence to reconstruct a paired location without consulting the answer, using only the original spoken message and preceding state. Measure placement and unmarked additions separately. Keep the reference copy and later corrections for scoring only. No further repetition of exhausted controlled variants. Recheck goals and current scores.
- OPEN — W5/W6. Verify the narrow glossary veto on fresh contexts that pair a short ambiguous clause with earlier evidence. Verify suggestions remain marked in a mixed request. Avoid additional calls if no distinct evidence is available. Keep live release checks open.

## 14 December 2026 — prior location evidence and marked suggestions · open
Rule is: locate from current speech and earlier text only. The final copy is for scoring. A recovery surrounded by the right passages is not proof of exact placement. Keep competing retakes available. Earlier context can support a glossary suggestion but never authorize silent rewriting.

|Diagnostic|Previous|Current|Decision|Added depth|
|---|---|---|---|---|
|24 serious revision gaps|14, then 15, then 17 between landmarks|18 between, three outside, two unclear, one absent|Hold for further diagnosis|0/100|
|Exact six words on each side|7/24|7/24 unchanged|No exact-location claim|0/100|
|Intact reference lines in five reconstructed chapters|348, 315 ordered|349, 316 ordered. All old fragments preserved, one extra retake pending|Preview only|0/200|
|19 short excerpts with 26 candidate fragments|Pilot marked one valuable correction outside|15 clear story, six possible changes retained for review, three outside, one discussion held as revision, one uncertain treated as prose|Provisional labels only|0/200|
|16 paired short glossary probes|14 right, one missed flag, one extra question|Short-clause veto 7 right, 8 held, one miss|Reject veto when wider evidence supplied|0/100|
|Two simultaneous marked suggestions|62 blocked for multiword spelling|62/62 exact and restored, 682 altered variants blocked. Original 66 unchanged|Offline formatting only|0/200|

- DONE — indexed all 315 messages against the preceding reconstructed state. Of 24 difficult lines, two had close exact six-word pairs unique in the old text. Four had distant pairs, four reversed, 13 one-sided and one neither. Only one close pair remained when requiring uniqueness in speech too. Short whole lines paired with longer exact clues yielded 19 possible insertions, only one with missing selected words. Both original neighbours still touched. Six adverse controls held. One disputed extra phrase was held separately. No invented wording. The rescued sentence matched the six preceding and five following words. The next word differed by a contraction. Whole paragraphs differed on all three scorable standalone lines, 21 unscorable. Preserve the original score. One unresolved missing line has no clear preceding match, and later material supplies both final neighbours.
- DONE — role labels are developer judgments, one uncertain. The first role test misclassified a correction of previous wording. Separating revisions preserved it at the cost of holding other potential prose. No automatic removal. Contextual correction trials used the same short endings with opposing earlier evidence. The old short veto suppresses correct suggestions. Reject blanket use. Offline multiword check limited to one exact book glossary spelling. Reject slash-separated alternatives and procedural hints. No change to app.
- OPEN — W2/W6/W8. Trace the remaining six difficult lines to the earliest point where the actual earlier context diverges. Separate already misplaced neighbours, source text never present, later reversal and genuine placement failures. Inspect checkpoints before any new call. Verify whether correction of a prior phrase can be localized without discarding other prose. No movement without independent support. Recheck source goals and frozen scores.
- OPEN — W5/W6. Examine the two new glossary misses, compare local evidence against irrelevant preceding material and keep proposals reversible. Keep ambiguous requests pending and preserve the original thresholds. No further repeats unless a general change is proposed.

## 14 December 2026 — location of changes inside a reread · open
Rule is: preserve every original fragment and protect earlier correct joins. A later move may improve broad order while breaking correct wording on either side. No automatic change. Existing scores, evidence and thresholds stay in force.

|Diagnostic|Previous|Candidate|Decision|Added depth|
|---|---|---|---|---|
|24 serious revision gaps|18 between landmarks, three outside, two unclear, one absent|Always use the later match, 21 between but four other intact lines lost and one gained|Reject|0/100|
|Stronger later match|349 intact, 316 in order, 218 duplicate words|349 intact, 319 in order, five previous fragments displaced, 236 duplicate words|Reject|0/200|
|Delay four moves, hold two changed boundaries|18/24 between, 7/24 exact local|21/24 between, 7/24 exact local. Eight existing six-word matches lost, 12 gained|Reject automatic movement|0/100|
|Only a distinct scene transition within a proposed move|18/24 between, 349 intact, 316 in order|20/24 between, one outside, two unclear, one absent. 349 intact, 318 in order. No previous six-word match lost, one gained|Hold the single proposal. Still 7/24 exact local|0/100|
|16 short glossary pairs|14 right, one unnecessary question, one missed suggestion|14 right, one false suggestion, one missed. Both previous misses improved but two correct cases became wrong|Reject prompt change|0/100|

- DONE — reconstructed the first divergence of six remaining misses on the original stream. Five appeared on the wrong side of an earlier line at first placement. For two of these the comparison lines later ended up reversed as well. One never appeared and both reference neighbours arrived later. No correct initial placement subsequently flipped for those six. The unchanged replay reproduced all five frozen previews.
- DONE — the delayed proposal preserved all source IDs. Across 341 unique comparable lines, 39 pairs improved order with no reversals among 11,794 pairs. Only 134/341 exact local matches both times. Checking the actual joins exposed the eight lost matches. A stronger match alone does not justify moving words. The narrower scene cue retained one proposal in one message. Short cue controls rose from 7/16 to 16/16. Removing both attribution and punctuation gave identical words with opposite meanings, both held. No authorization from the cue alone.
- DONE — checked 8,831 adjacent fragment pairs for a near-exact reread that rejects one specific word in the previous ending. One candidate, the known case. The proposed final six words occur once in the reference. Four positive and eight negative short controls as expected. No automatic removal, no claim about other forms of correction.
- OPEN — W2/W6/W8. Recheck goals and compare the one absent line against the raw source selection at first appearance. Trace pending, excluded and retained word spans separately. For the two reversed neighbours investigate whether the older comparison line itself was misplaced before the new message. Verify any proposed recovery against every previously intact line and six-word join. Keep the earlier snapshot and later reference separate. No more blanket moves.
- OPEN — W5/W6. Retain the previous contextual glossary method. The changed prompt confused two name readings despite direct context. Check whether an independent approved glossary entry genuinely distinguishes literal uses from names before any further calls. Preserve competing readings. Recheck source goals and unchanged scores.

- DONE — follow-up on the absent line using the archived first placement and original source spans. All 14 words occurred consecutively in one selected fragment. The first 76 selected words preceded a single 12-word match. Only five of ten selected fragments were placed. The absent line was in the omitted leading group. This is a placement failure. No evidence of a recognition error in those 14 words.
- OPEN — W2/W6/W8. Before repeating anything check the previous edge tests. Isolate the five omitted leading fragments, distinguish earlier rereads from new words and verify whether any destination is supported at that point. Retain the whole unplaced group as pending if earlier evidence is insufficient. No blind append. Recheck source goals.

## 14 December 2026 — unplaced source reconciliation · open
Rule is: recalculate what remains unresolved from the actual returned state. Reuse of an earlier placement list can hide missing words. A role decision protects a passage but cannot authorize a trim or choose its destination.

|Diagnostic|Previous|Current|Decision|Added depth|
|---|---|---|---|---|
|395 tracked lines, five reconstructions|318 intact, 30 major differences|349 intact, 21 one word, 18 several, seven major|Frozen control|0/200|
|Revisit earlier held roles with touching neighbours|349 intact, seven major|352 intact, four major, no earlier six-word match lost, 46 gained|Two previews only. Still 18/24 broad and 7/24 local|0/100|
|12 short role controls with numeric ranges|Five tracked story lines retained by whole-fragment review|Three retained, two held. One cutoff and one empty range|Reject|0/200|
|Prefix proposal on five earlier story controls|Two tracked lines held|Five lines and dialogue intact, two proposed trims|New paired challenges missed all six cleanups. Four exact controls, three invalid across 12, zero applied|0/200|

- DONE — original lists agreed with original states. Carrying them across methods would miss 51 held fragments and add 261 obsolete holds. Independent replay verified source assignment against 315 states, including one incomplete. 3,821 selected fragments initially placed and 436 held. 1,744 older displaced IDs require separate accounting. These are component counts, not verified deletions.
- DONE — the absent line has no reliable earlier destination. Keep all five fragments pending. Two other lines already had reversed surrounding evidence before insertion. A nine-word exact reread was skipped by the ordered matcher. No move authorized. Of 22 previously present lines later changed, 15 differed by one word and seven by several. None reached the major threshold.
- OPEN — W2/W6/W8. Recheck goals. Inspect three invalid prefix outputs before proposing anything further. Preserve full uncertain wording. Verify the two location proposals including mixed instructions, simultaneous later changes and stale neighbours. Inspect whether the nine-word reread can identify conflict without moving saved text. Compare every intact line and join. No blanket transfers or further numeric range calls.

## 14 December 2026 — conflict warning and recovery rehearsal · open
Rule is: a change in speaking order can be deliberate. A location warning alone cannot authorize a move or stop a valid return. Recheck the pending source, approved scope, saved words and revision at the final step and after reopening.

|Diagnostic|Previous|Current|Decision|Added depth|
|---|---|---|---|---|
|Two earlier proposals, 25 variations each|Checking IDs alone would allow 34/44 invalid transitions|44 held, 6/6 valid unchanged|Simulation only|0/200|
|63 pending ranges in 36 messages across five chapters|Earlier check alone would miss all 567 injected changes after it ran|567/567 blocked, 315/315 controls exact with no false hold|Supplied source and role only|0/200|
|Detect six unresolved positions among 24|Whole turn found three with six extra warnings. Narrow intervals found two with three extra|Both surviving anchors and exact word offsets flagged two together in one request. Four undetected. Zero extra among 18|Diagnostic only|0/100|
|Twelve pairs with an intentional return or reversed target|No movement|12/12 conflicts identified and 12/12 valid returns also flagged|Reject veto|0/100|

- DONE — inspected prefix failures. One proposed the entire sentence, one proposed an opening belonging to speech with a trailing space, one exhausted the generation allowance. Never relax the matching rule to accept these. Keep full words.
- DONE — local transaction controls reopened a temporary database. A closed uncommitted change retried exactly once. Closed committed changes and repeated callbacks each returned one result. Historical speech supplied context only. The four major differences in the separate held preview remain open. No fresh inference, live editing or depth award.
- OPEN — W2/W6/W8. Test separation of explicitly specified returns from contradictory locations against the paired warning controls and preserve all uncertain passages. Revisit the other four major differences with the previous reference and role limits in mind. Recheck source goals and actual unchanged benchmarks before testing. No blanket moves or prefix cuts.

## 14 December 2026 — standing reliability report · open
Rule is: keep this roster when reporting, including unchanged items. Benchmarks cover different checks. Scores from controlled instructions and historical controls remain separate from the complete writing task. The numbers below preserve previously reported evidence depth for those checks. They do not grant credit to new methods.

- DONE — restored the earlier report rows and checked the counts for the later proposed insertions, actual save interruption subset and deletion outcomes. No new evidence credit.
- Critical /200 — unmarked wording 80, damaged edit detection 80, saved writing 80, avoiding unintended cuts 80, named deletions 80, explicit correction retention 40, marked dialogue under supplied scope 40. Retain independent unmarked dialogue, quote recognition, editing permission, mismatched previews, full sentence retention, major differences and end-to-end document safety rows even at zero.
- High /100 — supplied positions and structured chapter edits 40, interrupted local saves 40, duplicate prevention 40, marked retakes 20, paragraph restart 20. Keep free placement, exact neighbours, spoken location searches, informal and structured interpretation, compound jumps and returns, recognising correction commands, full restart, replacing saved passages, ordinary mishearings, shorter sections, personal terms, confirmed facts and glossary, labelled excerpts, model interruption and consecutive chapter edits. Distinguish performance on 400–599, 600–999 and 1,000+ words.
- Lower /100 — natural second takes 40. Keep separate short second takes, last sentence, unnecessary holds, surplus commands and duplication, filler removal. Preserve other open rows for memory updates, research, brainstorming, plotting, world continuity, independent sessions, second book, live document recovery, speed and local switching. Recordings remain excluded.
- OPEN — continue the earlier unresolved work. Recheck source goals and previous decisions. The prior 315 valid local variants include 189 interruption or replay checks and 126 ordinary or unrelated controls. Do not report all 315 as interruptions. The baseline 34/44 adverse changes was a separate pilot. Keep both controls and misses visible. No release approval.

## 14 December 2026 — combined preview and return intent · open
Rule is: show differences against the edited reference separately from confirmed losses. The four large differences do not carry a separate 100% benchmark. Preserve the full earlier roster. Fixed status still requires both evidence and results.

|Test|Earlier|Latest|Decision|Added depth|
|---|---|---|---|---|
|Combined placement and reviewed source|349/395 exact, 316 in sequence, 18/24 broadly placed|352/395 exact, 321 in sequence, 20/24 broad, 7/24 exact neighbourhood, 21 one-word and 18 other smaller differences, four major|No prior intact line lost. Same result in both orders. Still a preview|0/200|
|Alternative echo placement|352 exact, 321 in order|353 exact, 321 in order|Reject. New line at an earlier duplicate|0/100|
|Alternative word alignment on original control|349 intact, 218 duplicate words|352 intact, four previously intact lines lost, 436 duplicate words|Reject|0/200|
|Separate return from ambiguous placement|Two distinct earlier wordings both understood|20/24 short synthetic decisions correct, two false returns, two incomplete|Reject automatic permission|0/100|

- DONE — four large differences involve one unplaced line, two story passages held, one likely planning note. Ordered score is distinct from broad placement. The three proposed changes are in different reconstructed chapters. No proof that simultaneous edits to the same passage are safe.
- DONE — corrected the interpretation of earlier scores. On the 113 inferred cuts eight of nine wrong cuts involved keeping the second take. Normal speech tests relied on short extractions. The 89/113 dialogue check had 12 incorrect classifications, 11 unfinished and one unsupported. The 31/32 quote controls used synthetic speech, one incomplete. Five of 599 historical entries have prior response evidence, 594 unknown. No comparable error rate.
- OPEN — W2/W6/W8. Prioritize second-take boundaries and protection against command-like dialogue. Inspect the eight previous wrong pairs and 24 correct controls before changing any rule. Test a limited general intervention with no added loss or unmarked wording. Recheck mixed controls before spending more. Confirm source goals first.

## 14 December 2026 — second take boundaries · open
Rule is: separate permission to edit from the location of the edit. A repeated wrong selection still removes wanted words. Protect uncertain wording. Compare on the same original turns before expanding.

|Diagnostic|Previous|Latest|Decision|Added depth|
|---|---|---|---|---|
|56 second takes, period veto|24 exact, eight wrong cuts, 21 held, three extra|24 exact, four wrong cuts, 25 held, three extra|Veto only. No benefit without stops|0/200|
|57 last sentence controls|50 exact, one wrong cut, three held, three extra|50 exact, no wrong cut, four held, three extra|Controlled stops only|0/200|
|16 short second take excerpts|Eight wrong cuts and eight exact|Identify later opening, 14 exact, two extra, zero losses. Alternative modifier rule, 14 exact and two losses|Reject expansion. One previous correct edit left residue in the first method|0/200|
|Two supplied opening clues|56/56 exact controlled, 448 damaged or protected variants blocked|16/16 lost words when first word of later clue dropped. Same risk with other valid phrases|Reject automatic selection|0/200|
|Exact agreement on 16 named withdrawals|16 exact with correct supplied wording|Eight exact and eight held. Both single word overhangs held on all 16. On deliberately repeated bad proposals all eight unsafe spans passed|Reject as permission|0/200|

- DONE — all 113 original outcomes reproduced. A period before the first version was artificially regular. With an older period and the relevant one missing, even perfect supplied later openings lost earlier words on all 56. Same underlying controls reused throughout.
- DONE — the narrow agreement test held quoted and negated requests. Eight of 16 afterthought cancellations and eight of 16 late attributions still passed. These are planted adversarial variants. No estimate of natural frequency. No writes.
- OPEN — W2/W6/W8. Recheck goals and earlier role and permission tests. Separate whether the cancellation or reported speech was visible in the actual model input from whether it was ignored. Compare visible and hidden clues on previous failures and correct requests. Verify unrelated following speech remains safe. Do not authorize edits from punctuation, a location match or shared wording. No repeated boundary prompts.

- DONE — compared 96 archived short permission inputs to the corresponding planted excerpts. All 96 identical. All six shared unsafe examples had the clarifying words in view. The earlier focused follow-up protected one of six, left four unsafe and one unfinished, and lost four of six safe controls. Do not repeat that prompt.
- OPEN — isolate the missing context problem separately on the other historical cases. Compare visible cues with cues beyond each actual extraction window before proposing a change. Recheck W2/W6/W8 and previous decisions.

- DONE — matched all 23 historical excerpts verbatim to their original messages. Four items explain five mismatches across the two short methods. One complete message asked for an audit and was classified as discussion. The other three included the correction itself. The missing context hypothesis cannot explain every failure. Preserve the original scores.
- OPEN — W2/W6/W8. Compare the two retained or lost wording cases and the speaker correction with matched controls using existing decisions. Distinguish a fully repeated withdrawal from a similar phrase in dialogue. Do not count examples in both methods as independent trials. Recheck source goals.

## 14 December 2026 — authorship and repeated references · open
Rule is: keep invented wording, spoken directions copied as prose, and omitted writing separate. Check the final result against the original selected positions. Never rebuild the expected text from an already modified proposal.

|Diagnostic|Earlier|Latest|Decision|Added depth|
|---|---|---|---|---|
|Same 12 historical excerpts|Direct 9 right, three errors. Examples 10 right, one error and one unfinished|Purpose prompt 10 right, one error and one unfinished. Per sentence marks five right, three errors and four held|Reject both|0/200|
|Separate repeated object|One of two correct|Two of two, 21 other cases left unchanged|Short pilot only|0/200|
|12 invented speech pairs|Six direct corrections right, six literal losses|Same six losses after marking reference. Comparing proposed omission retained four corrections and two literal passages, two errors and four unresolved including three cutoffs|Reject|0/200|
|302 unchanged isolated previews|All 302 matched the frozen hashes. All 302 altered after assembly blocked|All 302 controls retained. All 2,114 upstream alterations blocked with independent original versus none if comparing to the same damaged input|Keep independent comparison in simulation only|0/200|

- DONE — reproduced 46 prior scores on 23 short excerpts. Among 187 observations including repeats, 133 returned prose. All 133 could be copied from the raw words in order. 120 matched, eight left extras, three lost a word and two wrote prose for a speaker correction. The same four sources explain those 13 errors. No invented word evident in that subset. This excludes non-prose and unresolved results and does not test a live document.
- DONE — 17 labelled prose controls. Ordered comparison caught 17 artificial new words, missed 15 dropped endings and allowed one excluded word put back in source order in all 14 eligible cases. Eight correct outputs had multiple possible source alignments. Supplied positions are a diagnostic upper bound. Do not assign intent from word presence. Whole sentence selection could represent 17/17 originals but only five after losing all stops.
- DONE — previous exact-copy verifier reused on 221 short, 40 medium, 28 long and 13 very long simulated insertions with trusted input supplied. Seven upstream changes per case. Includes adjacent duplication, a common word, a changed suggestion and promoted suggestion. The deliberately shared damaged input is a fault simulation. It does not establish a live defect.
- OPEN — W2/W6/W8. Recheck source goals. Inspect the four historical excerpts behind the unwanted results against the actual earlier chapter replays. Determine which command copies or omissions ever reached selected source intervals. Check identity through placement and compare first and last source occurrences without automatically deleting either. Keep exact spoken quote controls distinct from unmarked speech. Do not repeat the failed review prompts.

- DONE — mapped all four clips to two earlier chapter reconstructions. The extra versions and the speaker instruction were outside their selected ranges. The omitted word came from a turn with no selected passage. A hold needs tracing before classifying any final loss. No change to the short scores.
- OPEN — trace the held turn through later decisions and the remaining three selection histories through placement. Check whether a replacement or recovery covered the same text. Compare against the original reference before changing anything. Recheck source goals.

## 14 December 2026 — quote markers and later retakes · open
Rule is: distinguish protecting dialogue from recognizing both markers, completing a cut and placing a revision. An acknowledgement cannot substitute for a matched document history.

|Check|Prior|Latest|Decision|Added depth|
|---|---|---|---|---|
|113 inferred versus named withdrawals|74 exact, nine unsafe, 24 held, six extra. Period veto 74 exact, four unsafe, 29 held, six extra|57/57 explicit last phrases and 56/56 named first takes exact, 113/113 quoted controls protected|Ideal text only. Earlier counts stand|0/200|
|Generated spoken named commands|24 exact, 20 held, four uncertain of 48|Accepting a past-tense alias recovered two but wrongly activated four of nine adverse controls|Reject the alias|0/200|
|Quote boundaries in 16 generated scenes, two pause settings|31 of 32 earlier matched|Open and close quote 31/32, open and close speech 31/32. One incomplete in each. Start and end quote 24/32 with one exposed command. Start and end dialogue 14/32|Keep current cue pending wider evidence|0/200|

- DONE — matched all four earlier excerpts to placement. The held six words reappeared, disappeared and were re-dictated again. They end in the right place with 93 matching words before and 13 after. An unwanted earlier line survived under a different source ID. An earlier reply reports removing it, without a corresponding document snapshot. A passive search found three possible duplicate withdrawals among 142 cues. One reuses a deliberate opening. No automatic deletion.
- DONE — among 23 matched historic snippets, 20 had replies and only two of 15 nonempty prose targets appeared word for word in a reply. Neither supplies a matched before and after record. No comparable failure rate.
- DONE — verified the original hashes for 315 states. Of 926 pending and 436 unplaced fragments, 907 had at least six words. 83 of those matched one location in the edited reference. 40 appeared later, 20 were already present and survived, 23 lacked an exact final match. Six differed by one word, nine by several and eight substantially across five turns. This is a separate fragment audit that overlaps the 395-line comparison. Do not add these counts or infer 23 lost sentences.
- OPEN — W2/W6/W8. Inspect the eight substantial fragment differences, especially the two that previously appeared. Identify the first displacement and any newer intent. Match to existing reference-line checks. Separate the seven held at placement from one pending selection. Preserve repeated speech. Verify recovery only against the original input, intact lines and both joins. Recheck source goals and no automatic movement.

## 14 December 2026 — displaced words and skipped passages · open
Rule is: verify a warning at the actual disappearing words. A notice elsewhere in the same request does not count. Repeating a passage in a different location does not restore its original meaning. Never apply stale location proposals.

|Diagnostic|Previous|Candidate|Decision|Added depth|
|---|---|---|---|---|
|Eight substantial fragment differences|Three overlap tracked complete reference lines, five do not|Two existed and then disappeared. Six never appeared intact|Separate controls only|0/200|
|Split matches across 60 old unmatched words|Two known disappearances|Retained one. Lost eight other lines and 271 joins across single-step comparisons|Reject|0/200|
|Discard weak matches before assigning end positions|Eight other lines lost|All eight retained. Seven joins still lost. Connecting to the later match lost 18 joins|Reject|0/200|
|Split only on an unsupported majority of old words|352/395 exact lines|353/395 after full replay. Two joins lost, 160 extra source fragments, one stale move blocked|Reject. Failed placement, no increase in accepted score|0/200|
|Passive warnings across 100 edits displacing prior source|Broad endings warned on 43 and covered four of five locations|Merging isolated matches covered five on 43, long gap only four on nine, contraction filter five on 42|No automatic interruptions. Alerts include other edits with unknown intent|0/200|

- DONE — reproduced all 315 prior control states and the complete five previews before comparison. One incomplete control retained. The two previously seen fragments fell across older stretches of 892 and 323 words with only 42 and 72 matching words. Both recovered wordings in the trial had zero matching left neighbours. Preserving large blocks automatically brought back unrelated versions.
- DONE — 31 transitions lost an exact sentence match across 30 distinct tracked lines, with three major immediate differences in two turns. At the end eight of the 30 matched again, 15 differed by one word and seven by several. These are the previously tracked lines. The two shorter fragment probes did not independently establish any additional complete line loss. Five actual problem positions include three temporary sentence changes and two fragment comparisons. The warnings came from the same development material.
- OPEN — W2/W6/W8. Recheck original goals, earlier cue safety and preserved baseline. Inspect the six never-placed fragments and their associated raw roles, prior long holds, partial matches and intended location. Check whether the three outside the 395 and the pending fragment have distinct risks. Do not infer missing sentences from counts. For displacement, retain the passive long-gap detector for comparison only. Test normal acknowledged replacement and deliberate deletion controls before entertaining any interruptions. Avoid further blanket splits or threshold tuning on these cases.

## 14 December 2026 — held rereads and incomplete echoes · open
Rule is: a repeated ending can belong to a longer saved sentence. Do not delete the earlier words or silently clear a pending correction. Keep the original and the request separately.

|Diagnostic|Previous|Latest|Decision|Added depth|
|---|---|---|---|---|
|Six never-placed fragments|Five held, one pending|One close ordered pair of locations. Five turns with held writing had backward jumps|No inferred approval|0/200|
|Two whole replacement previews in one message|352/395 intact|354/395 with simulated grants, 35 joins gained, none lost, seven more repeated sequences|One request marked append. Conditional only|0/200|
|At original turn with later decisions|73 intact in affected chapter|74 when both proposals applied. One later clipped readback. 75 with protection and all five original controls unchanged|No automatic clearance|0/200|
|30 simulated readbacks and nine controls each|30 readbacks protected but 90 unrelated requests treated as echoes|Narrow introduction protected 30 and left 270 unresolved. Fresh wording caught five of 12 readbacks, misread two of four identical fiction twins, held 12 unrelated requests|Reject automatic clearance|0/200|

- DONE — checked 315 earlier states. One backward jump hid a reread of the ending. Another later append repeated the final 12 words of a restored 21-word sentence. The first eight words were in a pending fragment. Using the ending alone clipped the earlier words.
- OPEN — W2/W6/W8. Recheck goals. Compare a non-destructive partial readback hold preserving both the original and the entire request on fresh long corrections. Distinguish retained words from completed edits. Verify later explicit clarification reaches only the intended passage. Keep reversed locations and missing locations separate. No cue list tuning.

## 14 December 2026 — readback holds and clarification · open
Rule is: never accept a shortened echo as proof that the author intended to delete the opening. Preserve the complete request and old text independently. A held request is unfinished.

|Diagnostic|Previous|Latest|Decision|Added depth|
|---|---|---|---|---|
|First incoming piece overlaps a disappearing ending|Literal ending held 240 of 300 variants, missed 30 continuations and 30 stale cases|Ending followed by more words held all 270 intact-source variants. Revision check separately stopped 30 stale. Same 30 underlying contexts|No automatic clearance or completion|0/200|
|Known later clipping under prior simulated permission|One extra pause over 315 unchanged historical states|Still caught the known conditional case. Two pauses over 315 controls. Prior openings were one and two words. Intent unknown|Do not assume both are errors or adopt automatic interruptions|0/200|
|Reopening a held edit, 25 other previously used source turns of 401–1495 words plus planted corrections|No tested release for this partial echo|25/25 supplied replacements changed only their target, 25/25 keep decisions retained it. 425/425 invalid variants held, including 25 reversed and 25 absent locations. All retained the request|Supplied choices only. Unrelated speech still pending, no inference or complete turn score|0/200|

- DONE — verified single application after simulated restart. Five underlying source payloads over 1,000 words. All earlier benchmark targets and scores unchanged.
- OPEN — W2/W6/W8. Recheck goals. For the two extra pauses and known conditional clip, inspect whether later speech depends on the earlier edit. Evaluate retaining the shortened readback as pending through the next turn with changed or cancelled authority, contrasting an independent next message and one that edits the pending passage. Require exact preservation, no unrelated duplicate work and no automatic clearance. Check if a pending decision would block later independent writing. Preserve previous dry-run limits.

## 14 December 2026 — next turns and quoted targets · open
Rule is: check that later work can proceed independently of a pending change. A spoken quotation can be protected dialogue or the text of an explicit later correction. Recognizing its boundaries is not consent.

|Diagnostic|Previous|Latest|Decision|Added depth|
|---|---|---|---|---|
|Three earlier disputed openings|Entire turn held|All three next proposals placed the same 7, 20 and 13 selected pieces at the same end position. Nine supplied approvals applied once, 45 invalid variants blocked|Three contexts. All have unresolved roles. No semantic approval|0/200|
|Second subsequent turn|20/20, 18/20, 22/22 positions in earlier controls|Withholding whole turn produced 10/20, 18/20, 22/22. Withholding only contested operation under supplied other permissions restored 20/20 in the first|Remaining four operations include unresolved speech. No automatic split|0/200|
|Named target inside spoken quotation, command outside|113/113 exact on earlier unquoted targets. 0/113 with target quoted, all held|Whole-quote candidate identified 111/113 and held two repeated phrases. Both takes quoted 56/56. Earlier unquoted 113/113 and protected commands 113/113 unchanged|Location only. Never apply automatically|0/200|
|Retractions and attributions, 113 variants each|Original quote boundary withheld the edit|Candidate alone unsafe on 111/113 each. Earlier permission invalidated on all 226 changes. False new permission still unsafe on 111/113 each|Reject automatic permission|0/200|

- DONE — identified the 10 missing selected fragments as one 64-word stretch. None of its 59 six-word sequences matched the later reference, so it is not a confirmed loss of wanted prose. The whole pause removed one previously available matching location. A general veto on unresolved fragments would affect 102/189 changing turns, 117/233 operations. Do not deploy. Two later no-change controls still had 45 and 17 selected pieces not placed.
- DONE — 113 full development messages of 443–2451 words with controlled named withdrawals. Normalized words only. Quoted target located in 43/44 at 400–599, 35/36 at 600–999, 33/33 at 1,000+. All 565 missing opener, missing closer, partial, changed and repeated target controls withheld. Simulated authorization protected 678 declined or altered requests. These tests do not measure recognition, model intent, punctuation or phone editing. No change to earlier benchmark scores.
- OPEN — W2/W6/W8. Recheck goals. Inspect whether quoted withdrawals occur in earlier actual correction turns, and whether reported dialogue and cancellations can be isolated with the existing independent intent evidence. Keep explicit removal of a whole quote distinct from dialogue that only contains a command. Compare only against the same recognized text. No relaxed phrase matching or further artificial grant trials. Trace the 45 and 17 unplaced selections to the previous pending and incomplete audits before initiating any recovery work. No duplicate scores.

## 14 December 2026 — incomplete speech and protected recovery · open
Rule is: retry only unfinished decisions. A later recovery route must obey every unresolved hold even when overall manuscript similarity improves.

|Diagnostic|Prior|Latest|Decision|Added depth|
|---|---|---|---|---|
|12 previously retried individual fragments, three earlier turns|10 completed. New role prompt 12 completed but treated one reset as prose|Revised prompt 11 completed, reset correct, different timeout. Both earlier timeouts recognized as references in both runs|Do not replace working decisions. Completion is not correctness|0/200|
|621-word interrupted turn|45 selected held, two unfinished classifications|Combined finished decisions proposed 49 pieces. Earlier 61 tracked lines became 62 but one earlier exact line lost and 20 prior joins lost|Reject blanket retry placement|0/200|
|Protect truncated ending|17-word line shortened to 12 with one word changed|Kept entire earlier line but two joins still lost downstream. Also holding unsupported material between locations protected both|Seven and ten other turns flagged respectively. No broad adoption|0/200|
|Later recovery bypass|One of 39 newly held positions returned through a different route|Protected both recovery paths. Zero returned. 61 to 62 intact in conditional preview, 27 joins gained and none lost. All five original controls reproduced|Six incoming pieces replace four older ones. Intent unverified. Not automatic|0/200|

- DONE — 599 earlier messages contain no exact open and close quote command pair and no exact earlier permission test excerpt. Natural post-dialogue formatting requests exist. No comparable withdrawal success rate. The 45 and 17 earlier unplaced selections include 22 and eight previously traced pieces respectively. Do not add them as separate losses. The latter request had no matching revision location. Recreated the stale location preview independently using only unchanged prior events.
- OPEN — W2/W6/W8. Recheck goals. Inspect all later recovery paths for reuse of previously held IDs on the five controls. Distinguish deliberate later release from a bypass. Validate a common protected source list across them and measure unnecessary holds. Investigate the unmatched 17 pieces and mixed formatting on remaining actual examples without additional spending unless evidence requires it. No approval by overlapping wording.

## 14 December 2026 — source holds and later retakes · open
Rule is: material lacking a location and material explicitly protected from insertion are different. Recheck protected positions and their original neighbours on every proposed recovery. An earlier story label does not decide what the author intended in a later retake.

|Diagnostic|Earlier|Latest|Decision|Added depth|
|---|---|---|---|---|
|New stop after a recovery proposal|Two of 23 protected pieces still appeared, both previously reviewed. Blocking source windows also stopped other work on all 63 support-only controls|Checking proposed membership and both neighbours kept all 23 out when individually protected. No changed result on the 63 controls. Three stops also deferred a dependent action|Diagnostic only. Rechecking location alone introduced a different earlier version on six cases|0/200|
|Simultaneous stops|Eight recorded recovery groups, one conditional move|Five original states, 94 single, 2,191 paired and two full-set variants agreed with independent dependency accounting. 1,257 changed previews require regeneration|Reused five histories. No live authorization or device race test|0/200|
|17 selected but unlocated pieces|Full request could not be placed|One local wording contrast found uniquely using an excluded correction, not selected prose alone. The shorter phrase agrees with the edited reference but the full line differs|Read-only locator. One example across 315 states. Never replace the entire message|0/100|
|Confirmed sound used as story|Present after initial dictation and next turn|Absent during a later extensive rewrite that replaced 58 earlier pieces. Neither the new transcript nor later edited reference includes that wording|Unknown final intent. Blocking the whole rewrite lost 22 of 78 other exact matches. Reject|0/200|

- DONE — verified all 315 original states. The 23 prior preview additions include 20 previously unplaced selections, one separately classified bridge and two reviewed pending pieces. Reviews alone never grant authority. In the 1,744 displaced pieces, 598 retained a wording match somewhere, 1,146 did not. Of 14 with matches only outside the changing range, 12 already existed elsewhere and two were supplied elsewhere in that turn. None crossed a boundary. These are not counts of unwanted losses.
- OPEN — W2/W6/W8. Recheck goals and original classifications. Compare retaining disputed older words with surrounding text in a separate reversible pending record against blocking a whole retake. Verify full later speech survives, recovery is unambiguous or withheld and earlier language cannot be inserted twice. Separate later intentional supersession from the original story label. Trace mixed roles in deferred shorter fragments, especially literal formatting directions, without automatic deletion. Do not repeat synthetic grant variants or infer acceptance from reference matches.

## 14 December 2026 — reversible records and excluded speech · open
Rule is: recovery and correct delivery are different. Retain the earlier passage, context and current complete speech independently. Never reinsert from a later reference or a role prediction.

|Diagnostic|Previous|Latest|Decision|Added depth|
|---|---|---|---|---|
|One confirmed literal followed by large retake|Whole pause lost 22 of 78 other exact matches|Unchanged preview plus separate earlier version retained all 78 matches. Full disputed wording recoverable. 315 earlier states, 9,146 fragments and 1,744 displaced IDs verified on reopen|No automatic restoration or certainty about later intent|0/200|
|Receipt damage before first simulated commit|Four of seven invalid pilot cases accepted|Independent prior identity check blocked seven, retained four clean or retry cases. Remaining 99 real replacements blocked 693 invalid and retained 396 clean or retry variants|Local transaction simulation only. Assumes independent input and selection|0/200|
|Excluded roles across 315 turns|Prior pending and placement audit did not by itself cover exclusions|3,963 excluded pieces. 1,766 shorter than six words outside this screen. Of 2,197 others, 167 had a unique reference overlap, 42 contributed to 40 absent phrase runs|17 one word, ten several, 13 at least half different. No inferred deletion rate|0/200|
|15 short excerpts from the 13 larger differences, eight adjacent controls, one confirmed literal|Seven story, five notes, three commands. One control became story|Book convention supplied, eight story, four notes, three commands. All eight controls stayed outside prose. Literal recognized in both|Both raised story or note on 12/13 locations, but different omissions. Neither approved for automatic use|0/200|

- DONE — 13 larger differences involve 12 messages. Eleven were present verbatim in a raw turn but not in any replay state. One entered and disappeared in a later revision. One was assembled across fragments. Two overlap at least six words of earlier tracked lines. These provisional intervals can include alternate takes, spoken directions or later edits. Never add them to previous losses. This diagnostic selects cases using the later reference, withheld from the model.
- DONE — a length threshold of twelve would review 829 of the longer exclusions and surface nine of 13. Between selected passages only would review 867 and surface ten. Obvious marker words alone surfaced none. Reject sole reliance on these filters. Recovery variant counts do not represent distinct speech.
- OPEN — W2/W6/W8. Recheck goals. Inspect the eleven raw-only cases, in particular whether an excluded fragment contains a near-complete passage on either side of a direction. Determine if the role was a broad hold, a retake, or an incorrectly excluded line. Test grouping related adjacent pieces using only the current turn and book convention against existing controls. Do not select by known outcome for any acceptance claim. Keep older wording available on uncertain targets. Verify explicit and implicit commands separately. No blanket second reviewer or app changes.

## 14 December 2026 — adjacent speech and explicit boundaries · open
Rule is: keep the original interpretation key separate from counterfactual speaker cues. A direction classified as a note is still a missed direction. Never count a cutoff as a safe decision.

|Diagnostic|Earlier|Latest|Decision|Added depth|
|---|---|---|---|---|
|15 candidate pieces, eight controls and one confirmed story sound|12/13 possible locations surfaced as story or note|11/13 grouped, eight pieces story, four notes, two directions, one withdrawal. All controls outside story, literal retained|Reject routine grouping. Locations are provisional|0/200|
|Earlier context by matching two opening words|Broader retrieval brought in unrelated text offline|Three eligible. One unchanged, one note became story and one cutoff on the disputed passage|Reject as automatic evidence|0/200|
|Nine simulated role assignments on reused text|5/9 complete groups right, 15/24 individual roles right|6/9 with written cues, 19/24 roles. Two notes instead of directions, three unfinished roles. One incomplete group in each arm|Promising for clarification only|0/200|

- DONE — of 2,197 longer excluded pieces, 686 on retry included ten of 15 candidates. Three shared words with a neighbour surfaced six of 15 in 448 pieces. Only one candidate belonged to an entire hold. Neither a retry nor overlap is a sufficient trigger.
- OPEN — W2/W6/W8. Recheck goals. Compare separating literal quoted words before interpreting adjacent directions against the same short controls including incomplete cues and cancellations. Test the mixed passage behind the remaining note errors and isolate only unfinished parts for retry. Keep unsplit source available throughout. Use no outcome cues for independent trials. No automatic cuts or app changes.

## 14 December 2026 — quoted speech and evidence origin · open
Rule is: a protected span, a correctly recognized request and permission to edit are three distinct things. Keep the source intact. Record apparent successes based on the wrong evidence separately without changing published baselines.

|Check|Previous|Latest|Decision|Added depth|
|---|---|---|---|---|
|Nine simulated marked exchanges on reused words|6/9 entire, 19/24 parts|9/9 broad, 24/24 parts. Fifteen roles supplied by explicit quote cues, nine modelled author asides|Parser credit separate. A single-word retake classified as pause, so only eight of nine detailed author labels right|0/200|
|Twelve additional artificial controls on the aside|10/12 with one note and one story treated as edit requests|12/12 with recipient instructions, including four cancellations. But only six of nine previous detailed asides correct, with one retake downgrade and one formatting hold|Reject both for permission|0/200|
|Continuous text without line separation|4/21 fully enclosed cases handled by whole-line adapter|Character spans preserved token order and scope in 21/21, also 21/21 without punctuation. All 82 one-cue omissions held|Six command-like quotes protected with both or either outer cue. All six exposed when both missing. No automatic authorization|0/200|
|Original paired control evidence audit|89/113 fictional roles labelled quoted, 12 read as orders, 11 unfinished, one unsupported|74 cited inserted source words and 15 cited something else. Of 49 alarms on 113 genuine orders, 36 cited one unrelated gesture. Nine of 12 fictional misses involved rehearsal or classroom repetition|Keep old score. Check citation origin separately|0/200|
|12 earlier paired excerpts, eight frame patterns|9/12 fictional, seven grounded. 5/12 genuine, six false alarms and one incomplete|Hiding other completed speech plus asking for attribution gave 4/12 fictional and 9/12 genuine, six cutoffs overall. Broad phrase search gave 11/12 grounded and 1/12 genuine, two unsupported citations|Reject both. One overrules protective flags, the other blocks direct commands|0/200|
|Ask for evidence of presenting actual words on the same 12 pairs|9/12 fictional and 5/12 genuine|11/12 fictional, ten citing the frame and one crossing its edge. 8/12 genuine, three alarms and one incomplete. Median 1.99 seconds|Reject deployment. One fictional order exposed and two previously correct real requests lost, one to a cutoff|0/200|

- DONE — the 113 controls use reused long message contexts with inserted framing and short decision windows. Comparison used 12 paired development contexts only. Distinguish coarse author versus story roles from detailed instructions and their safety. Complete literal boundaries shield a possible command, but they do not establish that the passage belongs in the book.
- OPEN — W2/W6/W8. Recheck goals. Do not expand or keep rewording this evidence prompt. Examine whether the words supporting a source claim extend into the instruction or refer to unrelated, already completed speech. Compare both leading and trailing explanations with prior passage role and retained unresolved source. If the distinction is not observable, keep it held and return to the delayed placement of still-unplaced passages. No release, private voice collection or live editing.

## 14 December 2026 — interrupted source placement · open
Rule is: preserve anchored words and never treat a formatting aside as a direction to move prose. After any revision regenerate the preview instead of reusing authority.

|Diagnostic|Prior|Latest|Decision|Added depth|
|---|---|---|---|---|
|Paired citation positions|74 grounded labels among 89 positives|28 before another closed quotation, 46 after apparent order. Crossing the quotation blocked 28 genuine signals and one of 49 false alerts|Reject positional veto|0/200|
|315 verified turns, 189 changed, 22 split|32 directly adjacent incoming pairs separated. 21 still apart at end, ten displaced and one joined|Moving intact islands worsened 12/20 first steps and 8/14 final proposals|Reject. Preserve anchored words|0/100|
|Only move unanchored words at a single interrupted boundary|Four changes. One formatting aside cost four earlier joins|Exclude unresolved and formatting asides and direct ending echoes. Three changed turns, 47 changed states, no earlier matches lost during replay|Stale later reviews lost three lines if left unresolved. Reject reuse|0/100|
|Conditional preview after regenerating two later role checks|352/395 intact, 321 in order, 20/24 broad and 7/24 local|352 intact, 323 in order, 21 broad, seven local, two unclear and one absent. Same 22,541 words and 218 duplicate-word measure. Eleven joins gained, zero lost|Diagnostic only. One line reached broad position only. No live approval|0/100|

- DONE — verified original and refreshed role proposals independently against exact revisions, blocked stale and duplicate requests. Retained source membership. No credit for replaying existing choices. No benefit shown for missing sentences.
- OPEN — W2/W6/W8. Recheck goals. Verify the three changed seams on surrounding full passages for interruptions that are discussion only, formatting without keywords, open corrections or a deliberately skipped block inside a reread. Confirm retained old words still make sense at both ends. Check fresh independent positive and negative controls before any expansion. Do not infer a jump from silence or grant edits by matching. Review the remaining absent opening separately.

## 14 December 2026 — placement controls and overlapping retakes · open
Rule is: an excluded aside can concern formatting, planning or a cancellation. It cannot authorize a change of location. Retain omitted versions separately when a repeated opening could have concealed a complete sentence.

|Diagnostic|Previous|Latest|Decision|Added depth|
|---|---|---|---|---|
|Exact local placement|7/24 unchanged in both reconstructions|Of 17 remaining, one absent, one wrong order, three close by one word within the immediate window and twelve other differences. One broad improvement still separated neighbouring wording by hundreds of words. Only three inner joins of nine new edges had matching reference evidence|Keep original 20/24 broad control. Conditional 21/24 is diagnostic only|0/100|
|Four reused full contexts with 72 artificial interruptions, 553–1,546 words, prior choices supplied|Moving on a unique break moved all 48 non-moves, 24 requested moves found|Bounded paired clues left 48 unaffected, found 16/24. One clue with a separate matching reread found 19/24, missed one short clue and four free phrasings|Reject automatic moves|0/100|
|Adjoining context stress on four controls|19/24 location proposals above|28/32 false moves when cancellation or attribution sat outside the supplied interruption. All eight benign continuations still recognized|Location alone inadequate. Do not relax scope|0/200|
|Overlapping discarded takes across 315 turns|40 pairs in 30 turns no longer present in the current selection or immediate state|Three pairs matched later reference wording. Two arrived later. Only one included the repeated lead of the next retained piece and stayed absent|A previously identified difference, not another confirmed loss|0/200|
|Twelve invented short choices, one unscored historical collision|Eight correct, three response cutoffs, one missed the second of two requested readings. Historical choice differed from later reference|Choice extraction trial stopped on two HTTP 403 responses, one completed correctly and ten never sent. Use the separate attempt ledger. No comparison yet|No automatic deletion or reinsertions|0/200|

- DONE — retained failed candidates and original observations. The original real example had no explicit choice between two overlapping versions. Earlier timing and later wording do not certify the intended choice. The frame variants simulate provided decisions in full speech. They do not establish how accurately a complete incoming message is understood.
- OPEN — W2/W6/W8. Recheck goals. Only the ten explicitly unsent decision tests can continue under the existing controls, no rerouting or retries of denied requests. If unavailable, continue offline. Keep supplied names and voice out. Assess the existing ambiguous repeated-phrase record as a recoverable pair with surrounding words, including the neighbouring formatting cue. Test held and superseded cases without ever granting a movement or deletion based on a model choice alone. Reconcile other incomplete formatting controls. Maintain all earlier scores separately.

## 14 December 2026 — overlapping choice and evidence integrity · open
Rule is: keep both original readings recoverable. A phrase appearing in the source is not independent authority to remove anything. In particular never bind a decision across an intervening quote or silently assign a choice to the most recent version.

|Diagnostic|Previous|Latest|Decision|Added depth|
|---|---|---|---|---|
|Twelve short simulated choices|8/12 correct, one lost second reading and three cutoffs|10/12 correct, two provider refusals untouched. All ten actually completed matched. Both methods guessed the first wording in an unscored historical example|Withhold. Its later edited wording differs|0/200|
|315 historical transactions|Existing input and displaced records|40 pairs recovered with original character offsets, all 80 altered offsets blocked. One interrupted collision safely reopened. Two pairs already represented elsewhere by the end, 19 lacking two witnesses, five missing a witness, 14 original intervals|Availability only. Preserve competing readings and intervening formatting cues|0/200|
|Numbered exclusions|537 ordinary decisions and 34 failed sections before recovery|All 537 mapped to their original positions. Of 271 possible standalone breaks, 221 excluded, 30 initially placed, 11 unplaced and nine pending. 27 remained in the preview|One retained marker touched one earlier disputed omission. No evidence of systematic ID drift|0/200|
|24 new short artificial follow-ups, 16 non-choices and eight direct decisions|Three non-choices screened and one direct decision missed before interpretation. Original method four false choices, seven requested choices right|With verbatim evidence one false choice, four requested right, two unnecessary holds, a cutoff and the screen miss|Reject. A later attribution was still missed|0/200|
|Witness location integrity|12 of 30 invalidated or ambiguous phrases accepted by normalized lookup|Contiguous unquoted unique matching rejected all 30 and retained six intact controls. No previous model result changed|Integrity check only|0/200|
|Reduce the decision to context outside the two readings|Verbatim witness row above|Two false choices, seven requested choices correct, previous screen miss persists. All three methods agreed incorrectly on one fictional command followed by attribution. Only four genuine decisions had unanimous active answers|Reject agreement as permission|0/200|

- DONE — confirmed the earlier handover prefers the latest correction of the same line. It separately protects purposeful repetition. A suppressed phrase embedded in another partial retake requires distinguishing a corrected line from more story. The later reference in the known case includes the second embedded phrase. Its inclusion is evidence, not a contemporaneous decision.
- OPEN — W2/W6/W8. Recheck the handover principles and test library, especially 12, 39 and 74. Compare latest-reading preference only on recognized retakes with the prior controls. For the one overlap, test whether a source-only candidate using the revised phrase and preserving the following complete sentence can retain the original, remain recoverable and avoid repeating the shared prefix. Verify the resulting passage and both neighbours against the frozen reference after generating the proposal. Use deliberate repetition, unrelated dialogue, skipped instructions and previously delivered variants as controls. No implicit authority to drop either reading. No further unchanged reviewer or evidence-witness trials. Keep earlier evidence separate.

## 14 December 2026 — nested retake recovery · open
Rule is: a later reading wins only inside an established correction. Intentional repetition and conflicting accounts remain protected. Keep all source text available. Check the whole proposed edit against the original, intended reading, formatting and destination before preview.

|Diagnostic|Previous|Latest|Decision|Added depth|
|---|---|---|---|---|
|Two readings withheld within a longer turn|40 pairs in 30 messages from 315 frozen turns|One fit. The later source fragment recovered an eight-word reference difference and eight extra six-word matches. Treating the separate layout cue as a paragraph gave 13 extra matches including both neighbours, versus seven with the earlier reading. All 78 tracked chapter lines remained. Same result at the turn and at the later checkpoint|Conditional preview only. Outside the 395. Later wording cannot authorize the change|0/200|
|Structural stress in 72 reused long contexts with artificial substitutions|No automatic move|62/72 proposed per eligible condition. Also proposed 310/360 unwanted moves. All 144 already delivered or interrupted controls held|Reject automatic placement from similarity|0/200|
|Short invented pairs, original wording|22/24 structurally eligible|8/11 corrections identified, one held, two unfinished. 8/11 deliberate alternatives protected, three unfinished. Comparing entire suffixes found both previously missed last-word changes offline and rejected 120 invalid variants|Structure can find candidates only|0/200|
|Same task with labelled readings|Original view protected a pair of witness accounts|Six correct retakes, four correct protections, one wrong change to separate witness accounts. One refusal and 12 unsent|Reject. Do not retry this approach|0/200|
|Altered preview data|48/64 corrupted simulations could render|Rebuilding from an independent saved record blocked 64/64 and reproduced 8/8 intact previews|Keep in isolated test setup only|0/200|

- DONE — rechecked handover cases 12, 39 and 74. The historical result reuses saved decisions. No raw source changes. Existing scores, misses, holds and depth are unchanged.
- OPEN — W2/W6/W8. Recheck source goals. Trace the other 12 retrospective differences. Separate text already present elsewhere, partial coverage and genuine gaps using exact positions and both immediate surviving neighbours. Compare competing readings at the original turn and after later edits. No blanket restoration or repeat of rejected prompts. Keep later reference material outside proposals.

## 14 December 2026 — excluded endings and mixed speech protection · open
Rule is: protect the complete quotation before splitting. A matching opening and closing direction do not prove that the intervening words are instructions. Keep the original position and text of every unresolved section. Do not restore omitted words from the final reference.

|Diagnostic|Previous|Current|Decision|Added depth|
|---|---|---|---|---|
|Other 12 large differences involving excluded words|One earlier nested case separate|14 original pieces in 11 turns. Eleven differences fully present somewhere within one raw piece each, one blended. Eleven never present exactly in recorded states. One arrived then disappeared in a later retake. Six retained both neighbouring selections together at both times|Wording differences only. No new confirmed losses|0/200|
|Always restore the last excluded line before selected text|230 eligible boundaries before duplicate checks|219 original-turn previews, 36 improved net matches, 132 tied, 51 worse. Later joint preview 106 candidates, 18 better, 59 tied, 29 worse. No tracked intact lines lost|Reject blanket insertion|0/200|
|Repeated ending continued in next sentence|One eligible historical case. Restoring whole line gained six matching sequences|Restoring its unrepeated opening gained nine with none lost at both checkpoints. 12/12 invented joins exact, but all 12 distinct speakers and 12 cancellations also proposed. 24 pending or already-present controls held|Reject automatic join|0/200|
|Quoted words within 36 previously generated long transcripts|29 complete structural parses. Earlier literal collector found 35|Independent quote map 35, one repeated opening held. Exact spoken content 27, seven extra, two changed. All 36 held by the separate strict edit rule|No gain on undamaged order. Never equate protection with successful editing|0/200|
|Simulated broken direction before those same quotes|Earlier collector found 0/36 literal spans but held all requests|Independent map found 35/36 and held the repeated opening. After the quote both found 35. All 1,585 character splits of 35 intact regions reproduced their exact protected span|Useful protection only, no permission|0/200|
|Adjacent instructions with lost return and next opening|24/24 still balanced with 147–511 intervening words exposed to misclassification|Exact validation held all 24 and 48 one-marker faults. It also held all 24 intact mixed requests. 12/12 single supported commands exact, 12 alternate wordings held|Keep validation. Mixed completion still unresolved|0/200|

- DONE — original 315 states and later combined preview separated. The latter added 23 positions and moved five. No change to 352/395 intact or 321 ordered. The 36 reused transcript variants had 12, 9 and 15 entries by rising length band, six over 1,500. Mapped 12, 8, 15. Exact dialogue 8, 7, 12. Separate short controls still 31/32 with one hold. Six paired losses still exposed. No explicit quote pairs in the 315 historical inputs, so no natural speech conclusion.
- OPEN — W2/W6/W8. Recheck source goals. Investigate why good named commands stall when another direction is unresolved. Test retaining an exact proposal without applying it, then resolving the pending direction on a later turn. Compare order changes, cancellation, partial and stale evidence, named words inside quoted dialogue and lost cues. No automatic partial commits. Keep delayed proposals separate from delivered writing. Do not repeat blanket joins.

## 14 December 2026 — mixed reply scope and marked delivery · open
Rule is: a later answer must identify the exact outstanding change without granting permission for unrelated words. Check both wording and the colour of each suggestion after combining edits. Never flatten a marked correction into author text or treat a recovered position as permission.

|Diagnostic|Earlier|Latest|Decision|Added depth|
|---|---|---|---|---|
|Two requests together, 24 script variants on 12 contexts|24 held|Supplied roles and exact later words produced 12 previews, then 24 with alternate named command. On generated transcripts only one, then two, respectively|Conditional word positions only, no automatic cut|0/200|
|Same 48 valid order controls and 576 adverse variants|48 exact, 72 unsafe proposals|Requiring a sentence boundary and an unquoted answer kept 48, held 552 adverse and still exposed all 24 fictional cases given wrong speaker roles and missing markers|Reject. Only 1/24 generated transcripts still usable|0/200|
|Earlier lost-cue and single controls|72 damaged, 24 single requests|All 72 held. Same 12 exact single requests and 12 alternate single forms held|No fallback across unresolved requests|0/200|
|Two marked substitutions after paired removals|Unadjusted addresses held 48|48/48 intact, all 912 altered variants blocked. Simulated removal roles only|Keep position check in simulation|0/200|
|Three substitutions at repeated words in 81 reused long turns|Unadjusted addresses held 81|40/40, 27/27 and 14/14 by rising length, two over 1,500. All 1,296 altered variants blocked|No proof of selection accuracy|0/200|
|Reconstructed chapter with three substitutions and a trailing bracketed insertion|Outer string alone indistinguishable in 324 colour faults|81/81 visible results and split styles exact. All 486 changed previews and 81 expired revisions held|Independent readback simulation only|0/200|

- DONE — full target recheck confirmed six structural failures in the 24 generated transcripts, 11 further first-command mismatches, five further second-command mismatches, two eligible. The later naming reply was supplied, not spoken. Scenario checks reused the same twelve contexts. Earlier unsafe results included 24 short answers and 24 visibly quoted replies. Reopening and retry retained exactly one decision per resolved simulation. Current raw rendering leaves surrounding punctuation. No recovered live writing, verified permissions or changes to the standing scores.
- OPEN — W2/W6/W8. Recheck goals and earlier speech checks. Locate the first actual differences in the 22 unusable transcripts against generated source, separating missing commands, misheard targets, repeated fragments, parser limits and correctly held ambiguity. Compare shorter generated controls if genuinely paired. Do not repeat grants or relax matching. For marked delivery check whether real held selection conflicts overlap a proposed correction and whether order changes can hide an unmarked addition when reviewing the same phrase twice. Preserve unresolved text and earlier baselines.
