# Build log — Gallery Lab

| Screen | Date | Status | What is included | Missing / risk |
|---|---|---|---|---|
| S01 Main media timeline | 2026-12-02 | partial | MediaStore image/video query, chronological date grouping, 3-column thumbnails | No paging/caching index; query performance and Android-version permissions need device QA |
| S02 Albums | 2026-12-02 | partial | Album bucket grouping, cover preview, count | Custom album CRUD, sorting, album groups absent |
| S03 Single album | 2026-12-02 | partial | Filters timeline to selected bucket | Rename/delete/move and long-lived album identity absent |
| S05 Favourites | 2026-12-02 | partial | Persisted favourite URI set and date grouping | Does not sync with external favourite providers or cloud |
| S06 Search | 2026-12-02 | partial | Local display-name and album substring search | Search by date/tags, filters, paging absent |
| S04 Media preview | 2026-12-02 | partial | Preview image/video thumbnail, save action, basic album/date context | Not a full-screen video player or dedicated viewer |
| S12 Settings | 2026-12-02 | partial | Explicitly labelled placeholder cards | Actual appearance/privacy/backup settings absent |

## Build validation

- Source written clean-room in Kotlin + Jetpack Compose; no source files or assets copied from LavenderPhotos.
- GitHub Actions workflow included to assemble a debug APK and upload it as an artifact.
- Local APK build not yet verified: this execution environment has no Gradle installation and cannot reach dependency repositories. Do not treat the included source as a tested APK until CI succeeds on GitHub Actions.

## Next build increment

1. Test permission paths on Android 12, 13, 14 and newer, including selected-only media access.
2. Replace the preview dialog with a dedicated immersive viewer and proper video playback.
3. Add a Room-backed index for tags, trash, favourite metadata and user-created albums.
4. Add safe file operations with Storage Access Framework and explicit confirmation.
5. Design secure-folder architecture independently before implementing encryption or biometric access.
6. Add cloud sync only after a provider contract, conflict model and failure/retry strategy are designed.
