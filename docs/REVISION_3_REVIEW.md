# Revision 3 Android UI review build

Revision 3 began with `1.5.1-review3` (version code 11). The review update was `1.5.1-review3.1` (version code 12), including the Add spacing and transparent dock correction. It is superseded by **2.0.0** (version code 14), with the same functionality. See [current verification](VERIFICATION_2.0.0.md).

## UI changes

- Lavender-to-sage light background and a dark violet/teal treatment, with a subtle static pattern.
- Overview/Spaces browsing, a real pinned-record highlight, compact space rows and existing space action menus.
- Sticky vault search and a raised circular Add button; Notes, Dates and Settings retain their existing destinations.
- Document illustrations and an original-attachment panel leading to the existing viewer. Illustrations are symbols, not cached document thumbnails.
- Readable search inputs/filter dropdowns, consistent controls and a responsive header for smaller screens/larger text. Content is bounded on wider screens.
- Existing lock/welcome, notes, reminders and settings adopt the palette. Navigation/sheet entrance animations were removed. Donation remains a non-sticky line in Settings only.

The future prototype concepts (dedicated password-manager layout, bundles/checklists, unified page tray and related-record layouts) were not implemented. Existing saved logins, local password generator/review, scanning/page tools, OCR, record history, archive/trash, reminders and original-file sharing remain available.

## Preservation boundaries

Only `MainActivity.java`, the new presentation-only `VaultVisuals.java` and the review version metadata changed in the app. Existing storage/key classes, scanner, providers/receivers, manifest, resources, dependencies and tests remain unchanged. Representative authentication, lock, import/duplicate, viewer/export, clipboard and note-save method bodies were compared as Java tokens to exclude formatter-only differences.

No vault schema, migration, key format, authentication policy or backup/recovery mechanism was added. The one-minute inactivity policy and screenshot/export behavior remain the existing behavior. This is not an independent security audit.

The merged APK has no Internet or network-state permission. No runtime dependency, account, cloud service, analytics, advertising, subscription, paid asset or paid service was introduced.

## Completed checks

- Offline cached Android build: `testDebugUnitTest assembleRelease lintRelease` succeeded.
- Existing unit suite: **21 tests, 0 failures, 0 errors, 0 skipped**.
- Release lint: **0 errors**; existing/non-blocking warnings remain.
- Signed APK certificate matches v1.5.0; Android accepted an in-place update on the dedicated API 35 ARM64 emulator without uninstalling/clearing storage.
- All six pre-update fictional records/notes remained searchable. New note autosave/reopening, spaces, pinning, document details and live search/filter reset were exercised.
- Multi-file share-to-app review detected identical content under different filenames; skipping duplicates retained the record count.
- Existing original-file viewer and Android sharing were exercised with a local test receiver. The received 47-byte fixture matched the original SHA-256.
- Camera permission/preview/capture saved a synthetic page as a new record; the earlier records and new note remained present.
- Light/dark navigation and manual lock/phone unlock were exercised.
- Final APK stayed unlocked before one minute, locked after the inactivity limit and reopened through phone authentication with the retained vault.
- 320dp at 130% system text and 800dp tablet layouts were captured and reviewed. The narrow header wrapping found during review was corrected.

## Limits and review installation

Testing used fictional emulator data. Physical phones/OEMs, real fingerprint/face sensors, the full OCR/PDF/editing regression matrix, every file type and independent security review were not rerun for this UI change. Source preservation and passing checks are not a guarantee of zero security risk.

Install the supplied signed review APK **over the existing app**. Do not uninstall or clear storage to install it. There is no backup/recovery; uninstall, data clearing, device loss or loss of the required device key can permanently lose local data. Exported files and allowed screenshots are outside vault protection.

This source branch excludes APKs, vault files, test-vault data, local screenshots/logs, private signing material and credentials. The signed APK is a release asset rather than a Git-tracked file. The landing page points to the updated review APK. A later build must use a version code greater than 14 to update this installation.
