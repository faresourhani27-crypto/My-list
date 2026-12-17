# My List 1.3: Calm Stones icon and new look (design)

Approved by the owner on 2026-12-17: the mockups in the UI design ("the designs are great"), with two
answers given the same day:

1. "Don't use the green button version. I don't like it. Use the other versions." Light mode never
   takes colours from the wallpaper. It is always cream and amber.
2. The work goes on a separate branch for the owner to approve before it reaches `main`, then a
   signed version 1.3 is built.

## Intent

The owner wants the app to feel calm, soft and warm, with a checklist layout in the spirit of a
phone notes app's checklist, and the Calm Stones icon they picked. Nothing the app does changes:
same features, same data, same accessibility actions. This is a new look only.

## Goals

- Calm Stones as the launcher icon: adaptive icon (honey gradient background, white stones with a
  soft shadow) plus the one-colour version for Android 13 themed icons.
- New look for the one screen, the add/edit panel and the empty state, as in the mockups.
- Fixed colours in both modes: cream/amber light, warm dark. No wallpaper (dynamic) colours.
- Nunito font, bundled in the app (works offline, no Google Play services needed).

## Non-goals

- No new screens or features. No logo inside the app screens (only the launcher icon).
- No change to saving, undo, reorder or the "finished are hidden" rule.

## Anti-goals (failure even if it works)

- Any green, or any colour taken from the wallpaper.
- Finished to-dos leaving a trace while hidden (no counter, no heading).
- Lag returning on +, drag or Show finished (the 1.2 fixes stay).
- Text cut off at large font sizes; touch areas under 48dp.

## Approaches considered

1. **Restyle the existing Material 3 components through the theme and a few modifiers (chosen).**
   Keep `Scaffold`, `SwipeToDismissBox`, the reorderable list and the custom sheet; replace the
   colour scheme, typography and the row/button/sheet visuals. Smallest change, keeps every
   behaviour and test hook, and the 1.2 performance work stays intact.
2. Rewrite the screen from scratch with custom components. Closer pixel control, but it would
   redo the lag fixes and risk the reorder/undo behaviour. Rejected: not worth the risk for a
   look-only change.
3. Keep dynamic colour and only change fonts/shapes. Rejected by the owner's answer 1.

## The design

Source of truth for values: `design/ui/pages/list.md` (copied below where
it matters), minus every "wallpaper" column.

### Colours

| Role | Light | Dark |
|---|---|---|
| background / surface | #FFFBEB | #1A1714 |
| panel (sheet) | #FFFFFF | #26211B |
| ink (text, title) | #1C1917 | #F4EEE3 |
| muted (count, hints, finished text) | #6B635C | #B3A899 |
| empty tick circle (outline) | #8C8279 | #8E8475 |
| hairline (outlineVariant) | #EDE4D0 | #37312A |
| accent: ticked circle, cursor, field border (primary) | #D97706 | #F2B84B |
| tick on accent (onPrimary) | #FFFFFF | #2A1C00 |
| "New to-do" and "Save" pill (primaryContainer) | #FFD873 | #F2B84B |
| text on pill (onPrimaryContainer) | #1C1917 | #2A1C00 |
| delete text (error) | #B91C1C | #FCA5A5 |
| swipe delete background | #C2410C | #9A3412 |
| Undo bar (inverseSurface / inverseOnSurface / inversePrimary) | #2E2923 / #F4EEE3 / #F2B84B | #3A342C / #F4EEE3 / #F2B84B |

Same schemes on every Android version.

### Type (Nunito, sp)

Title "My List" 34/800 · count 15/600 muted · to-do 17/600, line height 24 (finished 400, muted,
struck through) · "Finished" heading 15/700 muted · panel title 20/800 · buttons 16-17/700-800.

### Screen

- Big "My List" title at the top left with the ⋮ menu at the right (it still collapses on scroll).
  Under it, a count line: "6 to-dos". With Show finished on and finished to-dos present:
  "4 to-dos, 2 finished". With finished hidden, the count never mentions them.
- Rows: no cards. 24dp tick circle (2dp ring, filled accent with a white tick when finished) with a
  48dp touch area, text from 62dp, drag handle at the right in a quiet colour, rows at least 60dp,
  hairline divider from the text start to the edge.
- Finished (when shown): small "Finished" heading (no count), filled circles, muted struck text.
- "New to-do" pill (52dp, fully rounded, + icon, soft warm shadow) centred above the gesture bar,
  replacing the square + button. Its accessible name stays "Add a to-do".
- Swipe to delete: rectangle in the swipe-delete colour with a white bin; Undo bar is a warm pill
  with 18dp corners.
- Empty list: "Nothing to do" and "Enjoy the calm, or add a to-do with the button below."
- Add/edit panel: 28dp top corners, handle, title "New to-do"/"Edit to-do", rounded 16dp field
  with accent border, "Delete" with a bin (edit only) on the left, honey "Save" pill on the right
  ("Add" for a new to-do). No Cancel button: back, tapping outside, or pulling the panel down closes
  it, as today.

### Icon

`mipmap-anydpi/ic_launcher.xml` points at the Calm Stones background, foreground and monochrome
drawables from the logo kit in `design/logo/android/`. The old green colour resource goes.

## Left to the builder

Exact Compose components and modifiers; motion stays as today's (subtle, no new fades on finished
rows). Version 1.3 (`versionCode` 4). README and CLAUDE.md updated for the fixed colours and font.
