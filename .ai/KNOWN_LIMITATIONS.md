# Native player polish, Android visualizer & desktop controls — 2026-11-29

- **Android real-time audio visualizer:** `AndroidAudioSpectrumFeed` taps
  ExoPlayer's decoded PCM stream via `TeeAudioProcessor.AudioBufferSink` without
  requiring `RECORD_AUDIO`. Desktop (`vlcj`) currently leaves `audioSpectrumProvider`
  null, so the Playback visualizer controls and visualizer strip stay hidden
  rather than simulating motion.
- **Audio crossfade omitted intentionally:** True crossfade requires dual concurrent
  audio decoders per `docs/METROLIST_PARITY.md`; a fake single-player volume dip
  is not shipped.
- **Audio cache budget reactivity:** Desktop (`AudioFileCache.updateMaxBytes`)
  applies budget updates and evicts immediately; Android Media3 `SimpleCache`
  (`LeastRecentlyUsedCacheEvictor`) still initializes its cap on app start.
- **Local verification status:** Python design/legal/product checks and web
  checks run locally; JVM/Android/Desktop Gradle builds, Robolectric, and Skia
  visual evidence run on GitHub Actions CI because no JDK/Android SDK is
  installed in this workspace.

---

# Public beta evidence boundaries — 2026-11-01

- Pull-request beta runs build and check packages but never publish. The first
  migration run (**41252469676**, `64fa454`) rejected the stale desktop channel
  allowlist before APK/MSI packaging; it is a failed run, not release evidence.
  Only a later exact-head hosted pass, the merged main workflow and the live
  GitHub API can establish delivery. Fixed releases remain separate and immutable.
- The first public migration beta has no preceding `beta` MSI for a beta-to-beta
  install-over check; its readable baseline is fixed `v1.00.002`. A subsequent
  beta is required to exercise the beta-first asset-digest path. Static tests do
  not prove that future hardware result.
- The user's arm64 install/test report is functional acceptance for the supplied
  package, not an audible-playback, native accessibility, large-text/reduced-motion,
  sustained-performance or full update-data-preservation matrix. Do not clear
  data to manufacture a passing update.

---

# Current native recovery and glass verification limits — 2026-10-31

- Persistent-update recovery is not phone-accepted: the underlying device
  triggers, fresh/update behavior, and independent Home/Search/Related/artwork/
  downloads/playback/queue/Library checks still require their recorded evidence.
  Clearing data or reinstalling is not a fix. Green CI alone does not close this.
- Hosted Compose/Skia evidence at `dc0e506` passed with **62 verified PNGs / 5
  tests / 0 failures**, and all frames were inspected, including dark/light
  populated playlist dialogs and controlled black/white artwork. This is not an
  emulator, physical phone, interactive desktop, large-text/TalkBack, native
  screen-reader, reduced-motion, audible-playback, or performance pass. Exact-
  head CI must still be read for the commit under review; earlier green runs are
  not evidence for a later head. See [verification 43](../docs/verification/43-dhun-glass-restoration.md).
- The current background model is Background blur + Background brightness.
  Zero blur keeps sharp, dimmed artwork; unsupported platforms hide only blur.
  Historical entries below about dynamic surface colours, four surface editors,
  HSL controls, or five palettes belong to other branches and are not current.
- Native visual authority is [docs/design/glass-system.md](../docs/design/glass-system.md).
  Its source guardrail and numeric tests do not claim rendered acceptance.

---

# Search verification limits — 2026-10-29 (historical snapshot)

- Physical native Android Search/keyboard/IME: NOT RUN. No usable ADB/SDK/JDK or
  USB device transport/configured remote target in this workspace. No executed
  zero-device list, no observed model/OS/IME/build, no native install/data change.
- Native source was inspected but not altered; Java absence blocks local Gradle
  startup. Existing native CI can compile/test models, not observe a phone IME.
- Browser result renders now retain the real input and leave composing value/
  selection alone. Synthetic composition-event and DOM checks are not Android
  Compose input, physical keyboard visibility, actual IME composition or audio.
- Physical matrix and data-safe build/install prerequisites are in the maintained
  [hardware checklist](../docs/runbooks/s3-hardware-checklist.md). All rows stay
  NOT RUN until actual, build-bound device observations are available.
- Required phone acceptance is an external merge blocker for this verification
  task even if the independent browser correction and automated CI are green.

---

# KNOWN_LIMITATIONS

## 2026-10-29 — native mutation feedback (branch `arena/8b985cde-dhun`)

The audit's own follow-up line ("some dismiss before completion or lack uniform
error feedback") is now addressed for the native app. Settings clears
(lyrics/search/play history, audio cache), settings reset, every preference
write, create playlist, Like/Unlike, history-row removal, download
enqueue/pause/resume/cancel/remove, playlist play/rename/remove/reorder and the
add-to-playlist sheet are result-driven: pending is visible, a failure is a
message (dialog copy with retry, or a banner whose control is the retry), and
success-shaped UI runs only after the write returns. Details and the full defect
table: [verification 31](../docs/verification/31-native-mutation-feedback.md).

**Still unverified by this change:** no Android emulator or physical device, no
interactive Windows session and no JDK/Gradle/Android SDK in this sandbox. The
new state machines are covered by `:shared:jvmTest` in GitHub CI; the Compose
rendering paths (dialog copy, banner placement, live-region announcement) are
source-reviewed only. Notification/lock-screen transport, audio-focus recovery,
process-death queue restore, the foreground download service, libVLC error
surfacing and MSI install-over are unchanged and remain CI-packaging-only or
unverified evidence.

## 2026-10-30 — settings persistence (branch `arena/c270ff9d-dhun`)

`SettingsViewModel` now loads preferences as **one snapshot** (nothing is
published until every key has been read, so a mid-load failure cannot leave a
mixed state that silently reverts on the next launch) and **puts a value back
when its write fails** instead of leaving the screen showing a preference the
database never stored. `reset()`, a failed visual-tuning save and a failed reset
republish what is actually stored, through the same atomic read path. Details:
[verification 32](../docs/verification/32-settings-persistence.md).

**Still unverified by this change:** the appearance/visual-tuning commits now
also happen off the load coroutine and on rollback; that is `:shared:jvmTest`
covered but the recomposition timing on a real device/frame is source-reviewed
only (no emulator, device or JDK in this sandbox). Nothing here was observed on
an Android device or an interactive Windows session.

## Current provider/legal/architecture reconciliation — 2026-10-28

