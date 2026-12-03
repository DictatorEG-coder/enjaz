# Enjaz project instructions

Follow the shared engineering workflow in `DictatorEG-coder/Dictator_Tools-`:
inspect → plan → implement → test → security review → report.

## Project identity and compatibility
- Android application ID: `com.enjaz.app`.
- Keep the application ID stable; it is part of Android's install and data identity.
- Preserve existing SharedPreferences files and keys. Never reset or migrate user data casually.
- Do not change the existing signing identity. Verify the certificate of the installed/release APK before preparing an update.
- Keep app source, dependencies, configuration, and app-specific secrets in this repository. The central `Dictator-Updates` repository stores public APK releases and manifests only.

## Engineering rules
- Inspect the actual Kotlin/Compose implementation before changing behavior.
- Prefer small, reviewable changes and reuse existing dependencies.
- Validate external intents, URLs, downloaded files, and all other untrusted inputs.
- Perform network, file, and expensive work off the main thread.
- Handle offline mode, retries, cancellation, process death, low storage, and malformed responses.
- Keep user-visible operations recoverable; do not mark an item complete or an update installed before the operation succeeds.
- Avoid N+1 access patterns and repeated parsing. Cache immutable/static data when appropriate.
- If a future database is introduced: index frequent lookup/sort fields, avoid `SELECT * `, batch related reads instead of N+1 queries, and paginate long lists in batches of 20 with explicit Load More.
- Do not add a database or large framework unless the actual product requirements justify it.

## Update system
- Use the central manifest contract from `DictatorEG-coder/Dictator-Updates`.
- Fetch manifests over HTTPS; validate app ID, package name, channel, and versionCode.
- Reject downgrades and unsupported versions.
- Download only the declared APK; verify exact size and SHA-256 before opening Android's installer.
- Let Android enforce signing-certificate continuity. SHA-256 is not a substitute for APK signature verification.
- Never embed `DICTATOR_UPDATES_TOKEN`, keystore bytes, passwords, or other secrets in source code or the APK.
- Publish only a verified APK signed with the same established app signing identity.
- A successful CI build alone is not release approval.

## Verification
- Add focused tests for behavior changes and defects.
- Run unit tests, lint, and the APK build where the environment supports them.
- Test upgrade installation over the existing app before publishing.
- Regression-test study tasks, plans, reports, reminders, settings, saved items, and shared-link intake.
- Exercise offline mode, interrupted downloads, bad hashes, insufficient storage, and installer cancellation for update changes.
- Report exactly what was tested and what remains unverified.
