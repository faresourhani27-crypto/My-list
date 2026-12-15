# My List: notes for Claude

Read this instead of asking the owner to repeat earlier conversations. Keep it short and current:
when a decision changes or a new problem gets solved, update this file in the same commit.

## What this is

An Android to-do app. The owner asked for the to-do part of a phone maker's notes app, without
the notes. It is an **original** app: never copy another company's code, wording, artwork or
product names, and never use them in the app. Work from the owner's own description of a feature.

## Decisions the owner made

- Android only. Kotlin and Jetpack Compose (Material 3). minSdk 26, compile/target 36.
- To-dos stay on the phone only: no account, no server, no internet permission.
- Features: add, edit (tap the text), tick off, delete (swipe or edit sheet) with Undo, drag to
  reorder (handle or long-press), Move up/down accessibility actions.
- **Finished to-dos are hidden.** Nothing shows where they were (no section, no counter). The ⋮
  menu has "Show finished tasks". They start hidden again each time the app opens
  (`rememberSaveable`, not saved to disk).
- App name "My List", package `app.mylist`.

## Layout

- `app/src/main/java/app/mylist/data/TodoList.kt`: the list and every change to it (pure Kotlin).
- `data/TodoStore.kt`: JSON file in app storage; writes a temp file then renames it; an unreadable
  file is kept as `todos.json.unreadable`.
- `ui/ListViewModel.kt`: holds the list, saves every change, remembers the last delete for Undo.
- `ui/ListScreen.kt`: the whole screen. `ui/theme/Theme.kt`: colours.
- Strings: `app/src/main/res/values/strings.xml`. Versions: `gradle/libs.versions.toml`.

## Build and check

The SDK is at `/opt/android-sdk` (the `my-list` cloud environment installs it and sets
`ANDROID_HOME`). Otherwise put `sdk.dir=...` in `local.properties` (not committed).

```sh
./gradlew --max-workers=1 testDebugUnitTest lintDebug assembleDebug
```

The APK is `app/build/outputs/apk/debug/app-debug.apk`. Send it to the owner to install.

## Every change

1. Raise `versionCode` (and `versionName`) in `app/build.gradle.kts` for every build the owner
   installs, or the phone may refuse or hang on the update.
2. Run the checks above; say plainly what ran and what didn't.
3. Commit to `main` and push. The owner installs the APK on a Xiaomi phone.

## Known problems and fixes

- **Maven Central 429 "Too Many Requests"**: use `--max-workers=1` and retry after a minute.
  Robolectric's big jars are limited per IP: tests run on Android 13 (`@Config(sdk = [33])`) and
  `nativeruntime-dist-compat` is excluded, so screen tests can't take screenshots.
- **No emulator**: the cloud machine has no KVM. Robolectric tests stand in; tell the owner the
  app hasn't been seen on a real screen.
- **Undo used to delete again**: a restored to-do gets a new id (`TodoList.restore`) so the old,
  swiped-away row isn't reused. Keep it that way.
- **Renaming a res folder** can leave a stale build: run `./gradlew clean` before assuming the code
  is wrong.
- **Install hangs on the phone**: same `versionCode`, opening the APK from inside another app, or
  the Xiaomi installer's security scan. Suggest the Files app first; uninstalling loses the to-dos.
- The owner can't send a video link (no video access). Ask for the downloaded MP4 plus its
  transcript, or screenshots; frames can be pulled with `ffmpeg`.
