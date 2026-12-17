# My List: list screen (page override)

Rules here override `../MASTER.md` for the app's one screen and its add or edit panel.
Made with UI/UX Pro Max (nextlevelbuilder/ui-ux-pro-max-skill), from Fares's answers on Dec 17, 2026.

## Fares's answers
1. New look for the screens the app has today. No new screens.
2. Font like Apple Notes, soft and rounded.
3. Warm dark mode too.
4. Light mode takes its colours from the wallpaper. Dark mode keeps its own warm colours, not touched by the wallpaper.
5. Spacing and layout like the Apple Notes checklist (the to-do part, not the note-writing part).

## Where this differs from MASTER.md
- **Pattern:** MASTER's pattern is for a landing page. This is a single-list app screen, so it doesn't apply.
- **Fonts:** MASTER pairs Varela Round with Nunito Sans. One family is used instead: **Nunito** (rounded ends, close to Apple's rounded system font), from the repo's own "soft, rounded" font results.
- **Dark colours:** the repo's dark result was cold blue-grey (#0F172A). Fares asked for a warm dark, so the dark palette below is warm. Its contrast was checked against the repo's rules.
- **Foreground:** warm ink #1C1917 replaces slate #0F172A.

## Colour tokens

| Token | Light, no wallpaper colours (Android 8 to 11) | Light, wallpaper (Android 12+) | Dark (fixed, all phones) |
|---|---|---|---|
| background | #FFFBEB cream | `surface` from wallpaper | #1A1714 |
| surface (panel) | #FFFFFF | `surfaceContainerLowest` | #26211B |
| ink (to-do text, title) | #1C1917 | `onSurface` | #F4EEE3 |
| muted (count, hints) | #6B635C | `onSurfaceVariant` | #B3A899 |
| circle (empty tick box) | #8C8279 | `outline` | #8E8475 |
| hairline | #EDE4D0 | `outlineVariant` | #37312A |
| accent (ticked circle, cursor, field border) | #D97706 | `primary` | #F2B84B |
| tick on accent | #FFFFFF | `onPrimary` | #2A1C00 |
| New to-do button | #FFD873 honey | `primaryContainer` | #F2B84B |
| text on button | #1C1917 | `onPrimaryContainer` | #2A1C00 |
| delete text | #B91C1C | `error` | #FCA5A5 |
| swipe delete background | #C2410C | `error` | #9A3412 |
| Undo bar | #2E2923 / text #F4EEE3 / Undo #F2B84B | `inverseSurface` / `inverseOnSurface` / `inversePrimary` | #3A342C / #F4EEE3 / #F2B84B |

In Compose: `dynamicLightColorScheme(context)` when the theme is light and the phone is on Android 12 or later. Otherwise the cream light scheme above. Dark always uses the fixed warm scheme: no `dynamicDarkColorScheme`.

Contrast (WCAG, checked): text 4.6:1 or more in every theme (light ink 16.9, muted 5.7, finished 4.6; dark ink 15.5, muted 7.6). Controls 3:1 or more (light circle 3.6, ticked circle 3.1, dark circle 4.9).

## Type (Nunito)
| Use | Size | Weight |
|---|---|---|
| Title "My List" | 34sp | 800 |
| Count under title | 15sp | 600, muted |
| To-do text | 17sp, line height 24 | 600 (finished: 400, muted, struck through) |
| "Finished" heading | 15sp | 700, muted |
| Panel title | 20sp | 800 |
| Buttons | 16 to 17sp | 700 to 800 |

All sizes in sp, so they grow with the phone's text size setting. To-do text wraps onto more lines and is never cut off.

## Layout and spacing (Apple Notes checklist rhythm)
- Page side margin 20dp. Title 128dp from the top of the screen, list starts 24dp under the count.
- To-do row: at least 60dp tall (roomy). Circle 24dp at 20dp from the edge, with a 48dp touch area. Text starts at 62dp.
- No cards around rows. Hairline dividers start where the text starts and run to the edge, like Notes.
- Drag handle at the right, 48dp touch area, quiet colour.
- Finished to-dos (when shown) sit under a small "Finished" heading, with a filled circle and muted, struck-through text.
- "New to-do" is a soft pill (52dp tall, fully rounded) centred above the gesture bar, with a soft warm shadow. It replaces the square floating + button.
- Spacing steps of 4 and 8dp (4, 8, 12, 16, 20, 24, 32).
- Edge to edge: the list scrolls under the status bar, with padding so the last to-do never hides behind the button.

## Parts
- **Tick circle:** empty ring, 2dp outline. Tap fills it with the accent and draws the tick, then the to-do slides away (hidden unless "Show finished tasks" is on). Announced as a checkbox with the to-do's name.
- **Swipe to delete:** red area with a white bin appears as the row moves. Deletes at once and shows the Undo bar. No "Are you sure?" (repo rule: undo for reversible actions).
- **Undo bar:** dark warm pill, 18dp corners, "To-do deleted" and "Undo".
- **Add or edit panel:** bottom sheet, 28dp top corners, handle, title "New to-do" or "Edit to-do", rounded field (16dp corners, accent border while typing), "Delete" text button with bin (edit only) on the left, "Save" honey pill on the right. Scrim 32% ink over the list.
- **Empty list:** "Nothing to do" and "Enjoy the calm, or add a to-do with the button below." No picture, and no logo (Fares asked not to add the logo yet).
- **Menu (⋮):** keeps "Show finished tasks".

## Motion (repo dial: subtle)
- Tick: circle fills in 180ms, row leaves in 220ms (exit shorter than enter).
- Panel opens with a soft spring, closes faster.
- Press feedback within 100ms (ripple tinted with the accent).
- With "Remove animations" on in Android settings, changes happen with no movement.

## Accessibility kept from today's app
- Move up and Move down actions for screen readers (a non-drag way to reorder, repo rule "Dragging Movements").
- Touch areas 48dp or more, 8dp or more apart.
- Icons are vector, one outline style, 2dp stroke. No emoji.

## Repo's pre-delivery checklist (design stage)
- [x] Only relevant searches run (swipe undo, drag reorder, touch target, empty state, sheet focus, Compose theming and lists)
- [x] Dark mode contrast checked on its own
- [x] Touch targets 48dp or more
- [x] No emoji icons, one icon family and style
- [x] Semantic colour tokens per theme (table above)
- [x] Colour is not the only sign of a finished to-do (filled tick and strike-through)
- [x] Drag has a non-drag alternative
- [ ] Testing on a small phone, landscape, tablet, largest text and reduced motion: only possible once it's built in the app
