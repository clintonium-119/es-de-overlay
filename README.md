<img src="docs/assets/icon.svg" alt="" width="96" height="96">

# ES-DE Overlay

[![ci](https://github.com/clintonium-119/es-de-overlay/actions/workflows/ci.yml/badge.svg)](https://github.com/clintonium-119/es-de-overlay/actions/workflows/ci.yml)
[![codeql](https://github.com/clintonium-119/es-de-overlay/actions/workflows/codeql.yml/badge.svg)](https://github.com/clintonium-119/es-de-overlay/actions/workflows/codeql.yml)
[![Latest release](https://img.shields.io/github/v/release/clintonium-119/es-de-overlay)](https://github.com/clintonium-119/es-de-overlay/releases/latest)
[![Licence](https://img.shields.io/github/license/clintonium-119/es-de-overlay)](LICENSE)
![Android 13+](https://img.shields.io/badge/Android-13%2B-3DDC84)

ES-DE Overlay adds an in-game menu to [ES-DE](https://es-de.org) on Android. Press **Back** or **Menu** on your controller during a game you launched from ES-DE, and the menu opens over it in your ES-DE theme's colours and font. From it you can find guides and maps for the game, save them to read offline, read the game's manual, save a screenshot or clip straight into ES-DE's media, see the game's ES-DE info, and quit. Back in ES-DE, the same button can open a switcher for the games you played last.

Back is the Android Back button beside Home on Retroid and AYN handhelds. Menu is for controllers that have one. You can choose another button in settings, or open the menu from its notification.

![Opening the menu in Super Mario World, then a saved walkthrough and a map, each where they were left](docs/images/demo.gif)

**[Read the documentation →](https://clintonium-119.github.io/es-de-overlay/)** · **[Watch the two-minute demo →](https://youtu.be/rlKAGyHGKyA)** · **[Watch the Game Switcher video →](https://youtu.be/db0o5kHKeck)**

| MinUI Menu (Overlay) | Art Book Next | Iconic |
| --- | --- | --- |
| ![The menu over Super Mario World under MinUI Menu (Overlay)](docs/images/menu.png) | ![The same menu under Art Book Next](docs/images/menu-art-book-next.png) | ![The same menu under Iconic](docs/images/menu-iconic.png) |
| **TechDweeb** | **Canvas** | **Linear** |
| ![The same menu under TechDweeb](docs/images/menu-techdweeb.png) | ![The same menu under Canvas](docs/images/menu-canvas.png) | ![The same menu under Linear](docs/images/menu-linear.png) |

The same menu in six ES-DE themes. The first is a [fork of minui-menu-es-de](https://github.com/clintonium-119/minui-menu-overlay-es-de), and [Theme](https://clintonium-119.github.io/es-de-overlay/theme.html) explains how the app takes each theme's look.

## What it adds

| Guides | Manual | Capture |
| --- | --- | --- |
| ![A VGMaps map in the viewer](docs/images/viewer-map.png) | ![A manual page in the viewer](docs/images/manual.png) | ![The Capture menu](docs/images/capture.png) |
| Find maps, walkthroughs and guides from VGMaps, StrategyWiki, GameFAQs and more without leaving the game. Save one and it's kept on the device, so it opens offline, in your theme's colours and font. [More about Guides](https://clintonium-119.github.io/es-de-overlay/guides.html). | Read the game's scraped manual with ES-DE's own viewer controls: pages, zoom and pan. | Save screenshots and clips into ES-DE's media, named the way ES-DE expects, so they show up in the gamelist straight away. |

### Game Switcher

Turn it on, and the menu button in ES-DE lists the games you played last, each with a picture of where you left it: a save state's picture from RetroArch, PPSSPP or ARMSX2, or one the app kept when you quit. Pick a game and ES-DE starts it. Setup offers to turn it on, and it needs [Shizuku](https://clintonium-119.github.io/es-de-overlay/shizuku.html) and four ES-DE settings. [More about the Game Switcher](https://clintonium-119.github.io/es-de-overlay/use.html#game-switcher).

## Get it

You need:

- Android 13 or newer. The app is tested on Android 13 only.
- [ES-DE](https://es-de.org) for Android, set up with your games. The app was developed with ES-DE 3.5.0.
- A controller. The menu opens on Back or Menu by default, or on a button you choose in settings.

To install it, either:

- download `es-de-overlay-<version>.apk` from the [latest release](https://github.com/clintonium-119/es-de-overlay/releases/latest) and open it on the device, or
- add it to [Obtainium](https://github.com/ImranR98/Obtainium), which keeps it up to date: tap the badge below on the device, or add `https://github.com/clintonium-119/es-de-overlay` in Obtainium yourself.

<a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://app/%7B%22id%22%3A%22com.clintonium.es_de_overlay%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2Fclintonium-119%2Fes-de-overlay%22%2C%22author%22%3A%22clintonium-119%22%2C%22name%22%3A%22ES-DE%20Overlay%22%7D"><img src="docs/images/badge-obtainium.png" alt="Get it on Obtainium" height="48"></a>

The app was developed and tested on a Retroid Pocket Nova.

## Set up

Open ES-DE Overlay. Its first run walks you through picking your ES-DE and ROMs folders, three permissions and the menu button, offers Shizuku and the game switcher, then starts the service. Then press Back or Menu in a game. After a restart, the app starts again by itself. The [setup guide](https://clintonium-119.github.io/es-de-overlay/setup.html) walks you through it, says what each permission is for, and covers the optional settings, including [Shizuku](https://clintonium-119.github.io/es-de-overlay/shizuku.html) for quitting games directly.

## Build from source

You need JDK 17 and the Android SDK, platform 36.

```sh
./gradlew testDebugUnitTest assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb logcat -G 16M && adb logcat -s ESDEShot   # the app's debug log
```

[CONTRIBUTING.md](CONTRIBUTING.md) says how to report how the app works on your device and how to send a change, and [CHANGELOG.md](CHANGELOG.md) lists what changed in each version.

## Safety

ES-DE Overlay asks for broad permissions. It captures the screen and sound, intercepts one controller button (Back or Menu, or the one you choose) during games through an accessibility service, and draws over other apps. With Shizuku, it can also end other apps. [Privacy and safety](https://clintonium-119.github.io/es-de-overlay/privacy.html) lists what it can access and when it goes online. It adds no analytics, accounts or ads of its own.

ES-DE Overlay is written with an AI coding assistant and reviewed by its author. The code has been checked for the ways an app with these permissions could be misused, and each finding was fixed or accepted with a reason; [Privacy and safety](https://clintonium-119.github.io/es-de-overlay/privacy.html) says what was checked. Every push runs the unit tests and Android Lint, and CodeQL and OpenSSF Scorecard scan the main branch. There's no warranty (it's MIT-licensed), so use it at your own risk. To report a security problem privately, see [SECURITY.md](SECURITY.md).

Releases after 1.1.0 are built from a version tag by this repository's release workflow, which attaches a signed record of the build. To check that an APK you downloaded came from it, run:

```sh
gh attestation verify es-de-overlay-<version>.apk --repo clintonium-119/es-de-overlay
```

Every release is signed with the certificate whose SHA-256 is `c88e6bb16214286ce6c31f786c7c3d9441b3cf926cda43af0b85e6f4bd973a75`. [Check a download](https://clintonium-119.github.io/es-de-overlay/privacy.html#check-a-download) says how to compare it and the APK's checksum.

[![OpenSSF Scorecard](https://api.scorecard.dev/projects/github.com/clintonium-119/es-de-overlay/badge)](https://scorecard.dev/viewer/?uri=github.com/clintonium-119/es-de-overlay) [![OpenSSF Best Practices](https://www.bestpractices.dev/projects/16626/badge)](https://www.bestpractices.dev/projects/16626)

OpenSSF Scorecard rates a repository's security practices. Several of its checks need a second maintainer reviewing each change or a repository with a longer history, so a new one-person project like this one scores lower on those. The OpenSSF Best Practices badge links to the project's own answers to OpenSSF's checklist of practices, with the reason for each.

## Credits

Built for [ES-DE](https://es-de.org). The screenshots show a fork of Anthony Caccese's [minui-menu-es-de](https://github.com/anthonycaccese/minui-menu-es-de), a port of Shaun Inman's [MinUI](https://github.com/shauninman/MinUI). [Pixel Guide](https://github.com/rexmont/Pixel-Guide-Android) and [Pocket Codex](https://www.pocketcodex.app/) showed how useful game guides are on a handheld. The app bundles Mozilla's [Readability](https://github.com/mozilla/readability) and the [Shizuku API](https://github.com/RikkaApps/Shizuku-API). [Credits](https://clintonium-119.github.io/es-de-overlay/credits.html) has the full list with licences.

## Licence

[MIT](LICENSE).
