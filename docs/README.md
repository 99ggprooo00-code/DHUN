# DHUN documentation

> **Start here:** [PRD §1 (product direction)](PRD.md#1-product-definition-and-source-of-truth) · [Provider capability matrix](research/05-source-capability-matrix.md) · [ADR-010](decisions/ADR-010-multi-source-provider-direction.md) · [Claims alignment audit](research/06-multi-source-claims-audit.md)

These docs cover the Kotlin Multiplatform native app (YouTube Music), the static marketing site (`website/`) and the separate browser build at `/app/` (JioSaavn). Spotify remains planned and deferred.

## Releases and installation

- [Install guide](INSTALL.md) — fixed `v1.00.002` and rolling **DHUN beta** installers, upgrade and backup rules
- [DHUN beta](https://github.com/99ggprooo00-code/DHUN/releases/tag/beta) · [Rolling beta notes](releases/rolling-beta.md) — rolling public prerelease replaced on each passing build
- [Fixed `v1.00.002`](https://github.com/99ggprooo00-code/DHUN/releases/tag/v1.00.002) · [Release policy](releases/RELEASE-POLICY.md) — release immutability rules and gates
- [Security policy](../SECURITY.md) — supported channels, signing limits and vulnerability reporting

## Product & technical specs

- [PRD](PRD.md) — product scope, goals, action contracts and acceptance criteria
- [TRD](TRD.md) — architecture, platform boundaries, design tokens and quality gates
- [Application flow](app-flow.md) — user journeys, lyrics, downloads and error states
- [UI/UX design](ui-ux-design.md) — frosted-glass visual system, player behavior and accessibility
- [Backend & data schema](backend-schema.md) — local persistence (no custom DHUN backend)
- [Implementation plan](implementation-plan.md) · [UI/UX audit](ux-audit.md) — defect fixes, audit checklist and test strategy

## Web client (`/app/`)

Checked by `scripts/web_player_docs.py` (`npm run check:docs`):

- [Web overview](web-player/README.md) — priorities, enforced rules and native doc mapping
- [Architecture](web-player/ARCHITECTURE.md) — module map, routing, storage and service worker
- [Implementation status](web-player/IMPLEMENTATION-STATUS.md) — verified checks vs unproven release items
- [Known limitations](web-player/KNOWN-LIMITATIONS.md) · [Development guide](web-player/DEVELOPMENT-GUIDE.md)

## Key references

- **Verification & rollbacks:** [Pre-PR #196 native rollback](verification/39-pre-pr196-native-rollback.md) · [Native recovery ledger](verification/38-native-application-recovery.md) · [Browser mirror check](verification/29-web-app-mirror.md)
- **ADRs:** [ADR-002 (FullPlayer)](decisions/ADR-002-fullscreen-player-design.md) · [ADR-006 (Offline downloads)](decisions/ADR-006-offline-music-downloads-architecture.md) · [ADR-008 (Browser target)](decisions/ADR-008-browser-web-player-target.md)
- **Agent operating docs:** [MASTER_PROMPT](../.ai/MASTER_PROMPT.md) · [ROADMAP](../.ai/ROADMAP.md) · [DEBUG_LOG](../.ai/DEBUG_LOG.md) · [KNOWN_LIMITATIONS](../.ai/KNOWN_LIMITATIONS.md) · [WEBSITE_PLAN](../.ai/WEBSITE_PLAN.md)

> Keep verification claims distinct: source presence, unit tests, CI, native hardware checks and deployed-origin browser runs are separate levels of proof.
