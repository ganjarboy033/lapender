# Gallery Lab — Android gallery starter

**DEV BAGJA / KRUZENLAB** · Independent clean-room implementation study

This project is the first bounded implementation slice produced by applying three Replica workflow skills to the public product information for [LavenderPhotos](https://github.com/kaii-lb/LavenderPhotos): `replica-recon`, `replica-design`, and `replica-build`.

It is not the LavenderPhotos app, is not affiliated with its developer, and does not use its source code, images, logos, app copy, signing identity, or private APIs. It reconstructs a small, common gallery workflow from public feature descriptions and a public reference screenshot, using an original name, palette, strings, and implementation.

## What's in this starter

- Local photos and videos queried through Android MediaStore.
- Date-organized media timeline.
- Folder/album grouping and per-album browsing.
- Local favourites saved in app preferences.
- Filename/album search.
- Basic media preview dialog with album/date context.
- Runtime media permission request.
- GitHub Actions workflow that builds a debug APK and uploads it as an artifact.

## Not implemented yet

Cloud/Immich backup, remote storage shares, tags, trash/restore, album groups, secure folder, biometric protection, offline image editing, video editing, cross-provider favourite sync, metadata/EXIF viewer, copy/move, full media picker integration, and actual settings controls. These are tracked as `no` in `replica/features.csv`; they are not represented by fake working buttons.

## Project map

```text
app/                         Android Kotlin + Jetpack Compose starter
.github/workflows/           Debug APK build workflow
replica/recon.md              Screen/flow/component/data recon
replica/features.csv           Feature matrix (yes / partial / no / skip)
replica/design/tokens.json     Design token source
replica/design/tokens.css      Web token equivalent
replica/design/components.md   Component behaviour and state specs
replica/design/contrast.py     WCAG contrast checker (Python stdlib only)
validate_project.py             Static JSON/XML/CSV/path sanity checks
replica/build-log.md           Honest per-screen implementation status
```

## Build

### GitHub Actions

1. Create a new repository under your GitHub account and upload this project.
2. Push it to `main` (or `master`).
3. Open **Actions → Android Debug Build**.
4. Download the `gallery-lab-debug-apk` artifact from the successful run.

### Local build

Requirements: JDK 17 and Gradle 8.9.

```bash
gradle --no-daemon :app:assembleDebug
```

Output:

```text
app/build/outputs/apk/debug/app-debug.apk
```

The current execution environment did not have Gradle or an Android SDK available and could not access dependency repositories, so a local APK build could not be verified here. Treat the source as a starter until GitHub Actions reports a successful build and it has been tested on a physical Android device.

## Validation

```bash
python3 validate_project.py
python3 replica/design/contrast.py replica/design/tokens.json
```

Expected result for the included tokens: 11 of 11 configured contrast pairs pass. This is a token-pair check, not a substitute for checking every rendered state on-device.

## Next increments

1. Device QA of permission states, especially Android 14+ partial photo/video access.
2. A dedicated immersive viewer and video playback.
3. Room-backed local database for tags, trash and user-created albums.
4. Safe file operations using Storage Access Framework.
5. Separately designed encryption/key-management threat model before secure-folder work.
6. Provider integration and conflict-safe sync before any cloud backup implementation.

## Reference and attribution

- Public product overview and feature claims: https://github.com/kaii-lb/LavenderPhotos
- Public listing: https://f-droid.org/packages/com.kaii.photos/
- Public Favourites reference screenshot: https://f-droid.org/repo/com.kaii.photos/en-US/phoneScreenshots/Favourites.png
- Workflow method: https://github.com/Jakeschincariol/replica-skill

Gallery Lab is an independent starter. The original LavenderPhotos repository states GPL-3.0; no source files from it are included here. Review the original project license and your own dependencies separately before distribution.
