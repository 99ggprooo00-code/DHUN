# DHUN (धुन)

A free, open-source, cross-platform, multi-source music client. **YouTube / YouTube Music is the first implementation priority.** Native Android and Windows builds currently use YouTube Music via unofficial access. **Spotify is planned, not implemented**, pending technical, account/Premium, policy, legal, playback, privacy and cost review.

A separate experimental browser client uses JioSaavn via community wrappers ([browser guide](docs/web-player/USER-GUIDE.md)); live catalogue and audio playback remain unverified.

[Download beta](https://github.com/99ggprooo00-code/DHUN/releases/tag/beta) · [Install guide](docs/INSTALL.md) · [Beta release notes](docs/releases/rolling-beta.md) · [Changelog](CHANGELOG.md)

> **Experimental prerelease:** Beta builds are not stable. Upstream YouTube changes can break playback, the Android APK uses a public test key, and the Windows MSI is unsigned. Back up your data before uninstalling.

## Download and install

Rolling beta installers:

- **Android 7.0+:** [universal APK](https://github.com/99ggprooo00-code/DHUN/releases/download/beta/dhun-beta.apk) (recommended) · [arm64-v8a](https://github.com/99ggprooo00-code/DHUN/releases/download/beta/dhun-beta-arm64-v8a.apk) · [armeabi-v7a](https://github.com/99ggprooo00-code/DHUN/releases/download/beta/dhun-beta-armeabi-v7a.apk)
- **Windows:** [per-user MSI](https://github.com/99ggprooo00-code/DHUN/releases/download/beta/dhun-beta.msi) (install VLC separately for desktop audio; SmartScreen warnings may appear)

To update, install the new beta over the existing app—uninstalling Android removes your local library and downloads. GitHub release metadata holds SHA-256 digests. The fixed [v1.00.002 prerelease](https://github.com/99ggprooo00-code/DHUN/releases/tag/v1.00.002) is separate; see the [install guide](docs/INSTALL.md) for checksums and upgrade warnings.

## Features (native apps)

- Search and browse YouTube Music tracks, artists, albums and playlists
- Keep a local library with liked songs, playlists, history and downloads
- Play and queue tracks with shuffle, repeat and lyrics (when available)
- Use background playback and media controls (Android notification; Windows tray)

## Limits and privacy

- **Browser vs native:** The JioSaavn browser client does not provide offline audio, an equalizer or lyrics.
- **Third parties:** Not affiliated with YouTube, Google, JioSaavn or Spotify. Playback relies on upstream services and can stop working; permission questions for native extraction and downloads remain open ([YouTube policy notes](docs/research/03-youtube-youtube-music.md)).
- **Privacy:** No DHUN account or cloud library. Data stays local, though searches and playback expose your IP address to providers. Read the draft [privacy notice](legal/privacy.md) and [terms](legal/terms.md) before use.

## Project links

- [Issues & feature requests](https://github.com/99ggprooo00-code/DHUN/issues/new/choose) · [Security](SECURITY.md) · [Release policy](docs/releases/RELEASE-POLICY.md) · [Product direction](docs/PRD.md)
- [GPL-3.0](LICENSE) · [Third-party notices](THIRD_PARTY.md) · [Open-source licenses](legal/open-source-licenses.md)

## Website

This file is the repository quick start. The [DHUN project website](https://99ggprooo00-code.github.io/DHUN/) is published separately from `website/` via GitHub Actions (`build_type: workflow`); see the [site publishing runbook](docs/runbooks/publishing-the-site.md).
