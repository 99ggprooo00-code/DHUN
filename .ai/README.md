# `.ai/` — agent operating files

Working instructions, plans and incident notes for AI agents and maintainers. Product code lives in `shared/`, `app-android/`, `app-desktop/`, `app-web/` and `tools/`; user docs live in `docs/` and `README.md`.

## Boot checklist

1. Read [PRD §1](../docs/PRD.md#1-product-definition-and-source-of-truth) for the authoritative **multi-source** direction (native YouTube Music, browser JioSaavn, Spotify planned/deferred).
2. Check `git status`, active branch and current build/workflows—do not switch the session branch or treat historical notes as live status.
3. Read `.ai/ROADMAP.md` (**CURRENT ACTIVE TASK**), `MASTER_PROMPT.md`, `DEBUG_LOG.md`, `KNOWN_LIMITATIONS.md` and `WEBSITE_PLAN.md`.

## Key rules

- **Design & browser scope:** Follow [the glass design spec](../docs/design/glass-system.md) across native and `app-web/` (`website/` shares the shell and tokens). Generate GitHub Pages links for the `/DHUN/` base path.
- **Honest status & evidence:** Keep source presence, unit tests, CI, hardware checks and deployed-origin verification distinct. Report what was actually run.
- **Safety & destructive actions:** Keep destructive confirmations visible with pending/success/failure states until the operation succeeds.
- **Releases:** Rolling `beta` (`beta-release.yml`, `scripts/beta_version.py`) is public and replaces prior beta assets after gates pass; versioned releases are immutable.
- **Maintenance:** Update `.ai/ROADMAP.md` and `.ai/KNOWN_LIMITATIONS.md` every session, log major incidents in `.ai/DEBUG_LOG.md`, update `THIRD_PARTY.md` for new dependencies, keep secrets/personal data out of the repo, and write an ADR before changing locked extraction/architecture choices.
