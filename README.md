# My List

A simple to-do list for Android phones. Everything stays on your phone: no account and no internet.

## What it does

- **Add** a to-do with the **New to-do** button at the bottom. If you had scrolled down, the list
  glides back up and the new to-do fades in at the top.
- **Projects**: the row under the title holds your projects (Personal to start with), each with
  the number of to-dos left in it. Tap one to switch. Tap the current project, or press and hold
  any project, to rename or delete it. **New project** is in the **⋮** menu.
- **Tick it off** with its round tick box: a short sci-fi tick plays, amber sparks burst from the
  circle, a line strikes the to-do through, and it leaves the list. To see done to-dos, turn on
  **Show done tasks** in the **⋮** menu. They start hidden again each time you open the app.
  Untick one to bring it back to the top of its project.
- **Edit** a to-do by tapping its text.
- **Delete** a to-do by swiping it left or right, or from its edit sheet. **Undo** brings it back
  to where it was.
- **Reorder** your to-dos by dragging the handle on the right, or by holding a to-do down and
  dragging it. Screen reader users get **Move up** and **Move down** actions.
- Light and dark mode: cream and amber by day, warm dark colours at night. The colours are the
  same on every phone (they don't follow the wallpaper). Text is set in Nunito.
- The count under the projects shows how many to-dos are left in the current one.
- Opening the app shows the Calm Stones stones stacking up (Android 12 and newer; older phones
  show them still).

Your list is saved in the app's private storage after every change. Android's own phone backup may
keep it, so it can come back after a reinstall or on a new phone.

## Install on your phone

1. Get `app-release.apk` (see *Build* below) and copy it to the phone.
2. Open it from the Files app. If Android asks, allow your Files app to install unknown apps
   (Settings → Apps → Special app access → Install unknown apps). On Xiaomi phones this may also be
   under Settings → Privacy → Special permissions.
3. Tap **Install**.

Needs Android 8.0 or newer.

## Build

Requirements: JDK 17 or newer and the Android SDK (platform 36). Tell Gradle where the SDK is with
`ANDROID_HOME` or a `local.properties` file containing `sdk.dir=/path/to/android-sdk`.

Release builds are signed with a private key kept outside this repository, in a folder named
`my-list-signing` next to it (`signing.properties` plus the key file). Without it the release APK is
left unsigned. Use a release build on a phone: debug builds are much slower.

```sh
./gradlew assembleRelease      # the app: app/build/outputs/apk/release/app-release.apk
./gradlew testDebugUnitTest    # list logic, saving, and a tap-through of the screen (Robolectric)
./gradlew lintDebug            # Android lint
```

## How it's built

Kotlin and Jetpack Compose (Material 3).

- `data/TodoList.kt`: the list and every change to it (add, edit, tick off, delete, undo, move).
- `data/TodoStore.kt`: saves the list as JSON. It writes a new file, then swaps it in, so a crash
  can't leave a half-written list. A file that can't be read is kept as `todos.json.unreadable`
  instead of being overwritten.
- `ui/ListViewModel.kt`: holds the list and saves each change.
- `ui/ListScreen.kt`: the screen.

Drag-to-reorder uses [Reorderable](https://github.com/Calvin-LL/Reorderable) (Apache-2.0). The font
is [Nunito](https://github.com/googlefonts/nunito) by The Nunito Project Authors, under the SIL Open
Font License 1.1 (`licences/nunito-OFL.txt`); the app bundles fixed-weight copies made from its
variable font. The app icon (Calm Stones, files in `design/logo/`) and drag-handle icon were drawn
for this app; other icons are Material icons from Compose. The tick sound is `scifi/check` from
[UI SFX](https://github.com/romainsimon/uisfx) by Yuki Capital, dedicated to the public domain
under CC0 1.0 (`licences/uisfx-sounds-CC0.txt`).
