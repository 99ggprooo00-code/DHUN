# Provider research (`docs/research/`)

Start with [PRD §1](../PRD.md#1-product-definition-and-source-of-truth) and [ADR-010](../decisions/ADR-010-multi-source-provider-direction.md) (**Accepted**). DHUN is multi-source: YouTube / YouTube Music is first priority; Spotify is planned and deferred. Research notes are not implementation, permission or legal advice.

- [01 — Extraction spike](01-extraction-spike.md): dated Phase 01 extraction evidence
- [02 — 2026-10-20 baseline](02-baseline-audit-2026-10-20.md): historical baseline audit
- [03 — YouTube / YouTube Music](03-youtube-youtube-music.md): 2026-10-28 primary recheck; native own-client path and policy/download risks
- [04 — Spotify](04-spotify.md): 2026-10-28 primary recheck; API/SDK surfaces and account/policy/privacy/cost gates
- [05 — Capability matrix](05-source-capability-matrix.md): platform/provider support, privacy, gaps and R1–R12 risks
- [06 — Claims alignment audit](06-multi-source-claims-audit.md): repo-wide claim discrepancies and fixes ([matching-file inventory](06-multi-source-match-inventory.md))

**Evidence labels:** `[P]` primary source · `[R]` repo inspection · `[T]` named test · `[H]` historical runtime/hardware · `[S]` secondary source · `[U]` unverified.
