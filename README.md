# GlyphCast

**The time, the weather and your battery, drawn in dots on the back of your Nothing Phone (3).**

GlyphCast is a [Glyph Toy](https://nothing.community/t/glyph-sdk) for the 25 × 25 Glyph Matrix. It shows a weather icon with the temperature, a battery bar and the time on one minimalist screen, and it is configured from a small companion app.

![GlyphCast previews](imgs/preview.png)

## Features

- **Time, weather and battery** on one screen, with a mirrored "time on top" layout, or weather and battery alone with the time turned off; the temperature can be hidden too, leaving just the icon.
- **Thin pixel weather icons**: sun, sun behind clouds, clouds, fog, rain, showers, snow, sleet, hail and storm.
- **Real moon phase**, computed on the phone and mirrored in the southern hemisphere: a moon as big as the sun's disc on clear nights, peeking out from behind the cloud on partly cloudy and showery nights.
- **Eclipses**: solar eclipses by day and lunar eclipses by night replace the weather icon while they last, from NASA's tables up to 2040.
- **Rain alert**: a small drop appears next to the weather when rain is expected within the next hour.
- **Animated weather** while the screen is on: rain, hail and sleet fall, snow drifts down, fog slides, the sun twinkles, the storm bolt flickers and the rain alert pulses. With the screen off the matrix stays still to save battery.
- **Today's high and low, and the battery percentage**: long press the Glyph Button to see them for 5 seconds.
- **Battery bar**, in six styles (zigzag, dots, line, blocks, a battery outline, or the digits of the time dimming from the right), that sweeps while charging and blinks slowly at 15 % or less while the screen is on. Without it, the weather and the time close up around the centre.
- **Night mode** that dims the matrix at night, from 23:00 to 07:00 by default.
- **Pocket detection** that turns the matrix off in a pocket but keeps it on when the phone lies face down on a table.
- **Settings with live preview**: an icon for each setting, a city picker when several places match, language, layout, °C/°F, 12/24 h, weather update interval, battery style, what to show, brightness and night hours.
- **Icon gallery**: every weather icon, moon phase and eclipse in one list; tap one to see it on the matrix.
- **Languages**: English, Spanish and Simplified Chinese, following the phone or chosen in the app.
- **Home screen widgets** drawn in dots like the matrix, with the weather, the date, holiday icons, today's steps, your own text with emojis and icons from Glyph Museum, together or split over several widgets. See [Widgets](#widgets).
- **Always-on** support: the toy keeps updating while the screen is off.

## Requirements

- A **Nothing Phone (3)**. GlyphCast targets its 25 × 25 Glyph Matrix (`Glyph.DEVICE_23112`).
- Android 14 or newer.
- An internet connection for the weather. The time, battery and moon phase work offline.

## Install

1. Download `glyphcast.apk` from the [latest release](https://github.com/danijerez/glyph-cast/releases/latest), or build it yourself (see below).
2. Open it on the phone. Allow installing apps from that source when Android asks; if Play Protect complains, choose *Install anyway*.
3. Open **GlyphCast**, type your city and tap the search button; if several places match, pick yours from the list. The preview at the top shows the matrix as it will look.
4. Tap **Add to Glyph Toys** and enable GlyphCast. If the button does nothing, go to *Settings › Glyph Interface › Glyph Toys*.
5. Use the Glyph Button on the back to cycle to GlyphCast.

Updates install over the previous version and keep your settings, **as long as they are signed with the same key** (see [Signing](#signing)).

## Settings

| Setting | Options |
|---|---|
| Language | Auto (phone language), ES, EN, 中文 |
| On top | Weather (icon and temperature above the time) or Time |
| Temperature | °C or °F |
| Time format | Auto (phone setting), 24 h or 12 h; 12 h drops the leading zero and centres the time |
| Weather update | Fetch the weather every 15 min, 30 min or 1 h |
| Time | Show or hide the time; without it the icon and a large temperature fill the matrix. The time comes back while there is no weather to show |
| Weather | Show or hide the icon and temperature |
| Temp. | Show or hide the temperature; without it the weather icon is centred on its own |
| Battery | Show or hide the battery bar |
| Rain alert | Show a drop when rain is expected within the next hour |
| Night | 35 % brightness during the night hours |
| Pocket | Turn off in a pocket, based on proximity + orientation |
| Animation | Animate the weather icon and the rain alert while the screen is on |
| Battery style | Zigzag, dots, line, blocks (25 % each), battery outline, or in the time, whose digits dim from the right as the battery drains. With the time hidden, the outline and the time styles become a line and the zigzag becomes dots |
| Brightness | 20–100 % |
| Night hours | Start and end time for night dimming, 23:00–07:00 by default |
| Weather icons | *Preview icons* opens a list of every icon with its name; tap one to show it, animated, for 5 seconds on the preview and on the matrix |

Time, weather, temperature, battery, rain, animation, night and pocket are the eight tiles below the preview; long press any icon to see what it does.

The button at the bottom of the app shows the installed version. Tap it to look for a newer release on GitHub, and tap it again to download the APK in the browser.

Every change is applied to the matrix immediately. The refresh button next to *Updated …* fetches fresh weather right away.

## Widgets

![GlyphCast widgets](imgs/widget.png)

Long press the home screen, open the widgets and add GlyphCast. The options open when you add it; to change them later, long press the widget and tap the edit button. Every widget keeps its own options, with a live preview:

| Option | Choices |
|---|---|
| Weather | Icon and temperature, icon only, temperature only, or hidden |
| High and low | Today's, with the weather or on their own (hidden by default) |
| Date | Hidden, or as 24/12, 24 DEC, THU 24 or THU 24 DEC; the order of day and month follows the phone |
| Holiday icons | A small icon on holidays and nothing the rest of the year (shown by default) |
| Steps | Today's steps with a walking figure, bright when you have been walking in the last minutes (hidden by default) |
| Free text | One line of up to 32 characters, with emojis in color. Accents are left out, except in ñ |
| Glyph Museum icons | Up to 12 designs from [Glyph Museum](https://app.glyphmuseum.com), in the order you choose. See below |
| Background | Rounded square, or circle or pill, in any color, from solid to fully transparent |
| Margin | 0 fills the space the launcher gives the widget (default); 100 leaves half of it |
| Shadow | Color and strength of the shadow around the dots, visible on transparent backgrounds or in another color than the background |
| Dots | Round or square, in any color. The circle next to each thing shown gives it its own color |
| Order | What goes above and what below |
| When tapped | Open GlyphCast (default), another app, or nothing |

- **Split it up**: hide what you don't need to have one widget for the weather, another for the date and another for the steps.
- **Resize it**: the background always fills the widget and the content is made as big as fits. When the widget is wide enough, the weather lines up in a row.
- **Holidays**: Christmas (20–26 December), New Year (31 December and 1 January), Epiphany (5–6 January), Valentine's Day (14 February), Easter (Good Friday to Easter Monday) and Halloween (29–31 October). The longer ones change icon every day. A widget with only holiday icons is invisible the rest of the year.
- **Steps** come from Health Connect, where Android 14 counts them itself if the system is up to date. Android asks for permission to read them, also in the background. Unless another app already saves your steps there, the count starts when you grant it.
- **Updates**: the weather about every 30 minutes, whether or not GlyphCast is the selected toy, and the steps about every 5 minutes while the phone is awake.
- **Glyph Museum icons**: copy the link of a design, tap *Add* and paste it. Designs for the Phone (3) and the Phone (4a) Pro work; animations show their brightest frame. The list and the bottom of the app credit each author and link to the post. GlyphCast is not affiliated with Glyph Museum.

## Build

The APK is built **without Android Studio or Gradle**. A single Node.js script drives Google's command-line build tools directly.

### Prerequisites

- [Node.js](https://nodejs.org) 18 or newer
- A JDK 17 or newer, providing `java`, `javac`, `jar` and `keytool` (for example [Temurin](https://adoptium.net))
- On Linux, `unzip`
- An internet connection the first time

### Build the APK

```sh
# Windows
build.cmd

# Linux / macOS
./build.sh
```

The scripts check the prerequisites and run `node build.mjs`. The result is `bin/glyphcast.apk`, about 140 KB.

### What the build downloads

On the first run it fetches, and verifies by checksum, only what it needs:

| Package | Size | Source |
|---|---|---|
| Android build-tools 34 (`aapt2`, `zipalign`, `apksigner`) | ~60 MB | dl.google.com |
| Android platform 34 (`android.jar`) | ~60 MB | dl.google.com |
| D8 8.13.25 (dex compiler) | ~18 MB | Google Maven |
| Glyph Matrix SDK 2.0 | 60 KB | Nothing's GitHub |

The tools are cached in `%LOCALAPPDATA%\recreo-android` on Windows and `~/recreo-android` elsewhere; they take about 260 MB unpacked. Set `GLYPHCAST_TOOLS` to use another folder. The Glyph SDK is stored in `vendor/`.

### Build steps

`build.mjs` runs these steps in order:

1. Compile and run `test/FaceCheck.java`, plain-Java checks of the renderer; the build stops if one fails.
2. `aapt2 compile` / `aapt2 link` the resources and manifest, which also generates `R.java`.
3. `javac --release 17` the sources against `android.jar` and the Glyph SDK.
4. `d8` turns the classes, including the Glyph SDK, into `classes.dex`.
5. `zipalign` and `apksigner` align and sign the APK.

The newer D8 from Maven is needed because the D8 bundled with build-tools 34 crashes on anonymous classes when it runs on recent JDKs. For the same reason, the app code uses lambdas and top-level classes only.

### Versioning

Bump `VERSION` in `build.mjs` (`code` and `name`) before building a release, so that Android accepts it as an update.

### Signing

The first build creates `glyph.keystore` in the tools folder. **Keep it safe**: Android only installs an update over an existing install when both are signed with the same key. If you lose it, users have to uninstall GlyphCast, losing their settings, before installing a new build.

The keystore password defaults to a fixed value in `build.mjs`, which is fine for personal builds. If you publish builds, use your own keystore and keep the password out of the repository by setting `GLYPHCAST_KEYSTORE`, `GLYPHCAST_KEY_ALIAS` and `GLYPHCAST_KEY_PASS`.

## Project structure

```
AndroidManifest.xml        App, Glyph Toy service and permissions (internet, Glyph and optional steps)
build.mjs                  Build pipeline (download tools, compile, dex, sign)
build.cmd / build.sh       Wrappers that check prerequisites and run the build
res/                       Strings (en, es, zh), button icons, toy and widget previews, widget layout, locale config
src/app/glyphcast/
  Face.java                Pure-Java renderer: the scene → 25 × 25 brightness values
  Weather.java             Open-Meteo client, settings and scene assembly
  ToyService.java          Glyph Toy service: lifecycle, minute ticks, AOD, long press, animation
  Pocket.java              Proximity + accelerometer pocket detection
  Ticker.java              Minute tick receiver
  Version.java             Version comparison for the update check
  Screen.java              Look shared by both settings screens, built in code
  MainActivity.java        Settings screen
  MatrixView.java          On-screen matrix preview
  WeatherWidget.java       Home screen widget
  Museum.java              Glyph Museum designs for the widgets
  WidgetJob.java           Weather download for the widget
  Steps.java               Today's steps from Health Connect
  StepsPrivacy.java        What the app does with the steps, opened from the permission screen
  WidgetSettings.java      Options of each widget, with a live preview
  BrightnessListener.java  Brightness slider
test/FaceCheck.java        Renderer checks, run by the build
imgs/preview.png           Preview of the matrix
imgs/widget.png            Preview of the widgets
LICENSE.md                 PolyForm Noncommercial License 1.0.0
```

`Face.java` has no Android dependencies, so the build checks the matrix on the computer with plain Java (`test/FaceCheck.java`).

## How it works

- When GlyphCast is selected, the system binds `ToyService`. The service draws a frame on each minute tick, on the Always-on event and whenever a setting changes. It draws faster only while something moves: the battery bar while charging, and the weather icon or a low battery while the screen is on. Turning the screen on or off starts or stops the icon animation straight away.
- Weather comes from [Open-Meteo](https://open-meteo.com) every 15, 30 or 60 minutes (30 by default); if the phone is offline, it retries after 5 minutes. A single small request returns the current conditions, the rain for the next hour in 15-minute steps, and today's high and low. Weather older than 3 hours is hidden.
- The moon phase and the eclipses need no connection: the phase is computed from the date, and the eclipse dates are built in. A solar eclipse shows for two hours either side of its peak whenever it is day at your city, without checking whether its path crosses it; a lunar eclipse shows during its partial phase whenever it is night, which is when the moon is up.
- Each frame lights about 100 of the 489 LEDs, and the app does no work while the toy is not selected and there are no widgets, so the battery impact is minimal.

## Privacy

- GlyphCast does not ask for location permission. You type a city, and only its coordinates are sent to Open-Meteo to get the weather.
- The app contacts GitHub only when you tap *Check for updates*.
- The app contacts Glyph Museum only when you add a design to a widget, to download that one. It is then kept on the phone.
- The list of installed apps is read only when you choose what a widget opens, and it stays on the phone.
- Steps are off by default. If you turn them on for a widget, GlyphCast asks for permission to read them from Health Connect, also in the background. The count stays on the phone and is only used to draw the widget.
- There are no accounts, analytics or ads. Settings stay on the phone and are left out of Android's cloud backup.

## Licenses and credits

- **Glyph Matrix SDK**: © Nothing Technology Limited, under the [Glyph SDK End User License Agreement](https://github.com/Nothing-Developer-Programme/GlyphMatrix-Developer-Kit/blob/main/LICENSE.md).
  - The SDK may only be used to build your own apps that use its public APIs.
  - It must not be redistributed on its own, so it is **not included in this repository**; the build downloads it.
  - **Commercial use requires prior written permission from Nothing.**
- **Weather data**: [Open-Meteo](https://open-meteo.com), licensed [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/). Attribution is shown in the app. The free API is for non-commercial use.
- **Eclipse dates**: eclipse predictions by Fred Espenak, NASA/GSFC ([eclipse.gsfc.nasa.gov](https://eclipse.gsfc.nasa.gov)).
- **Android build-tools and platform**: by downloading them through the build you accept the [Android Software Development Kit License Agreement](https://developer.android.com/studio/terms).
- **D8 / R8**: BSD 3-Clause License.
- **Code, icons and pixel fonts**: © 2026 Dani Jerez, under the [PolyForm Noncommercial License 1.0.0](LICENSE.md). You may use, change and share them for any non-commercial purpose.

Any APK built with the Glyph SDK inherits its non-commercial restriction.
