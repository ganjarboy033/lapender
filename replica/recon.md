# Recon map — LavenderPhotos (Android)

**Workflow:** `replica-recon`  
**Reference:** kaii-lb/LavenderPhotos  
**Date:** 2026-12-02  
**Build target:** an independent Android gallery starter for DEV BAGJA / KRUZENLAB  
**Scope chosen for this run:** local media browsing core — timeline, albums, favourites, search, and a media detail preview. This is a bounded first vertical slice, not a claim to reproduce every LavenderPhotos feature.

## Sources

| # | Source | URL | What it supports | Confidence |
|---|---|---|---|---|
| 1 | Public repository README | https://github.com/kaii-lb/LavenderPhotos | Published feature inventory, Android platform, Kotlin statement, installation/build notes, screenshots inventory | High |
| 2 | F-Droid listing | https://f-droid.org/packages/com.kaii.photos/ | Public distribution record and app description | High |
| 3 | Favourites screenshot | https://f-droid.org/repo/com.kaii.photos/en-US/phoneScreenshots/Favourites.png | Timeline grouping by date, simple page header/back affordance, light canvas, square media tile | High for that screen only |
| 4 | GitHub releases | https://github.com/kaii-lb/LavenderPhotos/releases | Public release notes and current published release page at time of review | High |

**Source limitations:** The run used public README/listing material and the publicly displayed Favourites screenshot. It did not log into an account, inspect app source code, decompile an APK, access private APIs, or copy assets. Other screen behaviours listed below are documented by the README but have not been independently clicked through in a live installation. Those are marked inferred/documented rather than observed.

## Core loop

Find a photo or video in the local library, browse it in a date-organized timeline or album, search for it, then open it for viewing or save it to favourites.

## Screens

| ID | Screen | Route / how to reach | Purpose | Key components | States seen / required |
|---|---|---|---|---|---|
| S01 | Main media timeline | App launch / Photos tab | Browse local photos and videos chronologically | Top bar, date sections, media grid, bottom navigation | Filled (documented); empty, loading, permission denied, partial access, error (required) |
| S02 | Albums | Albums tab | Browse device folders and user-organized albums | Album cards/list, cover thumbnail, item count | Documented; empty/loading/error required |
| S03 | Single album | Tap album | Browse only media in an album | Album header, media grid, selection affordance | Inferred from flexible album feature; required states |
| S04 | Single media viewer | Tap a media item | View a photo or video | Full-screen media, navigation, action bar | Inferred from offline editing and quick-info flows; image/video/error states |
| S05 | Favourites | Favourites tab | Revisit saved media | Date groups, media thumbnails, back/header | Screenshot observed; empty and loading required |
| S06 | Search | Search entry | Find media by name, date or tag | Search field, filter mode, results list/grid | Documented; empty/no-results/loading/error required |
| S07 | Media information | Viewer action | Read metadata for the selected item | Metadata rows, file details | Documented as Quick Info; detail fields inferred |
| S08 | Tags | Media action / tag manager | Organize media with tags | Tag chips, add/remove controls | Documented; all UI details inferred |
| S09 | Trash | Navigation / management action | Review recently trashed media | Date/sort groups, restore/delete actions | Documented; UI details inferred |
| S10 | Secure folder entry | Navigation / privacy section | Unlock private media area | Lock state, authentication prompt | Documented; exact auth flow not independently observed |
| S11 | Secure folder contents | After successful unlock | Browse protected items | Protected media grid, lock action | Documented; states inferred |
| S12 | Settings — general | Settings entry | Configure app-wide behaviour | Preference rows, switches, selectors | Documented through customization claim; detailed setting set inferred |
| S13 | Settings — look & feel | Settings section | Customize theme and layout | Theme/color controls, preview | README lists customization; F-Droid/README screenshot inventory includes Look & Feel |
| S14 | Cloud account | Cloud / backup | Connect Immich | Login form, server URL, account state | Immich integration documented; UI details inferred |
| S15 | Cloud backup options | Cloud account | Select what to back up | Album selection, backup toggles, progress | Documented; exact states inferred |
| S16 | Network shares | Network sources | Browse connected remote storage | Provider list, connection state, file browser | Documented for cloud/network providers and RSAF; UI details inferred |
| S17 | Image editor | Open photo → Edit | Make offline photo edits | Preview canvas, tools, crop/effects, save | Documented; detailed tools inferred |
| S18 | Video editor/player | Open video | Play/edit video | Player controls, timeline/tools, save | Documented; exact tool set inferred |
| S19 | Album groups | Albums → groups | Organize albums into collections | Group cards, add/remove album picker | Documented; UI details inferred |
| S20 | Privacy mode / permission gate | Permission or privacy setting | Limit media visibility/access | Permission explanation, lock/privacy state | Inferred from privacy and secure-folder features |

