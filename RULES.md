# Rules

## Rule 1 — no personal names, no quoted conversations, no tool references

Rule is: nothing in this repository — code comments, notes, commit messages, file or folder names —
names a person, quotes a conversation, or refers to the tools used to write it. State the rule or the
reason instead, in this shape: "Rule is: [what must happen, what must not, and why]". A quoted remark
loses the situation that made it make sense; the next reader needs the intent. Project notes are
exactly four files: README.md (what this is, how to run it), RULES.md (this file), TODO.md (open
work), LOG.md (history). Nothing else is added.

## Rule 2 — one copy of the app, always the newest

Rule is: when this project is built, updated or installed, the new version replaces the old one in the
same place. Once the new version opens and works, every older copy is deleted in the same session:
dated or numbered app copies, backup copies, old release downloads and test builds. Build and install
steps overwrite the previous build and never save a new copy each time. Why: repeated builds left full
copies behind and filled the computer with over 100 GB of old versions.

## Writer Companion rules

Rule is: the installed Android companion works beside Docs. Save editable drafts privately and preserve manual corrections. Never claim that an unconnected service has received text.
Rule is: the author alone supplies prose. Keep scratch that in speech until the interpretation stage. No speech cutoff on pauses or automatic send.
Rule is: preserve application ID, signing identity and monotonic version code. Never put keys, private text, tokens or model binaries in Git.
Rule is: recheck the open Writer Manager roadmap in Author Dashboard before each step. Work on one stage at a time and confirm before closure.

## Architecture and change control

Rule is: consult README's ownership tree and the active TODO step before opening code. Change one behaviour at a time. Trace input, state owner, service, durable data, error, restart and recovery. Record reproduction or the specific missing evidence and decide user-visible checks first.
Rule is: change or replace the existing owner in place. Remove superseded routes, dependencies, flags and callers in the same change. No parallel editor, recording, save, permission, selection, search or retry path. A fallback requires a real distinct failure, a shared contract, a removal condition and tests. No speculative module scaffolding.
Rule is: keep the Android app in Kotlin with Compose, platform lifecycle and private SQLite. Native speech dependencies stay behind the speech boundary. Add a dependency only for a measured need after checking provenance, permission impact, licence, size and update route. Never fork a model or framework for a cosmetic change.
Rule is: sign and verify a candidate over the last delivered version. Test normal, narrow and short windows, permission denial, pending edits, worker failure, resume and data recovery with synthetic fixtures. Check release size, native libraries, permissions and stale code before publication. Stop on a regression. State physical-device unknowns explicitly.
Rule is: the lead controls interfaces, review, integrations and release. Give a lower-cost worker only the relevant section, test, file ownership and exit conditions. No concurrent edits to one owner. Keep research, test transcripts, secrets and book files outside source control.

Rule is: local file presence never proves delivery. Confirm the current version in the actual remote distribution channel before announcing availability. For Drive check the live folder and matching file size and supply a direct file link. Keep update distribution independent of manuscript access.

Rule is: public distribution uses the same project and a single signed Android package. Check the account's GitHub noreply identity for author and committer before every push. Review all staged source and history before changing visibility. Do not initialise a public repository with web-generated commits that may expose an account address. Scan all final APK entries for machine-specific paths, identifiers and secrets. Check the exact signed asset through an unauthenticated request before telling anyone an update is available.

Rule is: the app uses standard Material 3 screens: a top app bar, standard drop-downs and menus, list rows with chevrons, and real screens with system Back in place of dialog-based pages. Dialogs are only for confirmations. Keep the cream, plum, serif and pen colours and type as the app's identity. Keep dark mode opt-in. Use mobile chat references for layout and behaviour. Keep one uncluttered conversation with a collapsible recent-chat drawer on the left, project choice in the title and Settings at top right in both views. No draft library or unused placeholder actions. Keep the existing unsent text protection independent of manuscript storage.

Rule is: separate connection management from quick model selection. Connect a model and Updates are list rows with chevrons that open their own screens; one name, “Connect a model”, is used everywhere for setting up a model. Settings opens without a model picker. Place the model arrow next to Settings only for connections with multiple configured model choices. Never send hosted credentials to a private endpoint or automatically redirect a local request to a paid service.

Rule is: the chat model never sees a Doc and cannot change files; its system prompt, this file and the README say the same. Only the program writes to a Doc, and only the output of the cleaning steps, through one revision-guarded append that is read back and can be undone. Chat requests never include Doc text. This build writes only to Docs whose title ends with “ — app test”. Use explicit private connection choices with no automatic paid fallback.

Rule is: the same words are never added twice to the same Doc by accident. After a send, Send to Doc stays off until the composer text changes or the sent text is removed, because a second tap would add the paragraph again. Removing sent text always asks first and names the chapter, because it changes the Doc.

Rule is: every release announcement includes the version, exact taps, expected result and what to report if it differs. State when no device action is needed.

Rule is: before each reliability action read the latest direction and check the existing scorecard. Work only on an agreed row with a missing result, missed target or incomplete evidence. Use the simplest existing test and verify the outcome before moving on. The eight-minute check resumes unfinished work immediately when idle and never duplicates running jobs. Pause on request, completion or a genuine blocker across all remaining work. Group minor questions. Personal recordings are excluded and must never be requested, collected or treated as a blocker. Keep this evaluation isolated from installed software and live manuscripts.

Rule is: after a missed benchmark inspect the failures, propose one general correction and state the expected improvement and safety limits before retesting. Compare the same difficult cases and previously correct controls. Reject unsafe changes. Only expand to fresh cases when the method is promising or the score already meets the target and evidence is missing. Use a narrow diagnostic to distinguish causes if needed. Avoid spending on unchanged failures.

## Reliability reporting
Rule is: keep the entire agreed scorecard on every requested progress report. Include unchanged, untested and deferred rows. Always retain priority, previous and current results, correct count, denominator, errors, holds, target, cumulative depth and verdict. Only mark fixed when both the target and depth are complete. Mark separate simulations separately. Never combine the best scores of different methods or treat held edits as successful changes. Preserve comparable baselines so an unchanged result is clear.

Rule is: distinguish the agreed target from a proposed safeguard and never assign a perfect target to major wording differences. The agreed requirement is above 95% sentence retention and 99–100% interception of unmarked wording. Record major discrepancies as a diagnostic. Separate score and remaining verification in plain language. Identify which tests measure a component, which measure delivered text, and what a failure actually did.

Rule is: retain every scoreboard row and column in requested reports. Keep the explanation outside the scoreboard to a few plain lines covering readiness, what still fails, and what action is needed. When only a shorter explanation is requested, do not repeat the scoreboard.

## Fact-check every change

Check command: `./gradlew testDebugUnitTest lintRelease`

Rule is: after the last code change, run the check command above and report what passed and what failed in plain
words. Never call work done, unchanged or safe from memory or from reading the code; name anything the command
does not cover as not checked. The signed release build and the on-device checks are separate evidence and are
reported separately. Why: only a check run after the change is proof.
