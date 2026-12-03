# Project State — Enjaz

## Current baseline
- Package: `com.enjaz.app`
- Baseline release: `0.5.0`
- Existing study data remains in its original storage; the general achievement list uses its own preferences file.

## This update: share-to-achievements
- Accepts Android `ACTION_SEND` intents with text MIME types.
- Extracts the first HTTP(S) URL from shared text and pre-fills the achievement title, URL, and remaining description.
- Opens the app directly on the general achievements screen and presents the add dialog.
- Shared content is only pre-filled; the user must confirm Save before anything is stored.
- Adds the app to Android's text-sharing targets.
- Enables the Android build workflow on pull requests.

## Validation status
- Source and manifest changes committed on `feature/share-to-achievements`.
- Automated build and runtime regression tests: pending CI.
- Manual share validation still required with YouTube, Facebook, TikTok, Instagram, and a plain text URL.
- Confirm existing study tasks, plans, reports, notifications, and saved achievements remain intact after upgrade.

## Reliability constraints
- Do not replace or migrate the existing study-data store.
- Do not store temporary content:// media URIs as durable links.
- Preserve the current package ID and signing configuration.
- Do not mark the update complete until CI and device regression checks pass.
