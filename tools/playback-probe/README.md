# DHUN Playback & Extraction Probe

Validates DHUN's extraction and playback stack across live YouTube extraction and offline file playback.

## Entry points

| Task | Purpose |
|---|---|
| `./gradlew :tools:playback-probe:run` (`MainKt`) | Live search, stream URL resolution, Range fetch + container check, related tracks, offline `file://` check and engine diagnostics |
| `./gradlew :tools:playback-probe:offlineProbe` (`OfflineMainKt`) | Deterministic ADR-006 offline check using SQLDelight + bundled WAV fixture (`network-calls=0`) |
| `./gradlew :tools:playback-probe:smokeProbe` (`SmokeMainKt`) | Live smoke check across home feed, search filters, suggestions, related tracks, lyrics and streams |

## Output protocol

Emits machine-parsed `PROBE|<step>|<status>|<detail>` lines (kept in sync with `Main.kt` / `OfflineMain.kt`):

### Live probe (`:run`)
- `PROBE|environment|INFO|Java <version> (<vendor>) on <os> <osVersion> (<arch>)`
- `PROBE|version|PASS|WEB_REMIX <version> ...` or `FAIL|...` (aborts with `PROBE|verdict|FAIL|metadata path broken ...`)
- `PROBE|engine-version|PASS|yt-dlp <version>` / `INFO|yt-dlp not available in environment` / `PASS|NewPipeExtractor v0.26.5` (watch-only)
- `PROBE|search|PASS|<count> music-song results` + `SEARCH|<n>|<title> | <artist> | <id>` (failure exits 1 with `PROBE|verdict|FAIL|search broken`)
- `PROBE|home-feed|PASS|sections=<n> continuation=<true|false>; <kind>` / `FAIL|<error>`
- `PROBE|home-more|PASS|...` / `SKIP|...` / `FAIL|<error>`
- `PROBE|resolve|PASS|via <chain> ...` or `ENVIRONMENT_BLOCKED` / `UNAVAILABLE` / `FAIL` (via `classifyResolverFailure`)
- `PROBE|stream|PASS|HTTP <code> | <contentType> | <bytes>B | <magicHex> | <container>` / `FAIL|...` / `SKIP|resolve failed`
- `PROBE|related|PASS|<count> related tracks` + `RELATED|<n>|<title> | <artist>`
- `WATCH|own-client|...`, `WATCH|ytdlp|...`, `WATCH|newpipe-stream|...` (`OK` / `ENVIRONMENT_BLOCKED` / `UNAVAILABLE` / `BROKEN`, diagnostic only)
- `PROBE|verdict|<PASS|FAIL|ENVIRONMENT_BLOCKED|UNAVAILABLE>|<statusText>` (`extraction-pipeline-healthy` / `extraction-pipeline-broken` / `youtube-runner-bot-gated` / `external-extraction-service-unavailable`). **Exit 0 only on `PASS`.**

### Offline probe (`:offlineProbe`)
- `PROBE|offline-resolve|PASS|<file-uri> | network-calls=0`
- `PROBE|offline-load|PASS|<headerSize>B WAV header | <fileSize>B local file`
- `PROBE|offline-verdict|PASS|completed-download-resolves-and-loads-without-network`
- Failures emit `PROBE|offline-resolve|FAIL|...`, `PROBE|offline-load|FAIL|...` and `PROBE|offline-verdict|FAIL|<reason>`.

`classifyResolverFailure` maps explicit gate markers (`LOGIN_REQUIRED`, `SIGN IN TO CONFIRM`, `NOT A BOT`, `BOT DETECTED`, `BOT-GATING`) to `ENVIRONMENT_BLOCKED`.

## CI integration

**`.github/workflows/extraction-health.yml`** (workflow ID `360655315`) runs `:offlineProbe` then `:run` daily at `17 4 * * *` UTC (replaces deleted `rot-drill.yml` / `rot-drill-daily.yml`).

- Verifies both exit codes and `PROBE|offline-verdict|` / `PROBE|verdict|` lines (`offlineProbe` failure is always `FAIL`).
- `FAIL` opens/comments on `[rot-drill] Live extraction probe failed`; `PASS` comments on and closes it.
- `ENVIRONMENT_BLOCKED` and `UNAVAILABLE` warn and exit non-zero (2 / 3) so unverified streams never pass silently; `rot-drill-<run_id>` keeps `rot-drill.log` for 14 days.
- Runs with zero jobs are trigger noise, not a verdict.
