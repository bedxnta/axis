# Axis

An offline compass and two-axis spirit level for Android 9 and later, designed with Nothing phones in mind.

[Download Axis 1.1](https://github.com/bedxnta/axis/releases/download/v1.1/Axis-1.1.apk)

![Compass and leveller preview with sample readings](preview.png)

## Using Axis

- **Compass** — Point the top edge of the phone in the direction you want to measure. The needle points to magnetic north. Each change in the displayed bearing plays a tick. The four cardinal bearings have a distinct sound and haptic.
- **Leveller** — Lay the phone face up. The bubble moves towards the higher edge. The level indicator activates within 0.5° of your reference. Use **Set zero** to compare slopes and **Reset** to return to horizontal.
- **Controls** — Swipe the dial to switch tools. Tap **Hold** to freeze a reading. Open **?** for tips about the current tool. The gear opens shared settings for sound, haptics and appearance. Choose System, Light, Dark or AMOLED.

Axis needs no account, network access or runtime permissions. The optional [donation link](https://bedanta.space/#donate) opens in your browser.

## Build

Open the project in Android Studio with Android SDK 37 installed and use the included Gradle wrapper. From the project root, run `./gradlew :app:assembleDebug` on macOS or Linux, or `gradlew.bat :app:assembleDebug` on Windows.

The debug APK is written to `app/build/outputs/apk/debug/`. The package name is `dev.bedanta.axis`. Use your own signing key for release builds.

## Desktop tests

Run in PowerShell from the project directory with a JDK installed.

```powershell
$src = 'app/src/main/java/dev/bedanta/axis'
javac -encoding UTF-8 -d tests "$src/ControlLayout.java" "$src/Angles.java" "$src/Face.java" "$src/Heading.java" "$src/Cues.java" "$src/TickMixer.java" "$src/SheetContent.java" checks/*.java
foreach ($test in 'SettingsTest','ControlTest','ScaleTest','CardinalTest','SoundTest','CreepTest','Preview') {
    java -ea -cp tests "dev.bedanta.axis.$test" LIGHT
}
```

Preview draws sample readings with the shared dial code and approximate desktop controls. Pass DARK or AMOLED in place of LIGHT for other palettes.

## Compass sound

When sound is enabled, a change in the displayed bearing triggers one sound. Repeated frames of the same reading stay quiet. A reversal counts as another change. If the display jumps across a bearing, only the new number sounds. The first valid reading after opening or resuming starts silently.

Compass ticks and the Settings preview use the same volume setting. The main cue and haptic occur when the dial displays 000, 090, 180 or 270. Every other bearing, including 359 and 001, uses the ordinary tick. The Leveller only signals alignment.

The compass uses a low-latency PCM stream during movement. The app closes it after four seconds without heading updates, on Hold, when opening a sheet, when changing tools or when the app leaves the foreground. SoundPool handles previews, control feedback and fallback playback. The included PCM files are decoded from the two original recordings. To regenerate them with FFmpeg on PATH, run the following from the project directory.

    python checks/prepare_audio.py

## Android button rendering check

In PowerShell 7 with Android Studio and Android SDK platform 37.0 on Windows, run the following from this directory.

    .\checks\android\RenderCheck.ps1

This check runs the app's button creation and styling methods through Android Studio Layoutlib. It compares 60 consecutive draws of each header icon and checks that the question mark stays open. It checks foreground pixels, alignment and scroll position for 15 cases in each palette and saves three PNGs under the temporary Axis-Button-Test folder. It uses a small set of framework resources. Phone-specific fonts and complete screens still need a device check.

## Phone checks

1. Open Settings on each tool. Change the theme, sound and haptics. Switch tools and restart Axis to check persistence.
2. Select System and change the phone's theme. Check the status bar, navigation bar, dials and sheets. Check AMOLED in a dark room.
3. Open ? on each tool, expand a tip, then swipe down. Confirm readings resume unless held.
4. Slowly turn from 252 to 253 degrees, pause, then reverse. Expect one tick in each direction. Check 359 to 000 to 001 for an ordinary tick, the main cue at 000, then another ordinary tick.
5. Check that the question mark and settings gear have matching visible heights on both screens. Try Resume, Set zero and Reset with increased font size.
6. Keep the camera bump clear of the surface. Check the 0.5 degree level tolerance, Set zero, Reset and the centre cue. Tilting away should stay quiet.