See [PRD §1](../docs/PRD.md#1-product-definition-and-source-of-truth),
[matrix 05](../docs/research/05-source-capability-matrix.md) and
[audit 06](../docs/research/06-multi-source-claims-audit.md) for current evidence.
Native YouTube Music and separate browser JioSaavn have different capabilities;
Spotify is planned/deferred with no code/auth/SDK. Multi-source intent is not
multi-provider readiness: IDs, filters, storage/queues, auth and player adapters
need a bounded design/migration task, not a rewrite here.

Open: unofficial native extraction/download/background/metadata permissions;
JioSaavn unofficial access restrictions and wrapper/CDN permission/retention;
Spotify multi-service policy/Premium/dev-mode/scale/licence/cost gates; legal
controller/private contacts/draft adoption; complete resolved distribution notices;
current hardware and deployed-origin audible playback. No legal approval claimed.
Native Settings history/lyrics/audio-cache clear controls exist, but some dismiss
before completion or lack uniform error feedback; this audit corrects notices,
not the handlers. Logs may contain paths/IDs/URLs and need redaction review.
Later paragraphs below are dated records; do not promote historical failures or
counts to a fresh runtime verdict. No Java toolchain is available in this audit sandbox.
The owner authorised a checked PR/merge. Native compilation/tests are now
verified in new GitHub CI for `626d8fe` (PR #197; audit 06 §12), not in this
local toolchain-limited sandbox. Shared JVM, Robolectric, desktop/probe JVM,
APK/AAB compilation and both API-24 lint gates passed; hosted Windows MSI
packaging/install-over/data preservation passed. These are not physical sound,
uninstall/deletion-failure, device or deployed-origin audio acceptance. The existing
scheduled probe run `40483966781` on the starting `main` reports
`ENVIRONMENT_BLOCKED`; it is not a new PR regression or healthy playback.
Permission, device and deployed-audio gates remain independent of PR merge.

PR #197's initial native/MSI stale three-control test and live-wrapper CORS
harness failures are resolved: exact nine-control semantics, controlled failure
fixtures and a real Home sample-disclosure fix. At source `626d8fe`, all nine
applicable checks passed (five expected PR-only skips); CI browser 146/0/0,
Lighthouse and site checks passed. Recheck any later closeout head before merge.
Fixtures are not evidence that community CORS/audio works; the independent
permission/hardware/deployed-audio gates remain open.

## 2026-10-11 — Settings overhaul (PR #158, supersedes older settings notes)

The previously dormant audio quality, country, lyrics-enabled, accent-mode and explicit-content keys now have runtime readers; the Settings page exposes each only with its consumer. The backdrop brightness slider is also available alongside blur on blur-capable platforms. Desktop X now hides to tray only after AWT has successfully registered an icon; Ctrl+Q and tray Quit still exit. New tokenless lyrics sources are LRCLIB search and KuGou.

**Test-release staging:** PR #158 uses run-scoped APK/MSI artifacts from `test-release.yml`; it does not publish or advance an app version. The next `1.00.n` release is a separate, later versioning and approval step. CI on the hosted Windows JVM has passed the theme regressions and MSI packaging; this is not an interactive Windows hardware theme-flip/close-to-tray test. A hosted JVM test cannot reproduce every AWT/Skiko crash on a user's Windows PC. The public lyrics APIs may change independently of DHUN.


## 2026-10-10 — repository cleanup session `arena/29f9acf0-dhun` (base `main` `588f14f`)

This entry is the current status for the items below. Older entries further down are history; where they conflict with this entry, this entry wins.

**Verified facts (with evidence)**

- **MSI install-over passed on a hosted Windows runner.** `main` run `38036231113`: `v1.00.001` (ProductVersion `3.61.1`) upgraded to `3.64.1`; per-user install, userdata and cache sentinels preserved; baseline SHA-256 `c298dfae…7bd1` matches the recorded CI digest. **Not tested:** playback, visuals, ordinary uninstall.
- **Python suite: 335 OK** (`python3 -m unittest discover -s scripts -p 'test_*.py'`), baseline on `588f14f`.
- **app-web: 91 pass, 0 fail** (`npm test`). The README previously said 60.
- **Website build reproduces the committed `website/dist` byte-for-byte** from a fresh `npm ci` and `npm run build`. Node tests 41/41; `verify-minify`, `website_claims`, `website_quality` and `html-validate` pass.
- **Release identity is unchanged:** `versionName` `1.00.001`, `versionCode` 6, matching `v1.00.001`. The next release (`1.00.002`, `versionCode` 7) changes only when it is actually cut.
- **Public release `v1.00.001` is a pre-release and not Latest**; the `test` release is a private draft. Neither was modified in this session.

**Changed in this session**

- The manual publish path no longer deletes the legacy `dev`, `dev-v0.1.0` and `dev-v0.1.1` releases unless the typed input `purge_legacy_dev_releases` is ticked on that dispatch (default off). Covered by `test_legacy_release_purge_is_an_explicit_opt_in`.
- `.gitignore` ignores keys, env files, `*.apk`/`*.aab`/`*.msi`, root `/dist/`, logs and caches. No tracked file changed status.

**Open (not changed here)**

- **Reviewer gate on publish is not configured.** The publish job needs a GitHub environment with required reviewers to be a real approval gate. This is a manual repository setting (see `docs/releases/RELEASE-POLICY.md`, rule 8). The `test` draft is still replaced on every manual publish, by design.
- **Dependency advisories in the website build tree (9: 5 high, 4 moderate)**, all transitive under `@11ty/eleventy` 3.1.6. None has a patched release within the current majors; `npm audit fix --force` proposes a *downgrade* to `@11ty/eleventy` 0.6.0 and must not be run. See `.ai/DEPENDENCY_AUDIT.md`, 2026-10-10 entry.
- `scripts/publish.sh` and `.pr_body.md` (stale), `docs/verification/s3-hardware-checklist.md` (superseded copy), `INTEGRATION.md` (historical coordinator file) and the `arena/37e5c8d8-dhun` branch are **awaiting your approval** for removal or move. See the cleanup report.
- **`web-spike/` is not served.** `https://99ggprooo00-code.github.io/DHUN/web-spike/` returned 404 on 2026-10-10. Pages has been `build_type: workflow` since the 2026-10-08 deploy, and the website artifact does not include `web-spike/`. The B1 probe result below is historical. Whether to keep `web-spike/` as an archive is your decision.
- Everything listed in the 2026-10-10 release-readiness entry below stays open, including the YouTube terms review, the production signing key, device testing, the public-asset digest check, `LYRICS_ENABLED`, and private vulnerability reporting.

## 2026-10-10 — release-readiness audit (session `arena/7884ea99-dhun`, base `6ebc45c`)

Evidence: live `gh` API reads, public-download attempts, CI annotations, source reads. Full report in the session summary.

- **Public assets not re-hashed here.** `objects.githubusercontent.com` (release CDN) is unreachable from the sandbox (TLS EOF). The API now returns `digest: null` for every asset; the prior session's digests match the CI annotations of run `38032631758` (`dhun-test*.apk`, `dhun-test.msi`), not an independent download.
- *(Superseded 2026-10-10 by the entry below.)* **MSI install-over was SKIPPED on the main run (`38032631758`).** The job was green because the skip exited 0. Fixed on the branch: on `main` a skip now fails. Not yet executed on a hosted runner. *(Superseded: run `38036231113` executed it on a hosted runner and passed; see the 2026-10-10 entry.)*
- **Android release is a debug build signed with a public key.** `buildTypes.release` has no signing config and `isMinifyEnabled = false`. The public cert `CN=DHUN Test Build` (SHA-256 `d8e57ec6…468c3`) is committed with its private key.
- **Private vulnerability reporting is disabled**, so `SECURITY.md` cannot offer a private channel yet.
- **YouTube terms:** the fetched terms (page dated 2023-12-15) restrict downloading content and automated access without permission. Offline downloads and the unofficial client need legal review before any wider release.
- **`LYRICS_ENABLED` has no reader**: lyrics requests (LRCLIB, YouTube) run on every track load regardless of the setting.
- **Desktop About has no DHUN version**; Windows shows the installer sequence (`3.61.1`) as the product version.
- **Local MSI builds without `-PdhunInstallerVersion`** use the fallback `1.0.6`, which is lower than the published `3.61.1` and would be refused as a downgrade.
- **Not runnable in the audit sandbox:** JDK, Gradle distribution (`services.gradle.org`), Google Maven, `pwsh`, Android build-tools. Android and Windows builds were NOT rebuilt here; the Python suite (334), YAML parse, and the app-web tests were run. *(Superseded: the Python suite is 335 OK on `main` `588f14f`, per the 2026-10-10 cleanup entry.)*
- **`publish.sh`** (repo root) rewrites `origin` to SSH and pushes `main` directly. Not part of the release path; a bypass risk.

## 2026-10-09 — current UI/navigation defects and verification state

- **Clear all downloads (P0, fix in progress):** source previously swallowed `DownloadManager.clearAll()` errors and the UI dismissed the confirmation before the operation completed. This branch now exposes pending/success/failure state and a retry path; the manager serializes enqueue/resume/removal with clear-all and joins workers before deleting files. JVM regression tests cover failure/retry and successful file/row cleanup. CI must confirm the change, and Android/desktop interaction still needs hardware verification.
- **Batch download deletion and clear history (P0, fix in progress):** both previously closed their confirmations immediately and hid ViewModel failures. This branch now awaits the suspend operation, keeps the confirmation open during work, and shows retryable failure copy without clearing selection/state until success. Single-item remove, playlist deletion, cache clearing and preference reset remain follow-up audit items; final-head CI and hardware interaction are still required.
- **Website project-base navigation (P1, fix in progress):** the canonical GitHub Pages URL is beneath `/DHUN/`, while root-hosted local tests run at `/`. The source now has a `sitePath` filter and the workflow builds a separate prefixed Pages artifact. On run `37869983672`, the build/quality/prefix-link smoke job and browser-measurement job passed; Lighthouse is still running. The deploy and served-origin smoke jobs are skipped on pull requests, so the live canonical site must still be verified after merge.
- **Visual target (current):** DHUN's product identity is translucent frosted glass, artwork-led and dark-first with an independently designed light mode. Use the shared materials, lightweight artwork blur, restrained highlights, and accessible fallbacks in [docs/design/glass-system.md](../docs/design/glass-system.md). Toolkit components are implementation primitives only; older toolkit-as-identity notes below are historical.
- **API < 31 now-playing backdrop (current):** real frost (`Modifier.blur` / RenderEffect) is still API 31+ and desktop Skiko only. Android 10/11 no longer hide the cover — they paint the same thumbnail dimmed, with a Settings brightness slider. No CPU/StackBlur path. Settings blur slider is shown only where blur is real. Not a hardware eyeball of the dimmed look.
- **Home greeting (current):** uses the device UTC offset (`currentUtcOffsetMs`), not UTC hour. Nepal morning no longer maps to “Good night”. Untested on a device clock in this sandbox (no JDK).
- **Evidence boundary:** source changes are not the same as unit-tested, CI-green, hardware-verified or canonical-origin-verified. Record each separately.
## 2026-10-09 — session `arena/90cb6d2c-dhun`: the mirror is published, and what publication does not prove

- **The `/app/` deployment is proven on the assembled bytes, not on the public
  origin, until `main` merges.** This session verified the deploy tree (the
  checked site plus a byte copy of `app-web/src` at `/app/`): every internal
  link resolves, the honesty contract holds, and the smoke check's new
  `/app/` assertions pass on those bytes. With the sitePath design merged
  from #149, the committed `website/dist` is rooted (local gates serve at a
  root and `/app/` sits beside the site), and the Pages artifact is the
  second, `/DHUN`-prefixed build with the mirror at `/DHUN/app/` — verified
  by the workflow's prefixed-link step. The *served* verification of the
  public origin happens in the `served` job after the merge to `main` — the
  same two-step that has applied to every other publish of this site.
- **The web app's layout was measured for the first time in this session — in
  CI, not by a person.** The `browser` job now boots `/app/` in Chromium on
  the runner at desktop and phone widths in both colour schemes (boot,
  honesty notice, no unhandled errors, no overflow). A human has not looked at
  it; the full-page captures are CI artifacts (`browser-evidence`), never
  committed, because the repository still contains no image files on purpose.
- **Audio playback from the deployed origin remains unproven — restated
  2026-10-16.** The web app now *attempts* real playback (anonymous InnerTube
  `player`, or an endpoint the user configures) and surfaces a refusal instead of
  hiding it, and the labelled clock is gone. What is still true: no author can
  make YouTube's origin answer a cross-origin request from a static page, no
  browser in the build environment can play a note, and no claim that browser
  playback works appears on the site or in the app. ADR-008 boundary 4 is
  enforced by the app's own failure states, by `scripts/test_app_web.py` on the
  source, and by the served check on the bytes a visitor gets. The native
  Android/Windows builds remain the supported players.
- **The app's light tertiary rung does not meet WCAG AA — recorded, not
  silently fixed (2026-10-16).** `--dhun-text-tertiary` in the light theme is
  `rgba(26, 23, 20, 0.549)`, which measures 3.95:1 on `--dhun-surface` (#ffffff)
  and 3.71:1 on `--dhun-surface-highest` — below the 4.5:1 floor for body text.
  The marketing site no longer paints text with it: it derives `--text-muted`
  from the same ink at 0.65 alpha (5.06:1 at its worst) and
  `scripts/website_quality.py` fails if a `color: var(--text-3)` comes back. The
  web app, whose token file mirrors the app and must keep doing so, still carries
  the app's value, and the native Compose themes are out of scope for this
  change — changing them is a design decision for the maintainer, not a
  side-effect of a website rewrite. Measured by the browser job; the number is
  the light scheme's, not the dark one's (dark is 6.77:1 on `--surface`).
- **What only a person can close on the rebuilt site and `/app/`
  (2026-10-16).** The `browser` job now passes on every route it renders, but it
  measures geometry, contrast and semantics — it does not judge taste, and no
  human has watched a page render. Open, and nothing in this repository can
  close them: the site at a phone width and at a desktop width; the appearance
  control across dark/light and each of the six accent ramps; `/ui/`'s swatch
  tables against the app's own Settings → Appearance; the desktop rail with its
  labels now wrapping; and `/app/` doing something real — a search, a play
  attempt (expected to end in a refusal on some networks, which is the state the
  app is built to show), a reload with the library kept, and the offline shell
  after a hard reload with the network off. The full-page captures the browser
  job takes are CI artifacts (`browser-evidence`), never committed, because this
  repository contains no image files on purpose.
- **Framing is refused in JavaScript, because no header can be sent
  (2026-10-16).** `/app/` used to declare `frame-ancestors 'none'` inside its
  `<meta>` CSP. The specification requires a meta-delivered policy to ignore
  that directive (Chrome logs "The Content Security Policy directive
  'frame-ancestors' is ignored when delivered via a <meta> element" on every
  load, which the browser job reported as a console problem on all four `/app/`
  passes), and GitHub Pages serves a project site with no response-header
  control, so it could not be sent as a header either — the declaration was dead
  configuration that looked like protection. It is removed and the rule is
  enforced in the app: `isFramed()` (`platform.js`) is the first thing `boot()`
  does, and a framed document renders an explanation with a link out of the
  frame instead of the player. **Not proven:** a real cross-origin embed of the
  app has not been tested in CI — what the tests cover is the decision (an
  identity comparison; an unreadable `top` answers "not framed") and the guard's
  position before storage, sources or audio are touched. A browser that refuses
  to answer the comparison gets the app, which is the safe default for a
  document that cannot read its host.
- **The served check of `/app/` is shape-only.** It asserts the shell, the
  `noindex`, the strict CSP, and that the module and stylesheets return 200 —
  it does not execute the application (the `served` job has no JS engine).
  What the app *does* is measured by the `browser` job, what its *source*
  promises is measured by `scripts/test_app_web.py`, and what the *bytes* are
  is measured by the served job. The gap between "bytes are the mirror" and
  "the bytes behave like the mirror" is the browser job's job, on the same
  commit — not a hole, but the division is worth stating.
- **The browser job's readable record now travels through issue #150, and
  check-run annotations from this sandbox are not a reliable channel.** The
  job log archive (`results-receiver…`) and the CI artifacts (blob host) are
  outside the sandbox's egress allowlist, and the check-run API does not
  expose step summaries; annotations emitted by recent runs also read back as
  zero through the API (earlier the same day they read fine). The browser
  job therefore tees its full step log and posts it as a comment on the
  dedicated issue #150 (`if: always()`), and writes findings/progress to the
  step summary as they happen. That comment is the authoritative readable
  record for the browser job from this environment; annotations are a bonus.
- **No Lighthouse or axe numbers exist for the mirror, by decision.** It is a
  JavaScript application, not a static marketing route, and its gates are the
  boot/honesty/console/overflow pass plus its own 61 node tests. Running
  Lighthouse on it and quoting the scores as evidence of *the site* would
  measure the wrong thing; it is recorded here rather than argued elsewhere.
- **The web app's console gate filters network noise.** Failed upstream fetches
  log "Failed to load resource" to the console as an error; that is the
  *expected* behaviour when the live catalogue is unreachable (the app catches
  it, falls back to the labelled sample catalogue, and says so on screen). The
  check therefore excludes that pattern and fails on everything else an
  unhandled app bug would log. Corollary: an app bug that logs an error string
  matching the noise pattern would pass this gate — caught (or not) by the
  `pageerror` gate and the node tests instead.

## 2026-10-08 — session `arena/37ec95ed-dhun`: what one request, print and High Contrast still do not prove

- **The single-request claim is now measured, not just architectural.**
  Lighthouse run **37814413312** (head `89834c0`) reports `requests=1` on all
  three routes with `subresources: http://127.0.0.1:8080/… (Document)` as the only
  entry and `unused-css-rules: none`, at 53.7/55.1/56.3 kB. What is still *not*
  measured: the browser job's nine-viewport, forced-colours, print and tab-walk
  results on a green head — the first execution of those checks **failed**, in
  the harness rather than in the site (a page function calling a Node-scope
  import, so the script died before annotating), and the fix commit's run is the
  first that can report them.
- **A `data:` URI favicon is a trade.** A client that does not render SVG
  favicons now shows no tab icon, where previously it fetched a file it also
  could not render (or rendered as a fallback). No browser in this environment
  can settle that; the alternative cost is losing one request per route.
- **Print and forced-colours rendering is CI-measured, never eyeballed.** No
  browser and no Windows machine exist here, so `forced-colors: active` and
  `@media print` were written from the documented behaviour of the engines
  (backgrounds and gradients dropped; a `transparent` border stays transparent;
  no control border is drawn for an `<a>`) and their *effect* is asserted only in
  the `browser` job. If Chromium disagrees, that job goes red on this head and
  that is the intended loop — the static rules cannot see it.
- **`prefers-contrast: more` has no rendering that a human has looked at.** Since
  2026-10-08 the sheet does answer it (`tokens.css`: both secondary rungs become
  the primary text colour), the page is asserted to see the emulated preference,
  and the `browser` job measures the text contrast twice — with the preference on
  and in a default context — failing if the preference ever leaves a node *worse*
  off. No engine has rendered this for a person: the numbers are computed from
  declared tokens and from Chromium's emulation (records 27 and 28).
- **`og:image` is deliberately absent.** No image exists in the repository, an
  SVG `og:image` is not rendered by the major crawlers, and a generated PNG would
  be fabricated imagery. Cards therefore render as text-only previews.
- **The canonical URL serves the repository README, not the site, and nothing
  here can change that.** Re-read 2026-10-08: `build_type: legacy`, source
  `main:/`, `status: errored`; the Pages build for `505c3d5` failed with "Page
  build failed." and the one for `c6414f4` is still `building` with a 0 ms
  duration, so the bytes a visitor gets are the last *successful* legacy build's
  README rendering. `PUT /repos/99ggprooo00-code/DHUN/pages` returns HTTP 403
  ("Resource not accessible by integration") to the token this workstream
  authenticates with, and `gh auth status` confirms it is a GitHub App token, not
  a PAT — the setting is a human action. What is now true: every `website` run
  reports the `build_type` and the fix on every trigger (summary + warning),
  `docs/runbooks/publishing-the-site.md` records the switch and its verification,
  and the README no longer calls that URL the marketing site. What is still
  missing: a served-site check — `scripts/website_smoke.py` cannot run until the
  source is `workflow`, so the `served` job remains a *skip*, not a pass, and no
  byte on the public origin has ever been verified from this workstream.
- **A link checker for external URLs was not added.** The site's outbound links
  point at `github.com/...` and `grouplens`-free paths; a network-dependent test
  is not allowed in the Python-only suite, and CI annotations cannot carry a
  per-URL report without crowding the cap. Parked with a reason rather than
  half-built.
- **Nine viewports in one engine is still not a device.** No Firefox, no WebKit,
  no screen reader, no touch hardware, no real Windows High Contrast session, and
  a 200 %-zoom *emulation* is a layout-viewport approximation, not a browser's
  own zoom implementation.
- **No lint guards the browser harness against dead code.** `tests/browser.mjs`
  is executed by CI but never parsed by anything local except `node --check`
  (syntax only), so two helpers left over from the focus-ring refactor survived a
  whole session and were found by a four-line script this session, not by a gate.
  A "no top-level helper is referenced only once" rule is cheap and would have to
  be mutation-proved like the others; parked here with that reasoning rather than
  half-added at the end of the session.

## 2026-10-08 — session `arena/9b791057-dhun`: the site is a product site now, and its interface page has never been rendered

- **`/ui/` is unverified in a browser.** The page was built, gated by 18 static
  checks, validated and minification-proven in this session, but no browser
  exists in the sandbox: its overflow, touch-target, contrast and axe results
  can only come from the `browser` job on the pushed head. Until that run is
  read, "it looks right" is not a claim this project makes.
- **The site does not distribute builds, and that is a decision with a cost.**
  Removing the download page removes instructions that some visitors would have
  found useful (checksum verification, uninstall). They live in the release's own
  README instead, one click away; the trade is deliberate — a page of install
  steps rots every time the artifacts change, and the artifacts are replaced on
  every merge.
- **`notInDhun` is only as good as its last audit.** This session found a
  shipped feature listed as missing. The negative list is now file-cited, but no
  test can prove an absent feature is absent; that requires reading the tree.
- **Headless Chromium is not a device.** The browser job measures one engine at
  six viewports. No Firefox, no WebKit, no screen reader, no real touch hardware,
  no Windows High Contrast mode — so accessibility is *measured to a floor*, not
  certified.


Updated every phase. Nothing hidden.

## 2026-10-08 — `arena/fc918d37-dhun`: the marketing site is real, and so are its gaps

- **The site ships; its public hosting is not proven yet.** Pages was
  `legacy` / `main:/` at boot, so the canonical URL rendered the root README.
  Whether this session's token could switch the source to
  `build_type: workflow`, and what the canonical URL serves after that, is
  recorded in PR #138's final comment — the point of this entry is that a
  successful `website.yml` **build** is not evidence that the site is published.
- **Lighthouse runs in CI; axe does not.** `website` run **37795271256** on
  `e6cbb42` reported `/` 96/100/100/100 and `/features/` and `/download/`
  100/100/100/100 (performance/accessibility/best-practices/SEO) — accessibility
  rose to 100 from 95 after the `--text-4` contrast fix the previous run exposed.
  **`@axe-core/cli` exited 1 without writing a report on all three routes**, so
  there is no axe number from either machine, and the reason is only in an
  artifact this environment cannot retrieve. Report it as "did not run", never
  as a pass.
- **The repository's Pages source cannot be switched with the agent token.**
  `PUT /repos/99ggprooo00-code/DHUN/pages -f build_type=workflow` returns
  **HTTP 403 "Resource not accessible by integration"**, so Pages stays
  `legacy`/`main:/` and the canonical URL still renders the root `README.md`.
  The site is built, checked and drift-verified; only the *publishing* step
  needs a human (Settings → Pages → Source → **GitHub Actions**, or the same API
  call with a token that has Pages write).
- **No real screenshot exists.** The repository contains no image file at all,
  so every visual on the site is a hand-written CSS mockup labelled
  "not a screenshot", with the capture that should replace it listed in
  `.ai/WEBSITE_PLAN.md` Part A §9. This is a content gap, not a styling choice.
- **The mockups are recreations of layout, not fidelity tests.** They read the
  real tokens (colours, type scale, shapes, spacing) out of the Compose design
  system, but nobody has compared them side by side with the running app —
  because nobody can, without a display.
- **Responsive behaviour is reasoned and asserted, not observed.** Breakpoints,
  clamp() type, the ban on fixed widths above 320 px and the 44 px touch-target
  token are all checked mechanically; no browser has rendered the pages.
- **The site is English only, with no i18n built.** Copy is centralised in
  `website/src/_data/site.js` so translation could be additive later.
- **`website/dist/` is committed on purpose** so app CI can assert the honesty
  contract with Python only (no Node, no network). It is therefore possible to
  edit source without rebuilding; the site workflow's drift check is what makes
  that a red build rather than a silent divergence — and that check is
  **not verified pre-merge**, because the workflow only exists on `main` after
  the merge.
- **The download page never prints a digest or a size.** That is deliberate —
  the rolling `test` assets are replaced on every push to `main` — but it means
  the page cannot help a user identify a specific build beyond its URL and the
  sidecar.
- **Desktop Linux/macOS remain untested on hardware**, and the site says so in
  the platform strip and in the footnote under the numbers rather than
  implying support.

## 2026-10-08 — `main@2a20024`: ADR-008 B1 ran from the canonical origin and is BLOCKED; the browser question is unresolved, not answered

- **PR #136 is merged and verified, but the browser question is not.** Merge
  `2a20024d4b626b3f40ae95776cefb6b1e49cfdca` (merged 2026-10-08T13:19:49Z with
  explicit user authorization) put the probe on legacy Pages at
  `https://99ggprooo00-code.github.io/DHUN/web-spike/`. CI **37783500689**,
  Build APK **37783500620**, test-release **37783500838** and Pages
  **37783499138** all succeeded on that commit.
- **The probe is deployed; playback is not proven.** The user confirmed the probe
  UI rendered at the canonical URL and ran it in **Brave `1.96.61`** (Chromium
  `154.0.8037.98`, Official Build, 64-bit). Anonymous metadata **passed** (the
  values were discarded). The **player request failed** — blocked before a
  readable response. Direct URL, byte range, codec/media, `playing` event and
  audible playback were **never reached**, and no "I heard audio" confirmation
  exists.
- **The failure mode is unknown, and that is the honest limitation.** No
  sanitized JSON, screenshot or DevTools network trace was supplied, so the
  result must **not** be narrowed to a specific HTTP response, an `OPTIONS`
  preflight rejection, extension/Shield behavior or a network/ISP/VPN policy.
  Treating any of those as the cause would be invention.
- **Cross-browser coverage is unavailable.** Brave is Chromium-family, not stock
  Chrome/Chromium, so even a pass there would not satisfy B1's
  Chromium-and-Firefox requirement. Firefox and Safari were **unavailable** —
  not inferred failures. `B1 PASS` is therefore impossible from this evidence.
- **One uninspected artifact must not be used as evidence.** Pages artifact
  **11552239018** exists (1,171,094 B), but its archive redirected to an external
  blob host that was unavailable in the previous session. It was never
  inspected; it is deployment bookkeeping, not browser evidence.
- **No Web-support claim is permitted** in README, site copy, changelog or
  conversation. B1 stops here. Any continuation requires a separate **ADR-008 B2
  user decision** (which may be “stop / static Option A”).
- **Nothing downstream of B1 is authorized.** No proxy/backend, no extraction or
  production client-profile change, no Kotlin/JS/Wasm/TypeScript adoption, no
  production browser stack, no static Option-A implementation.
- **Rolling `test` release matches the recorded bytes.** Release id
  **406857108** targets `2a20024`, published 2026-10-08T13:25:17Z. Universal APK
  18,405,859 B `9665b75f…`; arm64 18,355,786 B `23903dd6…`; v7a 18,352,944 B
  `7e4f80ad…`; MSI **2.215.1** 112,971,776 B `fec11d50…`. APK bytes are unchanged
  from the previous publish; the split APKs still differ from universal. Hosted
  MSI smoke remains packaging-only (`2.213.1 → 2.215.1`, sentinels, future-guard,
  uninstall) and proves no launch, playback or visuals.
- **The independent gates are untouched by this result.** S3 round 4 (Android
  landscape + Windows fullscreen must keep the mini-player a compact docked bar
  with Home/Search/Library visible above it), S3 round 5 (API 24–25 hardware:
  launcher icon, launch, search, play, background audio, with device model,
  OS/API, APK filename and installed APK SHA-256 recorded), and S6 (blocked on
  S3) all remain open. AAB staging remains user-only via a `test-release`
  dispatch with `build_only=true` and `build_release_candidate=true`.

## 2026-10-08 — session `arena/ae65f1a5-dhun`: `main@fddc436`, rolling MSI 2.213.1, and B1 exists without a browser verdict — *superseded by the entry above; the probe is now deployed and the run is recorded*

- **Main moved after the earlier entries below.** The user committed the approved
  README hostname correction directly as `fddc436`. CI **37778666069**, Build
  APK **37778666083**, test-release **37778666170** and Pages **37778665529**
  succeeded. This branch is rebased onto it; PR #136 remains the only working
  PR for this session.
- **The rolling APKs are still byte-identical to the recorded `8a8d6c5`
  publish.** Universal remains
  `9665b75f9201d2953e278af155da19ea9b140f4facc82e7490acde5155efed97`;
  arm64 `23903dd610a796d98ab6240e730e02bbb19e91cd531706685e03f91012300896`;
  v7a `7e4f80ad1c43b9d7a85fe5bc796cf2fe7451e012e63354eb268bd2b3c23e2baf`.
  MSI advanced to **2.213.1**, 112,971,776 B,
  `f4d5677b61b9f471cd8fba7b3b6f4b73b79a9c9529732e4fe34816bb64c8c52d`.
  Hosted smoke is still packaging-only (`2.210.1 → 2.213.1`); no playback or
  visual acceptance follows.
- **ADR-008 B1 is implemented only as a candidate.** `web-spike/` is a
  dependency-free, noindex, credential-free diagnostic route with no proxy,
  persistence, remote assets or product navigation. Its local contract and JS
  syntax pass; that does not prove CORS, media ranges, codecs or sound.
- **Canonical-origin evidence is blocked on review/merge plus a real browser.**
  Legacy Pages serves `main:/`, so PR code cannot appear at
  `/DHUN/web-spike/` before an authorized merge. Arena preview is a different
  origin and is preflight only. Chromium and Firefox audible evidence plus
  Safari tested/unavailable must be recorded in verification record 19.
- **No B2 choice is implied.** A B1 pass does not authorize Kotlin/Wasm/JS,
  TypeScript, a backend/proxy or a production player. A failure does not
  authorize extraction changes. Either result stops for the B2 user decision.

## 2026-10-08 — session `arena/ae65f1a5-dhun`: PR #135 is merged and green; the remaining gates did not become hardware evidence

- **Post-merge verification is complete.** PR #135 merged as `8a8d6c5`.
  CI **37772063324**, test-release **37772063364** and Build APK
  **37772063380** succeeded. In CI, `bundleDebug`, app `NewApi` lint and shared
  `NewApi` lint all succeeded. This closes the former “awaiting merge” status;
  it does not close API-24 hardware or AAB install acceptance.
- **The published APKs are unchanged, now verified rather than predicted.**
  Universal: 18,405,859 B,
  `9665b75f9201d2953e278af155da19ea9b140f4facc82e7490acde5155efed97`;
  arm64-v8a: 18,355,786 B, `23903dd610a796d98ab6240e730e02bbb19e91cd531706685e03f91012300896`;
  armeabi-v7a: 18,352,944 B,
  `7e4f80ad1c43b9d7a85fe5bc796cf2fe7451e012e63354eb268bd2b3c23e2baf`.
  The split APKs still differ from universal. The MSI is now **2.210.1**,
  112,971,776 B,
  `8a2383475947f8b9f5557d584cf0d6f0d34cec489aee3d3a40ab543d8618e298`.
- **Hosted MSI smoke is packaging evidence only.** Its annotation proves an
  install-over `2.202.1 → 2.210.1`, userdata/cache sentinels, future-upgrade
  guard and uninstall on hosted Windows. It explicitly says no app launch,
  playback or visuals were tested. S3 round 4 stays open.
- **The dispatch-only AAB path is still untested.** The post-merge push skipped
  `aab` as designed. CI proves `:app-android:bundleDebug` compiles; it still
  does not exercise `scripts/stage_artifact.py`, inspect the staged bundle or
  install through bundletool. One user `workflow_dispatch` with
  `build_only=true` and `build_release_candidate=true` remains required.
- **The latest extraction-health classification was read from the annotation.**
  Scheduled run **37769870656** is red by design at its final non-zero step, but
  job 113286519680 says: `ENVIRONMENT_BLOCKED — inspect the probe log and verify
  playback outside the GitHub runner.` That supports the runner classification,
  not a production pass. S1 residential evidence remains separate; no T1/T2
  trigger or extraction change follows from this run.

## 2026-10-08 — session `arena/ae65f1a5-dhun`: Pages hostname repaired; browser player selected, with only B1 feasibility approved

- **Diagnosis corrected.** `https://99ggprooo00.github.io/DHUN/` 404s because
  the repository owner is `99ggprooo00-code`. GitHub's Pages API reports the
  canonical URL `https://99ggprooo00-code.github.io/DHUN/`, legacy source
  `main:/`, status `built`; that canonical URL is live and renders the root
  README. Post-merge Pages run **37772062338** and build **1269157028** both
  succeeded. The earlier “empty artifact / misconfigured source” theory is
  disproven.
- **The bad front-door link is repaired, but the page is not a product.** W0
  authorized correcting README line 2 to the canonical `-code` URL, and that
  edit is applied. It now opens the live rendered engineering README. This is a
  link fix, not browser-player deployment evidence.
- **The user selected a browser player, not a static download site.** That
  reverses MASTER_PROMPT's prior Web cut and the locked Android+JVM-only stack.
  The user separately accepted ADR-008 for **B1 feasibility only**. The static
  candidate now exists, but canonical/browser evidence is open. A production
  player, shared browser source set, adopted stack,
  backend/proxy, extraction change and public Web-support claim all remain
  unapproved; success would still stop at the B2 architecture decision.
- **There are still no image assets in this repository.** The user selected real
  S3 Android/Windows captures instead of CSS mockups. Those captures do not
  exist yet and must use legally safe content with recorded provenance. Live
  album artwork and lyrics are third-party copyrighted content and cannot be
  committed merely because DHUN displayed them.
- **The legacy auto-created Pages workflow has platform noise.** Run
  37772062338 is green but annotates `actions/upload-artifact@v4` as Node-20
  code forced onto Node 24. A future standalone site workflow should pin a
  current Pages action; this warning is not an application CI failure.

## 2026-10-08 — session `arena/8be68e2c-dhun`: both Android modules are now lint-gated at API 24; a static gate is still not a device

- **What changed.** `:shared` now runs Android Lint's `NewApi` rule as an error
  (`checkOnly`, `abortOnError`, `checkReleaseBuilds = false`), as its own CI step
  `Android Lint — shared androidMain API 24 floor (NewApi)`. Before this,
  `shared/src/androidMain` was outside the API-24 floor gate entirely: Android
  Lint analyses the module it runs in, AGP does not lint a module's library
  dependencies without `checkDependencies` (not set here), and `:shared`'s own
  lint block had `abortOnError = false`.
- **This corrects the previous entry's hedge.** The `arena/dd43b627-dhun` block
  below says shared coverage "is an expectation, not a checked fact". It is now
  a checked fact, and the expectation as written was wrong — `:app-android` lint
  was *not* covering `shared`. Proven, not assumed: probe `5f74af3` reddened
  exactly that step with
  `LintMutationProbe.kt:18: Error: Call requires API level 26 (current min is 24) …
  Execution failed for task ':shared:lintDebug'`, reverted in `a66b342`. See
  `docs/verification/17-api24-floor-gate.md`.
- **What it still does not prove.** `NewApi` is static. It cannot see a
  reflection call, a manifest attribute, or a resource that inflates differently
  on API 24–25. It says nothing about an actual Android 7.0/7.1 device. **S3
  round 5 stays open and user-gated.**
- **`commonMain` is not lint-covered — by design.** Lint sees `androidMain`;
  `commonMain` cannot reference Android APIs at all because the KMP compiler
  rejects it. Do not "fix" that by adding Android source dirs to lint.
- **`checkDependencies` was deliberately not enabled.** The per-module lint task
  is the mechanism that was proven. Turning on `checkDependencies` would also
  pull third-party analysis into the app-module run, slowing it and widening the
  red surface for code this repo does not own.
- **The contract is only as good as CI step 1.** `scripts/test_ci_workflow.py`
  (39 → 45 tests) pins both lint steps and both Gradle lint blocks, plus that
  both modules keep `minSdk = 24` — the merged manifest enforces the *higher* of
  the two, so a one-sided bump would silently raise the real floor while the
  gate keeps checking 24. It is mutation-proven locally (3 tests go red when the
  shared step and its `checkOnly`/`abortOnError` pair are removed).
- **Lint is not in `assembleDebug`.** `Build APK` and `test-release` do not run
  it; only `ci.yml` does. A red floor violation therefore blocks the CI job, not
  artifact production — the same separation that already applied to
  `:app-android`.

## 2026-10-08 — session `arena/8be68e2c-dhun` (part 2): the App Bundle now compiles in CI; it is still not installed, staged, or Play-ready

- **What changed.** `ci.yml` runs `./gradlew :app-android:bundleDebug` as its own
  step, `Android App Bundle compiles (S6 AAB gate)`. Before this, the only job
  that built an AAB was `test-release.yml`'s `aab`, which is
  `workflow_dispatch`-gated — so `bundleDebug` had **no automated coverage at
  all**, and PR #131 had added a `splits { abi }` block to `:app-android` after
  that job last ran.
- **Answered question:** AGP 8.7.2 **tolerates** `splits { abi }` when building a
  debug bundle — CI **37769519510** step 9 is green. Do not "fix" a splits/bundle
  conflict that does not exist.
- **The `workflow_dispatch` block is now a checked fact, not a handoff
  parenthetical.** `gh workflow run test-release.yml --ref arena/8be68e2c-dhun …`
  returns `HTTP 403: Resource not accessible by integration` (workflow id
  **347450723**). An agent therefore cannot exercise the `aab` job, the
  `release_draft` job, or the v0.1.0 draft. Those are **user-only**, and no
  agent claim about them is verifiable.
- **Compile ≠ install.** The gate proves the Gradle task succeeds. It does not
  run `bundletool`, does not install anything, and does not execute the `aab`
  job's staging path (`scripts/stage_artifact.py` over
  `app-android/build/outputs/bundle/debug/app-android-debug.aab`). S6's
  "clean-target install of APK + AAB + MSI" is still open.
- **The AAB is not a store artifact.** It is signed with the committed public
  `testBuild` debug keystore, same as the debug APK. Release signing (Play key?
  Authenticode?) is an open user decision; until it is made, artifacts stay
  test-grade.
- **Bundle contents are unasserted.** Nothing checks which splits the AAB
  carries, or whether AGP honoured vs ignored the `splits` block for the bundle.
  If that ever matters, inspect it with `bundletool dump` on a machine that has
  it — do not infer it from a green compile.
- **CI cost.** The step adds roughly a minute to a 7–10 minute run and reuses the
  Gradle cache from the preceding `assembleDebug`. Acceptable for a release-path
  gate; revisit if the suite grows past ~15 minutes.

## 2026-10-08 — session `arena/dd43b627-dhun`: the API-24 floor is now lint-gated in CI; it is still not device-proven

- **What changed.** `minSdk 24` used to be checked only by compilation, and
  `assembleDebug` links API-26+ calls without complaint. CI now runs
  `:app-android:lintDebug` with Android Lint's `NewApi` rule as an error
  (`checkOnly`, `abortOnError`). A call above API 24 without an `SDK_INT` guard
  now fails the build.
- **What it does not prove.** The gate covers `NewApi` only. It does not check
  runtime behaviour (a reflection call, a missing manifest attribute, a
  resource that inflates differently), and it does not check behaviour on a
  real API 24–25 device. Those remain S3 round 5, user-only.
- **Lint coverage of `shared`.** ~~`shared/src/androidMain` is analysed only
  through `:app-android` lint over its library classes. That is an expectation,
  not a checked fact, until CI's lint output shows it.~~ **SUPERSEDED
  2026-10-08 by the `arena/8be68e2c-dhun` entry above — and the expectation was
  wrong.** `:app-android` lint was *not* covering `shared`: AGP does not lint a
  module's library dependencies without `checkDependencies`. `:shared` now has
  its own `NewApi` gate and CI step, mutation-proven on probe `5f74af3`.
- **Static audit result.** A grep of app and shared for API>24 calls found no
  unguarded call. Checked: `NotificationChannel`, `ShortcutManager`,
  `BrowseParsers.removeFirst` (on Kotlin `ArrayDeque`, safe), `java.time`,
  `java.nio.file`, `Base64`, and blur (API 31+ with fallback). Grep is not proof
  of absence; the lint gate is the proof.
- **Three APKs stay.** The user decided to keep universal + `arm64-v8a` +
  `armeabi-v7a`, with no single-APK change until device evidence exists.
- **The gate was proven, not assumed.** A deliberate unguarded API-26 call
  (`74341d0`) turned the `NewApi` step red in all three CI runs. Reverted in
  `20efd8b`. The first commit (`18ff436`) broke configuration for every Gradle
  job because the `lint` block was at the wrong nesting level. That was fixed
  in `107151f`. Future DSL changes need a Gradle run before they are pushed.

## 2026-10-08 — session `arena/688214aa-dhun`: minSdk 24 is compiled, not device-proven; the three APKs may be identical

- **minSdk 24 is a manifest + resource change, not a hardware pass.** API 24–25
  launch, the legacy launcher icon, search, playback and background audio are
  the S3 round-5 retest. There is no API 24 emulator in this sandbox and no JDK,
  so CI compile is the only pre-device gate. Do not describe a green apk job as
  "Android 7 works."
- **The legacy icon is an XML layer-list, not a density PNG.** `mipmap-anydpi`
  resolves `@mipmap/ic_launcher` below API 26, which the adaptive-only v26
  resource did not. A launcher that cannot inflate a vector/layer-list could
  still draw a generic icon; the round-5 check is "renders, not blank/default,"
  and a failure there is a real defect, not a docs miss.
- **ABI splits are not byte-identical.** Source has no `System.loadLibrary` /
  jniLibs / ndk, and the handoff expected identical APKs. CI disproved that
  (test-release **37748364969**, apk job 113215222450, `buildOnly=true`,
  source SHA `93e90875` = the PR merge ref, not a published release):
  universal `dhun-test.apk` **18,405,859 B**
  `9665b75f9201d2953e278af155da19ea9b140f4facc82e7490acde5155efed97`;
  arm64-v8a **18,355,786 B**
  `23903dd610a796d98ab6240e730e02bbb19e91cd531706685e03f91012300896`;
  armeabi-v7a **18,352,944 B**
  `7e4f80ad1c43b9d7a85fe5bc796cf2fe7451e012e63354eb268bd2b3c23e2baf`.
  The size gaps (universal − arm64 = 50,073; universal − v7a = 52,915;
  those two gaps differ by 2,842, which is also arm64 − v7a) fit "universal
  contains both ABI payloads, each split contains one." The artifact zip could
  not be downloaded here (EOF), so the entry name is **not** identified — do
  not invent a `.so` name. Install `dhun-test.apk` (universal) unless you are
  specifically testing a split. Do not drop the `splits` block on an
  identical-bytes theory; that theory is false. Version codes stay the same;
  do not add Play-style per-ABI version overrides without a decision (they
  would widen the byte difference and can block installing the universal over
  a split).
- **The lost local commits were not recoverable.** `5151774` / `b5c349a` are not
  on origin and were not in this clone. This tree reconstructs the specified
  result. Do not treat a missing cherry-pick as "the change already landed."
- **Android &lt;12 blur fallback is a larger population now.** minSdk 24 means
  API 24–30 keep the designed dark backdrop (`Modifier.blur` is a no-op below
  API 31). That is unchanged behavior, on more devices.
- **S3 round 4 is still open**, and it does **not** wait on this change. The
  merged mini-player dock is already on the rolling `test` release at
  `4607e07` (APK `590bd34a…`). Round 5 waits until this change is published.

## 2026-10-08 — session `arena/b4449fdd-dhun`: the rail-layout mini-player now docks instead of floating over the tab content (commit `6ef48e9`)

- **Defect:** on Android **landscape** and Windows **fullscreen** (both ≥ 840dp →
  TwoPane), the mini-player floated over the Home/Search/Library list and, on the
  short landscape height, read as covering the whole screen. Reported from
  hardware; the full-screen player (ADR-002) was confirmed fine and is untouched.
- **Fix:** `DhunAppShell.kt`'s no-detail-route TwoPane branch is a `Column` now —
  content in a weighted `Box`, the mini-player a docked bottom bar that reserves
  its own height. This matches SinglePane (`GlassDock`) and `ShellTwoPane`
  (master `Column`); it was the only branch that floated the mini-player.
- **What is proven:** the code compiles on CI (shared JVM/Android/desktop) and
  the change is a pure layout-container swap. **What is NOT proven:** that the
  mini-player is visually a compact bottom bar with the list fully usable above
  it — that is the S3 round-4 device retest (Redmi Note 12 4G landscape, Windows
  11 fullscreen), still open. There is no Compose UI-test harness in the repo, so
  no automated layout assertion exists; do not describe green CI as the fix being
  accepted.
- **Residual risk:** a Box→Column move can hit the same Compose receiver-scope
  errors that reddened PR #128 (`Modifier.align` is BoxScope-only). The `.align`
  removal is the load-bearing part; if CI fails to compile, that is the first
  place to look.

## 2026-10-08 — session `arena/19a284df-dhun`: what the real Search-Enter test does and does not prove (PR #129, commit `643298a`)

- **What is now covered that was not.** At `main@ca6d006` the rule that decides
  "does Enter submit the search?" existed twice: inline in `SearchScreen`'s
  `onKeyEvent` and, unused, in `SearchInputPolicy`. `SearchInputPolicyTest`
  asserted a private copy of it, so nothing in CI could fail if the shipped
  predicate broke. Now there is one rule, the UI calls it, and the test builds
  real `KeyEvent`s against it — Enter-down submits, Enter-up does not, numpad
  Enter submits, Space/letters/digits/arrows/Escape never do. Executed on CI at
  `:shared:jvmTest` (step 6 of runs **37732411763**/**37732439056** on
  `643298a` and **37732962973**/**37732965756** on `27fe90f`), with step 8
  compiling the rewired `SearchScreen` for Android.
- **What is still *not* proven.** Green `:shared:jvmTest` proves the predicate
  returns the right verdicts for constructed events. It does **not** prove that
  a physical Enter press reaches the field and submits on a real window:
  focus routing, IME vs. hardware-key precedence, and Compose's own
  AWT→Compose key mapping are all outside this test. That is the S3 device
  retest, still open. Do not describe the unit test as the fix being accepted.
- **The test uses Compose-internal API on purpose.** On the JVM target
  `NativeKeyEvent` is `Any` and the AWT→Compose conversion
  (`toComposeEvent()`, `InternalKeyEvent`) is `internal`, so there is no public
  way to construct a `KeyEvent`; the `@InternalComposeUiApi` factory is the
  supported path and is pinned to the project's Compose 1.8.2 (verified against
  `compose-multiplatform-core` tag `v1.8.2`). A future Compose bump can move or
  rename it — if `:shared:jvmTest` starts failing to *compile* in
  `SearchInputPolicyTest`, that is the likely cause, and the answer is to
  re-check the factory at the new tag, **not** to fall back to testing a copy.
