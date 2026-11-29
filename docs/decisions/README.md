# Architecture Decision Records (`docs/decisions/`)

Write an ADR only for decisions with real alternatives and a blocking scenario. Product direction lives in [PRD §1](../PRD.md#1-product-definition-and-source-of-truth) and stack rules in `.ai/MASTER_PROMPT.md`.

- [ADR-001](ADR-001-extraction-engine.md) — Extraction engine / tokenless client chain
- [ADR-002](ADR-002-fullscreen-player-design.md) — Full-screen Now Playing design lock (2026-09-05)
- [ADR-003](ADR-003-parallel-identity-chain.md) — Staged wave parallel identity chain (2026-09-06)
- [ADR-004](ADR-004-remove-separate-miniplayer-window.md) — Remove separate desktop mini-player window; use docked in-app MiniPlayer (2026-09-06)
- [ADR-005](ADR-005-next-track-prebuffering-and-temp-cache.md) — Next-track pre-buffering, temp cache lifecycle and stream isolation (2026-09-06)
- [ADR-006](ADR-006-offline-music-downloads-architecture.md) — Persistent offline downloads: schema v3, range-resume and offline-first routing (**Accepted**, 2026-09-07)
- ADR-007 *(Proposed, unfiled — PR #54)* — Android PO-token / attestation contingency (implement only on triggers T1/T2 with explicit approval)
- [ADR-008](ADR-008-browser-web-player-target.md) — Browser player target & boundaries (**Accepted**, amended 2026-10-16: ships at `/app/` with no DHUN backend/proxy)
- [ADR-009](ADR-009-marketing-site.md) — Static marketing site (**Proposed**, 2026-10-08; "no player/PWA" clause superseded for `/app/` by ADR-008 amendment)
- [ADR-010](ADR-010-multi-source-provider-direction.md) — Multi-source direction (**Accepted**, amended 2026-10-28: native YouTube kept, Spotify planned/deferred pending all gates, no web IFrame)
