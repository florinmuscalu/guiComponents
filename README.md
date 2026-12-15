# guiComponents

Android widgets shared by the Real Ear Training, Real Music Dictation and Real Piano Keyboard apps.
Java package: `io.github.florinmuscalu.gui`. Min SDK 28.

| Class | What it does |
|-------|--------------|
| `FractionButton` | Button showing text with a numerator and denominator (for example a figured chord), with optional checkbox and help button |
| `AppRate` | Asks for a Google Play in-app review after a number of days or launches |
| `ApiClient`, `ApiCallBack` | Posts JSON to the backend on a background thread and hands the parsed answer to a callback |
| `AppLog` | Logs errors and warnings to Logcat and Firebase Crashlytics. The app must include Crashlytics itself |

The library also holds the resources the apps share: the `btn_*`, dialog and dropdown drawables, the `accent_border` and `accent_shadow` colors, and the Raleway font (`@font/ralewey`).

## Use

The apps include the library by relative path, so clone this repository next to the app.

`settings.gradle`:

```groovy
include ':guiComponents'
project(':guiComponents').projectDir = new File('../guiComponents/gui')
```

`app/build.gradle`:

```groovy
implementation project(':guiComponents')
```

## FractionButton

```xml
<io.github.florinmuscalu.gui.FractionButton
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:text="C"
    app:Numerator="6"
    app:Denominator="4"
    app:isCheckbox="true" />
```

| Attribute | Default |
|-----------|---------|
| `android:text`, `app:Numerator`, `app:Denominator` | empty (hidden) |
| `android:textSize` | 20px |
| `android:textColor` | black |
| `app:isCheckbox` | `false` |
| `app:Checked` | `false` |
| `app:checkedColor` | `#FF6347` |
| `app:showHelpButton` | `false` |
| `app:overlapPercent` | `20` |

`setOnClickListener` handles taps on the button, `setOnHelpClick` handles taps on the help button.

## AppRate

```java
AppRate.Start(activity, 3, 3); // prompt after 3 days or 3 launches
```

## Build

```
./gradlew :gui:assembleDebug
```

Toolchain setup is in [AGENTS.md](AGENTS.md).

## License

Apache License 2.0, see [LICENSE](LICENSE).

This repository started as a fork of [android-phone-field](https://github.com/lamudi-gmbh/android-phone-field),
copyright 2016 Lamudi. Later changes are by Asociatia Melodic Art. The phone field is no longer part of the library;
the tags `0.1.0` to `0.1.3` still contain it.
