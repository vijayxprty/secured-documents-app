# DocuBuds 1.5.1-review3.1 verification

Version code 12. Published review APK using the existing signing identity; not an independently audited security release.

## Change
Revision 3 UI with an 8dp Add-label gap and transparent floating-dock surroundings. Scroll content can pass behind the controls, while a measured bottom inset keeps final actions reachable. Existing authentication, storage, record formats and action callbacks are unchanged. No new dependencies, network permissions, backup or recovery.

## Completed checks
- Offline signed Android build succeeded; 21 existing unit tests passed with no failures/errors/skips.
- Release lint: zero errors (60 non-blocking warnings).
- APK package/version checked; certificate matches v1.5.0; no Internet or network-state permission.
- API 35 emulator: in-place update retained the six original fictional records/notes; note autosave, search/filter reset, duplicate skipping, original-byte sharing checksum, synthetic camera capture, light/dark navigation and manual/one-minute inactivity lock were exercised.
- Dock correction: main screens captured in light/dark; all eight fictional QA records retained; Add opens the existing sheet; final Settings action scrolls fully above the controls in both themes; 320dp/130% text and 800dp layouts reviewed.
- Final packaging changes only version metadata/About text relative to the tested dock fix.

## Limits and installation
Physical phones/OEMs, real fingerprint/face sensors and the complete OCR/PDF/editing regression matrix remain unverified for this UI update. Passing checks do not establish zero security risk.

Install over the existing app. Do not uninstall or clear storage: there is no backup/recovery, and uninstall/data clearing/device or key loss can permanently lose the vault. Exported copies/screenshots are outside vault protection.

APK SHA-256: `bbb1855d291a815c04ea41b034fd2bdac479f45d605289b52554b323042ccd4a`

No vault data, test-device files or private signing credentials are in this source update or release assets.
