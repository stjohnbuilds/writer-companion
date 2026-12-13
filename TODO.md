## 13 December 2026 — One conversation · open
Rule is: protect unsent text silently. No manuscript store, new-chat navigation, project controls, placeholder actions or permanent recording labels. Use Settings for the selected paid route, key and Updates. Preserve older records in place without exposing a browser.
- DONE — inspected the supplied mobile chat reference (header, compact transcript, voice and send controls), Android menu conventions https://developer.android.com/develop/ui/compose/components/menus and existing key, update, storage and speech owners. Compare rendered normal and short windows before delivery. Recheck W4/W5.
- DONE in code — explicit OpenRouter Send with bounded same-route context, reply streaming, stop and error recovery. Check https://openrouter.ai/docs/guides/features/presets and https://openrouter.ai/docs/api/reference/streaming. Verify no secrets in logs or automatic submissions. Recheck W4.
- DONE — replace full editor with one bottom composer, independent scrolling, five or six lines subject to height, speech cancel and stop, Settings, saved selection and keyboard handling. Check migration, pause, interrupted send and restart. Recheck W5.
- DONE — installed over 0.1.7 and verified published release. OPEN — confirm real phone response separately. Recheck README.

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