## Flows

```text
F01 Browse local media
    S01 -> S04 -> S07
    happy path: open app, grant media access, tap a media item, inspect details
    edge cases: no media, partial Android 14+ access, unsupported/corrupt media, permission revoked

F02 Browse albums
    S02 -> S03 -> S04
    happy path: open Albums, choose an album, open a media item
    edge cases: empty album, album removed externally, long album name

F03 Save and revisit favourites
    S01 or S04 -> S05 -> S04
    happy path: favourite a media item, open Favourites, revisit it
    edge cases: no favourites, item deleted or moved, persisted state after app restart

F04 Find media
    S06 -> S04 -> S07
    happy path: enter a filename/date/tag query, inspect a result
    edge cases: no results, blank query, special characters, large libraries

F05 Protect media (deferred)
    S10 -> authentication -> S11
    edge cases: cancelled authentication, failed authentication, protected media missing

F06 Cloud backup (deferred)
    S14 -> S15 -> sync progress
    edge cases: offline server, invalid credentials, duplicate media, interrupted sync
```

## Components

| Component | Variants / states | Used on |
|---|---|---|
| Top app bar | Root title, contextual title, back, actions | S01–S20 |
| Bottom navigation | Photos, Albums, Favourites, Search, active/inactive | S01, S02, S05, S06 |
| Date section header | Date label, collapsed/expanded (collapse inferred) | S01, S05 |
| Media tile | Image/video, favourite marker, selected state (selection details inferred) | S01–S06, S09, S11 |
| Album card | Cover, name, item count | S02, S19 |
| Search field | Idle, focused, populated, cleared, invalid/empty result | S06 |
| Preference row | Switch, choice, navigation, disabled | S12–S13 |
| Metadata row | Label/value, unavailable value | S07 |
| Empty state | Icon/illustration, explanation, action | S01–S20 |
| Permission panel | Rationale, request, denied, partial access | S01, S20 |
| Dialog / bottom sheet | Confirm, cancel, destructive, form | S07–S19 |

## Inferred data model

```text
MediaItem
  id, content_uri, display_name, mime_type, date_added, date_taken,
  album_id, dimensions, duration, size_bytes, favourite, trashed
  evidence: S01, S04, S05, S07; README feature list
  confidence: medium

Album
  id, title, storage_location, cover_media_id, created_at, item_count
  evidence: S02, S03, flexible albums feature
  confidence: medium

AlbumGroup
  id, title, ordered_album_ids
  evidence: album groups feature
  confidence: medium

MediaTag
  id, label, color_role
  evidence: media tagging feature
  confidence: medium

MediaTagLink
  media_id, tag_id
  evidence: search by tag and media tagging features
  confidence: medium

TrashEntry
  media_id, trashed_at, original_location
  evidence: trash-bin feature
  confidence: medium

SecureMediaEntry
  media_id, encrypted_blob_reference, nonce, encrypted_metadata
  evidence: secure-folder / AES-256 feature
  confidence: medium (cryptographic schema not reverse-engineered)

BackupAccount
  provider, server_url, account_reference, connection_state
  evidence: Immich integration feature
  confidence: medium

BackupTask
  id, album_id, media_id, state, progress, last_error, updated_at
  evidence: cloud backup feature
  confidence: medium
```

Relationships: Album 1-to-many MediaItem; AlbumGroup many-to-many Album; MediaItem many-to-many MediaTag; MediaItem 0-or-1 TrashEntry; MediaItem 0-or-1 SecureMediaEntry; BackupAccount 1-to-many BackupTask.

## Feature matrix summary

See `features.csv`. Must-have first slice: local timeline, date grouping, photo/video thumbnails, albums, favourites, basic search, media preview and permission handling. Should/could features remain explicitly deferred unless implemented and tested. Cloud sync, remote shares and encryption are not represented as working functionality in this starter app.

## Out of scope (cannot or should not be cloned)

- LavenderPhotos name, logo, icons, screenshots, copy, proprietary visual assets, signing identity, package ID, or developer identity.
- Its source code and private implementation details; this work is a clean-room implementation based on public product descriptions and public screenshots.
- User media, cloud accounts, network/user ecosystem, provider services, Immich server infrastructure, or third-party storage credentials.
- Claims of AES-256 secure-folder parity, remote share protocol parity, or cloud-backup parity without a separately designed and independently tested implementation.

## Size

Screens: 20 mapped. Flows: 6 mapped (3 in first slice). Entities: 8 inferred. Hard parts: media permissions and scoped access across Android versions, reliable MediaStore indexing, secure encryption/key management, cloud sync conflict resolution, and media editing/rendering. Full product size: XL. This run builds an S-sized first vertical slice only.
