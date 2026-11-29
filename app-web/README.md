# `app-web/` — DHUN browser app

Static browser client for DHUN, sharing the native dark-first frosted-glass shell with no server, no account and no runtime dependencies.

> **Product scope:** DHUN is a free, open-source, cross-platform, **multi-source** music client ([PRD §1](../docs/PRD.md#1-product-definition-and-source-of-truth)). Native builds prioritize YouTube / YouTube Music; this separate browser client reads **JioSaavn** via community wrappers (`saavn.dev`, `saavn.sumit.co`, `saavnx.vercel.app`). Spotify is planned and deferred.

## Commands

```bash
node tools/serve.mjs 4173     # Serve src/ locally at http://0.0.0.0:4173/
npm test                      # Run 340 tests (node --test, no network)
node tools/build.mjs          # Copy src/ -> dist/ and verify shell assets
npm run gen:icons             # Regenerate src/js/icons.js from DhunIcons.kt
```

## Structure

| Path | Role |
|---|---|
| `src/js/main.js`, `router.js`, `shell.js` | Boot, frame refusal, hash routing, app bar, nav and mini player |
| `src/js/api.js`, `demo.js` | JioSaavn wrapper failover, error formatting and silent sample fallback |
| `src/js/player.js`, `player-ui.js` | Queue, shuffle/repeat, stream resolution, Media Session and full player |
| `src/js/library.js`, `app-storage.js`, `indexeddb-storage.js`, `transfer.js` | Local likes, playlists, history, settings and JSON export/import |
| `src/js/views.js`, `components.js`, `shortcuts.js`, `dom.js` | Screens, UI components, keyboard shortcuts and safe escaping |
| `src/js/legal.js`, `markdown.js`, `data/web-legal.js` | Browser legal pages (`data/legal-content.js` is native-only and excluded from `dist/`) |
| `src/js/pwa.js`, `src/sw.js` | Service worker registration and best-effort shell asset caching |
| `src/css/tokens.css`, `src/js/icons.js` | Mirrored design tokens and generated icon paths (do not hand-edit `icons.js`) |

## Behavior and limits

- **Host failover:** Remembers the last working JioSaavn host and races backups on failure; shows exact host errors instead of faking results.
- **Silent sample fallback:** When all hosts fail, falls back to a clearly badged sample catalogue (`demo: true`) with no audio streams.
- **Browser boundaries:** No offline audio downloads, equalizer, lyric service, server sync or iframe embedding.
- **Service worker:** Caches only the static app shell on a best-effort basis (`offlineReady` stays `false` until verified; audio/API responses are never cached).

## Checks & deployment

- `npm test` (340 tests), `scripts/test_app_web.py` and `website/tests/browser.mjs` (local Chromium/axe checks; does not prove deployed-origin audio).
- Deployed under `/app/` via the GitHub Pages site workflow; see [docs/web-player/](../docs/web-player/README.md) for architecture, status and troubleshooting.

## Keyboard shortcuts

`Space` play/pause · `N` / `P` next/previous · `→` / `←` seek 5s · `↑` / `↓` volume · `M` mute · `S` shuffle · `R` repeat · `/` search · `?` help · `Esc` close sheet/player.