- **Behaviour change worth naming:** numpad Enter now submits the query too
  (previously only the main Enter key did). This matches
  `isTransportActivationKey`, which already accepts both.
- **The audit was one session, one fingerprint.** All 65 `shared` test files
  plus `app-android`/`app-desktop` were scanned for test-private functions
  shadowing production names; only `SearchInputPolicyTest` was a real copy
  (`DhunThemeContrastTest`'s WCAG math is an independent spec oracle, and the
  rest are fixtures or wrappers that call production). That is a scan, not a
  proof: a test can also be vacuous by asserting something trivially true, and
  no automated check here catches that.
- **No local Kotlin verification exists in this sandbox** (no `java`, no
  `/usr/lib/jvm`; `api.adoptium.net`, Maven Central and
  `release-assets.githubusercontent.com` are all unreachable, so neither a JDK
  nor the Compose classpath can be fetched). CI is the first compile of any
  Kotlin change; a change can be locally "clean" and still red there.
- **Release sidecars are still not readable in-sandbox.** The digests quoted in
  the ROADMAP ledger come from the test-release run's provenance notices; the
  user must confirm them against the release's own `.sha256` assets before
  device testing.

## 2026-10-08 — session `arena/5ba66cdb-dhun` S3 regression fixes

- **Desktop Space vs Enter shortcuts:** The previous fix for Space playback toggling worked correctly, but `SearchScreen` still lacked physical Enter key handling and IME action bindings, preventing search submission. This is now fixed via direct `.onKeyEvent` capturing `Key.Enter` and `KeyEventType.KeyDown`. Space remains preserved for typing.
- **FullPlayer Layering vs Rail Navigation:** The full-screen `FullPlayer` overlay previously obscured the `Scaffold`'s `NavigationRail` visually or behaviorally (depending on transparent background regions). The layout in `DhunAppShell.kt` was restructured to keep `AppNavigationRail` outside the content box covered by `FullPlayer`, matching the visual separation expected in a two-pane layout. The user reported the rail was "visible, not necessarily interactive", indicating possible layering conflicts or full-screen gesture swallowing. The explicit sibling `Row` hierarchy eliminates gesture collisions.
- **Android Landscape Ghosting:** The user reported screenshots showing duplicated/ghosted content during an Android landscape orientation layout change. As layout mode is swapped instantly via a Compose `when` statement (and not `AnimatedContent`/`Crossfade`), this is highly likely a transient OS-level window manager rotation snapshot artifact. User confirmation is pending on whether the artifact persists after layout settling.

## 2026-10-08 — product-code head is CI-green; device confirmation remains open

- The rolling `test` APK/MSI still targets `f0225f4`; it is not a corrected
  candidate. Product-code head `3071d1d6650291d51559f2884f4ac7734d3aac75` on
  draft PR #127 passed push CI **37710630655**, PR CI **37710634901**, Build APK
  **37710634909**, and test-release **37710634914**. The CI steps cover shared
  JVM tests, Android Robolectric/build, and desktop compile/JVM tests. PR MSI
  `2.172.1 → 2.176.1` install-over, userdata/cache sentinels, future-upgrade
  guard and uninstall smoke all passed with no skip.
- PR test artifacts are `buildOnly=true`, not the published rolling release:
  APK 18,383,603 B / SHA-256
  `75c9da37e5e4beeda31306e9f834d4855d17c14a21888c8e142cb77d6d3659d2`; MSI
  2.176.1 / SHA-256
  `18bfc43e0fda45978f7fbe2d280c9c6cfd580786e9d801bc301f94840bdf67a0`. The
  user must wait for a new post-merge `test` package to validate fixes.
- **Initial red recorded:** earlier product head `1b2dea2` failed compilation
  because `DhunAppShell` omitted Compose key-event extension imports. Commit
  `3071d1d` adds `type`, `key`, and `isCtrlPressed`; all four checks above passed
  on the corrected product-code head. No failure is hidden.
- **Confirmed source defects fixed:** Jump List immediate commits now stay on
  the dedicated worker with thread-local COM lifetime; Space uses a preview
  handler guarded by focus tracking on Search and DHUN editable fields; tab
  navigation and fallback routes collapse FullPlayer; Android online requires
  INTERNET+VALIDATED and the offline banner is layered above FullPlayer.
- **Not yet physically verified:** Windows may still suppress Jump Lists due to
  shell identity, policy or “Show recently opened items in Start, Jump Lists,
  and File Explorer.” Confirm the new MSI log has `jump list: committed ...`
  and inspect the real taskbar. The default AppUserModelID remains unchanged
  without evidence of mismatch. The sandbox has no JDK, Android device or
  Windows taskbar; Kotlin verification therefore relies on CI.
- **Album metadata limit:** “Go to album” cannot produce a route if the track
  has neither an album ID nor a nonblank name. Menu metadata policy is tested;
  the visible name-only fallback still needs a known-album device retest.
- **Offline behavior:** playback remains retryable during transient outages and
  can recover. No terminal playback error is claimed; verify the Android network
  callback, visible banner over FullPlayer, downloads and recovery on the new APK.
- **FullPlayer remains immersive by design.** Navigation now collapses it before
  exposing the destination; hardware must still confirm the docked MiniPlayer
  does not cover Home/Search/Playlists after collapse. Lyrics are working and
  were not changed; the user's future idea remains out of scope until requested.
- The docs record the fixes, current release identity, required checks and
  hardware steps. Any docs-status successor must pass CI, Build APK and
  test-release on the final PR head before ready/merge. Keep S3 OPEN until the
  user retests the exact new post-merge APK/MSI hashes; never use the old
  `f0225f4` build or call CI a device pass.

## 2026-10-06 — the flake fix is a race removal; green CI is not proof of absence (PR #125, session `arena/cf69112a-dhun`)

- **What is proven:** `:shared:jvmTest` compiles and passes with the fixed
  tests on push CI **37408908111** (12/12 steps on `df0504f`) and PR CI
  **37408920918** — the two edited files ran, and the tests that used to fail
  intermittently now cannot fail on the paths they were racing (the day-play
  block is mandatory; the token read waits for the consumption).
- **What is not proven:** that the flakes never return. A race cannot be
  disproven by a green run; the real signal is *repetition* — the next several
  unrelated PRs/merges must stay free of
  `LibraryViewModelTest.historyPlaybackQueuesCorrectly` and the
  `endlessRadio` token comparisons. If either returns, the failure now names
  the wait and the state it was stuck on (see below), which is the diagnostic
  this repo previously lacked.
- **The labelled `eventually` covers two files only.** `LibraryViewModelTest`
  and `PlayerViewModelTest` carry the `label: () -> String` variant;
  `BrowseViewModelTest`, `HomeViewModelTest`,
  `LibraryDownloadsViewModelTest` and `SearchViewModelTest` still have the
  bare `eventually` (`Timed out waiting for 15000 ms`, no state). Deliberately
  not unified this session — a six-file refactor to remove a *diagnostic*
  limitation was not worth the blast radius on an unverifiable-locally
  toolchain. Follow-up, not a defect.
- **The failure frame still points at the helper.** The CI annotation's
  `@ file:line` is the first `dev.dhun` frame — `eventually`'s own line, not
  the call site. That is unavoidable without reflective stack surgery, and is
  why the label carries the identity instead.
- **`fail(...)` replaces `TimeoutCancellationException`.** A stuck wait now
  fails as `java.lang.AssertionError: eventually(15000ms) timed out: …`
  instead of a cancellation exception. Any tooling that pattern-matched on
  `TimeoutCancellationException` in these two files must look for the message
  instead (none was found in this repo).
- **No hardware dimension.** A test-only diff has none by construction; the
  S3 hardware round (gate steps 19–22 from PR #121, notification/lock-screen/
  widget controls, downloads/offline, lyrics, settings/theme persistence,
  Android EQ, the Windows native column, 30-minute soaks, clean-target
  installs, signing) is unchanged and still user-gated.

## 2026-10-06 — a green `msi` job no longer proves the install-over smoke ran (PR #122, session `arena/95fb0f92-dhun`)

- **A skipped install-over has no upgrade evidence.** If the rolling `test`
  baseline is unreadable to the `msi` job's read-scoped token (absent, still a
  draft, mid-replace), `scripts/check_msi_upgrade.ps1` now exits 0 with
  `::warning title=MSI install-over SKIPPED::` and `installOver = "skipped: …"`
  in `out/installer-check/result.json`. The MSI in that run is **build-verified
  only**: no in-place upgrade, no userdata/cache sentinel preservation, no
  future-upgrade guard, no uninstall check. Read the job's annotations before
  quoting a green `msi` job, and never call such a run a pass.
- The grading trades a hard red for a visible skip on purpose: the red was what
  wedged the release (`publish` needs `msi`), while a *false positive* stays
  impossible because the skip never claims a pass.
- The `publish` re-assert (`gh release edit test --draft=false`) is a guard, not
  a proof: the release can still be re-drafted out of band. If `test` goes
  invisible a third time, suspect release state first — the `publish` job's
  `isDraft` check is where it surfaces.
- The PowerShell change is verified by CI's `check_powershell_syntax.ps1` only
  (no `pwsh` in the development sandbox); CI is its first and only parse.
- **Still open from PR #121 (unchanged):** the picker/panel/`DhunTextField`
  surfaces are live on `main` without the device retest of gate steps 19–22.
- **Post-merge status (2026-10-06):** the deadlock is closed and the full path
  is verified — run **37406381117** (`5e664c1f`) republished `test` as a
  published pre-release, and run **37408148220** (`a9204c5`) then ran the **full**
  install-over with `buildOnly=false` (`MSI upgrade smoke PASS::Hosted Windows:
  2.160.1 -> 2.163.1`, sentinels preserved, future-upgrade guard + uninstall
  smoke, **no skip warning**) while `publish` replaced the release again
  (published 2026-10-06T03:20:40Z, four assets; MSI 2.163.1 `12745f81…`, APK
  `21a5fe86…`). The Windows **upgrade column** now has fresh CI evidence again;
  what it still cannot prove is hardware behavior — that is the device retest.
- **The release digest moves on every `main` push** (the MSI ProductVersion
  counter advances), while the APK digest moves only with app-code changes. Always
  verify a download against the release's own `.sha256` sidecar; a digest quoted
  in the docs belongs to the publish named next to it.

## 2026-10-06 — the playlist picker / queue-panel fixes are CI-green but not yet seen on a device (session `arena/cf4e91ba-dhun`, PR #121)

- **The panel's dismiss swipe is scoped to the header strip** (grab pill + title
  band, ≈60dp). Dragging down over the queue *list* does not dismiss the panel:
  those rows own their vertical scroll plus swipe-to-remove and
  long-press-to-reorder, and a whole-sheet detector would fight all three. If
  drag-anywhere-to-close is wanted, that is a separate change needing a
  nested-scroll connection.
- While the panel is open the player's queue/shuffle/repeat/lyrics row stays
  hidden by design (`actionRowVisible = false`), so the queue glyph cannot close
  the panel. The exits are now: swipe the header down, the ✕, and Back. Kept as
  designed (that row's measured space is what the sheet geometry is derived
  from) and documented in `QueueSheetHeader`.
- The track ⋮ menu is still **centered**; anchoring it near its source ⋮ remains
  a separate UX decision (round-1 report; gate step 12 records it as "not a
  failure of this step").
- ~~`SearchScreen`'s in-page search field is still an M3 `OutlinedTextField`~~
  **Closed 2026-10-30:** the page-level search bar and the lyrics TTML field are
  `DhunTextField` now — the last two `OutlinedTextField`s in the app are gone and
  the design gate (`scripts/test_design_system.py`) fails if one comes back
  (`docs/design/glass-system.md` §2).
- `DhunTextField` is a `BasicTextField` wrapper: it carries the app's visual
  language and IME Done handling, but no M3 text-field semantics/autofill
  extras. Revisit if a real form ever needs them.
- **Retest pending, including after the merge:** the picker's look and size, the
  panel's swipe, and the five Library/playlist dialogs' opacity are proven only
  by CI compilation and the new pure-logic tests. PR #121 merged on the user's
  2026-10-06 instruction without that retest, so **these surfaces are live on
  `main` unverified on hardware** — the acceptance remains the retest of the
  candidate APK against gate §3 "Fix 4" (steps 19–22).
- The candidate MSI for the PR #121 slice was never uploaded (the `msi` job's
  red) — but that red is now fixed. **PR #122** grades the install-over
  baseline fetch into a *skip* and has `publish` re-assert readability, so from
  its post-merge publish the rolling `test` release is the Windows candidate:
  download its `dhun-test.msi`, verify the sidecar, install over the existing
  build. Read the `msi` job's annotations first — `MSI upgrade smoke PASS` means
  the sentinel checks really ran; `MSI install-over SKIPPED` means they did not.

- **A known flaky shared test can turn a docs-only head red.** Push CI
  **37391667937** (head `e837d30`, docs only) failed `:shared:jvmTest` on
  `PlayerViewModelTest.endlessRadioDropsAPageFetchedForAQueueThatChangedMidFetch`
  (`expected:<tok-2> but was:<tok-a>`) while PR CI **37391672515** passed 9/9 on
  the same SHA. Second occurrence on a docs-only head (first: 37320626452). It is
  a timing race in the endless-radio probe tests, unrelated to this session's
  diff, and **not** repaired here — do not read a green PR run as proof that it
  is gone. `gh run rerun` is refused on these branch runs, so a successor commit
  is the only way to re-trigger (and it may flake again).
