# DHUN Web (`/app/`)

Documentation for the static browser client deployed at `/app/` (`app-web/`).

> **Scope:** DHUN is a free, open-source, cross-platform, **multi-source** music client ([PRD §1](../PRD.md#1-product-definition-and-source-of-truth)). Native builds currently use YouTube / YouTube Music; this separate browser build reads **JioSaavn** via unofficial community wrappers (`saavn.dev`, `saavn.sumit.co`, `saavnx.vercel.app`). Spotify is planned and deferred pending technical, account, policy, legal, playback, privacy and cost review.
>
> **Status:** The UI, library and player pass Chromium checks in CI, but live deployed-origin audio playback and wrapper reliability remain unverified ([IMPLEMENTATION-STATUS.md](IMPLEMENTATION-STATUS.md)).

## Overview

`app-web/` is a zero-dependency static web app (HTML, CSS, ES modules, manifest and service worker) with no DHUN server and no user account. Likes, playlists, history and settings stay in browser IndexedDB (with `dhun.web.v3` localStorage fallback). When upstream wrappers fail, the app shows the exact host errors and falls back to a clearly marked silent sample catalogue.

## The priority order

1. **Honesty** — every control works or explains why it cannot; no fake playback or invented progress.
2. **Real audio** — playback comes only from catalogue stream URLs via `<audio>`.
3. **Zero backend cost** — static hosting only; requests go directly from the browser to the catalogue.
4. **DHUN design** — dark-first frosted glass using shared app tokens.
5. **Cross-device shell** — responsive mobile/desktop layout and keyboard shortcuts.
6. **Polish** — visual and interaction refinement after the rules above hold.

## Core rules and checks

| Rule | Checked by |
|---|---|
| Static only, no DHUN backend | CSP in `app-web/src/index.html`; `scripts/test_app_web.py`; `ADR-008` |
| Real playback & honest errors | `app-web/src/js/player.js`, `api.js`; `app-web/tests/` |
| Sample catalogue labelled & silent | `app-web/src/js/demo.js`, `components.js`; `scripts/test_app_web.py` |
| Unsupported features stay absent (no downloads, no offline audio, no equalizer, no lyrics, no account sync) | `scripts/test_app_web.py`; `scripts/website_claims.py` |
| Shell cached offline (not audio/API) | `app-web/src/sw.js`, `app-web/tools/build.mjs`; `website/tests/browser.mjs` |
| No tracking, indexing or framing | `noindex, nofollow` + frame guard in `main.js`; `scripts/test_repo_health.py` |

## Documents

| Document | Topic |
|---|---|
| [PRD.md](PRD.md) | Product goals, scope and non-goals |
| [TRD.md](TRD.md) | Platform, CSP, storage, service worker and accessibility |
| [APP-FLOW.md](APP-FLOW.md) | Boot, routing, user journeys and error states |
| [UI-UX-DESIGN.md](UI-UX-DESIGN.md) | Layout, tokens, components, contrast and motion |
| [DATA-SCHEMA.md](DATA-SCHEMA.md) | IndexedDB schema, legacy migration and JSON export/import |
| [PROVIDER-INTEGRATION.md](PROVIDER-INTEGRATION.md) | JioSaavn wrappers, failover, errors and sample catalogue |
| [PLAYBACK.md](PLAYBACK.md) | Queue, repeat/shuffle, stream picking and Media Session |
| [SECURITY-PRIVACY.md](SECURITY-PRIVACY.md) | Network requests, local storage, CSP and framing rules |
| [TESTING.md](TESTING.md) | JS tests, Python checks, Playwright suite and test gaps |
| [RELEASE-DEPLOYMENT.md](RELEASE-DEPLOYMENT.md) | Versioning, GitHub Pages deployment (`/app/`) and rollback |
| [RUNBOOK.md](RUNBOOK.md) | Troubleshooting catalogue, playback, storage and caching |
| [RESEARCH-REGISTER.md](RESEARCH-REGISTER.md) | Browser research notes and verification links |
| [DECISIONS-AND-CHANGES.md](DECISIONS-AND-CHANGES.md) | Browser design decisions and doc changelog |
| [USER-GUIDE.md](USER-GUIDE.md) | End-user guide, shortcuts and troubleshooting |
| [ARCHITECTURE.md](ARCHITECTURE.md) | Module map, boot flow and subsystems |
| [DEVELOPMENT-GUIDE.md](DEVELOPMENT-GUIDE.md) | Running, building, testing and contributor rules |
| [IMPLEMENTATION-STATUS.md](IMPLEMENTATION-STATUS.md) | Verified checks vs unproven items |
| [IMPLEMENTATION-PLAN.md](IMPLEMENTATION-PLAN.md) | Current state, known issues and next steps |
| [KNOWN-LIMITATIONS.md](KNOWN-LIMITATIONS.md) | Plain-language summary of current browser limits |

### Native documentation mapping

See [`docs/README.md`](../README.md) for the native app docs:

- `docs/PRD.md` → [PRD.md](PRD.md) · `docs/TRD.md` → [TRD.md](TRD.md) · `docs/app-flow.md` → [APP-FLOW.md](APP-FLOW.md)
- `docs/ui-ux-design.md` → [UI-UX-DESIGN.md](UI-UX-DESIGN.md) · `docs/implementation-plan.md` → [IMPLEMENTATION-PLAN.md](IMPLEMENTATION-PLAN.md)
- `docs/backend-schema.md` → [DATA-SCHEMA.md](DATA-SCHEMA.md) · `docs/INSTALL.md` → [USER-GUIDE.md](USER-GUIDE.md)
- `docs/development/` → [DEVELOPMENT-GUIDE.md](DEVELOPMENT-GUIDE.md) · `docs/decisions/` → [DECISIONS-AND-CHANGES.md](DECISIONS-AND-CHANGES.md) (`ADR-008` & `ADR-010` apply)
- `docs/research/` → [RESEARCH-REGISTER.md](RESEARCH-REGISTER.md) · `docs/verification/` → [IMPLEMENTATION-STATUS.md](IMPLEMENTATION-STATUS.md)
- `docs/runbooks/` → [RUNBOOK.md](RUNBOOK.md) · `docs/releases/` → [RELEASE-DEPLOYMENT.md](RELEASE-DEPLOYMENT.md)
- `docs/legal/` → [SECURITY-PRIVACY.md](SECURITY-PRIVACY.md) (`app-web/src/js/data/web-legal.js` holds the in-app texts; not legally reviewed)
- `docs/ux-audit.md` (not mirrored yet) · `docs/METROLIST_PARITY.md` & `docs/history/` (native-only)

## Deployment & shortcuts

Deployed at `https://99ggprooo00-code.github.io/DHUN/app/` by the site workflow.

**Keyboard:** `Space` play/pause · `N` / `P` next/previous · `→` / `←` seek 5s · `↑` / `↓` volume · `M` mute · `S` shuffle · `R` repeat · `/` search · `?` shortcuts · `Esc` close dialog/player.
