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
- **Done to-dos are hidden.** Nothing shows where they were. The ⋮ menu has "Show done tasks"
  (then a "Done · N" section). They start hidden again each time the app opens
  (`rememberSaveable`, not saved to disk).
- **Features (1.4)**, from the preview the owner approved: projects (chip row with counts under the
  title, count line shown once, tap the current chip or hold any chip to rename/delete, New project
  in ⋮, no Edit button, no repeated project heading; every to-do has a `projectId`, old files load
  into "Personal"); the Burst when ticking (pop, amber sparks, strike line, then the row leaves:
  timed at screen level on the frame clock, `BURST_MS`); the "Hologram" tick sound (UI SFX
  `scifi/check.ogg`, CC0, `res/raw/done_hologram.ogg`, played by `DoneSound` via SoundPool); the
  "Stacking stones" opening screen (SplashScreen API, AVD in `drawable/splash_stacking_stones.xml`,
  still icon before Android 12); after adding while scrolled down, the list glides to the top and
  the new row (already holding its place) fades in once it stops.
- App name "My List", package `app.mylist`.
- **Look (1.3)**: fixed colours on every Android version, cream and amber in light mode, warm dark
  in dark mode. **Never** wallpaper (dynamic) colours and no green: the owner turned that down.
  Nunito font bundled in `res/font` (static weights cut from the variable font; licence in
  `licences/`). Calm Stones launcher icon. Design and values: `design/` and
  `docs/superpowers/specs/2026-12-17-new-look-design.md`.
- The owner gets **release** builds (since 1.2), signed with the key in the private repo
  `faresourhani27-crypto/my-list-signing`. Debug builds lagged on the phone. Never send a debug
  APK or a build signed with any other key: the phone won't install it over the app.

## Layout

- `app/src/main/java/app/mylist/data/TodoList.kt`: the list and every change to it (pure Kotlin).
- `data/TodoStore.kt`: JSON file in app storage; writes a temp file then renames it; an unreadable
  file is kept as `todos.json.unreadable`.
- `ui/ListViewModel.kt`: holds the list, saves each change 0.4 s after the list goes still (a drag
  makes many moves), and at once when the app goes to the background (`MainActivity.onStop`).
  Remembers the last delete for Undo.
- `MainActivity.kt`: opening screen and the done sound (`DoneSound.kt`).
- `ui/ListScreen.kt`: the whole screen. The add/edit sheet is drawn in the app's own window on top
  of the keyboard, not as a `ModalBottomSheet` (a new window each time felt slow).
  `ui/theme/Theme.kt`: the two fixed colour schemes; `ui/theme/Type.kt`: Nunito sizes.
- `app/src/main/baseline-prof.txt`: asks Android to compile the app's code ahead of time.
- Strings: `app/src/main/res/values/strings.xml`. Versions: `gradle/libs.versions.toml`.

## Build and check

The SDK is at `/opt/android-sdk` (the `my-list` cloud environment installs it and sets
`ANDROID_HOME`; if a session starts on another environment, switch to `my-list` and install it from
dl.google.com). Otherwise put `sdk.dir=...` in `local.properties` (not committed).

Add the private repo `faresourhani27-crypto/my-list-signing` to the session and clone it next to
this one (`/home/user/my-list-signing`); the release build reads `signing.properties` from there.
Without it the release APK comes out unsigned (`app-release-unsigned.apk`) and must not be sent.

```sh
./gradlew --max-workers=1 testDebugUnitTest lintRelease assembleRelease
```

The APK is `app/build/outputs/apk/release/app-release.apk`. Check it with
`apksigner verify --print-certs` (SHA-256 must match the one in my-list-signing's README), then
send it to the owner to install.

## Every change

1. Raise `versionCode` (and `versionName`) in `app/build.gradle.kts` for every build the owner
   installs, or the phone may refuse or hang on the update.
2. Run the checks above; say plainly what ran and what didn't.
3. Commit to `main` and push. The owner installs the APK on a Xiaomi phone.

## Known problems and fixes

- **Maven Central 429 "Too Many Requests"**: use `--max-workers=1` and retry after a minute. If it
  keeps failing, Google's copy of Maven Central works: an init script (not committed) passed with
  `-I` that swaps `repo.maven.apache.org` for `https://maven-central.storage-download.googleapis.com/maven2/`
  in the settings repositories and sets the test system property `robolectric.dependency.repo.url`
  to the same address (Robolectric downloads its Android image itself). `repo1.maven.org` shares
  the limit.
- **Screen tests leak into each other**: a second Robolectric screen test (even in another class)
  can be handed the first test's screen. Don't assume a screen test starts with an empty list.
  Robolectric's big jars are limited per IP: tests run on Android 13 (`@Config(sdk = [33])`) and
  `nativeruntime-dist-compat` is excluded, so screen tests can't take screenshots.
- **No emulator**: the cloud machine has no KVM. Robolectric tests stand in; tell the owner the
  app hasn't been seen on a real screen.
- **Undo used to delete again**: a restored to-do gets a new id (`TodoList.restore`) so the old,
  swiped-away row isn't reused. Keep it that way.
- **Renaming a res folder** can leave a stale build: run `./gradlew clean` before assuming the code
  is wrong.
- **Lag** (1.1 on the owner's phone: + button, dragging, Show finished tasks): fixed in 1.2 by the
  release build plus the changes above. Keep finished rows appearing without a fade.
- **Install hangs on the phone**: a different signing key (1.0 and 1.1 were signed with throwaway
  debug keys), same `versionCode`, opening the APK from inside another app, or
  the Xiaomi installer's security scan. Suggest the Files app first; uninstalling loses the to-dos.
- The owner can't send a video link (no video access). Ask for the downloaded MP4 plus its
  transcript, or screenshots; frames can be pulled with `ffmpeg`.