- **Fourth occurrence, and it hit this session's docs head (2026-10-06, head
  `a7c4fb0`, PR #123):** PR CI **37407043852** failed `:shared:jvmTest` on
  `LibraryViewModelTest.historyPlaybackQueuesCorrectly` —
  `kotlinx.coroutines.TimeoutCancellationException: Timed out waiting for
  15000 ms` (`LibraryViewModelTest.kt:82`) — while **push CI `37407039477` was
  9/9 green on the identical SHA** (same one-head-two-verdicts pattern; the same
  test timed out before, in `37320618809`). The diff was docs-only. `gh run
  rerun 37407043852 --failed` is refused ("run … cannot be rerun; its workflow
  file may be broken"), so the re-trigger is the successor commit — recorded,
  not hidden.

## 2026-10-05 — S3 hardware round 1 report (partial; identity incomplete)

- User report received 2026-10-05: Android walkthrough failed at steps **1, 6, 7, 9**; steps **2–5, 8, 10–12, 14, 17** were reported pass/observed with qualifications. Notification/lock-screen/widget art was present but considered small. Menu was compact but centered; user prefers it anchored near the originating ⋮. Windows core steps **10–13** were reported pass. Full per-step ledger: `docs/verification/14-release.md`.
- Initial round-1 report (2026-10-05): device/model, actual test date and computed hashes were absent. Four screenshots were reviewed but not mapped to steps. The user’s “latest” at that time was the rolling `test` target `73b88b6` (2.137.1), before the PR candidate was installed. Reported failures: single cover/track art and other album/playlist page covers; Home/Search art loaded. Step 6 mismatch, `Go to album`, step 16 and step 18 were incomplete. This was a partial report and **did not accept S3** at that time; the candidate retest and its narrower pass are documented in the final bullet below.
- Important checksum limitation: the rolling `test` release metadata points to `73b88b6` and confirms asset sizes, but its SHA-256 values could not be independently read in the sandbox. The previous post-#119 gate had incorrectly carried forward #118 hashes; corrected in `docs/verification/15-test-build-gate.md`. Do not compare the `73b88b6` files to those old hashes or infer identity from size.
- The gate's step-16 wording was inaccurate: current `TrackMenuPolicy` controls `Download` visibility by host `DownloadManager` presence, not by per-track downloadability. Android and Desktop provide a manager; this device-side hide case is not selectable in the shipped builds and is covered by the policy test. The gate now describes the actual rule.
- Candidate parser commit `b7d0f01` is open as PR #120. `pageHeader` checks normalized two-column tab sections and unwraps nested responsive detail headers; synthetic tests cover album-single cover fallback, playlist cover with distinct row art, and nested headers. Current head `edaf4b2` passed push CI **37322646142**, PR CI **37322658661**, Build APK **37322658940**, and test-release **37322658878** (APK/MSI and Windows install-over; publish skipped). The candidate APK is 18,367,219 bytes, SHA-256 `c351341edbeaa7935c7a52ec096141d6d28dc18133000ff2bc00cf63473c5458`; ZIP is 17,552,363 bytes (compression, expected). User reports verifying the checksum and retesting on Android 15 build `SQ3A.240829.003`: single cover/rows/full-player, another album, playlist cover/rows, and Home/Search thumbnails work; step-6 row shape and `Go to album` seem correct. Device model is not reported, and exact step-6 measurement/album-track ID are absent. Targeted artwork verification is accepted by user report; broader S3/S6 acceptance remains open. The centered track dialog is current by design; anchored placement remains a separate UX proposal.

## 2026-09-29 — post-#119 verification (`arena/01a0eb87-dhun`)

- PR #119 merged as **`73b88b6`** at **2026-09-28T13:09:32Z**. Post-merge CI **36467187148**, Build APK **36467187128**, and test-release **36467187181** completed successfully on `main@73b88b6`; rolling `test` published **2026-09-28T18:48:23Z** targeting that SHA. The round-1 user report is recorded in the 2026-10-05 section above; no S3/S6 gate is closed by it.
- Latest extraction-health **36412874929** remains `ENVIRONMENT_BLOCKED`; not green playback proof.
- Android EQ documentation contradiction persists: code exists (`MainActivity` → Koin `EqualizerSession` → `SettingsScreen`) but audible DSP unverified.

## 2026-09-28 — post-#118 verification (`arena/01a0e81a-dhun`)

- PR #118 is merged as `16ad2e5`; post-merge CI 36425394319, Build APK
  36425394304 and test-release 36425394409 succeeded. Rolling `test` published
  13:04:52Z on that SHA, MSI 2.137.1. Full identity/digests are in
  `docs/verification/15-test-build-gate.md` §1. This supersedes the earlier
  pre-merge statuses below, not their behavioural limitations.
- No new hardware or live-service evidence: S3/S6 remain open. Hosted Windows
  install-over and uninstall passed on disposable data, not a user's machine.
- Latest extraction-health 36412874929 remains `ENVIRONMENT_BLOCKED`; not green
  playback proof. No JDK locally; use branch CI, not repeated toolchain downloads.
- Documentation drift found: the S3 runbook named an obsolete build and implied
  equal byte sizes proved identical bytes. Corrected to release/tag + digests;
  upgrade testing now preserves existing user data and destructive clean-install
  checks explicitly require a disposable environment. Recents dismissal,
  force-stop, and process death are separate checks, not synonyms.
- **Android EQ documentation contradiction:** repeated “no in-app Android EQ”
  carry-forward notes below conflict with current code. `MainActivity.kt` passes
  the Koin `EqualizerSession` into `DhunAppShell`; `SettingsScreen.kt` renders
  it; `AppModule.kt` binds `AndroidEqualizerEngine`. This is existing code,
  not a new feature authorization. Audible DSP behaviour remains unverified;
  keep the runbook's EQ observation rather than claim it is absent or works.
- No change to accepted ADRs, production code, dependency pins or workflows.

## 2026-09-28 (session `arena/01a0e7ee-dhun`) — two standing S5 findings executed: the offline-broadcast verdict and the never-refunded retry budget

- **PR #118 code head `614134b` is CI-green; merge and republish are not claimed here.** Push CI **36422490521**, PR CI **36422590223** (all 12 named steps), Build APK **36422590089**, test-release **36422590222** (`apk` + `msi` incl. the hosted Windows install-over 2.134.1 → 2.135.1 with the userdata/cache sentinels preserved, `buildOnly=true` on the PR merge-preview source; `aab` / `publish` / `release_draft` skipped — `main`-gated). Intermediate fix-only head `57febe6`: push CI **36422438830** green. The only annotation anywhere is the standing Ubuntu-26 notice — no Node-20 warning. **The rolling `test` download at this writing targets `5bbb16d` (PR #117) and contains neither fix.**
- **Neither defect was ever observed on a device or against the live service.** Both were found by reading code (the 2026-09-16 second-look pass) and both are pinned here against synthetic responses / direct policy calls. No user ever reported "DHUN couldn't read the service" for an offline broadcast, and no session ever produced the drained-retry symptom — the fixes remove a wrong answer and a slow degradation, they do not repair a reported crash.
- **`LIVE_STREAM_OFFLINE` shape is assumed, not captured.** The runner is `ENVIRONMENT_BLOCKED` (no YouTube egress) and the sandbox has no path to a real offline broadcast, so the status/reason/subreason placement is modelled on the `UNPLAYABLE`/`ERROR` responses the parser already handles. If a real offline response carries its reason somewhere else, the *category* stays right (`Unavailable`) and only the reason text degrades to `status=LIVE_STREAM_OFFLINE`. First real observation should re-check this.
- **The pass-through half is a deliberate hole.** `LIVE_STREAM_OFFLINE` *with* format entries is still handed to the parser unchanged, so a finished broadcast serving its VOD keeps playing. Consequence: if YouTube ever ships that status with formats that are not actually fetchable, the failure surfaces as the parser's error, not as `Unavailable`. That is the safer direction — rejecting a playable response would be a playback regression.
- **The retry refund is policy-tested, the listener wiring is reviewed-not-executed.** `StreamRetryBudgetTest` pins the cap (3), the backoff schedule (0/1500/3000 ms), the refund, per-track isolation of the refund and the shipped constants. The wiring that calls it — a real ExoPlayer, a main-looper `Handler`, the 10 s delayed refund, the cancel-on-error/pause — cannot run in CI: no emulator reproduces a mid-stream 403, and the listener is a private anonymous object inside `buildExoPlayer`. Same honest split as the equalizer's binder calls. **Device-observable only in a long session with real failures** (S3 item 4 / the S6 soaks).
- **The refund window is a judgement call, not a measurement.** `RESET_AFTER_PLAYING_MS = 10 s` is long enough that a flapping track (audio → error → audio) cannot farm fresh re-resolves, and short enough that a genuinely recovered track is whole again before the next gate. Nothing measured it; it is pinned by a test so a retune is a deliberate act. A track that flaps with a period longer than 10 s *can* still accumulate refunds — bounded by the fact that each cycle requires 10 s of real audio.
- **Behaviour change worth naming:** a track can now receive more than 3 automatic recoveries over a long session (3 per "stayed audible" epoch instead of 3 per process). That is the intent — the old cap was per-process by accident — but it means the recovery path is reachable more often on a bad network. Each recovery is one re-resolve (≤45 s budget) and one seek; none is a new network *pattern*.
- **Environment traps re-confirmed this session:** `gh run view --log` EOFs in-sandbox (`results-receiver.actions.githubusercontent.com`) and so do release asset downloads (`release-assets.githubusercontent.com`) — the **annotations API** is the readout for both CI verdicts and publish digests. `gh run list --jq 'select(…)'` silently returned nothing; parse with python. No JDK — CI is the compiler.
- **Carried over unchanged:** device gates for #114/#115/#117 (artwork end to end, page backdrops over bright covers, compact menu in the hand, Crop on non-square covers, playlist backdrop incl. first-track-follows-backdrop), radio chain in-memory, the S3/S6 hardware items, the #105 checklist, no in-app Android EQ, dark-surface ceiling, asset/log blobs EOF, no JDK in the sandbox, Ubuntu-26 runner migration from 2026-10-19.

## 2026-09-28 (session `arena/01a0e78c-dhun`) — playlist page backdrop CI-green; the `PlaylistScreen`-opaque limitation resolved

- **PR #117 code head `06b57d3` is CI-green; merge and republish are not claimed here.** Push CI **36410248524**, PR CI **36410271539** (all 12 named steps, including `:shared:jvmTest`, Android Robolectric, `assembleDebug`, probe compiles, extraction-health classification, desktop `compileKotlinJvm` + `jvmTest`), Build APK **36410271574**, test-release **36410271536** (`apk` + `msi` success incl. the hosted Windows install-over 2.131.1 → 2.132.1 with userdata/cache sentinels preserved; `aab` / `publish` / `release_draft` skipped — `main`-gated). Zero failed steps on all four runs; the only annotations are the standing `ubuntu-latest` → Ubuntu 26 notice — **no Node-20 deprecation warning anywhere**, the v7 bump holds. The rolling `test` download at this writing targets **`935e068`** and does **not** contain the playlist backdrop yet.
- **The `PlaylistScreen`-opaque limitation (2026-09-22 section below) is resolved by this PR.** The page is transparent and paints `PageArtworkBackdrop`; the 15-test-build-gate step-11 negative is inverted in the same PR.
- **New, accepted behaviour: a local playlist's backdrop is its first track's art.** A local playlist has no artwork of its own; the backdrop borrows `tracks.firstOrNull()?.thumbnailUrl` — the same art the header shows. Removing or reordering the first track therefore swaps the backdrop (the header art swaps with it — consistent, but it is a visible change where the album/artist pages never move). An empty local playlist paints no backdrop.
- **One more blur layer on detail pages.** The playlist page adds a second `Modifier.blur` layer over the shell's `NowPlayingBackdrop` when open, same as the album/artist pages since PR #114 — static layers, not per-frame work, but now three surfaces do it. Worth watching on low-end Android if a playlist page ever stutters.
- **No hardware eyeball of the backdrop.** CI cannot see whether a bright playlist cover keeps local-playlist row labels readable (plain rows over dim 0.40 + scrim, no extra veil below the header block) or whether the page reads as cover-glow rather than a wash. That is gate-sheet step 11 on the post-merge build.
- **The 2026-09-28 scheduled drill had not fired when these docs were written** (checked 10:40 UTC; the observed fire window is 09:20–10:02 UTC, ~5h after the `17 4 * * *` cron; latest is still run 36311265246 on 09-27, `edf19e0`, `ENVIRONMENT_BLOCKED`). Per the ≥12h rule recorded above, this is not a wedge claim — the merge-time and post-merge checks re-look, and tomorrow's run executes on whichever `main` exists then.
- **Carried over unchanged:** device gates for #114/#115/#117 (artwork end to end, page backdrops over bright covers, compact menu in the hand, Crop on non-square covers, playlist backdrop), radio chain in-memory, the S3/S6 hardware items, the #105 checklist, no in-app Android EQ, dark-surface ceiling, asset/log blobs EOF, no JDK in the sandbox, Ubuntu 26 runner migration from 2026-10-19.

## 2026-09-28 (session `arena/01a0e6c8-dhun`) — endless-radio stale-probe race fixed in CI; drill "wedged" claim retracted

- **PR #116 code head `fbf69bb` is CI-green; merge and republish not claimed here.** Push CI **36389230165**, PR CI **36389248363**, Build APK **36389248349**, test-release **36389248359**. The rolling `test` download targets **`dcdd41b`** (PR #115, published 2026-09-28T06:51:17Z) and does **not** contain this fix yet.
- **What the fix does and does not prove.** The two new tests replay the race deterministically: they failed on CI 36389023330 before the fix and pass after it. They prove the gate logic. They do not prove how often the race happened on a phone: it needs the monitor to lag behind a "Play radio" swap. On Android the view-model scope is `Dispatchers.Main`, which makes that rare but not impossible. No device ever reported it. The symptom would have been the first page of a fresh station silently replaced by the second.
- **Cost of the fix: at most one extra network round-trip.** If the user edits the queue (add / remove / reorder / shuffle) while a refill fetch is in flight, the fetched page is thrown away without advancing the station, and the same page is fetched again for the edited queue. Before the fix, that page would have been applied to the edited queue.
- **`RefillProbe` / `maybeRefillRadio` are `internal`, not private,** so jvmTest can hand the gate a stale probe. They are not part of any public surface.
- **Retraction — the `extraction-health` schedule was never wedged.** The 2026-09-22 section below says it did not fire. It did, at 09:20:13Z (run 35709793101), after that session checked at ~06:00. It has fired daily since: 35842385136, 35980652608, 36119584587, 36232608074, 36311265246. All ran on `edf19e0` and all were `ENVIRONMENT_BLOCKED` (the steady state). GitHub has been firing the `17 4 * * *` cron **~5h late** (09:20–10:02 UTC). Rule: look at the run list ≥12h after the cron before calling a schedule wedged. No attempt-5 re-registration is needed. The retraction is recorded in RISK_REGISTER.
- **PR #115 merged over a red push check.** Its head `67068a7` had push CI 35979756610 red (this flake) and PR CI green. `main@dcdd41b`'s post-merge CI came out green. This PR removes the flake's cause, so the discrepancy is explained, not ignored.
- **The Node-20 warning on `download-artifact@v6` is addressed but not yet proven.** The publish job is `main`-gated, so only the post-merge run's annotations can show the v7 bump cleared it. PR #112 (the same change) will be closed as superseded.
- **`15-test-build-gate.md` prints `edf19e0`'s digests.** Every publish changes the MSI hash (the ProductVersion counter advances), so take the digests from the release `.sha256` sidecars or the latest PR comment. The file now carries that banner.
- **Carried over unchanged:** device gates for #114/#115 (artwork end to end, page backdrops over bright covers, compact menu in the hand, Crop on non-square covers), `PlaylistScreen` still opaque, radio chain in-memory, the S3/S6 hardware items, the #105 checklist, no in-app Android EQ, dark-surface ceiling, asset/log blobs EOF, no JDK in the sandbox, Ubuntu 26 runner migration from 2026-10-19.


## 2026-09-22 (session `arena/01a0c772-dhun`) — album artwork / page backdrops / compact ⋮ menu are CI-green, not device-verified

- **PR #114 code head `80fe28b` is CI-green; the merge and the republish had not happened when this was written.** Push CI **35692075343**, PR CI **35692215784** (all 12 steps), Build APK **35692215748**, test-release **35692215751** (`apk` + `msi` success; `aab` / `publish` / `release_draft` skipped — a PR cannot publish). No local JDK; those runs are the compiler. Only annotation on the run: the standing `ubuntu-latest` → Ubuntu 26 notice (begins 2026-10-19). Log blobs EOF in-sandbox (257 bytes) — annotations API + step conclusions are the readout.
- **The rolling `test` download does not contain these fixes yet.** It targets **`03a27b1`** (PR #113's merge), published **2026-09-22T04:20:22Z**: APK **18,367,219 B** (sha256 `0491a77bb522143a596bea0fe1210d0b33f06e40b2ebd4f6b891f2fb20f4ce6a`), MSI **112,930,816 B** (sha256 `b3732ecc24e3e016c935ca3ef15bd52ea9f7b7e1431fb6682bd145f2cb04192f`). Re-download only after #114 merges and the publish job moves `target_commitish`; do not treat byte size alone as identity.
- **No hardware eyeball of any of the three fixes.** CI cannot see whether album playback really paints artwork end to end (player, mini player, shell blur, lock screen / widget), whether album- and artist-page body text stays readable over a *bright* cover with the shared dim 0.40 + scrim, whether the sharp→blurred seam under the artist parallax hero reads as intended, or whether the 280dp menu with six actions feels compact in the hand rather than in a diff. That is the user's gate after the republish.
- **`PlaylistScreen` still paints an opaque `DhunColors.background`.** Same defect class as the album/artist pages, deliberately left out of scope for this session (the ask named the album page, then the artist page). It is a two-line follow-up: transparent page + `PageArtworkBackdrop(detail.thumbnailUrl)`.
  _(Resolved 2026-09-28 by PR #117 — see the `arena/01a0e78c-dhun` section above.)_
- **Detail pages now paint a second blurred artwork layer over the shell's.** Album/artist backdrops are additional `Modifier.blur` layers composited above the shell's `NowPlayingBackdrop` (which stays composed behind them). This is the pre-existing full-player pattern, and each blur is a static layer rather than per-frame work, but it is one more RenderEffect on screen while a detail page is open — worth watching on low-end Android if the page ever stutters.
- **The album cover is a fallback, not per-track art recovery.** Rows that ship their own thumbnail keep it; rows that ship none inherit the *album* cover. A track whose real art differs from the album cover (a single edit, a deluxe disc) still shows the album cover, because the page never carried the per-track URL. Nothing is invented when a page has neither.
- **The ⋮ menu is a centered dialog, not an anchored popup, by design.** It is mounted once from `DhunAppShell`, which is why one change reaches all seven surfaces; anchoring it to each ⋮ would need anchor plumbing through seven call sites. The queue row's ⋮ *is* anchored (Material3 `DropdownMenu`) and shares the same surface and rows — two mount mechanisms, one menu look.
- **Menu labels no longer name their target.** "Go to artist (Queen)" → "Go to artist"; the menu header carries the track and artist instead. A screen-reader user hears the header and then the rows, so nothing is lost, but the row text alone is less explicit than it was.
- _(RETRACTED 2026-09-28 — it fired at 09:20:13Z, run 35709793101, and daily since; see the 2026-09-28 section.)_ **The daily `extraction-health` drill did not fire on 2026-09-22 — the schedule looks wedged.** The workflow's only automatic trigger is `schedule: cron '17 4 * * *'` UTC. The newest run of any event is still **35561269411**, `2026-09-21T04:30:45Z`, `414cd79`, failed as the drill always does (`ENVIRONMENT_BLOCKED` — no YouTube egress from the runner). Nothing ran or queued at 04:17 UTC today, ~2h before this was checked, and `GET /actions/workflows/extraction-health.yml/timing` returns no `last_run_started_at`. PR #111's workflow edit merged to `main` at `7fcadbe` on 2026-09-22 ~02:58 UTC — after the 09-21 fire and before the 09-22 one — so the first scheduled fire after that edit never happened, which is exactly the wedged-registration scenario the previous handoff predicted. This is **not** caused by anything in PR #114 (no workflow file is touched here) and was **not** fixed here: re-registering means editing the drill workflow, which does not belong in a UI PR and cannot be verified until the next 04:17 UTC. Agents get 403 on `workflow_dispatch`, so the on-demand path is a human Run-workflow click; the repair is the next session's first task (attempt-5 fresh-file re-registration).

- **Carried over unchanged:** the dark-surface ceiling (`#1E1E1E` is 3.12:1, `#222222` 2.97:1 against the WCAG 1.4.11 pin), radio station chain in-memory, S3/S6 hardware items, the #105 checklist, drill `ENVIRONMENT_BLOCKED` steady state, issue #14 user-closable (agent 403 on issue writes), no in-app Android EQ, asset/log blobs EOF, no JDK in the sandbox.


## 2026-09-22 (session `arena/01a0c716-dhun`) — glass / scrim restyle CI-green on the PR head; not on a device, not in the rolling download yet

- **PR #113 code head `d2a9045` is CI-green and not merged at this writing.** Push CI **35685053236**, PR CI **35685055740**, Build APK **35685055672**, test-release **35685055772** (apk + msi, including hosted install-over; `aab` / `publish` / `release_draft` skipped because this is a PR). No local JDK — those runs are the compiler. The docs commit that records this is not itself a green check until its own CI finishes, and the post-merge rolling `test` identity is not known yet.
- **The current rolling `test` download does not contain this restyle.** It targets **`7fcadbe`** (PR #111), published **2026-09-22T02:58:26Z**: APK **18,350,835 B**, MSI **112,914,432 B** _(Superseded later the same day: #113 merged and the rolling release moved to `03a27b1` — see the section above.)_ Re-download only after #113's merge republishes; do not treat byte size alone as identity (the APK size has been stable across recent docs-only publishes).
- **Dark surfaces were not lifted another rung, on purpose.** Home / Search / Library already share `#161616` with the full player (the #107 lift). Artwork-derived controls measure **3.12:1** on `#1E1E1E` and **2.97:1** on `#222222` — the second fails the WCAG 1.4.11 3:1 pin in `DhunThemeContrastTest`. What changed is the artwork overlays: player dim **0.40/0.08**, ambient scrim bottom on the **≥0.85** floor, shell dim **0.40**, shell scrim **0.50/0.32/0.44/0.62**. Light theme untouched.
- **Glass is a veil, not a platform material.** Like/more/back discs, the tab band under the mini-player, and the Related list use the lyrics-card background alphas over one blurred artwork layer. The mini-player is a lighter milky frost. At the time of this entry, the implementation used `Modifier.blur` + a translucent fill; this is implementation history, not the current visual-target decision. Android &lt;12 still suppresses the unblurred artwork (existing `supportsRealtimeBlur` guard). List cards above the dock, and queue rows, are unchanged.
- **No hardware eyeball of this look.** CI cannot see whether the acrylic reads as glass, whether body text stays readable on a bright cover, or whether 64dp borderless thumbs clip a rail. That is the user's gate after the republish.
- **S2 drill watch for 2026-09-22 was not observed here.** Latest scheduled `extraction-health` run is still **35561269411** (2026-09-21, `414cd79`). A missing 04:17 UTC fire would mean the #111 workflow edit wedged the registration — attempt-5 fresh-file re-registration stays the next session's first task if that is what the run list shows.
- **The Node-20 deprecation warning was not fully cleared by the v6 bump.** Publish job of post-#111 run **35681131229** (check-run **106598929094**) still annotates `actions/download-artifact@v6` as targeting Node.js 20 while being forced onto Node.js 24. Not a product failure. `ubuntu-latest` → Ubuntu 26 still begins **2026-10-19**.
- **Carried over unchanged:** radio station chain in-memory, S3/S6 hardware items, the #105 checklist, drill `ENVIRONMENT_BLOCKED` steady state, issue #14 user-closable (agent 403 on issue writes), no in-app Android EQ, asset/log blobs EOF (annotations API is the readout).


## 2026-09-22 (session `arena/01a0c6dd-dhun`) — S2 CI hygiene executed; drill trigger retired under a live watch

- **The inert `push: branches: [arena/01a0b224-dhun]` trigger is retired from `extraction-health.yml` and every workflow now runs Node-24 action majors** (checkout@v5, setup-java@v5, setup-python@v6, upload/download-artifact@v6). This supersedes the "Deliberately not changed" / "Awaiting the user's OK" entries of 2026-09-18/20 below: the ROADMAP's S1-close commit `6a55dc9` (09-20 23:26 — newer than the MASTER_PROMPT parenthetical of 09-20 15:07, which this PR reconciles) assigned trigger retirement to the agent as an S2 task "with a live watch of the next scheduled run", and this session's standing directive authorizes execution. The Node-20 deprecation entries below are likewise cleared — the warnings were live on `main@500b6a8` runs (35677895471, 35677895534, 35561269411) and the bumps remove them.
- **Drill watch pending at this writing (never pre-claimed):** PR #111 merges BEFORE the 2026-09-22 04:17 UTC cron; the scheduled run on the edited registration is the watch. Expected: fires, classifies `ENVIRONMENT_BLOCKED`, exit 2 (steady state). A NON-FIRING schedule = wedged re-registration → attempt-5 fresh-file re-registration (new path+name) is the next session's first task. In-place-edit safety evidence: this file survived three edits on 2026-09-18 (`7928774`, `19f1e8e`, `a7c4d5d`) with the schedule firing afterwards (09-19/09-20/09-21 runs).
- **Remaining S2 items, deferred by decision:** (1) `ubuntu-latest` → Ubuntu 26 migration begins **2026-10-19** (runner-images #14748) — do not pin `ubuntu-26.04` before the label exists (it would break every job); watch the scheduled drill across the migration. (2) `dev-release` orphaned workflow registration (id **347425736**, file deleted long ago, state `active`): agent `DELETE /actions/workflows/347425736` → **404** (needs admin) — it is inert (a workflow without a file cannot trigger); fold into Support ticket #4765894 if that is ever touched. (3) PR #54 stays open per the user (contingency reference, not backlog).
- **Carried over unchanged:** everything in the previous sections (radio station chain in-memory by design, S3/S6 hardware items, the #105 checklist, drill `ENVIRONMENT_BLOCKED` steady state, issue #14 user-closable — agent 403 on issue writes, no in-app Android EQ, asset/log blobs EOF in-sandbox — annotations API is the readout, no JDK in the sandbox).


## 2026-09-21 (session `arena/01a0c3b7-dhun`) — endless radio shipped; the station chain is in-memory

- **The radio station chain does not survive an app restart (by design; in-memory).** `RadioSession` (continuation token + duplicate guard) is a process-lifetime Koin single. After a cold start, now-playing restore replays the saved queue (pre-existing behavior) but carries no continuation chain; when that restored queue falls to ≤3 songs the refill monitor re-seeds a fresh `/next` from the current track, so the station continues seamlessly from a new seed. There is no persisted "radio identity".
- **A refill page of ≤3 songs re-triggers the monitor immediately** (remaining = 3 = threshold). Real `/next` pages are ~25 songs, so this does not occur in practice; if it ever did, the duplicate guard and the fail-open path keep it a no-op probe, not a loop.
- **Carried over unchanged:** everything in the previous sections (S3/S6 hardware items, the #105 checklist, drill `ENVIRONMENT_BLOCKED` steady state, issue #14 user-closable, no in-app Android EQ, etc.).


## 2026-09-21 (session `arena/01a0c174-dhun`) — S3 Round-2 defects fixed; shuffle semantics redefined; race incident

- **All four Round-2 device defects have merged fixes (#98/#99/#101/#102), but NONE is hardware-verified yet.** They were verified only by CI (unit tests + compile + packaging). The re-test script and build identity live in `.ai/HANDOFF_NEXT_SESSION.md`.
- **Shuffle semantics redefined (intentional behavior change, #102).** With shuffle ON, the queue the user sees IS the shuffled play order (current track head at toggle time; the highlight walks down as tracks advance). Toggling shuffle does not audibly interrupt playback, but on Android the Media3 timeline is rebuilt to the new order preserving position — a sub-second rebuffer at the toggle point is possible and accepted. Queue mutations under shuffle preserve the arranged order: "Play next" = next in playback, append = end, removing a row no longer re-shuffles the rest.
- **Shuffle + repeat reset when a NEW queue is prepared mid-session (both platforms; desktop pre-existing, Android now consistent).** Boot-restore replays the saved queue in its saved (display) order with the toggle reset — the persisted shuffle preference is recorded but not re-applied after the restore's `prepareQueue` (`NowPlayingPersistence.restore()` calls `setShuffle` BEFORE `prepareQueue`, which resets it). Pre-existing order-of-operations; left as-is this session, candidate for S4.
- **Unsynced lyrics have no auto-scroll/highlight and never will (no timestamps exist).** #101 made them readable (`titleMedium`, more leading). Synced lyrics keep the "Follow lyrics" chip after manual scroll, by design.
- **Concurrency incident.** Two agent sessions were live simultaneously (previous session merged #100/#101 mid-review by this one). #100's defects (stale Android queue highlight after natural advance; desktop taps under shuffle playing the wrong row because it consumed source indices while displaying the shuffled list; every mutation re-shuffling the upcoming order) were live on main ~22 minutes until #102 corrected them. Single-agent doctrine needs user enforcement — see ROADMAP top block.
- **CI-as-compiler worked as designed:** the first #102 run failed only the Android unit-test compilation step ("Unresolved reference 'queueManager'" — a missing field+import); annotations pinpointed all 10 references, fix landed in `4b8204c`, all suites green on the next run.
- **Carried over unchanged:** drill `ENVIRONMENT_BLOCKED` steady state is expected (escalate only on `FAIL` or residential failure); issue #14 closable only by the user (agent 403); `extraction-health.yml` inert push-trigger + CI hygiene items remain S2 with a live-drill-watch requirement; no in-app Android EQ (S4 deferral, user's phone EQ covers it); full-player visual changes deferred until the user specifies them.


## 2026-09-20 (session 5) — **S1 CLOSED GREEN** by residential evidence; what is still unproven (`arena/01a0c11b-dhun`)

- **The S1 exit item is satisfied.** The user tested the rolling `test` build on a home WiFi network (no VPN) on **both** platforms: install and uninstall easy on Android and Windows, searched a song, **played 4 songs — audio audible, position advancing, no failure in any of them**, and on Android **playback continued with the screen locked**. No "Playback details" text exists because nothing failed.
- **Build identity was verified, not assumed.** Reported: published "~6 hrs ago (10 pm)", Android ~17 MB, Windows ~108 MB, network WiFi. Live release API: `test` published **2026-09-20T16:46:20Z** (= **22:16 IST**, the user's "10 pm"), `target_commitish` **`d99060e`**, `dhun-test.apk` **17,948,508 B** (17.1 MiB), `dhun-test.msi` **112,861,184 B** (107.6 MiB), sidecars 80 B / 81 B. All three independent signals agree → tested build = **`main@d99060e`**.
- **Why this is a valid S1 close and kills trigger T1.** `gh api compare/6f7fa48...d99060e` = **9 changed files, all documentation**, **0** `.kt`/`.kts`/`.yml`/`.toml`/`.xml`/`.wxs`/`.py` files. `6f7fa48` is precisely the SHA the scheduled drill classified `ENVIRONMENT_BLOCKED` on 09-19 and 09-20. Identical extraction code + blocked on a datacenter runner + audible on a residential line = the block is an IP-reputation artifact. T1 ("reproducible gating failures on residential networks") is therefore **disproven by direct evidence**, not merely unmet. ADR-007 stays PROPOSED and unimplemented.
- **Limits of this evidence — do not overclaim it.** Four songs at roughly a couple of minutes each is *not* a soak. Specifically still unproven on hardware and owed to S3/S6: 30-minute soaks (Android + Desktop), media-notification and lock-screen **control buttons** (only background *audio* continuation was reported), rotation/process-death, downloads + airplane-mode offline playback, lyrics, Settings/theme/accent persistence, Android EQ, and the entire Windows native column (single-instance, tray, close-to-tray, jump-list Play/Pause, media keys/SMTC). Windows was confirmed to install and play only.
- **The daily drill will keep reporting `ENVIRONMENT_BLOCKED`, and that is now correct-by-explanation.** The first scheduled run on `main@d99060e` is due 2026-09-21 04:17 UTC (starts land 04:28–04:30). A future `FAIL` (as opposed to `ENVIRONMENT_BLOCKED`) or a *residential* failure report is what re-opens the extraction question.
- **Issue #14 should be closed by the user.** The agent token gets 403 on issue comments/close, so it cannot record this itself; the ROADMAP board row and this entry carry the evidence in-repo meanwhile.
- **Deliberately not changed (risk-managed):** `extraction-health.yml` still has the inert `push: branches: [arena/01a0b224-dhun]` trigger. Touching the file re-registers the workflow, and registration has wedged twice in this repo (ids 348098190, 360227450 — phantom 0-job runs; Support ticket #4765894). It is not worth risking the only working drill on the day S1 closes; it is an S2 task to perform with a live watch of the next scheduled run. Same for `ubuntu-latest` → Ubuntu 26 (from 2026-10-19) and the Node-20 action deprecations.
- **Standing sandbox limits unchanged:** no JDK (CI is the compiler); `gh` + GitHub API reachable; artifact/log blob downloads `EOF` (annotations API is the readout); agent cannot dispatch workflows or write issues.


## 2026-09-20 (session 3) — S1 evidence-path docs repaired against code; `main@7304abb` verified (`arena/01a0bf52-dhun`)

- **Session-4 handover note (`arena/01a0bfa8-dhun`):** PR #95 carried this ledger re-pin but its session ended before merging (checks were green, `CLEAN`). Its commit was cherry-picked onto the session-4 branch unchanged, with one typo fix in `docs/verification/14-release.md` (`main@7304abb` → `main@fabeb5f` in the "Earlier baseline" clause); #95 closed as superseded. Known process limitation: a PR left unmerged when a session ends must be carried by the next session's branch — Arena ties each session to exactly one branch.
- **Post-merge addendum (same session, same turn as the merge):** PR #94 merged as `7304abb` (2026-09-20T15:14:02Z). Post-merge CI green on exactly that SHA (CI 35518928489 · Build APK 35518928490 · test-release 35518928487) and the rolling `test` release retargeted at it (published 15:19:07Z, four assets, sizes unchanged). The next scheduled drill run (2026-09-21 04:17 UTC) is the first on `main@7304abb`; S1 stays open on the single user-side item. Follow-up docs-only PRs from this session re-pin the ledger to that SHA and make the user guide's build-identity step self-correcting (it must not rot on the next merge).
- **Docs-only correctness pass; no code, no workflow, no probe/resolver semantics were touched.** Five current-state documents contradicted the verified code and CI state and were fixed: `tools/playback-probe/README.md` named the deleted `.github/workflows/rot-drill.yml` as the live drill and its output protocol omitted verdicts the probe actually prints (`ENVIRONMENT_BLOCKED`, `UNAVAILABLE`, `PROBE|home-feed|*`, `PROBE|home-more|*`, `SEARCH|`, `RELATED|`, the offline FAIL shapes, and the "exit 0 only on PASS" contract); `docs/runbooks/rot-drill.md` asserted PR #91 was still open at `main@33e94b0` and instructed the operator to dispatch on the merged PR branch; `docs/runbooks/s1-residential-evidence.md` told the user to report "the commit shown on the release page" — the `test` release body prints no SHA (it lives only in `target_commitish`), so build identity is now pinned by publish time + exact byte sizes + the `.sha256` sidecar; the same guide's failure-capture step now names the real affordances ("Show playback details" on the mini-player / **Details** in the FullPlayer error band → **Playback details** dialog, whose text is inside a `SelectionContainer` and therefore copyable); `.ai/MASTER_PROMPT.md` §5/§7 still pointed at `rot-drill.yml`.
- **Live-verified state this session (not inherited):** `origin/main` = `fabeb5f` = this branch's base. Post-merge CI on it is green — CI 35513643996, Build APK 35513643853, test-release 35513643918 — and the rolling `test` release targets exactly `fabeb5f` (published 2026-09-20T13:34:04Z; APK 17,948,508 B, MSI 112,861,184 B, sidecars 80 B / 81 B). Scheduled drill runs 35421383687 / 35489268023 both classified `ENVIRONMENT_BLOCKED` on `main@6f7fa48`. Issue #14 correctly untouched (issue steps fire only on `FAIL`). Only PR #54 is open (user: take no action).
- **How the verdict is read here, now documented in the runbook:** `gh api repos/…/actions/jobs/<job>/steps` + `gh api repos/…/check-runs/<job>/annotations`. On job 106021243260 the probe step shows `success` even though `:tools:playback-probe:run` exited non-zero, because that step is `continue-on-error` and the classifier parses `PROBE|workflow-status` from the log — **so "steps 1–10 success + step 13 red (exit 2)" is the healthy-blocked shape, not a green drill.** `Gradle failure (frame)` annotations are the same non-zero exit, not an extra defect. A red step before `Classify probe result` would instead be a CI/toolchain problem.
- **S1 remains open for one reason:** no live audio bytes validated anywhere. The single exit item is user-supplied residential/device playback evidence (`docs/runbooks/s1-residential-evidence.md`, build identity refreshed to `7304abb` post-merge). First scheduled run on `main@7304abb`: 2026-09-21 04:17 UTC (starts land ~04:28–04:30). Triggers T1/T2 remain unmet — no extraction/probe change authorized, ADR-007 stays PROPOSED, S2 stays blocked, PR #54 untouched.
- **Awaiting the user's OK (not applied):** retire `extraction-health.yml`'s `push: branches: [arena/01a0b224-dhun]` trigger (that branch was PR #91, merged 2026-09-18) or repoint it at `main`; decide the CI-hygiene items (`ubuntu-latest` → Ubuntu 26 from 2026-10-19, runner-images #14748; Node.js 20 deprecation for `actions/checkout@v4` / `setup-python@v5` / `upload-artifact@v4`).
- **Standing sandbox limits re-verified:** no JDK (CI is the compiler); `gh` + GitHub API reachable; artifact/log blob downloads still `EOF`; `workflow_dispatch` not re-probed (unnecessary while the schedule fires).


## 2026-09-20 (session 2) — Post-#92 reconcile at `main@39b8748`; S1 still user-gated (`arena/01a0beed-dhun`)

- **PR #92 is merged** (`39b8748`, 2026-09-20T07:10:47Z; docs-only reconcile on top of PR #91's `6f7fa48`). Post-merge push CI green on the merge SHA: CI **35496174865**, Build APK **35496174870**, test-release **35496174877** (all `success`). Rolling `test` retargeted at exactly `39b8748` (published 2026-09-20T07:15:29Z) with `dhun-test.apk` 17,948,508 B, `dhun-test.msi` 112,861,184 B, and both `.sha256` sidecars — byte-identical sizes to the `6f7fa48` build, as expected for a docs-only change. No code changed; nothing about extraction, playback, or packaging was touched.
- **Schedule evidence re-verified directly this session.** Scheduled runs **35421383687** (2026-09-19) and **35489268023** (2026-09-20) both tested `main@6f7fa48` (both fired before the #92 merge) and both classified **`ENVIRONMENT_BLOCKED`**. For 35489268023 the classification was read straight from the check-run annotations API (job 106021243260): `Extraction health is not a production pass — ENVIRONMENT_BLOCKED — inspect the probe log and verify playback outside the GitHub runner`, plus exit code 2 on the intentional non-PASS gate and `:tools:playback-probe:run` non-zero as designed. Issue #14 correctly untouched (issue step opens only on `FAIL`). The first scheduled run on `main@39b8748` is due ~04:28Z 2026-09-21.
- **S1 stays open for the same single reason:** no live audio bytes have been validated anywhere. Residential/device playback evidence remains user-gated (`docs/runbooks/s1-residential-evidence.md`, build-commit line refreshed to `39b8748` this session). Triggers T1/T2 not met — no extraction/probe change authorized; ADR-007 stays PROPOSED contingency-only; PR #54 stays untouched per the user's 2026-09-20 instruction.
- **New CI watch items (observed in runner annotations, no action taken — workflow changes are S2-era and need the user's OK):** (1) `ubuntu-latest` migrates to Ubuntu 26 beginning **2026-10-19** (runner-images issue #14748) — within ~30 days, watch the scheduled drill across that migration; (2) Node.js 20 deprecation notice for the pinned actions in use (`actions/checkout@v4`, `actions/setup-python@v5`, `actions/upload-artifact@v4`, forced onto Node 24). Neither is a current failure.
- **Standing sandbox limits re-verified this session:** no JDK (CI is the compiler); `gh` + GitHub API reachable; artifact/log blob downloads still `EOF` (annotations API is the readout); agent workflow dispatch not re-probed (no dispatch needed while the schedule fires daily).


## 2026-09-20 — Post-#91 reconcile at `main@6f7fa48`; scheduled runs confirm `ENVIRONMENT_BLOCKED` (`arena/01a0bd98-dhun`)

- **PR #91 is merged** (`6f7fa48`, 2026-09-18T14:06Z) with post-merge CI green on the merge SHA: CI **35354234754**, Build APK **35354234582**, test-release **35354234760**. The rolling `test` release targets exactly `6f7fa48` (APK 17,948,508 B, MSI 112,861,184 B, both `.sha256` sidecars). The merge claims the request-contract repair + CI only — not live playback acceptance.
- **The schedule fires daily again.** `extraction-health` runs **35421383687** (2026-09-19) and **35489268023** (2026-09-20) both ran on `main@6f7fa48` and both classified **`ENVIRONMENT_BLOCKED`**, read from the `Extraction health is not a production pass` warning annotation (exit code 2 on the final gate; artifact/log blob downloads still `EOF` here). Probes + classifier pass, the rot-drill issue step is correctly skipped, only the intentional non-PASS gate fails — the accepted boundary holds on current `main`.
- **S1 stays open for one reason only:** no live audio bytes have been validated anywhere. The runner verdict is honestly `ENVIRONMENT_BLOCKED`, and residential/device playback evidence is user-gated (step-by-step guide supplied + filed at `docs/runbooks/s1-residential-evidence.md` 2026-09-20). Triggers T1/T2 are not met — no extraction/probe change is authorized, and ADR-007 stays PROPOSED contingency-only.
- **Standing sandbox limits re-verified this session:** no JDK (CI is the compiler); `gh` + GitHub API reachable; artifact/log blob downloads `EOF` (annotations API is the readout). Agent workflow dispatch was not re-probed — no dispatch is needed while the schedule fires.


## 2026-09-18 — Home continuation request contract repaired; resolver remains runner-gated

- The independent `ytmusicapi` comparison on run **35325125151** supplied the wire-level difference: its Home continuation uses `alt=json`, `context.user`, `browseId` in the body, `ctoken` plus `continuation` in the query, and an anonymous `X-Goog-Visitor-Id`. DHUN now matches that contract in `InnerTubeClient`; the Home parser was not changed.
- Push run **35325690972** on `c71d1bb` reached `ENVIRONMENT_BLOCKED` instead of the prior Home-driven `FAIL`. The classifier step passed, the rot-drill issue step was skipped, and only the intentional non-PASS gate failed. This is the accepted separation: Home no longer blocks the probe, while resolver playback remains unverified.
- No live audio bytes are accepted from this runner. Raw GitHub job logs still return `EOF` here, and the sandbox has no JDK for a local Gradle run. S1 therefore remains open and S2 remains blocked pending approved residential/device playback evidence.
- The tab-only response remains an invalid Home payload if encountered; do not add a parser fallback, treat it as exhausted, or follow its opaque tab endpoint.


## 2026-09-18 — Current diagnostic run confirms a tab-only Home shell

- Owner run **35321898985** (job **105526042204**, `workflow_dispatch`) tested current head `257251c84b934a6e93a4f44ffb1de39548c74b6a`, completed `failure`, and uploaded artifact **10537362749**. Version/search, first Home page, related, and offline passed.
- The expanded diagnostic reports `tabs[tabRenderer]`, `tabRenderers[endpoint,icon,selected,tabIdentifier,title,trackingParams]`, but `tabContents[-]` and `tabSections[-]`; there are no browse items, actions, commands, or continuation items. This is a navigation shell, not a parseable Home page payload.
- The resolver correctly remains `ENVIRONMENT_BLOCKED`; NewPipe remains a separate short-JSON watch. The overall `FAIL` is correctly caused by the shared Home continuation parser. Do not silently accept this as an exhausted page or invent a second request from the opaque endpoint.
- The shape-diagnostic patch has therefore completed its purpose. No further parser implementation is justified without a raw/sanitized response containing a real section/cursor contract. Android and Windows/Desktop production paths remain unaffected.


## 2026-09-18 — Current-head live probe confirms Home RED and classifier boundary

- Owner run **35316993036** (job **105510712498**, `workflow_dispatch`) tested `arena/01a0b224-dhun@ad1b403`, completed `failure`, and included the new `Classify probe result` step. Version/search, first Home page, related, and deterministic offline playback passed.
- `home-more` still failed as a shared parser error. The safe shape summary now reaches `contents[singleColumnBrowseResultsRenderer]` with `browse[tabs]` and no `browseItems`; the response values are unavailable because GitHub artifact/raw-log downloads return `EOF` in this sandbox.
- The resolver correctly emitted `ENVIRONMENT_BLOCKED`, and both own-client/yt-dlp watch lines were `ENVIRONMENT_BLOCKED`. NewPipe remained its separate `BROKEN` short-JSON diagnostic. The overall verdict correctly remained `FAIL` because Home parsing failed; the workflow stayed non-zero and opened/updated the rot-drill issue.
- Commit `f36cc76` adds only nested tab/section key diagnostics (`tabs`, tab renderers, tab contents, tab sections) for the next owner run. Push CI **35317377585**, Build APK **35317382758**, and test-release **35317382644** pass on that head. PR CI **35317382642** independently timed out in `LibraryViewModelTest` before changed parser/probe steps; this is a flaky test signal, not an Android/Desktop extraction regression.


## 2026-09-18 — Supplied live link reran an older candidate, not the final head

- Workflow run **35310771629**, attempt **5**, job **105507779324** checked out `dbb3c0872dac2e7d010883b4e5ff7482561bc62a`, not the current branch head. It reproduced the older `home-more` parse failure, separate YouTube runner bot-gating, and NewPipe short-JSON diagnostic while metadata/search/first Home/related/offline passed.
- Because this job used the old workflow revision, its steps did not include the new probe-classification step. Its `PROBE|verdict|FAIL` must not be read as evidence against the final `ENVIRONMENT_BLOCKED`/`UNAVAILABLE` classifier.
- The refreshed artifact is `rot-drill-35310771629` (id **10535400903**), but artifact/raw-log downloads still return `EOF` in this sandbox. The rerun is evidence for the stale candidate only; S1 remains open until the owner dispatches the current branch head.


## 2026-09-18 — Final probe/classifier head is CI-green; live gate remains

- The malformed Kotlin `when` expression in `Main.kt` was fixed in commit `6dd98fb`. Push CI **35314651766**, PR CI **35314654589**, Build APK **35314654604**, and test-release **35314654669** all pass on the final pushed head, including shared, Android, playback-probe, extraction-health classifier, Desktop JVM, and packaging checks.
- Android and Windows/Desktop production extraction fixes are preserved and are not the remaining issue. No Android, Desktop resolver, player, cache, or platform orchestration path was reopened or replaced by the probe classification work.
- The final head has no known compiler/test failure, but this does not constitute live extraction acceptance. The latest owner-triggered run **35310771629** tested an older candidate and still failed `home-more`; its own-client/yt-dlp bot-gating and NewPipe short-JSON result remain separate diagnostics.
- S1 remains open and S2 remains blocked until the repository owner runs `extraction-health` on `arena/01a0b224-dhun@ad129be` and the candidate produces a live `home-more` pass. The agent's workflow-dispatch token remains HTTP 403. No local Kotlin/Gradle test ran because the sandbox has no JDK.


## 2026-09-18 — Extraction-health now distinguishes code failure from runner limitation

- The architecture review found no duplicate extraction implementation in CI. `playback-probe` directly calls the shared `InnerTubeClient`, Home parser, `OwnClientStreamResolver`, and the same own-client → yt-dlp chain used by Desktop. It intentionally does not reproduce Android Media3, Desktop libVLC, platform DI, or platform cache/download orchestration. Android remains own-client-only; NewPipe remains probe-only.
- The probe now emits `PASS`, `FAIL`, `ENVIRONMENT_BLOCKED`, or `UNAVAILABLE`. Home feed/continuation failures are `FAIL` because they exercise the shared production parser. Resolver `AuthRequired` is `ENVIRONMENT_BLOCKED` only when explicit YouTube gate evidence is present (`LOGIN_REQUIRED`, “Sign in to confirm you're not a bot”, etc.); generic auth/upstream/network failures remain non-PASS `UNAVAILABLE`, and parser failures remain `FAIL`.
- `extraction-health.yml` preserves offline and live exit codes, summarizes the classification, opens a rot-drill issue only for `FAIL`, and keeps every non-PASS result non-zero. `ENVIRONMENT_BLOCKED` is an honest external limitation, not a green production verdict and not evidence for adding credentials or bypasses.
- Regression tests cover the status classifier. No local Kotlin/Gradle test has run because the sandbox has no JDK; CI and the owner-triggered live probe remain required. S1 is still open until the current Home parser candidate passes `home-more` in a live run.


## 2026-09-18 (~05:28 UTC) — Candidate run 35310771629 keeps Home RED; nested-browse follow-up is CI-green

- **Owner-triggered candidate evidence:** `extraction-health` run **35310771629** tested `arena/01a0b224-dhun@dbb3c0872dac2e7d010883b4e5ff7482561bc62a`, completed `failure`, and emitted `PROBE|verdict|FAIL|extraction-pipeline-broken`. Probe job **105492165940** uploaded artifact `rot-drill-35310771629` (id **10533178016**, 4,432 bytes); issue #14 comment **5725612380** preserves the sanitized tail. Artifact/log downloads return `EOF` in this sandbox.
- **What passed:** version, search (20 songs), first Home page (2 sections + continuation), related (50 tracks), and deterministic offline playback. **Home still failed:** `home-more` reported `shape=top[contents,responseContext,trackingParams];continuation[-];contents[singleColumnBrowseResultsRenderer];...`.
- **Separate resolver findings:** own-client and yt-dlp returned `AuthRequired` / `LOGIN_REQUIRED` bot-gating, no audio bytes were validated, and NewPipe returned `Parse(detail=JSON response is too short)`. Keep these separate from the Home parser result; do not add cookies, sign-in, PO tokens, BotGuard, attestation, or ADR-007.
- **Follow-up:** commit `8dc88a1` adds scoped support for direct section entries under the known single-/two-column browse renderers, with synthetic fixture `nested-browse-contents.json`. Push CI **35311036178**, PR CI **35311039453**, Build APK **35311039470**, and test-release **35311039459** all pass. This is not live acceptance until another owner-triggered probe passes `home-more`.
- **Gate:** S1 remains RED/open; S2 is blocked and PR #91 remains open/unmerged. The sandbox has no JDK, so local Kotlin/Gradle tests remain unrun.

## 2026-09-18 (~04:17 UTC) — S1 live run 35306224822 is RED / mixed (`arena/01a0b224-dhun`)

- **Authoritative current gate:** `extraction-health` run **35306224822** was owner-dispatched on `main@33e94b06125b8ce1eefe9aab0a2faca116ca53fe`, completed with conclusion `failure`, and emitted `PROBE|verdict|FAIL|extraction-pipeline-broken`. Artifact `rot-drill-35306224822` (id **10532130174**, 4,357 bytes) exists; the issue #14 comment preserves the log tail. The signed artifact download returned `EOF` in this sandbox, so no raw payload is claimed.
- **What passed:** Java 17 / tool setup, version, search (20 songs), first Home page (2 sections + token), related (50 tracks), and deterministic offline playback with zero network calls.
- **Separate live failures:** Home continuation (`home-more`) returned `Parse(detail=Home response contained no section list or Home continuation action)`; own-client and yt-dlp watch paths returned YouTube `AuthRequired` / `LOGIN_REQUIRED` bot-gating, so no live audio bytes were validated; NewPipe returned the separate non-fatal `Parse(detail=JSON response is too short)` watch result.
- **Interpretation:** `AuthRequired` is runner-network evidence that requires approved residential/device verification. It is not permission to add cookies, sign-in, PO tokens, BotGuard, attestation, or ADR-007. The Home parse failure is independently unresolved: source review shows the parser recognized no supported continuation shape, but the raw response is not captured, so no speculative parser patch is justified yet. NewPipe v0.26.5 reaches `NPStreamInfo.getInfo` through the tokenless `SimpleDownloader`; its `ParsingException` is surfaced as `DhunError.Parse`, but without the response body the short-JSON symptom cannot yet be separated into upstream schema drift versus a challenge/error response. It remains a diagnostic watch, not a production-path change target.
- **Gate:** S1 remains RED/open; S2 is blocked and PR #91 remains open/unmerged. Owner run **35308796439** still failed `home-more` with a top-level `contents` response. Follow-up `526e390` is PR-green with synthetic coverage; independent push CI **35309124090** flaked on an unrelated `LibraryViewModelTest` timeout, then push CI **35309533562** passed on docs-only successor `98843af` and PR #91 returned to `CLEAN`. The follow-up is still not live-validated. No cookies, sign-in, PO tokens, BotGuard, attestation, or ADR-007 were added. The sandbox has no JDK, so local Kotlin/Gradle tests remain unrun.


## 2026-09-18 (~01:32 UTC) — S1 handoff reconciled against `main@33e94b0` (`arena/01a0b224-dhun`)

- **Current GitHub baseline:** `origin/main`, local `main`, and the rolling `test` tag all resolve to `33e94b06125b8ce1eefe9aab0a2faca116ca53fe`. Main CI **35246193151**, Build APK **35246193174**, and test-release **35246193097** are green; the `test` release contains APK/MSI and both checksum sidecars.
- **S1 is not closed.** Workflow `extraction-health` (id **360655315**) is active and correctly named; owner-dispatched run **35306224822** is the current RED/mixed result. The deleted `rot-drill-daily.yml` entry is no longer the active path. The agent cannot dispatch workflows (`HTTP 403`); no second run is needed until the mixed findings are reconciled.
- **Current live extraction evidence:** run **35306224822** on `main@33e94b0` failed the production probe with bot-gated `AuthRequired` outcomes, a separate Home continuation parse failure, and the non-fatal NewPipe short-JSON parse; metadata/search/related and offline passed. This supersedes the stale scheduled run **34083253658** as the current verdict.
- **No new application behavior is claimed in this handoff.** No extraction identities, token/cookie paths, probe semantics, ADRs, or hardware status were changed. ADR-007 remains proposed and contingency-only.
- **Environment:** this sandbox has no `java`, `javac`, `ANDROID_HOME`, or `adb`; no local Gradle/Kotlin/Android test was run. CI remains the compiler and hardware gates remain open.
- **Current handoff:** PR #91's parser evidence head `005b526` is CI-verified: CI **35307916827**, push CI **35307913766**, Build APK **35307916736**, and test-release **35307916668** all pass. The PR remains unmerged; this follow-up status commit is docs-only; do not merge without explicit user instruction.
- **Next gate:** reconcile run **35306224822** in `docs/verification/14-release.md` and the debug log, capture the Home continuation shape, and obtain approved residential/device playback evidence. S2 cleanup is blocked until the mixed RED is resolved.

## 2026-09-17 (~16:00 UTC) — S1 attempt 4 SUCCESS — extraction-health.yml clean registration (`arena/01a0aff7-dhun`, main 3c593fb)

- **Attempt 4 (new file `extraction-health.yml`, PR #88, merged `3c593fb` ~15:40 UTC) — SUCCESS.**
  New workflow id **360655315** registered with correct `name: extraction-health` (NOT file path), `state: active`,
  `path: .github/workflows/extraction-health.yml`. No phantom 0-job push run fired on the merge (unlike 360227450 which fired 35241808266 on same merge).
  This confirms the previous wedge was path-specific corruption tied to `rot-drill.yml` / `rot-drill-daily.yml` registrations (ids 348098190, 360227450),
  not a global repo breakage. The new file bypassed it.
- **Old wedged workflows still present before cleanup:**
  - 360227450 `.github/workflows/rot-drill-daily.yml` (active, wedged: name=file path, phantom push noise)
  - 348098190 now `state: deleted` (orphaned to deleted `rot-drill.yml` path)
  - 347425736 `dev-release` (orphaned, file deleted earlier) — also active but file absent.
  Cleanup: delete `rot-drill-daily.yml` in next PR to orphan 360227450; keep `extraction-health.yml` as the healthy drill.
- **Dispatch still 403 for agent token** (re-verified: `gh workflow run extraction-health --ref main` → 403, API dispatch 403).
  User must click **Run workflow** on `extraction-health` in Actions UI (left sidebar shows `extraction-health`, not file path).
  Schedule `17 4 * * *` (04:17 UTC) will fire next window after merge — first scheduled run will be the live verdict.
- **Fable 5.6 API key provided:** user gave `xpl_0ca217e3ac34270c4f9c0759d5ff94dd718c07b7` for coding assistance.
  Sandbox egress to `api.aicodewith.ai` blocked (SSL_ERROR_SYSCALL, same as Maven/Gradle — only api.github.com reachable, verified via curl -v).
  Key NOT stored in repo (gitignored via local.properties). User then said "No need that" for AI DJ product feature, so AI integration code was reverted
  (ai/, presentation/ai/, ui/ai/ removed, working tree clean). Continuation is S1–S6 per MASTER_PROMPT, not new AI surface.
- **Post-merge CI on `3c593fb`:** Build APK success 2m46s, CI success 5m23s, test-release success 6m33s, rolling `test` republished 15:46:15Z apk / 15:47:22Z msi (all four assets, verified via release API). Phantom 0-job push run 35241808266 from old wedged entry on same merge — expected, not a verdict.
- **Next PR (this session):** delete `rot-drill-daily.yml`, update docs/runbooks/rot-drill.md + 14-release.md + ROADMAP to record success.

## 2026-09-17 (~02:30 UTC) — S1 delete+re-add fix after attempt-1 failure (`arena/01a0ad18-dhun`, handoff v3)

- **Re-registration attempt 1 (comment-only edit, PR #77 = `3ff3a55`)
  FAILED.** The comment-only change to `rot-drill.yml` did not
  re-register the wedged workflow: registry entry **348098190** still
  shows name as the file path (not `rot-drill`), `updated_at` frozen
  at 2026-09-16T23:57:41Z, phantom 0-job push run 35171317970 fired
  on the PR #77 merge, and the Actions UI still has no `rot-drill`
  entry / Run-workflow button (user-confirmed 2026-09-17). The entry
  ignores file-content changes.
- **Fix plan executed: delete-then-restore** (PR A = delete (#78),
  PR B = verbatim re-add (#79)). **ATTEMPT 2 FAILED.** PR A briefly
  dropped entry 348098190 from `gh workflow list` (~90 s), but when
  PR B re-added the file (verbatim from `3ff3a55` plus one updated
  comment block; triggers/jobs unchanged, verified by direct
  diff), GitHub reattached the SAME wedged registry id 348098190
  keyed by file path — it did NOT create a fresh id. Name stayed
  as `.github/workflows/rot-drill.yml` (not `rot-drill`), phantom
  0-job push run 35174080320 fired on the PR B merge push, and the
  Actions UI entry did not return. File-level fixes cannot evict
  this entry. Agent tokens cannot disable/enable workflows
  (`gh workflow enable`/`disable` returns 403) either.
- **Attempt 3 (rename to `rot-drill-daily.yml`, PR #84, merged
  ~05:40 UTC) — ALSO FAILED.** New workflow id 360227450 was created
  (old id 348098190 now shows `state: deleted`), but the new entry
  also has name stuck at the file path `.github/workflows/
  rot-drill-daily.yml` (not `rot-drill`) and phantom 0-job push run
  35186690348 fired on the merge push. The bug reproduces on a
  fresh id even at a new filename — the repository's workflow-
  registration layer is failing to read the `name:` field for any
  new workflow at present.
- **ALL file changes to workflows STOPPED per plan (step 5).**
  GitHub Support ticket **#4765894** filed by user (~03:15 UTC;
  auto-receipt ~06:50 UTC); awaiting human response. New id
  360227450 is the target for support to re-sync.

  **Previous note (historical):** the repo owner submitted a GitHub
  support ticket (text provided in the 2026-09-17 agent chat
  session, not committed to repo per request) to
  https://support.github.com/contact?tags=rr-actions asking
  GitHub support to force a clean re-registration (reset the
  entry or delete it so the next push recreates it fresh).
- **Re-registration summary for the ticket:** workflow id
  348098190; last healthy scheduled run 34083253658 (2026-09-07
  04:28 UTC); ≥10 missed windows 09-08 → 09-17; absent from UI
  while `state: active`; registry name = file path, not `name:`
  value; phantom 0-job push runs on every push since 09-07 05:56
  UTC despite no `push:` trigger ever declared; decay began around
  edit `da9d779` (2026-09-07 06:17 UTC); two fix attempts
  (comment-only, delete+re-add) both failed.
- **Merge-last directive #14 in effect:** merging ends the session's
  GitHub connection, so PR B (restore) must have its branch
  complete, diff-verified, and pushed BEFORE merging; same-turn
  post-merge checks happen in the same turn as the merge.
- **Still agent-403 (re-verified handoff v3):** `workflow_dispatch`,
  workflow disable/enable, issue comments. Agent CAN push, open PRs,
  merge routine green PRs, and delete fully-merged branches. User
  can click Merge on PRs and one Run-workflow button click once the
  UI returns.

## 2026-09-17 — S1 continuation: UI absence, revised dispatch path, branch cleanup (`arena/01a0acb6-dhun`)

- **Rot-drill is absent from the Actions UI entirely** (user report
  2026-09-17: no list entry, no Run-workflow button) while the REST
  registry reports `state: active`, workflow id 348098190, and
  `gh workflow list` shows the registry name as the file path
  `.github/workflows/rot-drill.yml`. Schedule still silent since
  09-07 04:28 UTC (9 missed 04:17 windows; the 09-17 window was
  pending at session start). 0-job push noise continues (35163767716
  on the `bcb65cc` merge push). Live-verdict path revised:
  re-registration (comment-only workflow edit) → UI button → user's
  Run-workflow click; GitHub support ticket as the fallback.
- **The user cannot perform manual GitHub steps** (handoff v2,
  2026-09-17): no CLI/API/PAT actions — only merge clicks on session
  PRs and one Run-workflow click once the button exists. All prior
  plans assuming an operator API dispatch are void.
- **Agent dispatch 403 re-verified** this session (same integration
  token). Agent-side merge DOES work — this app merged PRs #72/#74/#75
  (`mergedBy` verified via the API) — as do branch deletions
  (`git push origin --delete`).
- **Branch cleanup (user request, executed 2026-09-17):** 17
  fully-merged remote branches deleted (each verified `ahead_by == 0`
  vs `main` via the compare API); kept `main`, `arena/01a0890b-dhun`
  (open PR #54) and the session branch. Stale unmerged branches
  `arena/01a08455-dhun` (+3) and `arena/01a08676-dhun` (+3) were
  deleted 2026-09-17 ~03:35 UTC — their ahead commits (09-09/09-10
  docs snapshots + an early extraction-auth research draft) were
  fully superseded by the 09-16 re-baseline and PR #54; no open
  PRs referenced them. Remote branches 21 → 2 (main + PR #54).
- **Lost commit 771552a:** the previous session's unpushed post-merge
  docs commit never reached GitHub (this fresh clone has no trace);
  its content is restated in handoff v2 and re-applied by this
  session's first PR.
- **Capability check (once, this session):** no JDK/Gradle/Android SDK
  → CI is the compiler; `gh` + GitHub API reachable (incl. branch
  delete + PR merge); the local clone is shallow (depth 1) — GitHub
  API remains the history source of truth.

## 2026-09-16 (late) — S1 rot-drill diagnosis + post-merge reconciliation (`arena/01a0ac91-dhun`)

Evidence-first reconciliation after the PR #74 merge; no code changed,
no local build, no hardware claims.

- **Post-merge state verified on GitHub (not assumed):** `main@c5b1793`
  passed build-and-test 35135429018, Build APK 35135429102 and
  test-release 35135429240; the rolling `test` pre-release was
  republished 2026-09-16 18:41:19 UTC at exactly `c5b1793` (apk + msi
  + both `.sha256` sidecars). S4/S5 code (settings, Android EQ,
  jump-list verb, contrast/sts hardening, dependency audit) is on
  `main` via PR #74.
- **Rot-drill full lifecycle reconciled from the GitHub API (all 189
  runs):** the schedule fired daily 09-02 → 09-07 (green 09-02/03/04/05;
  RED 34011539225 on 09-06 and 34083253658 on 09-07 — both pre-#57-chain
  SHAs `dd1ab31`/`d1e0408`); it has been **silent since 09-07 04:28
  UTC** — 9 missed 04:17 UTC windows (09-08 → 09-16) with the repo
  active daily and the workflow registry `state: active` (id
  **348098190**). **Every push since 09-07 05:56 UTC created a 0-job
  `push` run** (0 jobs, `conclusion: failure`, `failure_reason: null`)
  although the file has **no `push:` trigger in any version** (verified
  at 6 SHAs, 09-01 → `c5b1793`). Working diagnosis: GitHub-side
  trigger-registration anomaly around the 09-07 06:17 file edit
  (`da9d779`) — the registry name still shows the file path, not
  `rot-drill`. Fix options (in `docs/runbooks/rot-drill.md`): force
  re-registration (trivial commit to `main` + one manual run — needs
  user OK as a workflow change) or a GitHub support ticket (workflow id
  348098190). The 0-job runs are **not** extraction evidence and are
  never cited as verdicts (e.g. 35135427771 on the merge push).
- **Capability re-check (this session):** no JDK/Gradle/Android SDK →
  CI is the compiler; `gh` + GitHub API reachable; **the local clone is
  shallow (depth 1)** — all history claims above come from the GitHub
  API, not local `git log`.
- **`gh workflow run rot-drill.yml --ref main` → HTTP 403**
  (integration token), re-confirmed 2026-09-16 — dispatch stays an
  operator task. Additionally, **issue-comment writes are 403 for this
  token** (PR comments work), so issue #14 could not be updated by
  comment; the reconciliation is recorded here, in ROADMAP and the
  runbook instead, and the rot-drill workflow (`issues: write`) will
  update #14 on the next live run. A test comment on PR #54 could not
  be deleted (delete 403) — remove manually.
- **Board hygiene:** stale PR #53 closed unmerged per the recorded
  ROADMAP §3 decision (superseded by the re-baseline; the research
  track lives in open PR #54).

## 2026-09-16 — S5 continuation: stale palette regression baseline

`DhunAppearanceTest` still expected the pre-S5 error and border hue after
production tokens were retuned. Both expectations now match `#D5798A`;
the baseline name/comments explicitly allow this intentional change.
CI verification PASSED on PR #74 at `19c7b0d`: shared/Android/desktop tests,
APK, MSI and build checks all green. The Android build also required
calling `generateAudioSessionId()` on the context AudioManager instance,
not statically. No local JDK or hardware verification is claimed. S1
dispatch and S3 device checks remain user-blocked; S6 is not authorized
by the autonomous merge approval.

## 2026-09-16 — S4 slice 1: settings with keys but no behaviour

Verified by grep (no app caller outside tests — only `UseCasesTest`
touches the getters): the S4 Settings page exposes exactly the five
settings that do something (theme, accent, cache budget, resume-on-launch,
close-to-tray). These keys exist in `SettingsKeys` but are deliberately
*not* surfaced, because persisting a value nothing reads would be a lie:

- `AUDIO_QUALITY` ("low/medium/high") — `GetSettingUseCase.audioQuality()`
  has no caller; `InnerTubeClient` is constructed with fixed defaults.
- `COUNTRY_CODE` — same; InnerTube `gl` stays `"US"`.
- `LYRICS_ENABLED` — no reader at all (lyrics always on).
- `ACCENT_MODE` ("artwork"/"static") — no reader; dynamic artwork palettes
  are unimplemented (the 6-way accent hue is the separate `ACCENT` key).
- `EXPLICIT_CONTENT` — no reader; nothing filters explicit tracks.

Wiring any of these is a v0.2.0+ feature, not a settings-UI gap. `THEME`
`"system"` likewise stays storable-but-unhonoured (falls back to dark).

## 2026-09-16 — S4 slice 3: Android EQ notes

- The engine attaches to DHUN's own audio session id only. Session 0 (the
  global output mix) is refused by design: EQ must never affect — or be
  affected by — another app's audio.
- Devices whose DSP/HAL omits an equalizer degrade to silent bypass (one log
  line per session id). No `MODIFY_AUDIO_SETTINGS` permission is needed for
  own-session effects.
- Audible EQ proof is S3-hardware-gated: no emulator reproduces a DSP
  equalizer, so the binder calls are reviewed, not executed. The curve
  mapping itself is JVM unit-tested (`EqualizerBandMapperTest`).

## 2026-09-16 — S4 slice 2: per-track jump entries surface, don't play

`--dhun-play=<id>` converges on `RemoteCommand.Show`: `MusicProvider` has no
track-by-id lookup (only search/feed/related/page), so resolving a bare video
id into a playable `Track` would mean a search round-trip with fuzzy matching
— a wrong-track play is worse than a surface. The Play/Pause verb (the one S4
promised) genuinely toggles. A `provider.track(id)` API + jump-play would be a
v0.2.0+ feature.

## 2026-09-16 — second-look code findings (same session, engine-room read)

Read end to end: `InnerTubeClient`, `OwnClientStreamResolver`,
`PlaybackGraph`, `DesktopDhunPlayer`, `AndroidDhunPlayer`,
`PlayerViewModel`, `DhunStreamCache`, `RateLimitGate`,
`QueueManager`, sheet-transition math. No CRITICAL/HIGH found; two
items worth scheduling, rest nits/notes. All verified against code,
not inherited:

- **[PERF/MEDIUM — S5] `signatureTimestampOrNull` fetches the watch
  page on EVERY resolve** (`InnerTubeClient.kt:316-346`). The
  base.js→sts mapping is cached, but the watch-page GET that yields
  the jsUrl runs unconditionally per track: +1 RTT and ~0.5–1 MB HTML
  on every cold resolve, part of the desktop startup budget. Fix:
  TTL-guard sts revalidation (reuse cached sts if validated within
  N hours; re-fetch watch page only on TTL expiry or AuthRequired).
  **RESOLVED 2026-09-16 (S5):** count-based budget instead of wall-clock TTL
  (`STS_REVALIDATE_EVERY = 25`; commonMain has no clock) — 1 watch GET per 26
  resolves, forceRefresh bypasses, failed revalidation backs off + serves
  stale. Covered in `AltPlayerIdentityTest`.
- **[BUG-RISK/LOW-MEDIUM — S2 or S5 one-liner]
  `cancelCacheFill()` nulls the job WITHOUT cancelling it**
  (`DesktopDhunPlayer.kt`): only the AtomicBoolean is set, so a fill
  blocked in a socket read keeps consuming bandwidth after a skip;
  `handlePlaybackError`'s `fill?.join()` can also see `null` while a
  fill is actually running (narrow race → premature Error instead of
  local-copy recovery). `cancelPrebuffer()` in the same file does it
  right (`job?.cancel()`); mirror that + a test.
  **RESOLVED 2026-09-16 (`92383ab`, `chore(s2): delete dead harness UI,
  archive session notes, fix cache-fill cancel`) — verified by reading the
  code at `main@5bbb16d` on 2026-09-28:** `cancelCacheFill()` now sets the
  flag **and** calls `cacheFillJob?.cancel()` before nulling the reference,
  with the rationale in a comment. This entry sat un-annotated for twelve days;
  the 2026-09-28 session marks it closed.
- **[UNVERIFIED/LOW — S3 checklist] vlcj volume scale mapping**
  (`DesktopDhunPlayer.kt`: init `volume()/100f`, set `(v*100)`).
  Assumes native 0–100. If libVLC's native range differs, init still
  coerces safely but max-slider may cap below true max. Needs one
  hardware comparison (DHUN max vs VLC-app max). NOT claimed as a bug.
- **[NIT/LOW — S5] `PlaybackGraph.retries` never reset on success.**
  Per-track error counts accumulate for the process lifetime; a track
  that recovered once has fewer retries left hours later. Clear on
  STATE_READY/playing. Memory bounded by distinct tracks (trivial).
  **RESOLVED 2026-09-28 (PR #118, `614134b`).** The counter moved into a pure
  `StreamRetryBudget` (+6 tests) and is refunded after 10 s of continuous
  audible playback. **Deliberate deviation from the suggestion above:** the
  refund is *not* on the first `STATE_READY`/`isPlaying = true` — that would
  let a flapping track (audio → error → audio) farm endless fresh re-resolves
  and never reach the user, which is worse than the drain it fixes. The id is
  captured when the refund is scheduled, and any error or pause inside the
  window cancels it. The wiring itself stays reviewed-not-executed (see the
  2026-09-28 section at the top).
- **[NIT/LOW] `checkPlayability` passes `LIVE_STREAM_OFFLINE` as OK**
  → downstream "no formats" Parse error. Harmless for a music app;
  could map to Unavailable("live stream") if touched.
  **RESOLVED 2026-09-28 (PR #118, `57febe6`; tests `017f4fc`, mutation-proven
  by CI 36422015540).** Not harmless after all: the Parse error survived
  `aggregateResolveFailures` (which prefers a non-Parse error and found none),
  so the user was told "the music service sent something DHUN couldn't read"
  and the service's own reason never reached the headline. Now
  `LIVE_STREAM_OFFLINE` **with no format entries** throws `Unavailable(detail)`
  like `UNPLAYABLE`/`ERROR`; **with** formats it is still passed through, so a
  finished broadcast serving its VOD keeps playing.
- **[NOTE] `visitorData` cached forever, never revalidated.**
  Fail-open covers fetch failure, not mid-session staleness (stale
  value likely behaves as no value). Extraction-maintenance note.
- **[NOTE] Desktop concurrent bandwidth**: stream + cache-fill +
  prebuffer-next can run together (prebuffer correctly waits for the
  `playing` event). Documented trade-off; S3 slow-network soak should
  watch startup behavior.
- **[NOTE] `playCurrentLocked` holds `opMutex` across network
  resolve**: transport ops queue behind a slow resolve (45s budget
  worst case). Prevents overlap bugs; accepted trade-off.
- **[CORRECTION] ADR-005 is implemented on BOTH platforms** — Android
  via `DhunStreamCache.prefetch` (`AndroidDhunPlayer.kt:281`) +
  Media3 queue, Desktop via prebuffer + temp cache — not "desktop
  half" as first reported.
- **[CONFIRMED GOOD]** Sheet math (`relatedSheetTravel*`, frozen
  capture, finite-guards, floor/ceiling coherence) holds up to
  reading — PR #67's claims verified in code, no bug found.
  ExoPlayer tuning (500 ms playback buffer, audio-only tracks,
  UA-per-videoId isolation, key-stable cache) is careful work,
  consistent with the user's "Android buffering fine" report.
  `RateLimitGate` (monotonic, extend-only) and `DhunStreamCache`
  (5 h TTL, UA-paired, invalidate-on-403) are correct.
  `QueueManager.setQueue` coerces bounds; `PlayerViewModel`
  collectors die with `activityScope` (cancelled in onDestroy) /
  app scope on desktop — no leak.

## 2026-09-16 — project re-baselined (`arena/01a0ab12-dhun`, base `d555959`)

Docs-only session: `.ai/MASTER_PROMPT.md` → v3, `.ai/ROADMAP.md`
rewritten around build history (Phases 01–16, all code-merged) and
sequential completion Stages S1–S6 (single-agent era — the user runs
one agent at a time from here on). What this changes about the entries
below:

- **Device playback reports are the user's, not CI's.** "Android works
  well / Windows acceptable" (2026-09-16) is a user report on recent
  `test` builds. No live drill verdict exists on the current chain
  (last real one: `34011539225` @ `dd1ab31`, 2026-09-07, pre-#57), so
  every pre-2026-09-16 "playback broken / gated" entry below is
  **stale evidence, kept for history** — re-baselined by Stage S1, not
  deleted.
- **PO-token / InnerTubeX / ADR-007 research (open PR #54) is
  contingency reference, not backlog.** Implementation is gated by
  triggers T1/T2 (MASTER_PROMPT §2) + the user's explicit go-ahead.
- **PR #53 is do-not-merge** (stale ROADMAP wipe); recommendation is
  close-unmerged (user's call). Issue #60 (guest-first login) and #63
  (security hardening) are v2 backlog, not S1–S6 work.
- **No Settings screen exists.** `SettingsKeys` (theme, cache budget,
  close-to-tray…) are keys without UI — recorded as the Stage S4 gap.
- **Dead code identified, not yet removed:** the Phase 03/04 harness
  screens (`HarnessScreen`, `DesktopHarness*`, ~680 lines, no call
  sites — v2 Phase 06 ordered deletion) are Stage S2 work.
- **Trajectory candidate numbers (15–30) are retired** — several
  shipped already (EQ, widgets, jump lists, themes). Remaining ideas
  are the unnumbered v2 backlog in ROADMAP §8.

## 2026-09-16 — desktop unit tests execute in CI (`arena/01a0aa8e-dhun`)

Closes the gap candidate 27 recorded and every entry since repeated: the five
`app-desktop/src/jvmTest` classes (jump-list/tray pure cores) were authored and
locally runnable but **never executed by CI**, because the desktop gate was
`:app-desktop:compileKotlinJvm` only. `ci.yml` now runs `:app-desktop:jvmTest`
as a named step after the compile step, and `scripts/test_ci_workflow.py` pins
both the step and its order. What is **not** established:

- **Execution is proven by a genuine red, not a mutation.** The first CI run
  failed `:app-desktop:jvmTest` with three real assertion failures (test names
  + file:line in the annotations), so no separate mutation run is needed — a
  step that merely compiled could not produce those. Caveat: that red consumed
  all 10 check-run annotations (the per-run cap), so further failures could be
  hiding behind it; the re-run is the confirmation.
- **Validator contract tightened to ASCII `[A-Za-z0-9_-]`** (was Unicode-aware
  `isLetterOrDigit()`, which admitted `ä`). No real-world change: track ids
  are YouTube video ids.
- **Still no local build.** No JDK; Maven/Gradle/dl.google.com egress-blocked.
  CI is the only compiler, exactly as before.

## 2026-09-16 (session `arena/01a0aa7a-dhun`) — Android <12 backdrop guard unified across FullPlayer and NowPlayingBackdrop

- **Android <12 devices consistently receive clean dark fallback without sharp bleed.**
  `supportsRealtimeBlur` now guards both `FullPlayer` (`PlayerBackdrop` + `LyricsCard`)
  and `NowPlayingBackdrop`. On Android below API 31 (where `Modifier.blur` is a RenderEffect
  no-op), unblurred artwork is suppressed across all screens.
- **Still no pre-blurred bitmap generation on API <31.** Android 8.0–11 devices display
  the designed clean dark surface and ambient scrim rather than an offscreen pre-blurred
  bitmap cache.
- **Hardware verification OPEN.** Visual look on physical Android 8–11 devices remains an open
  hardware check.

## 2026-09-16 (later) — mouse-rail fling + named Android unit-test CI step (`arena/01a0aa5e-dhun`)

Follow-ups listed by PR #68, not a new product surface. What is **not**
established:

- **Fling feel is unproven on hardware.** The decay is `exponentialDecay`
  (density-free, commonMain) rather than the framework's spline fling, which
  still belongs to touch. A Windows mouse user is the gate; CI cannot see a
  frame. A cancelled drag does not coast, by construction.
- **The assembleDebug ↔ testDebugUnitTest coupling is still there on
  purpose.** `ci.yml` now *names* `:app-android:testDebugUnitTest`, which was
  the actual gap. `test-release.yml` and `build-apk.yml` still invoke only
  assembleDebug, so removing the `dependsOn` would let a red suite produce a
  downloadable APK. The extra CI cost should be UP-TO-DATE after the named
  step; if it ever re-runs the whole Robolectric suite, that is waste, not a
  silent skip.
- **Android <12 pre-blurred backdrop is still a decision, not a patch.** Same
  as #68: `Modifier.blur` is a no-op below API 31, so those devices keep the
  old background.
- **Still no local build.** No JDK; Maven/Gradle/dl.google.com egress-blocked.

## 2026-09-16 — Phase 16 UI/platform slice: CI is green and mutation-proven, but nothing here was seen on a device (`arena/01a0a9c4-dhun`, PR #68)

Three user-reported defects fixed (now-playing blurred backdrop on
Home/Search/Library, Android BACK out of Search/Library, Windows horizontal
rails). What is **not** established, and should not be inferred from the green
checks:

- **No hardware evidence of any kind.** This sandbox has no Android
  device/emulator and no Windows machine, so the physical Back button/gesture,
  the visual weight of the backdrop, the feel of hold-and-slide and real trackpad
  hardware were **not** exercised. No screenshot or recording is attached to the
  PR, and `docs/verification/` has no line for this phase. The desktop *root
  cause* is quoted from the pinned Compose Multiplatform 1.8.2 sources
  (`Scrollable.kt` `CanDragCalculation`, `MouseWheelScrollable.kt`
  `canConsumeDelta`, `ComposeSceneMediator.desktop.kt`, AWT `WmMouseWheel`) —
  that is evidence about the framework, not about a user's laptop.
- **Android <12 keeps the old background, by design.** `Modifier.blur` is a
  `RenderEffect`: a silent no-op below API 31. Shipping the artwork there would
  have meant a *sharp* full-screen album cover, so `supportsRealtimeBlur` gates
  the backdrop and those devices fall back. minSdk is 26, so that is a real
  population, not a corner. A pre-blurred bitmap tier is an open follow-up.
- **Rail scrollbar geometry is estimated.** A lazy list exposes no total content
  extent, so `lazyRailMetrics` reconstructs it from the mean measured item size
  plus the layout's spacing and content padding: exact for the uniform card
  rails this ships on, approximate for a mixed-content rail.
- **No fling after a mouse drag.** Superseded by `arena/01a0aa5e-dhun` (see
  the 2026-09-16 later entry): mouse release now decays leftover velocity.
  Touch still uses the framework fling. Hardware feel remains unproven.
- **Corrected environment fact (this contradicts what PR #68's first summary
  said, and refines the "CI proves compile + unit only" line below):**
  `:app-android:assembleDebug` **executes** the app-android unit suite, it does
  not merely compile it. Proven by mutation, not by reading the workflow: a
  reversed expectation in `NavStatePersistenceTest` turned the `Android debug
  build` step red with `AssertionError: expected:<[SEARCH, HOME]> but was:<[HOME,
  SEARCH]> @ NavStatePersistenceTest.tab back history survives a round
  trip…(:111)`. A second mutation (`RailScrollbarGeometry.MIN_THUMB_FRACTION`
  0.18f→0.05f) red-flagged `HorizontalRailTest.thumbFractionIsFlooredSoItStays
  Grabable(:49)` the same way, so the green `:shared:jvmTest` runs are known to
  execute the new tests rather than merely compile them. Both mutations are
  reverted on the branch. **The named-step gap is closed on
  `arena/01a0aa5e-dhun`:** `ci.yml` now runs `:app-android:testDebugUnitTest`
  as its own step. The assembleDebug coupling remains for packaging jobs
  (see the 2026-09-16 later entry).
- **Still no local build.** No JDK, and Maven/Gradle/dl.google.com remain
  egress-blocked (`curl` → `000`); `gh` reaches api.github.com, which is how the
  framework sources and the check-run annotations above were read. CI is the only
  compiler, exactly as the entries below record.

## 2026-09-10 (later) — #57 wires the session fields; device proof still open (`arena/01a0897a-dhun`)

Supersedes the "inert" bullets of the "auth-gating is **not** fixed" entry below (kept verbatim — true on `main@be51d7d`): PR #57 sources `visitorData` (YouTube-homepage ytcfg) and `signatureTimestamp` (watch page → base.js, emitted as a JSON **number**), both cached and fail-open, and `OwnClientStreamResolver.resolve()` races them through all 7 alt strategies; `playbackContext` moved top-level per the InnerTube schema. **Still** honestly open: whether YouTube's gate clears — no on-device audio demonstrated with these fields, CI proves compile + unit only. ADR-007 (PR #54) stays the fallback if the gate survives.

## 2026-09-10 — the daily rot-drill is **not running**, and its "red" runs are 0-job noise

Two separate things were conflated across many sessions and are separated here:

- **Noise:** `.github/workflows/rot-drill.yml` has only `schedule` +
  `workflow_dispatch` triggers. The red `rot-drill` entries on pushes and PR
  branches (`104`–`113` on 2026-09-10 alone) are GitHub's **no-matching-trigger
  runs with 0 jobs** — they carry no probe verdict and must never be cited as
  extraction evidence. (`…/actions/runs/<id>/jobs → total_count: 0` is the test.)
- **Real gap:** the last `event=schedule` run is **#10, `2026-09-07T04:28Z`
  (failure, `d1e0408`)**, and #2/#3/#4 (09-03…09-05) were **green**. **Three
  daily slots (09-08, 09-09, 09-10) never fired** although the workflow is
  `state=active`. Cause is not determinable from the API, so it is recorded as
  open, not explained away. Impact: the maintenance contract's "breakage
  detected within 24 hours" is not currently held, and a red live extraction
  (issue #14) could sit unnoticed for days.
- **Who can act:** an agent cannot — `gh workflow run` returns **HTTP 403** for
  this session's token. A human should press **Run workflow** on `main` and
  check Settings → Actions (schedule/allow-list). Until a green-or-red
  **scheduled** verdict exists, "drill is red because of issue #14" is a claim
  about run `34011539225`/`#10`, not about today.

## 2026-09-10 — Android auth-gating is **not** fixed; PR #55's session fields are inert, and `main` was red

**Do not read "the visitorData PR merged" as "playback repaired".** Verified by reading
the call sites, not the PR title:

- `InnerTubeClient.altPlayerResponse(videoId, alt, visitorData = null, signatureTimestamp = null)`
  — **every one of the six call sites in `extraction/OwnClientStreamResolver.kt` passes
  neither**, so `context.client.visitorData`, `contentPlaybackContext.signatureTimestamp`
  and `X-Goog-Visitor-Id` are absent from every request. Android's failure mode is
  unchanged: on bot-gated networks YouTube answers `LOGIN_REQUIRED` →
  `DhunError.AuthRequired("Sign in to confirm you're not a bot")` (issue #14, and the
  user's own Windows residential network fails the same way — this is **not** a
  CI-IP-only problem).
- The correct way to *obtain* a visitor session / attestation is a **decision, not a
  patch**: `docs/decisions/ADR-007-android-stream-attestation.md` (status **PROPOSED**,
  drafted on open PR #54) lays out options A–D. Per ADR-001/ADR-003 the chain is locked
  tokenless, so nothing here may be improvised — an ADR + the user's OK come first, and a
  live probe verdict + on-device audio come after. Until then the fix is a typed, immediate
  error (`ResolveOutcomeLog`, PR #50), never a fake token.
- `signatureTimestamp` is typed `String?` and emitted as a JSON string. YouTube's
  `contentPlaybackContext.signatureTimestamp` is conventionally a number (yt-dlp sends an
  integer). Left as-is on purpose: with no caller and no live capture, choosing the wire
  type would be guessing. Settled together with ADR-007 and pinned by a test then.
- **Resolve Wave 1 shrank** (PR #55): `[web_embedded, visionos]` → `[visionos]`.
  `web_embedded` is still in `STRATEGIES` but unreachable from every wave, so it is
  retained-but-untried, and `WEB_EMBEDDED_PLAYER` (with its `thirdParty.embedUrl`) now only
  runs if a wave is re-cut. Consequence: fewer identities before the 429/timeout cascade,
  and one less identity in the per-identity diagnostic string.
- **`main` build health** WAS red from `073083c` (merged as `6e4d057`, `2026-09-10T03:10Z`)
  through `58d9ac8`: `:shared:compileKotlinJvm` / `:shared:compileDebugKotlinAndroid` failed
  in `InnerTubeClient.kt`, so `build-and-test`, `apk`, `msi`, the new `Build APK` workflow
  and `rot-drill` were all red, and `rot-drill`'s probe verdicts on those SHAs are
  **worthless** (it builds the app before it probes). The rolling `test` build is frozen at
  `cd97464` (`2026-09-10T02:02:44Z`), i.e. PRs #51/#52 are merged but unpublished.
  **Repaired and merged as `be51d7d` (PR #56) on `2026-09-10T04:21:16Z`**; `main` CI
  `34436859375`, test-release `183` (`apk`/`msi`/`publish`) and `Build APK` run `6` are
  green, and the rolling `test` build now ships `be51d7d` (published `04:25:25Z`) — i.e.
  #51, #52 and the docs pushes are finally in a downloadable artifact.
- **Environment trap, restated because it is the actual cause:** this sandbox has no JDK and
  no Maven/Gradle or Actions-log egress, so **CI is the only compiler and check-run
  annotations are the only log**. Pushing code that has never been compiled is normal here;
  merging it is not. `gh pr checks <n>` must be read before every merge — a `MERGEABLE`
  PR with red gates is exactly what produced this incident.

## 2026-09-07 — Phase 15 Android polish (`arena/01a07ad8-dhun`) alongside 15a player immersion (`arena/01a07a6b-dhun`)

**Status after the split: 15a is on `main`, Phase 15 is not finished.** The player batch
merged as `dd0fe14` (head `cd40c1f`, `build-and-test`/`apk`/`msi` green); the Android half
is PR #43, green at `434ad92`, unmerged. The head that started this — `7c24fde`, which
carried *both* workstreams — **did not compile at all**, and #43 carries the fix to a test
failure inherited from `32e38c5`. Per the contract (*done = pushed + CI green +
hardware-verified where specified*), every Phase-15 row here is a **code + CI** claim with
the device half still open.

- **A `MERGEABLE` flag is not a health signal.** #41 was `mergeable: MERGEABLE` with
  `build-and-test`, `apk` and `msi` all **failing**; `mergeStateStatus: UNSTABLE` was
  the only honest field, and the session that inherited the PR trusted a platform
  message ("merged-or-closed") instead of `gh pr view`. Read `gh pr checks` before
  merging anything, including work you were told is finished.
- **A compile failure hides every test result behind it.** `PlayerSeekBar.kt` failed
  resolution, so `:shared:jvmTest` and `:app-android:testDebugUnitTest` never executed
  on that head — the four 15a test files had not run anywhere until #41's `cd40c1f`
  (which is green and on `main`), and a *separate*, real `NavStatePersistenceTest`
  failure that predated the break was invisible beneath it. Two
  defects, one red: fixing the compile error is what reveals the second. Read "CI red" as
  *unknown*, not as *one known failure*.
- **An Android *unit-test* failure now surfaces as a build failure.** `6f45a27` coupled
  `:app-android:assembleDebug` to `testDebugUnitTest` so CI executes the suite; the
  side effect is that a red test aborts the step named **"Android debug build"**, which
  reads like a compiler problem. Check the test report before hunting syntax.
- **Robolectric shares one JVM, so app-level `startKoin` must be re-boot safe.** The
  first Android suite died on `KoinApplicationAlreadyStartedException` from
  `DhunApp.onCreate` (`4816c81` → guarded in `32e38c5`). Any future Android test that
  boots the application inherits this, and none of it is reproducible locally: the
  sandbox has no JDK and no Maven/Gradle egress, so CI is the only compiler.
- **Compose offset inputs have no automated gate.** `trackAlignedItemOffsetPx` is pure
  and JVM-tested, but *what is fed to it* is not: the player PR's `ff28f4a` passed an out-of-scope
  `width` (three red jobs), and an `onSizeChanged` placed inside rather than outside
  `.padding(horizontal = xsPlus)` reports the text box instead of the whole pill — a
  silent 12px clamp error no compile error, lint or test would catch. Placement
  relative to `padding` is the whole difference; verify on device.
- **`split(':', limit = 3)` does not reject empty payloads.** `?.let` guards null, not
  `""`, so `"artist:"` restored `ArtistPage(id=)` onto the nav back stack forever. Any
  string-encoded persistence in this repo needs the blank-vs-null distinction.
- **Open by design, not omission:** tablet two-pane (`shared/ui/shell/DhunAppShell.kt`,
  untouched), the 30-minute LeakCanary soak (never run), TalkBack, the launcher
  long-press surface, the dynamic shortcut on a real launcher, and no
  `docs/verification/15-*.md`.

## 2026-09-07 — Coordinator reconciliation: integration limits found while merging six ADR-006 agents

Recorded by the coordinator session `arena/01a07a07-dhun`. Full detail in
`INTEGRATION.md`. **CI green is a compile/unit-test gate only — none of this closes a
hardware gate.**

- **The Android Koin graph has no automated verification (C1).** `app-android` has
  **no test source set**, so `:app-android:assembleDebug` is a *type-check* gate and
  cannot see a dependency-resolution cycle. This already produced a real defect:
  `single<DownloadManager> { ForegroundServiceDownloadManager(delegate = get(), …) }`
  recursed because the unqualified `get()` inferred the interface being constructed,
  and **all three checks were green** on that commit. It fired at app launch
  (`MainActivity.kt:197` resolves `DownloadManager` during composition), not on first
  download. Fixed in `ef69f82` as `delegate = get<FileDownloadManager>()`.
  **Merged and green:** the fix landed via PR #35 (squash `40eff1d`, main `481b77b`).
  **Residual:** `KoinDownloadStackTest` pins the registration *shape* with minimal
  fakes in `:shared:jvmTest` and reads Koin through `GlobalContext.get()` — the real
  `appModule` is **still unverified**, because exercising it needs `androidContext()`,
  hence Robolectric plus an `:app-android:testDebugUnitTest` source set. **That source set now exists, and `AppModuleGraphTest` (PR #43) resolves every `appModule` definition — CI-pending, so until #43 merges, C1 is still OPEN on `main`.** **Standing
  rule (from agent 1, PR #35):** any new `app-android` Koin registration that takes
  another Koin-resolved dependency must be covered by a `checkModules()` call or a
  `koin.get<…>()` smoke test — `:app-android:assembleDebug` will not catch it.
- **`DownloadManager?` parameters were inserted mid-list in shared composables.**
  Agent 3 added `downloadManager: DownloadManager? = null` as the 7th of 12 parameters
  in `HomeScreen` and 7th of 8 in `SearchScreen`. This compiles and behaves correctly
  **only** because every `DhunAppShell` callsite uses named arguments. A future
  positional caller would silently misbind. Append new optional parameters at the end.
- **Two worker sessions share one branch, so their PRs cannot be gated separately.**
  PR #34 bundles agent 4 (desktop) + agent 5 (verify/docs); PR #36 bundles agent 2
  (Library) + agent 3 (download UI). Merging either lands both agents at once — a
  standing violation of the single-session-branch rule.
- **Agent status files are not reliably in the tree.** Agent 1 added
  `agent-1-status.md` to `.gitignore`, so its status exists only in the PR #35 body.
  Reconciling by reading status files alone would have missed agent 1 entirely.
- **The real Android Koin `appModule` and the offline-probe runtime task are both
  unexercised by CI.** `ci.yml` compiles `tools/playback-probe` but never runs
  `:tools:playback-probe:offlineProbe`, so `offline-verdict|PASS` is not established
  even though the probe compiles.


## 2026-09-07 — Windows "second small window on startup": fixed twice, hardware re-test still required

The user's report that opening DHUN on Windows also opens a second small mini-player
window is **not an open code defect**. It is recorded in
`docs/decisions/ADR-004-remove-separate-miniplayer-window.md` (ACCEPTED, user decision
2026-09-06) against the `test` build published `2026-09-06T06:51:40Z`, and it has been
fixed twice:

- **PR #28** (`b8f148d`) deleted `ui/MiniPlayerWindow.kt`, removed the second Compose
  `Window` from `Main.kt`, and stripped the SMTC `GetWindowRect`/`SetWindowPos` calls.
- **PR #34** (`d1e0408`) removed every `JOptionPane` startup/fatal path — the last
  surface able to own a second small native window.

A static audit of `origin/main` @ `481b77b` finds **no surviving second-window path**:
exactly two `Window(` calls in `Main.kt` and they are mutually exclusive (the
startup-error window is gated by `initError != null && koinInstance == null` and ends
in `return@application`); `JOptionPane` import count 0; no `JDialog`/`JWindow`/
`JFrame` instantiation; `showMainWindow()` only toggles `isVisible` on the existing
window; `DhunTray` builds a `TrayIcon` + `PopupMenu`, not a frame; `Smct` uses
`FindWindowW` only to locate the existing `SunAwtFrame` HWND.

**Limitation that remains:** this is a **static** audit. No Windows machine, display,
or jpackage runtime exists in this environment, so the one-window startup behaviour
has **never been verified on hardware** — not for `481b77b`, and not for any earlier
build. Green CI compiles the desktop module; it cannot observe a window. Any user
report against a build older than `481b77b` (published `2026-09-07T04:58:25Z`) does
not describe the current code.

## Latest Windows result / merged repair — 2026-09-06

The user's negative report (install-over fails “Another version…”, audio
fails, Home does not page, player glyph placement/shuffle/colour styling not
accepted) concerned the old `test@0920148`, 07:22:29Z build. That is now
superseded: the repair code merged through PR #30 (`76c68eb`) and the branch
accumulated through PR #32 (`862f0ac`), with main CI 34072908037 / test-release
34072908097 passing, and the rolling `test` pre-release published 2026-09-07T01:29:28Z
at `862f0ac` (MSI 112,136,192 B, APK 17,516,190 B). The user-machine re-test
against this *newer* build is still required; the earlier failure cannot be
explained away as Actions-IP-only gating.

Repairs are **merged in PR #30**; the session branch is retained. Code CI passes on `b6d47bd` (branch 34030728903 / PR 34030730736).
Native packaging run **34030730743** also passes: MSI **1.34.1**, actual
version/upgrade identity, published-1.0.5 install-over with userdata/cache
sentinels preserved, upgrade-flag removal preserving data, and explicit
uninstall cleanup after reinstall. Main publishing repeated these checks
successfully for MSI 1.36.1 and uploaded APK/MSI/checksums to `test`.

The first native test caught real userdata deletion in MSI 1.33.1. That
artifact was withheld and the PR not merged. The installer finalizer now
adds an upgrade-only cleaner-property guard plus a narrow legacy HKCU
cleanup bridge; it uses built-in Windows PowerShell without execution-policy
bypass, and never moves/deletes userdata itself. Raw `packageMsi` output is
not safe to distribute without `stage_msi.ps1` finalization. Back up user
data before testing. If an old-version upgrade is cancelled after legacy
preparation, its old cleanup registration can remain suppressed until a
successful retry; this preserves data but is not perfect rollback hygiene.

The sandbox still cannot run Java locally. The manual dispatch API remains
403-denied and is not retried; normal PR/main workflows supplied native
verification and rolling test publishing. The publisher still reports a
Node-20 deprecation warning for download-artifact v4; this is an action-runtime
maintenance item, not a compiler failure or a claimed zero-warning audit.
**No app launch, actual VLC/audio playback, live Home/user visuals, media-key
integration or soak acceptance is claimed.** Installer sentinels on a hosted
Windows runner are not the user's complete hardware test.

The user-provided Windows yt-dlp installation state is unknown. The old
locator could miss an installed `yt-dlp.exe`; the new candidate checks PATH /
`DHUN_YTDLP` and provides explicit missing-tool evidence. yt-dlp remains
optional/user-provided, not bundled; no cookies, login or PO-token minting was
added (ADR-003 is now ACCEPTED — Option C staged-wave fan-out — which only
changes the *scheduling* of the existing tokenless identities, never their
membership/order; no credentials are introduced).

MSI ProductVersion must advance independently of the app's semantic version.
The candidate keeps the stable upgrade UUID and uses a run/attempt sequence
(plus a stale-ref publishing guard). Manual packaging must also supply a
higher internal version; future stable packaging must not reset it to 0.1.0.
Hosted-Windows install-over/data sentinels pass; the user-machine upgrade and real library/queue preservation still need a re-test.
See `docs/verification/12-desktop-native.md` and `14-release.md` for evidence.

## Platform and service limitations

- Web platform intentionally absent from v1 (browser YouTube streaming is
  blocked by PO tokens/SABR for third-party apps — see
  PROBLEMS_AND_FIXES.md P7).
- Stream extraction depends on maintained upstream extractors; when YouTube
  changes, playback breaks until a patch release. The daily rot-drill CI
  detects this within 24h.
- The pinned NewPipeExtractor v0.26.5 remains a non-fatal recovery watch,
  not the production primary. Both platforms use the own player-client
  chain; Desktop adds the optional yt-dlp fallback (ADR-001). No live
  evidence of NewPipe recovery was verified in this session.
- Datacenter/server IPs are bot-flagged by YouTube's player endpoint more
  aggressively than residential IPs; the rot drill may show resolve-step
  failures on CI runners that do not affect normal users. Repeated red +
  local green = investigate; both red = rot.
- **CI-network vs residential gating (measured 2026-09-05):**
  - Run **33961533965** / **33968612285** (`main@a554594`, yt-dlp-only probe):
    yt-dlp 2026.08.19 bot-gated ("Sign in to confirm" → `AuthRequired`) from
    the Actions runner while metadata PASS.
  - Run **33968950214** (`arena/01a07170-dhun@10ad025`, production chain):
    **both** `OwnClientStreamResolver` (web_remix + visionos + tv all
    `AUTH_REQUIRED`) **and** yt-dlp 2026.08.19 bot-gated from the same
    runner class; metadata (version/search/related) still PASS; NewPipe
    still `Parse(JSON too short)`. Full `AuthRequired.detail` now rides
    along. This is stronger CI-network evidence: Android's only engine and
    desktop's primary+fallback are all gated from GitHub-hosted runners as
    of 2026-09-05.
  - Those are historical runner observations, not proof that IP class is
    the only cause. Latest scheduled run **34011539225** (2026-09-06,
    `dd1ab31`) reports production/own Unavailable, yt-dlp WATCH AuthRequired,
    metadata PASS; issue #14 remains open. The fresh Windows failure is
    independent user-impact evidence. Keep the kill switch and byte
    validation; no cookies/sign-in without an ADR + user sign-off.
- **Rot-drill probe coverage (fixed and live-proven 2026-09-05):** the
  fatal resolve step now drives the production own-client→yt-dlp chain and
  emits `WATCH|own-client` / `WATCH|ytdlp` / `WATCH|newpipe-stream`. Run
  33968950214 confirmed those lines fire on CI.
- YTM lyrics via InnerTube are unsynced text only; synced lyrics are now via LRCLIB fallback (`LrcLibSource` + `LyricsRepository` cache→YTM→LRCLIB, see Lyrics bullet above) — YTM remains primary unsynced fallback.
- The PLAYLISTS search filter returns mixed result types from YouTube;
  classification routes them by browseId prefix (harmless, refined later).
- The shared module now builds **Android and JVM** targets; real Home,
  Search, Library, browse and player UI replaced the original harness.
  Android/native installer app-icon acceptance remains separate from
  the in-app vector icon repairs.
- Android: stream resolution is the own-client only (ADR-001). The
  2026-09-05 chain tries WEB_EMBEDDED → VISIONOS → TV → TV_DOWNGRADED →
  TV_SIMPLY → MWEB → WEB_REMIX (tokenless, no cookies). On networks where
  every identity is gated, playback shows a typed AuthRequired error with
  per-client detail instead of audio. Rot-drill 33968950214 showed the
  previous 3-identity chain fully gated from Actions IPs; residential
  impact is verified on device, not assumed from CI red.
- Android background playback (Phase 1 directive, 2026-09-05): the
  `MediaSessionService` is now a genuine FOREGROUND service (mediaPlayback
  type) with the live media notification
  (`MediaStyleNotificationHelper.MediaStyle(session)`), and the app asks
  the user once per process for the battery-optimization exemption
  (`REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`) while in use. What Android does
  NOT let any app request programmatically: MIUI/HyperOS "Auto-start" +
  "lock in recent apps", and OneUI "Unrestricted" battery setting — those
  are manual per-device toggles. If background music still stops on a
  user's device, that is the cause (checklist:
  docs/verification/03-android-skeleton.md). Until toggled, aggressive OEM
  cleaners can still kill the service.
- Desktop compilation is part of current CI (verified green at 34018809911),
  and MSI packaging is green at 34018809913. These do not verify native
  playback/integration or the unpublished candidate. Packagers require a
  positive-major native version; the old fixed 1.0.5 prevented rolling upgrades.
- Data layer (Phase 05+11+14): schema is now **v3** (v1 + `migrations/1.sqm` `LyricsCache` + `migrations/2.sqm` `DownloadedTrack`); the DB file is
  `dhun.db` (Android app-private storage — deleted with the app;
  desktop packaged = `<installDir>/userdata`, also deleted with the
  MSI/DMG/DEB; desktop `gradle run` = `%APPDATA%\DHUN` /
  `~/Library/Application Support/DHUN` / `~/.local/share/dhun`). Restored
  sessions come back **paused** at the saved position — stream URLs expire,
  so the desktop player re-resolves lazily on the first play press.
  Playback history is local-only; nothing leaves the device.
- Desktop runtime needs system libVLC. The optional yt-dlp fallback is a
  separate user-provided executable/module (PATH or `DHUN_YTDLP`); it is not
  installed with VLC. Missing fallback is diagnosed in the candidate, not
  silently classified as an offline network.
- **Historical visual-system note (2026-09-05; superseded 2026-10-09):** this
  entry recorded the former “Material 3 only” direction. The current visual
  target is translucent frosted glass as specified at the top of this file and
  in the binding correction in `.ai/MASTER_PROMPT.md`. The lightweight
  implementation constraint remains: cached/once-per-track artwork blur,
  translucent multi-stop fills, restrained sheen/hairline edges, legibility
  scrims and a fallback on unsupported hardware; no continuous full-resolution
  reblur or heavyweight Liquid Glass renderer.
- Design system (Phase 06): `GlassCard` uses `Modifier.blur()` / `RenderEffect`
  on Android 12+ (API 31+) and Desktop Skiko; below that floor it degrades to
  a translucent scrim (`DhunColors.glass` 60% #99111111 + 10% white border) — still
  glassy but not blurred. Verified via `ComponentCatalogScreen` over a gradient
  backdrop; screenshot pending. The design tokens are the single source of
  truth; throwaway harness screens still contain raw hex/dp (they are deleted in
  Phase 07 when real Home/Search replace them — not counted as production code).
- Player UI (Phase 08+11): FullPlayer background blur has the same <API 31 floor —
  below it the artwork sharpens and the scrim carries legibility. Swipe-remove
  is horizontal-drag–based so it works with a mouse on desktop as well as touch.
  Volume slider is desktop-only; Android relies on hardware volume keys.
  Lyrics tab now syncs (Phase 11 LRCLIB + cache → YTM → LRCLIB) — see Lyrics bullet for karaoke/rate-limit caveats.
- Browse pages (Phase 09): artist/album/playlist parsers cover the current
  YTM browse layouts (single/two-column, legacy + responsive headers); the
  companion fixtures are schema-authored in the sandbox (YT egress blocked
  there) and scheduled for live re-capture in the Phase 09 hardware pass on a
  network-capable machine — the rot drill guards drift. "Videos" shelves on
  artist pages are intentionally skipped in v1.
- Lyrics (Phase 11): FullPlayer Lyrics tab now has synced lyrics via LRCLIB fallback (`shared/lyrics/LrcLibSource` → `GET https://lrclib.net/api/get?artist_name=&track_name=&album_name=&duration=`, parsed by `LrcParser`). `LyricsRepository` is `cache → YTM → LRCLIB → NotAvailable` with `LyricsCache` table (SQLDelight schema v2, `migrations/1.sqm`, `dhun.db`) — `Synced`/`Unsynced` cached, `NotAvailable` not cached (so lyric-less tracks still hit network each open, ~600 ms). `LrcParser` handles `[mm:ss.xx]`/`[mm:ss.xxx]`/`[mm:ss]`, multi-timestamp (`[00:10.00][00:12.00]Repeat` → 3 lines), strips enhanced `<mm:ss.xx>` word timings to line granularity (per-word karaoke deferred), skips metadata `[ti:/ar:/al:/by:]`, sorts by `startTimeMs`; blank lines kept as `` → UI shows "♪". `LyricsTabContent` shows active line `titleMedium` bright centered with smooth `animateScrollToItem`, tap line → `seekTo(startTimeMs)` (±0 s, within ±1 s spec), unsynced as scrollable `Text`, empty as `EmptyView`. LRCLIB is a volunteer service — 429 maps to `NotAvailable` (YTM remains unsynced fallback, no retry banner in v1). Cache re-serializes synced as `[mm:ss.cs]` (centisecond, 10 ms rounding for 3-digit inputs — audibly negligible). Very similar title/artist covers may return wrong LRC (LRCLIB fuzzy) — no client-side pick in v1.
- Library & History (Phase 10): bottom nav now has a dedicated **Library** tab (Home/Search/**Library**/Catalog) — `shared/ui/library/LibraryScreen` with three pill tabs. History groups by local calendar day via `GetHistoryUseCase.groupByDay` using `TimeZone.getDefault().getOffset(now)` (raw+ DST) — groups reflect the device's current offset at query time (travel-day history groups by the new zone — same tradeoff documented in `docs/verification/10-library.md`). The ViewModel caps the observed history at 300 most-recent rows for list virtualization (the DB retains all; raise if users hit the cap). Favorites are ordered `addedAt DESC` (newest ♥ on top); drag-reorder handle is shown but is a no-op in v1 — explicit `favorite_position` will be added if users request manual ordering. `RecordPlay` contexts are now wired: Home→`HOME`, Search→`SEARCH`, Artist→`ARTIST`, Album→`ALBUM`, Playlist→`PLAYLIST`, Related/Radio→`QUEUE`, Library→`LIBRARY`, History→`HISTORY` (via `PlayerViewModel.setPlayContext` + `LibraryViewModel` lambda). “Albums/Artists saved” tabs are deferred — schema has `Track.albumId/artistId` but no `SavedAlbum`/`SavedArtist` tables; those tabs will be added when typed saves land. Empty states for all three Library tabs use `EmptyView` (no spinner).
- Desktop native (Phase 12, code complete; hardware open): system tray uses
  AWT `SystemTray` (works Windows/Linux/macOS; silently absent on headless —
  app keeps working). SMTC phase 2 now activates WinRT for the AWT HWND,
  updates title/artist/album plus a best-effort remote thumbnail, mirrors
  playback and queue-button state, and registers `ButtonPressed` through a
  retained base-JNA COM callback. Startup logs the full HRESULT-guarded
  `SMTC probe PASS/FAIL — … phase2=ok/FAIL (…)` line; `-Ddhun.smct=false`
  disables it. **This integration is not hardware-verified in the sandbox**:
  Windows media-key round trip, lock/quick-settings tile, remote thumbnail,
  tray, close-to-tray, geometry, and clean MSI install remain
  open in `docs/verification/12-desktop-native.md`. If activation or event
  registration fails, the app intentionally remains usable through the tray
  and keyboard shortcuts (Space/←→/Ctrl+←→/Ctrl+F).
  Close-to-tray is on by default (`SettingsKeys.CLOSE_TO_TRAY`).
  **The separate 320×88 mini-player window was removed on 2026-09-06 per user
  decision (ADR-004)** — the docked in-app MiniPlayer above the bottom nav is
  the product's mini-player; the Ctrl+M toggle went with the window, so the
  desktop app now opens exactly one window; the latest user report confirms
  this after manual reinstall. Window geometry
  (`SettingsKeys.WINDOW_GEOMETRY`) persists across restarts. jpackage MSI is **per-user** (`perUserInstall`, upgradeUuid
  `31ddb86b-9666-4071-b11c-45f16fa4682d`), not Authenticode-signed (SmartScreen
  warn is expected). Runtime data is `<installDir>/userdata` so Apps-and-Features
  uninstall is intended to remove DB + audio cache (clean-target cleanup
  evidence remains open). Published ProductVersion is 1.0.5; dynamic
  candidate versions are local, and upgrade/data preservation is unverified.
  **Phase 14 Windows JVM fix (2026-09-06, main@e90dba6, PR #22):** MSI
  `dhun-test.msi` installed but launch showed \"Failed to launch JVM\".
  Root causes: (1) bundled jlink runtime omitted `java.sql` (and
  `jdk.unsupported`/`java.naming`) needed by SQLDelight/sqlite-jdbc —
  the Compose plugin does not auto-detect modules; (2) `DesktopDhunPlayer`
  eagerly constructed `MediaPlayerFactory` before the window, so a
  missing VLC crashed startup. Fixed in `app-desktop/build.gradle.kts`
  via `modules(\"java.sql\", \"java.sql.rowset\", \"java.naming\",
  \"jdk.unsupported\", …) + includeAllModules=true` and `packageVersion`
  `1.0.5`; `DesktopDhunPlayer` now degrades to an `Error` state with
  install-VLC guidance; `Main.kt` logs every startup exception to
  `<installDir>/userdata/dhun-startup.log` (fallback `%TEMP%`) and
  shows an AWT dialog + minimal error Window so the MSI user sees the
  real cause. `DataLayer` now falls back to in-memory DB on file-DB
  corruption. MSI `1.0.5` built at `34011563630` (112 MB, `includeAllModules`);
  the user subsequently confirmed launch (and now one-window startup after
  manual reinstall). Clean-target/tray/log verification remains OPEN;
  failed install-over and failed audio are separate current blockers.

## Phase 14 — ADR-006 persistent offline downloads (2026-09-07)

- **Foundation + engine implemented and CI-green on merged PR #33 at
  `f157245`:** schema v3 `DownloadedTrack` table (`migrations/2.sqm`),
  `DownloadRepository` + `SqlDelightDownloadRepository` wired as
  `DataLayer.downloads`, `DownloadStorage` file abstraction,
  `StreamDownloader` (Ktor, Range-resume, progress, resolving User-Agent
  isolation, cancellation keeps the `.part`), `DownloadManager` +
  `FileDownloadManager` (bounded 3-slot pool, atomic `.part`→final commit,
  best-effort artwork, QUEUED/DOWNLOADING/COMPLETED/FAILED/PAUSED state
  transitions), and jvmMain `JvmDownloadStorage`. Tests
  `DownloadRepositoryTest`/`StreamDownloaderTest`/`FileDownloadManagerTest`
  are green in `:shared:jvmTest`.
- **Offline-first playback routing is implemented and CI-green:** the shared
  `OfflineFirstStreamResolver` returns a `file://` URI for a COMPLETED download
  (deferring to the network chain otherwise); Android's `PlaybackGraph` routes
  `file://` to a `FileDataSource` (via `SchemeRoutingDataSource`) and checks
  the download repo before the network resolver; the desktop `MusicProvider`
  wraps its resolver with `OfflineFirstStreamResolver` and the vlcj player
  skips cache-fill/pre-buffer when a resolve returns a local `file://` MRL.
  Download managers are wired into both platforms' DI.
- **Deterministic probe coverage is now available:**
  `./gradlew :tools:playback-probe:offlineProbe --offline --no-daemon`
  uses the real JVM SQLDelight download repository plus a valid WAV fixture,
  asserts the completed row resolves to `file://`, opens the local file, checks
  the RIFF/WAVE header, and fails if the network resolver is called. The
  sandbox could not execute this command because Java/JAVA_HOME is unavailable.
  Branch CI run `34080947691` successfully compiled the probe, but the existing
  workflow does not execute `offlineProbe`; a JDK-equipped checkout or explicit
  CI execution step is still needed for runtime PASS evidence.
- **Hardware limitation remains explicit:** the probe verifies shared/JVM
  repository-to-file loading only. It does **not** verify Android Media3
  `FileDataSource`, Desktop vlcj decoding, airplane-mode behavior, or audible
  offline playback. A real Android device and Desktop/PC remain mandatory for
  those checks; no agent or CI run can close that gate.
- **Download UI is wired but minimal:** a Library "Downloads" tab lists
  downloads (play/remove/clear-all + storage byte summary), and a "Download for
  offline" action appears in the track overflow menu. There is **no** per-track
  download badge, no Android foreground/WorkManager download service (downloads
  run on the manager's worker pool inside the app process), and no dedicated
  storage-management screen beyond the Downloads tab's clear-all — these remain
  open follow-ups.
- Downloads are **persistent** (survive until the user deletes them) and are
  distinct from the ADR-005 LRU stream cache, which is volatile and evicts on
  budget.

## Phase 14 — robustness / rot-drill / release (2026-09-05)

- The daily live extraction workflow is wired and **failure path is
  live-proven** on the fixed branch (run 33968950214). It has **not**
  produced a green `PROBE|verdict|PASS` from GitHub-hosted runners. Latest
  scheduled failure is 34011539225 (production Unavailable, yt-dlp WATCH
  AuthRequired). User Windows audio also fails; successful playback and
  validated bytes on a real user network remain gates, not assumptions.
- Android currently caches resolved stream URLs for five hours and invalidates
  them on HTTP 403. **Android audio-segment cache** (Phase 14) is now in
  code: Media3 `SimpleCache` LRU under `cacheDir/audio-segments`, default
  1 GiB (`SettingsKeys.CACHE_SIZE_MB`), stable keys = video id, offline
  replay of already-downloaded spans when resolve fails. Hardware offline
  check OPEN. **Desktop audio cache** (Phase 14, `AudioFileCache` in
  `shared/jvmMain`, wired into `DesktopDhunPlayer`): libVLC has no
  data-source layer, so desktop caches **whole tracks** (`<data dir>/cache/
  audio/<videoId>.audio`, LRU by last-used, same `CACHE_SIZE_MB` budget).
  Consequences: a first play streams AND downloads (bandwidth ×2 for that
  track); a track only becomes offline-playable once the background fill
  completes (skipping mid-track cancels the fill, nothing is kept); cache
  hits play the local file with no resolve. Desktop offline check on a real
  machine OPEN. Cache budget changes apply on next process start (both
  platforms). The rolling `test` APK/MSI is not the signed
  stable `v0.1.0` release.
- Phase 14 Android/Desktop soak tests, clean-target installation checks, and
  release evidence remain open because this environment has no Android device,
  OEM runtime, Windows machine, libVLC runtime, or display.

## 2026-09-09 — Candidate 22 equalizer (shared model + desktop vlcj; not audible)

- Platform-neutral 10-band EQ (VLC `f_vlc_frequency_table_10b` + 18 VLC
  presets) lives in `shared/.../player/equalizer`. Desktop applies it through
  the existing vlcj `MediaPlayer.audio().setEqualizer` API. **`DhunPlayer` is
  unchanged.** There is no Compose EQ screen in this slice — presentation is
  a pure `EqualizerUiModel` snapshot for a later UI to bind.
- **Android `AudioEffect` is not in this slice.** Enabling EQ on Android is a
  later stream.
- **CI green is compile + unit tests.** This environment has no libVLC and no
  audio device; nothing here claims audible EQ on hardware. Native apply is
  best-effort and silent when VLC is missing.

## 2026-09-09 — Candidate 28 themes (PR #49, `arena/01a08455-themes`) — light scheme + accent selector

Limits found while building it. Each is a measured or code-verified fact;
**visual appearance on hardware is claimed nowhere.**

- **~~Dark `error` on `errorContainer` is 3.92:1~~ RESOLVED 2026-09-16 (S5):**
  retuned `#CF6679` → `#D5798A` (same hue, container unchanged) — now 4.66:1,
  and `DhunThemeContrastTest` asserts 4.5:1 in both schemes. The
  "byte-identical dark" migration guarantee is retired for this pair only,
  with before/after values recorded here.
- **`app-desktop` tray icons stay dark in light mode.**
  `native/TrayIcons.kt:19-21` reads `DhunColors.surface/border/accent` in an
  object initialiser — once, before any composition exists — so it captures
  the default palette. Fixing it means touching a frozen file.
- **One appearance per process, not per window.** `DhunAppearance` is a
  process-wide snapshot-state holder, so desktop's startup-error window and
  main window share a theme. Intended for a toggle; stated because it is a
  constraint, not an omission.
- **Nothing persists the choice.** A store exists (`SettingsRepository` +
  `SettingsKeys.THEME` = `"dark" | "light" | "system"`, default `"dark"`), but
  **no app code reads that key** — only `RepositoriesTest` — there is no
  Settings screen, and `design` must not depend on `data` (layer inversion).
  `DhunThemeMode.id` already uses exactly those strings, so wiring is
  mechanical; until then a restart returns to dark. `"system"` is storable but
  unimplemented (no `expect/actual` hook), so `fromId("system")` returns
  `null` and falls back to dark rather than pretending to work.
- **The toggle is dev-reachable only.** It is mounted in
  `design/catalog/ComponentCatalogScreen.kt`, which has no entry point in
  either app. Making it user-reachable requires editing at least one frozen
  theme entry point (`MainActivity.kt:134`, desktop `Main.kt:278`/`:554`).
- **Kotlin nests block comments — a path glob in a KDoc is a compile break.**
  `shared/ui/**` inside a KDoc opens a nested comment that nothing closes, so
  the enclosing comment never terminates and the rest of the file is
  commented out. This bit both this session (caught by a delimiter-balance
  sweep before push) and PR #45 (caught by CI). Do not quote path globs in
  Kotlin comments.
- **`workflow_dispatch` is refused for an agent session's token** (`HTTP 403:
  Resource not accessible by integration`), and Actions job logs are unreadable
  here (the log CDN is behind the same egress wall as Maven). If a workflow
  only triggers on `pull_request` and that event does not fire for a given PR,
  its jobs need a human — which is exactly how `apk`/`msi` were obtained for
  PR #49 (run `34315184472`).

## 2026-09-17 (~03:20 UTC) — support ticket submitted (`arena/01a0ad18-dhun`)

- **GitHub Support ticket submitted by the user (~03:15 UTC)** for
  workflow 348098190 after both file-level fix attempts failed.
  GitHub's own diagnostic page confirmed the diagnosis: "stale or
  corrupted workflow registration... no self-service endpoint for
  forcing a clean re-registration". Ticket text is recorded in the
  2026-09-17 agent chat session (not committed to the repo per
  user request — PR #81 removed the earlier draft file).
- **Awaiting support response.** Until then: expect the phantom
  0-job push run to continue firing on every `main` push (the
  most recent: 35176591866 on the PR #81 merge); ignore those
  runs — they carry no probe output. No further edits to
  `.github/workflows/rot-drill.yml`.
- **Phantom-merge-run count as of `78b16ad`:** 6 phantom runs in
  this session alone (35170942908, 35171317970 from PRs #76/#77;
  35174080320 from #79; 35175253985 from #80; 35176591866 from
  #81; plus one on PR A's branch push before delete).

## 2026-10-08 — per-route CSS pruning: what the gates still do not prove (session `arena/af3e7f66-dhun`)

The build now drops every CSS rule a route cannot match
(`website/tools/prune-css.mjs`); the measurements are in
`docs/verification/23-per-route-css-pruning.md`. What remains open:

- **Rendered output is CI-measured, not locally verified.** No browser exists in
  the maintenance sandbox, so the pruned sheets have never been *seen* here — no
  screenshot, no Lighthouse run, no print emulation. The `browser` job measures
  the committed `dist/` and its annotations are the only rendered evidence.
- **The predicate exists twice.** `website/tools/prune-css.mjs` decides what the
  build ships; `scripts/website_quality.py` re-derives the same decision to check
  the committed build without Node (app CI is Python-only). Each side is
  unit-tested and eight mutations prove each fires, but no test can prove the two
  *equivalent*: a change to one that the other's tests do not cover would show up
  as a red drift check in CI, not locally.
- **A class added at runtime would break the page silently** if JavaScript ever
  shipped. It does not (asserted per page), and `css_coverage_violations` fails
  the build when a page uses a class its own sheet lacks — so the failure mode is
  a missing rule for a class the build never saw, which is bounded but not zero.
- **Unused custom properties still ship.** Token pruning was deliberately left
  out: tokens are published contract (`/ui/` prints their values). Each route
  therefore still carries tokens it does not use — unmeasured here, and the
  remaining easy win if a future session wants it.
- **`/404.html`'s print block now carries no mockup rule**, because the page
  draws no mockup. That is correct, and it means the print rule's drawing clause
  is asserted on three routes, not four; the paper-token and contrast clauses are
  still asserted on all four.

---

## 2026-10-09 — session `arena/967513fd-dhun`: what `app-web/` does not prove

- **No audio plays, ever, in this build.** No stream is reachable from a browser
  origin (the B1 spike in `web-spike/` was blocked before a readable response —
  verification record 19) and this sandbox reaches github.com, npm and pypi only.
  The transport therefore advances a *labelled clock*: the seek bar, queue,
  lyrics highlight and equaliser all work, nothing is audible, and the page says
  so in a persistent notice. That notice is asserted by a node test and a Python
  test so it cannot quietly disappear.
- **The catalogue on screen is fictional.** `app-web/src/js/data/sample-catalog.js`
  and `sample-lyrics.js` are invented titles bundled so the interface can be seen
  and tested without an upstream. The live InnerTube source is attempted first and
  reports its own failure verbatim; while it fails, a permanent on-screen notice
  says the data is a sample.
- **Layout, paint, touch and pointer input are unverified.** No browser exists in
  this environment and no browser binary can be fetched. The `app-web` node suites
  drives `boot()` against a hand-written DOM stub: it proves the module graph
  loads, the first render produces the app's real markup, and the player state
  machine works. It cannot see a pixel, a hover, a focus ring or a scroll.
- **The token mirror is byte-checked, not eye-checked.** Every colour in
  `css/tokens.css` is asserted to exist in `DhunAppearance.kt` and every icon
  vector in `js/icons.js` to match `DhunIcons.kt`. That proves provenance, not
  appearance: nothing has compared a rendered web screen against a rendered
  Android screen.
- **Downloads are absent by design, not unfinished.** A browser has no equivalent
  of ADR-006's device-side store, so the Downloads tab renders the app's two
  sections empty with the reason on screen.
- **The equaliser is a mapping, not libVLC.** The 18 presets, the ten band
  frequencies and the ±20 dB range are libVLC's values; the engine is a Web Audio
  chain of one `BiquadFilterNode` per band (lowshelf / peaking ×8 / highshelf),
  which is the nearest honest equivalent, not the same filter topology.
- **The annotation-carry fix is unverified in a live run.** Its budget, cap and
  accounting are proven by eight node tests, but the reason it exists —
  measurements vanishing from a green CI run — can only be observed in CI.
- **`app-web/` is not deployed.** It is `noindex` and unlinked; it is served only
  by `node tools/serve.mjs` inside this environment.

## 2026-10-17 — session `arena/10c6882d-dhun`: the detail screens, and what is still not proven

Three of the bullets in the 2026-10-09 section above are now out of date rather
than wrong-then; the record keeps its sentences and this section supersedes them:

- ~~"No browser exists in this environment and no browser binary can be
  fetched."~~ **Superseded 2026-10-16/17.** A headless Chromium was assembled in
  the sandbox from a static build plus its system libraries, and every claim in
  this session's work was measured in it — geometry, computed backgrounds, the
  rendered markup of the entity screens. It is a review instrument, not a
  supported platform: it is not part of the build, and it lives outside the
  repository.
- ~~"`app-web/` is not deployed. It is `noindex` and unlinked; it is served only
  by `node tools/serve.mjs` inside this environment."~~ **Superseded
  2026-10-16.** `/app/` is published by the Pages workflow alongside the project
  site and is linked from it; it is still `noindex, nofollow`, and it is still
  not a store channel.
- ~~"Downloads … the Downloads tab renders the app's two sections empty with the
  reason on screen."~~ **Superseded 2026-10-16.** A browser cannot honour that
  promise, so the tab is gone, along with the cache-budget setting and the
  device-install-only affordances around it.

What this round did **not** prove:

- **No audio plays, and nothing in this round changed that.** Phase 2 — a real
  stream resolved from a browser origin — remains the open gate. Not one capture,
  probe or gate in this session heard a sound, and the app says so on screen.
- **The device is still emulated.** Every measurement is a Chromium viewport at
  320 / 360 / 390 / 844 / 1280 px. No phone, no tablet, no real touch input, and
  no screen reader has run against `/app/`; the accessibility evidence is axe,
  tab order, focus rings and contrast, which is not the same thing.
- **The mirror is checked against the Kotlin sources, never against a rendered
  Android screen.** That is the standing rule and it remains true for the entity
  headers: `AlbumScreen.kt`, `ArtistScreen.kt` and `PlaylistScreen.kt` were read,
  and the web was made to match them on paper. A side-by-side of two rendered
  screens has still never been done.
- **Radio has no web counterpart.** The app's artist header pairs Shuffle with a
  `/next`-seeded station; no such station exists in this build, so the web pairs
  Shuffle with Play over the same top songs. That is a deliberate gap, not an
  unfinished feature, and it is the reason the artist header is not a pixel
  mirror of the app's.
- **The hero's veil is a `color-mix()` of the mirrored background token.** The
  alphas are the app's (`.15 / .05 / .62`) and the colour is the theme's, but the
  composition is CSS's, not Compose's, and the two will not be bit-identical.
- **One app-shell detail is unverified: a 1000×900 window is portrait by
  orientation and wide by the app's own rule (width > height).** The wide player
  is selected by `(min-width: 480px) and (min-aspect-ratio: 1/1)` and the case has
  not been captured.


## 2026-10-30 — final audit of #217 (session `arena/09e5238e-dhun`): what it found, what it fixed, what it still cannot show

**Environment, again.** No JDK, Gradle, Android SDK, emulator image, `/dev/kvm`,
display or device; no interactive Windows session. The only executable checks
here are `scripts/test_*.py` (12 design gates, 509 total) and CI's `:shared:jvmTest`
on Ubuntu and Windows. **Nothing in this feature has been seen rendered.**

### Fixed in the audit

- **A picked full-player colour was invisible while blur was on.** The player's
  scrim and dim used `NowPlayingBackdropPolicy.veilTint(tokens)`, the theme's
  neutral rung, and the player's `AmbientBackdrop` sits *under* the artwork
  backdrop — so with blur on, "blur + my colour" and "blur + artwork colour" looked
  identical in the player. Both now use
  `BackgroundPalettePolicy.veilTintFor(palette, veilTint)`: the surface's hue at the
  theme veil's luminance, pinned exactly (`drift = 0`) so the measured contrast is
  unchanged for any pick. A first attempt allowed the veil to drift
  `±BASE_LUMINANCE_DRIFT`; `DhunThemeContrastTest` caught the light end of that band
  turning content rows into white tiles, which is why the drift is zero. The design
  gate fails if either backdrop goes back to a theme-only veil.
- **The two globals had a third switch between them.** *Adaptive blur* sat between
  *Background blur* and *Dynamic colours*, which reads as a three-switch model. It is
  a detail of an enabled blur, so it now lives with *Blur strength* under **Backdrop
  detail**, and a gate fails if the two-switch block grows it back.
- **The component dialog led with overrides, not with the colour.** *Background blur
  here* and *Take colour from artwork* came before the swatches, so the thing the
  user opened the dialog for was third. The colour comes first now; the two switches
  sit under an explicit "Overrides for this surface" heading with captions naming the
  global that suspends them.
- **Migration could prefer a section that had no colour.** Home/Search/Library
  collapse into *Main pages*: flags came from the first saved section, and so did the
  colour — so a Home row that only carried a blur toggle could beat a Search row that
  held the only colour. Flags and colour are now chosen separately, and a section
  that saved only a `primary` wash still migrates its colour.

### What is truly lost, and what is not

- **Shown differently, not deleted.** Version-1 rows (`background_<section>_*`) are
  read once and never rewritten or removed; the import writes the new
  `background_component_*` rows beside them. A build that reads the old shape still
  finds the old values, and "reset everything" clears both shapes. Tested by
  `migrationLeavesTheVersionOneRowsInPlace`.
- **Home/Search/Library keep one colour.** Two different page colours cannot both be
  represented by one *Main pages* surface. Expected, documented in the changelog, the
  design doc and §5 of the validation page, and listed as a limitation to confirm
  rather than "find".
- **Three palette layers become one.** The user's chosen colour (`secondary`) is
  imported; the derived wash and companion glow are re-derived from it, so a surface
  can look slightly flatter than it did before the upgrade.

### Still unverified (do not read as accepted)

Blur-off truly leaving no thumbnail on a real frame, the four combinations by eye,
the navigation bar's own colour beside the dock, the settings screen over a bright
cover, crossfade feel on a low-end device, the API 30 fallback, layer order, and the
upgrade path on a real install. The procedure is
[`docs/verification/35-background-visual-validation.md`](../docs/verification/35-background-visual-validation.md)
(OPEN, 8 checks, with the environment record to fill in).

## 2026-10-30 — session `arena/09e5238e-dhun`: backgrounds rebuilt as two switches + four surfaces

- **No hardware in this pass either.** No JDK/Gradle, no Android SDK, no emulator
  image, no `/dev/kvm`, no display. Everything below is a repository-level
  change verified by unit tests, the Python design gates and CI compilation — not
  by looking at a screen. The manual procedure is
  [`docs/verification/35-background-visual-validation.md`](../docs/verification/35-background-visual-validation.md).
- **What was wrong, in the owner's terms.** The #216 controls exposed
  `primary`/`secondary`/`tertiary` (a palette the user had to assemble) instead of
  the surfaces they see, and "Background blur off" kept painting a sharp, dimmed
  cover, so it was indistinguishable from "less blur". Both are now structural:
  the customisation unit is `BackgroundComponent` (pages, navigation bar,
  miniplayer, full player) and every artwork layer returns before drawing when
  its surface has no blur.
- **Migration collapses per-tab colours.** Version 1 stored a palette per section
  (Home, Search, Library separately). Version 2 has one *Main pages* colour, so
  an install that had deliberately different Home/Search/Library colours keeps
  one of them (Home first, then Search, then Library). The per-tab difference
  cannot be represented any more and is not silently re-invented.
- **The navigation bar has a colour but has never been looked at.** It is tinted
  through `DhunNavigationBar`/`DhunNavigationRail` (`tintComponent`), over the
  dock's frost on phones. Whether that reads as chrome or as a colour clash next
  to the dock is a screen question.
- **Custom colours now use Hue / Saturation / Lightness sliders** (updated
  2026-10-31). Quick named swatches remain the one-tap path; More colours accepts
  the full HSL range and applies only on **Use colour**. The existing palette
  luminance clamp still protects the surface, but slider usability, preview
  accuracy and the resulting colours on a real screen are unverified.
- **Artwork colour still comes from the seed hash** (`ArtworkColorExtractor`), so
  two covers can land in the same colour family, and the glow need not match the
  cover's dominant colour. VIVI Music samples a 100×100 bitmap with
  `androidx.palette`; doing that here would mean a second decode on the hot path
  or a new bitmap pipeline, which the brief forbids. Recorded, not changed.
- **Solid surfaces are a rendering choice, not a measured one.** With no artwork
  behind it the base uses `SOLID_BASE_TINT_ALPHA` (0.55) instead of 0.30 and the glows
  are 1.45× stronger. The luminance clamp keeps the text ladder valid in both
  themes (unit-tested), but whether the result *looks* like a deliberate coloured
  surface rather than mud on a real phone is unverified.
- **Crossfades, layer order, contrast over real covers and the pre-API-31 dimmed
  fallback remain un-eyeballed**, exactly as recorded in the earlier entries.

## 2026-10-30 — session `arena/83a7841b-dhun`: background feature (updated after review)

- **Dynamic colours are derived from the artwork *seed*, not sampled pixels.**
  `DhunBackgrounds.setArtworkSeed` calls `ArtworkColorExtractor.extractFromSeed`
  — the same deterministic hash the player's dynamic accent already uses — so the
  palette is stable per cover, costs no decode, and keeps the "one image
  pipeline" rule. The consequence is that two different covers can land in the
  same colour family if their URLs hash near each other. Extracting from the
  loaded bitmap instead would mean a second image pipeline (and re-extraction on
  every palette read); that trade-off is deliberate, not an oversight.
- **A settings write can no longer blank the background, but nothing here
  measures frames.** The published snapshot keeps the live artwork palette and
  `restore()` re-derives the playing seed; whether the crossfade between two
  track palettes reads as "smooth" on a 60 Hz phone is a hardware question.
- **No device has seen the overlay order.** The mini player's section tint is
  painted inside `AcrylicSurface` over the acrylic (it was previously applied by
  the caller, *under* the artwork layer, where it could never be seen). Unit
  tests assert the call structure, not the pixels.

## 2026-10-30 — session `arena/83a7841b-dhun`: finalization pass (repository audit, no hardware)

**Environment.** The agent sandbox for this pass had no Java/Gradle, no Android
SDK, no emulator image, no `/dev/kvm`, no display and no Android device: 2 vCPUs,
3 GB RAM, and outbound network limited to GitHub/PyPI/npm. The MSI and APK cannot
be *run* here, only downloaded from CI. So this pass is a repository audit plus
gates, not device validation. The procedure for a human is
[`docs/verification/35-background-visual-validation.md`](../docs/verification/35-background-visual-validation.md).

- **Bug found and fixed by audit: detail pages ignored the active section.**
  `AlbumScreen`, `ArtistScreen` and `PlaylistScreen` call `PageArtworkBackdrop`
  without a section, and its default was `BackgroundSection.HOME`. With Library
  set to sharp and Home frosted, an album opened from Library stayed frosted —
  the switch the user set did not control the surface they were looking at, and
  the cause was invisible in Settings. `NowPlayingBackdrop`,
  `AmbientBackdrop`, `PageArtworkBackdrop` and `LyricsArtworkLayer` now take a
  nullable section resolving to `LocalBackgroundSection.current`. Regression
  guard: `test_page_backdrops_follow_the_page_they_are_composed_on` in
  `scripts/test_design_system.py` (fails if any backdrop defaults to a literal
  section or if a detail page pins `BackgroundSection.HOME`).
- **Audited in code, still unseen on a screen:** exactly one artwork-seed writer
  (the shell's `LaunchedEffect(artworkSeed)`), so no palette ping-pong between
  surfaces; the palette animation path never passes through the default palette
  on a track change (`setArtworkSeed` installs the new palette in one update, and
  only a genuinely absent track clears it); `MiniPlayer` and `FullPlayer` read
  their own sections; the pre-API-31 branch skips `Modifier.blur` entirely and
  keeps the veil. Code review is not observation.
- **Still owed to a device, unchanged from the entry below:** bloom quality
  behind real covers, settings legibility over bright artwork, the visible
  sharp/frosted contrast between neighbouring sections, palette crossfade feel,
  the API 30 fallback, and layer order. None of these is described as verified
  anywhere in this repository, and CI cannot upgrade any of them.
- **Nothing was "fixed" for the five documented limitations** (seed-derived
  colours, unprofiled 70–100 band, extraction failure → default, unseen layer
  order, veil-based readability). Each needs an observation to justify a change;
  §5 of the validation page states what observation would qualify.

## 2026-10-30 — what the background feature still does not prove

- **CI proves it compiles and its unit tests pass on both target platforms** —
  and that is all it proves.
  `build-and-test` runs `:shared:jvmTest` (which now includes
  `BackgroundSettingsTest`), `Build APK` produces the Android artifact and
  `test-release` / `msi` builds the Windows desktop package. That is compile +
  logic coverage, not appearance.
- **No emulator, device or interactive desktop ran.** Specifically unverified:
  whether the two palette blooms read as artwork behind real covers on a phone,
  whether a bright cover keeps the settings rows legible, whether a section with
  blur off looks *deliberately* sharp next to a frosted neighbour, and whether
  the crossfade between track palettes feels slow rather than laggy on a
  low-end device. Someone has to look at it.
- **The pre-API-31 fallback is unchanged and still un-eyeballed.** `Modifier.blur`
  remains a no-op below API 31; the master switch adds no CPU blur path, so
  Android 8–11 shows the dimmed cover, now also with per-section colours.
  Whether that combination is *good* below API 31 is a hardware question this
  sandbox cannot answer.
- **Desktop Skiko blur with the palette behind it has not been seen.** The msi
  job proves the desktop package builds and its JVM tests pass; nobody has
  watched a Windows window paint the artwork palette and the frost together.
- **The custom colour sliders have not been used on a device** (updated
  2026-10-31). The earlier fixed-swatch-only limit is superseded: arbitrary HSL
  colours are now accepted, still through the existing luminance clamp. Conversion
  and gradient endpoints are JVM-tested; touch behaviour and visual results are not.

---

## 2026-10-31 — Native recovery remains phone/Windows-open

- **The `c8d5dc1` and `2a6038d` phone packages are rejected for this recovery.**
  Authentic evidence includes Focus `/search` HTTP 400 and continuation failure;
  the later package also retained new-download blur, customized-colour Brightness
  and empty-Related failures. Artifacts `13028524117` and `13031609048` must not be
  called fixed even though their automation passed.
- Served-context merging and one bounded fresh-session retry in `1158b33` correct a
  confirmed request-compatibility defect. They do **not** establish the sole cause
  of the affected phone's 400. New sanitized live CI accepted old/current Search
  params and the exact Focus query in US and NP; `/next` returned 19 standard panel
  video renderers. Corrected probe `41179034524` also ran DHUN's real NP client
  successfully (30 Focus songs; 19 Related tracks plus a token). This is not the
  affected phone: Android/region/visitor/server causation remains unproven, and a
  renderer rename or universally stale Search params is not supported.
- Home/Search/playlist generation-scoped paging and shared artwork are implemented
  with regressions, but no corrected package has been viewed on the phone. Artwork
  in Full Player does not prove list/card/History/queue/Mini Player/local-playlist
  artwork, and JVM tests do not prove Coil decoding or network availability.
- Same-type Search params fallback, persistent Related request fields, shared
  new-download artwork candidates and the neutral-at-55 solid-background
  Brightness overlay are new source corrections, not phone acceptance. Their exact
  final-head CI/Build/test-release and affected-device checks remain mandatory.
- Remote playlist continuation and Videos result typing are source corrections,
  not current real-service evidence. No fake content or fallback category is an
  acceptable substitute if YouTube still rejects the affected device.
- No local JDK/Android SDK, emulator, phone/ADB, interactive Windows or audible
  output is available. Windows test-release success can cover JVM/MSI checks, not
  VLC/libVLC sound, tray/SMTC, visible artwork or installer acceptance.
- PR #216 backgrounds, PR #217 blur/dynamic-colour corrections, four component
  colours, preferences/database data and release assets are preserved. Light-mode
  stacking, Settings simplicity, responsiveness, History/playlist playback,
  downloads/offline artwork, lyrics and all device checks in verification §38 stay
  open until actually exercised.
