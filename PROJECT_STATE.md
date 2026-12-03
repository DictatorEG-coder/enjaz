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

## Dictator Tools adoption
- Added root `AGENTS.md` based on the shared Dictator project instructions.
- CI now runs `testDebugUnitTest`, `lintDebug`, and `assembleDebug` on pull requests.
- Central manifest created at `DictatorEG-coder/Dictator-Updates/apps/enjaz/stable.json` with `published: false`.
- Central contract: appId `enjaz`, packageName `com.enjaz.app`.
- No updater client or release publisher has been enabled yet.
- Existing build uses a repository-hosted `app/debug.keystore`; Release signing identity has not been verified. Do not publish an APK or mark the manifest published until the installed certificate and secure signing arrangement are verified.
- Never create or replace a signing key as part of this work; preserve the currently installed app's signing identity.

## Reliability constraints
- Do not replace or migrate the existing study-data store.
- Do not store temporary content:// media URIs as durable links.
- Preserve the current package ID and signing configuration.
- Do not mark the update complete until CI and device regression checks pass.
