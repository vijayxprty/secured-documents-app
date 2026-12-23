# DocuBuds 2.0.0 verification

Version code 14. Signed production-variant APK using the original signing identity. Version 2.0.0 replaces the published 1.5.1-review3.1 download; the review suffix is removed. The version label does not add security guarantees.

## Scope
Same tested revision 3 interface, 8dp Add-label spacing and transparent floating dock. Relative to the tested dock update, only version metadata and two About labels changed. Storage, keys, authentication, vault format, dependencies and permissions are unchanged. No cloud, account, backup or recovery added.

## Checks for this build
- Cached offline signed build succeeded.
- 21 unit tests passed: zero failures/errors/skips. Release lint has zero errors.
- APK package/version verified: com.docubuds.app, 2.0.0, version code 14.
- APK signature verified; certificate matches v1.5.0. No Internet or network-state permission.
- Source comparison confirms the version-only change from the already-tested dock fix.

## Existing native evidence and limits
The underlying UI/data-preservation flows were exercised on an API 35 emulator: in-place upgrade, retained fictional records, notes, search/filters, duplicate skipping, original-byte sharing checksum, synthetic camera capture, light/dark navigation, manual/one-minute lock, final-action reachability and larger-text layouts.

This metadata-only build was not subjected to a new physical-device/OEM or complete OCR/PDF/editing regression. It is not independently security-audited.

Install over the existing app; do not uninstall or clear storage. No backup/recovery exists; device/key loss, uninstall or data clearing can permanently lose local data. Exported copies and screenshots leave vault protection.

APK SHA-256: `d95c6351a9e1ba3d1203dc913cf8645fa71eb1bcadf61d4285b2ee845b68eebc`

No personal vault data, test-device files or private signing material are included in the source update or release assets.
