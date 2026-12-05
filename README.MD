<h1 align="center">Resiscik</h1>

<p align="center">
  A free and open source resistor color code calculator for Android 🎨<br>
  Native Material 3 design. Value to colors and colors to value. Built for phones and tablets.
</p>

<p align="center">
  <strong>English</strong> • <a href="README.tr.MD">Türkçe</a>
</p>

<p align="center">
  <a href="app/build.gradle.kts"><img src="https://img.shields.io/badge/Android-11%2B-3DDC84?style=flat-square&amp;logo=android&amp;logoColor=white" alt="Android 11 or newer"></a>
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat-square&amp;logo=jetpackcompose&amp;logoColor=white" alt="Jetpack Compose and Material 3">
  <img src="https://img.shields.io/badge/Kotlin-100%25-7F52FF?style=flat-square&amp;logo=kotlin&amp;logoColor=white" alt="Written in Kotlin">
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-C77B3F?style=flat-square" alt="License: MIT"></a>
</p>

<p align="center">
  <a href="#features">Features</a> •
  <a href="#screenshots">Screenshots</a> •
  <a href="#build-from-source">Build</a> •
  <a href="#faq">FAQ</a>
</p>

## Why Resiscik?

Reading a resistor usually means jumping between websites, each with a different layout and its own quirks. Resiscik puts it all on one screen: type a value and watch the bands change, or tap the bands and get the value. It has no ads, and everything except the update check works offline.

## Features

- **Value → colors:** type a value, choose Ω, kΩ, MΩ or GΩ, and the resistor redraws itself instantly.
- **Colors → value:** tap any band on the resistor and pick a new color. Each color shows what it means in that position (×100, ±1 %, 50 ppm/K).
- **Quick input:** shorthand like `4k7`, `2.2M`, `4R7` or `10kΩ` works, with either a comma or a dot as the decimal separator.
- **4, 5 and 6 bands:** with tolerance, the min–max range, and the temperature coefficient on 6-band resistors.
- **Clear feedback:** if a value doesn't fit the bands, it is rounded and you see a note saying so. Values that are too small or too large are flagged.
- **Common values:** one tap for standard values like 220 Ω, 4.7 kΩ or 10 kΩ.
- **History:** recently viewed values, plus a list of the ones you use most. Tap any to open it again.
- **Adaptive layout:** one column on phones, and two panes on tablets and landscape phones.
- **Make it yours:** system, light, dark and AMOLED themes, dynamic colors on Android 12+, a beige or blue resistor body, color names, and haptic feedback.
- **Choose your language:** English and Turkish. Pick one in the app or in Android's per-app language settings, or follow the system.
- **Changelog and updates:** release notes in the app, a "What's new" note after updating, and a heads-up when a newer version is on GitHub.

## Screenshots

<table>
  <tr>
    <td align="center" width="25%"><img src=".github/assets/phone_1.png" alt="resistor with value, tolerance and common values" width="200"><br><strong>Read it at a glance</strong></td>
    <td align="center" width="25%"><img src=".github/assets/phone_2.png" alt="history with most used and recent values" width="200"><br><strong>Pick up where you left off</strong></td>
    <td align="center" width="25%"><img src=".github/assets/phone_3.png" alt="settings screen" width="200"><br><strong>Make it yours</strong></td>
    <td align="center" width="25%"><img src=".github/assets/phone_4.png" alt="about section with changelog" width="200"><br><strong>Changelog and updates</strong></td>
  </tr>
</table>

## Build from source

**Requires Android 11 (API 30) or newer.** Package ID: `com.lechixy.resiscik`.

Open the project in Android Studio, let Gradle sync, and run the `app` configuration. Or build a debug APK:

```sh
git clone https://github.com/lechixy/Resiscik.git
cd Resiscik
./gradlew assembleDebug
```

On Windows, use `gradlew.bat assembleDebug`. APKs are written to `app/build/outputs/apk/debug/`.

Run the unit tests for the color code logic with `./gradlew testDebugUnitTest`.

## Language support

| Language | App interface | README |
| --- | --- | --- |
| English | Supported; default resources in [values](app/src/main/res/values) | [English](README.MD) |
| Türkçe | Supported; translations in [values-tr](app/src/main/res/values-tr) | [Türkçe](README.tr.MD) |

To add a language, translate [strings.xml](app/src/main/res/values/strings.xml) into `app/src/main/res/values-<language>/`, keeping the resource names and format arguments.

## FAQ

### Which values can I enter?

Anything the bands can show: from 0.01 Ω (silver multiplier) up to 99 GΩ on 4-band and 999 GΩ on 5- and 6-band resistors.

### Why was my value rounded?

A 4-band resistor has only two significant digits, and 5- and 6-band resistors have three. A value like 4750 Ω becomes 4.8 kΩ on 4 bands. Switch to 5 bands to keep it exact.

### Is a lowercase `m` milli or mega?

Mega. Milliohms are below the smallest value that color bands can show, so `2.2m` and `2.2M` both mean 2.2 MΩ.

### Does it need the internet?

Only for the changelog and update check, which reads the public release list on GitHub. Everything else works offline, and nothing about you is sent anywhere.

## Contributing

Bug reports, translations, accessibility improvements, documentation, and code contributions are welcome.

- Read the [contribution guide](.github/CONTRIBUTING.md) before submitting a pull request.
- Use the [issue templates](https://github.com/lechixy/Resiscik/issues/new/choose) to report a bug or suggest a feature.
- Follow the [Code of Conduct](.github/CODE_OF_CONDUCT.md) when participating in the project.

## License

Resiscik is free and open source software released under the [MIT License](LICENSE). The software is provided without warranty; see the license for its full terms. Dependencies remain subject to their own licenses.
