# Gallery Lab — component specifications

All components use `replica/design/tokens.json`. Avoid raw color literals in screen code; add missing roles to tokens first.

## App bar
- Variants: root title, contextual title, back navigation, action button.
- Height: content-driven, 16 dp horizontal inset.
- States: default, long-title ellipsis, action disabled.
- Accessibility: descriptive content labels; back action exposes a clear label.

## Bottom navigation
- Destinations: Photos, Albums, Saved, Search. Settings is reached from the app-bar action in the first increment.
- States: selected, unselected, pressed, keyboard-focused.
- Touch target: at least 48 dp; icon never communicates destination alone (selected item includes text).

## Date section heading
- Full-width label above each date bucket.
- 14–16 sp semibold, 16 dp leading inset.
- Supports empty groups by omitting them; chronology newest first.

## Media tile
- 3 columns on compact phones, 4+ on larger widths in a future adaptive pass.
- Crop thumbnail, 4–8 dp radius, 3–4 dp gutters.
- Variants: image, video (play marker), favourite marker.
- States: loading placeholder, loaded, missing thumbnail, selected (future).
- Accessibility: content description from display name; item action includes open/view context.

## Album card
- Cover image, album title (1 line with ellipsis), media count.
- States: loading, empty/no cover, populated.
- Entire card is actionable; card text remains accessible independent of cover image.

## Search field
- Leading search icon, query text, clear action (planned), rounded container.
- States: idle, focused, text entered, no results, loading, error.
- Search supports filenames now; date and tag operators are deferred.

## Empty state
- Simple icon, short title, one-line explanation, optional next action.
- Must distinguish: no permission, no media, no favourites, no albums, no search result, and load failure.

## Media preview dialog (first-slice substitute for a dedicated viewer)
- Large contained preview, media name, album/date context, favourite action.
- Dismiss via close/back/outside tap.
- Follow-up increment: immersive image/video viewer, paging, share, metadata and edit actions.

## Settings card
- Section title plus secondary description.
- First increment clearly labels settings that are placeholders; never display non-working controls as active.

## Permission gate
- Explains why media access is needed before opening Android permission flow.
- Must support denied, partial selection, revoked permission and open-system-settings recovery states.

## Contrast and accessibility
- Body text pair target: WCAG AA 4.5:1.
- Large text and UI boundaries target: 3:1.
- Visible keyboard focus and minimum 48 dp touch targets.
