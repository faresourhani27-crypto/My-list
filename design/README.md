# Design files for My List 1.3

Inputs for `docs/superpowers/specs/2026-12-17-new-look-design.md`. The spec wins where they differ.

- `logo/`: the Calm Stones icon kit the owner picked. `logo/android/` holds the adaptive icon files
  to copy into `app/src/main/res/` (background, foreground, monochrome, `mipmap-anydpi/ic_launcher.xml`).
  `logo/png/` has the Play Store 512 px icon and legacy sizes; `logo/README.md` has the colours.
- `ui/pages/list.md`: the screen's values (colours, type, spacing, parts). Ignore every "wallpaper"
  column and line: the owner turned the wallpaper (green) version down, so light mode is always
  cream and amber.
- `ui/MASTER.md`, `ui/tokens.*`: the general design system the page file builds on.
- `ui/mockups/`: the approved screens 1 to 5. In `review-sheet.png`, screen 6 (green wallpaper
  example) is the version the owner rejected: don't build it.
