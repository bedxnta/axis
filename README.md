# Axis

An offline compass and two-axis spirit level for Android 9 and later, designed with Nothing phones in mind.

![Compass and leveller preview with sample readings](preview.png)

## Using Axis

- **Compass** — Point the top edge of the phone in the direction you want to measure. The needle points to magnetic north. Sound and haptics mark the four cardinal bearings.
- **Leveller** — Lay the phone face up. The bubble moves towards the higher edge. The level indicator activates within 0.5° of your reference. Use **Set zero** to compare slopes and **Reset** to return to horizontal.
- **Controls** — Swipe the dial to switch tools. Tap **Hold** to freeze a reading. Open **?** for calibration tips, sound volume and haptics.

Axis needs no account, network access or runtime permissions. The optional [donation link](https://bedanta.space/#donate) opens in your browser.

## Build

Open the project in Android Studio with Android SDK 37 installed and use the included Gradle wrapper. From the project root, run `./gradlew :app:assembleDebug` on macOS or Linux, or `gradlew.bat :app:assembleDebug` on Windows.

The debug APK is written to `app/build/outputs/apk/debug/`. The package name is `dev.bedanta.axis`. Use your own signing key for release builds.

## Desktop tests

Run these commands from the project root with a JDK on your path.

```sh
javac -encoding UTF-8 -d tests app/src/main/java/dev/bedanta/axis/Angles.java app/src/main/java/dev/bedanta/axis/Face.java app/src/main/java/dev/bedanta/axis/Heading.java app/src/main/java/dev/bedanta/axis/Cues.java app/src/main/java/dev/bedanta/axis/Detents.java checks/*.java
java -ea -cp tests dev.bedanta.axis.CardinalTest
java -ea -cp tests dev.bedanta.axis.ScaleTest
java -ea -cp tests dev.bedanta.axis.SoundTest
java -ea -cp tests dev.bedanta.axis.Preview
```

The checks cover bearing wraparound, simulated sensor noise, dial spacing, tilt thresholds and sound triggers. The preview uses sample readings. Verify sensor accuracy, audio, haptics and refresh rate on a physical phone.
