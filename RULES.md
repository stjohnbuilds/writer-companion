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

Rule is: preserve the original cream, plum, serif and pen identity by default. Keep dark mode opt-in. Use mobile chat references for layout and behaviour. Keep one uncluttered conversation with a collapsible recent-chat drawer on the left, project choice in the title and Settings at top right in both views. No draft library or unused placeholder actions. Keep the existing unsent text protection independent of manuscript storage.

Rule is: separate connection management from quick model selection. Connections and Updates are full-width navigation buttons with chevrons. Settings opens without a model picker. Place the model arrow next to Settings only for connections with multiple configured model choices. Never send hosted credentials to a private endpoint or automatically redirect a local request to a paid service.

Rule is: preview only the file explicitly picked for the active chat. Never include previews in chat requests. Limit formatting tests and undo to a separate newly created file and guard changes by revision. Use explicit private connection choices with no automatic paid fallback.

Rule is: every release announcement includes the version, exact taps, expected result and what to report if it differs. State when no device action is needed.
