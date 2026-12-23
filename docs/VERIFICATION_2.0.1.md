# DocuBuds 2.0.1 verification

Version code 15, original signing identity. Offline, free and ad-free; no new permissions, dependencies, accounts, cloud or recovery.

## Fixes
- Replace decorative document artwork with real PNG/JPEG/HEIC/platform-supported image and first-page PDF previews wherever attachment records appear: vault/space lists, search, pinned overview, attachment details, archive/trash, dated records and import review.
- Keep original filenames readable; show actual file type/size and original attachment names under custom record titles. Preserve provider names, including Unicode; use unique typed fallbacks only when no name is supplied.
- Infer missing/generic MIME from known extensions for existing records without migrating or rewriting them, including viewing, sharing, OCR, crop/rotate and image-to-PDF entry checks.
- Respect EXIF orientation; downsample previews before allocating full-resolution pixels. Thumbnail decoding runs on one background worker with a bounded queue and 4 MB bitmap cache. Non-previewable files do not need their content read just to show a type icon.
- No plaintext thumbnail files. Temporary source byte arrays are cleared; cached/view bitmaps are released on lock, backgrounding and activity destruction. Stale in-flight results cannot reappear after lock. Managed-memory/OS erasure is not guaranteed.
- Damaged/unsupported files fall back to a format label rather than fake paper content; the original remains available.
- Remove the empty subfolder heading in document-only spaces.
- On explicit file rename, update a single-file Document title only when it still equals the previous filename; leave other/custom titles and multi-file groups alone. Validate rename input and update the modified time. No automatic renaming of existing records.

## Completed checks
- Offline signed build and release lint passed: zero lint errors (60 non-blocking warnings).
- 33 unit tests passed, zero failures/errors/skips, including 12 filename/MIME/rename regression tests.
- Standalone native checks on the actual production decoder/loader code: PNG/JPEG, genuine HEIC, PDF first page, EXIF rotation, a 70-megapixel image decoded to <=320px, corrupt-file fallback, bounded cache, cache/view clearing on lock, cancelled in-flight results, zeroed temporary input arrays and no new reads while locked or for TXT thumbnails.
- Real API 35 signed-app upgrade retained all eight existing fictional records. Imported ten synthetic files into Personal IDs, including blank-name and generic-MIME cases; all 18 records remained after further use and authentication.
- Actual encrypted-file previews checked in import review, list, search, pinned overview, detail and image/PDF viewers, in light/dark.
- File rename and subsequent search checked. Custom/multi-file title preservation is covered by unit tests.
- Shared HEIC bytes matched the source fixture SHA-256. Original attachment bytes are never regenerated from thumbnails.
- Real-app one-minute lock with thumbnails loaded and unlock/data retention checked.
- Existing storage/key classes, manifest/resources, receiver/provider classes and prior tests are byte-identical; no vault format, authentication or backup policy changes. MainActivity integrates preview lifecycle handling and the UI/metadata fixes.

## Limits
Native checks used an API 35 emulator and synthetic documents, not personal files. HEIC/AVIF decoding depends on the device's platform codec; unsupported encodings receive a fallback. No new physical-device/OEM or comprehensive OCR/PDF-editing regression matrix or independent security audit was performed.

Platform references: [ImageDecoder](https://developer.android.com/reference/android/graphics/ImageDecoder), [supported formats](https://developer.android.com/media/platform/supported-formats), [PdfRenderer](https://developer.android.com/reference/android/graphics/pdf/PdfRenderer).

Install over the existing app; do not uninstall or clear storage. No backup/recovery exists; uninstall/data clearing/device or key loss can permanently lose local data. Exported files and screenshots are outside vault protection.

APK SHA-256: `7e5647004e8be7226035a6ffe3c52e04b1191ec42f9d4d4dd34ea9a3ba03c2db`

Only source, tests and verification are committed. No personal vault files, fixture app/assets, local screenshots/logs or private signing credentials are included in the repository or release.
