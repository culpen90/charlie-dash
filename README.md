# Charlie Dash

A native Android endless runner starring Charlie, a fluffy ginger Nova Scotia Duck Tolling Retriever with a dramatic personality. Charlie auto-runs through the neighborhood. Jump the hydrants, fences, and crates, land on them and jump again, slide under branches and clotheslines, and keep a combo going as the street gets faster and more crowded. Falling onto a solid obstacle is a safe perch. Hitting its side is still a crash. Branches and clotheslines cannot be stood on.

## Screenshots

| Start | Gameplay | Game over |
| --- | --- | --- |
| ![Charlie Dash start screen](screenshots/start.png) | ![Charlie standing on a crate](screenshots/gameplay.png) | ![Charlie Dash game over](screenshots/gameover.png) |

## Controls

This is a touch-only phone game.

- Jump: tap, or swipe up. Jump again after landing on a hydrant, fence, crate, stacked boxes, or raised platform
- Slide: swipe down
- Start: tap
- Restart after a crash: tap the Restart button
- Resume from pause: tap

The game pauses when the app goes to the background. High score is saved on the device and survives app restarts.

## Install the APK

Download `CharlieDash-v1.1.1.apk` from the [v1.1.1 release](https://github.com/culpen90/charlie-dash/releases/tag/v1.1.1).

v1.1.1 is a signing fix. Builds before it were signed with machine-specific debug keys, so Android rejects an update over those installs. If Charlie Dash is already installed from v1.0.0 or v1.1.0, uninstall it once, then install v1.1.1. After that, later releases install over the top.

1. Copy the APK to a Samsung Galaxy S25 Ultra (or another Android 8.0+ phone).
2. On the phone, allow installs from the file manager or browser you use to open the APK.
3. Open the APK and install **Charlie Dash**.
4. Launch the app in portrait.

USB install from a computer with Android platform tools:

```bash
adb install -r CharlieDash-v1.1.1.apk
```

## Build from source

Needs JDK 17+ and an Android SDK with platform 35.

```bash
./gradlew test assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

```bash
./gradlew assembleRelease
```

Release builds are signed with the permanent Charlie Dash release key. They do not fall back to a debug key. Provide the keystore path, passwords, and alias through `CHARLIE_DASH_KEYSTORE`, `CHARLIE_DASH_STORE_PASSWORD`, `CHARLIE_DASH_KEY_ALIAS`, and `CHARLIE_DASH_KEY_PASSWORD`, or a local gitignored `keystore.properties`. The signed APK is written to `app/build/outputs/apk/release/app-release.apk`. GitHub Actions reads the same key from repository secrets and fails if those secrets are missing.
