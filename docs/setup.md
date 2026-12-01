---
---

# Set up

## Install

Download `es-de-overlay-<version>.apk` from the [latest release](https://github.com/clintonium-119/es-de-overlay/releases/latest) and open it on the device. Android asks once to allow installs from the app that opened it, such as your browser or file manager. Or add `https://github.com/clintonium-119/es-de-overlay` to [Obtainium](https://github.com/ImranR98/Obtainium), which installs the app and its updates for you.

## The first run

Open **ES-DE Overlay** (ES-DE also lists it under Android Apps). The first time, it walks you through setup: two folders, three permissions and the menu button, one screen each, then offers Shizuku and the game switcher, which you can skip. A step that's already done is skipped, so an update over a working install shows none. Each screen has **Back** and says where you are (*Step 2 of 9*).

![Setup's Welcome screen: what the menu opens during a game and what setup takes, with Set Up](images/setup.png)

1. **Welcome** says what the menu opens during a game. Tap **Set Up**.
2. **ES-DE folder**, the folder that holds ES-DE's `gamelists`, `logs` and `downloaded_media`. Tap **Choose ES-DE Folder**. Android's folder picker opens at the ES-DE folder the app found, when it found one; tap *Use this folder*, then *Allow*. The step then shows the folder, *This is ES-DE*, how many systems have gamelists and the theme in use. Tap **Next**.
   - If it says *No ES-DE log here; set the ES-DE folder*, you picked the wrong one: tap **Choose Another** and pick the folder that contains `logs/es_log.txt`.
   - If it says *ES-DE shows media from …*, ES-DE keeps game media in another folder. Captures and guides still go to `downloaded_media` in the folder you picked, so ES-DE won't show them.
3. **ROMs folder**, the folder that holds your system folders (`snes`, `gbc`…). When it can tell, the step names where ES-DE's games look to be, and the picker opens there. Tap *Use this folder*, then *Allow*, and setup moves on. Android won't let an app have a whole SD card, which is why this is a second pick. If it says *No ES-DE system folders here*, none of the folders in it matches a system ES-DE has a gamelist for: tap **Choose ROMs Folder** and pick again.
4. **Display over other apps**, for the menu, the guide viewer and the browser. Tap **Allow**, turn on *ES-DE Overlay* on Android's screen and come back: the step ticks itself and moves on.
5. **Usage access**, so the menu opens only over a game ES-DE launched. Tap **Allow** and do the same.
6. **Controller button**, the accessibility service that sees your menu button. Tap **Turn On**, turn on *ES-DE Overlay* in Android's accessibility settings, and answer Android's question about full control. [Setup](#setup) says what the service does.
   - Android 13 can refuse to turn on an accessibility service for an app installed from a browser or file manager, with a *Restricted setting* message. If you come back with the service still off, the step says so: tap **Open App Info**, tap the menu at the top right, tap **Allow restricted settings**, then turn the service on again. See [Google's help page](https://support.google.com/android/answer/12623953). On the Nova it was tested on, installed from a file manager, the service turned on without that message.
7. **Menu button**: press the controller button that should open the menu. It's Back or Menu until you press another, and the step names the one it heard. The D-pad and **A** still work the screen and **B** goes back, so those, **X**, **Y**, the shoulder buttons and Home can't be chosen. Tap **Next**.
8. **Shizuku** (optional), the helper that lets Quit Game end a game without showing its App Info page, runs the game switcher, and reads themes from ES-DE's theme downloader. The screen says where Shizuku stands, with one button to get it further and **Skip**:
   - *Not installed*: **Get Shizuku-Next** opens its download page. Shizuku-Next starts itself when the device starts, so you set it up once. Install it and come back.
   - *Installed, not running*: **Open Shizuku** and start it; **How to Start It** opens [Shizuku](shizuku.md). In Shizuku-Next, then turn on *Start on boot*.
   - *Running, not allowed*: **Allow** shows Shizuku's own question. Allow *ES-DE Overlay* there.

   Once Shizuku is ready, setup moves on by itself.
9. **Game switcher** (optional): in ES-DE, your menu button lists the games you played last, and ES-DE starts the one you pick. The screen ticks the five things it needs, as they are now: Shizuku; *Enable Custom Event Scripts*, *Browsing Custom Events* and *Debug Mode* under *Other Settings* in ES-DE; and *Last Played* under *Game Collection Settings* › *Automatic Game Collections*. Tap **Turn On** to turn the switcher on, or **Skip** to leave it off. Neither waits for the ticks: ES-DE keeps its button until all five are ticked, and the [Game Switcher](#game-switcher) page keeps the list. With the switcher already on, the step offers **Next**.
10. **Try it**: setup is done and the service is running. Android asks once for Notifications, which the service's notification with **Open Menu** needs. With the game switcher on, it also lists what ES-DE still needs for it, under the menu that holds each. Tap **Open ES-DE**, start any game and press your menu button. The menu opens over the game, and its first open says *Setup is done.* and points you to **Guides** (or **Find Guides**), which finds walkthroughs and maps for the game. [Use](use.md) goes through the menu.

From then on the app opens on its settings. If you leave setup with **Back** before it's done, it shows again the next time you open the app. If something it set up is turned off later, such as a permission, the app shows that one step again. Shizuku and the game switcher show in a first run only while they're not ready, and skipping them never brings setup back: set them up later on the Setup and Game Switcher pages. **Run Setup Again**, on the [Setup](#setup) page, walks every step from Welcome, the optional ones too.

Android asks for permission to capture the screen the first time you pick Capture, not during setup. See [Capture](use.md#capture).

## Settings

The settings open on a home page: the overlay's status at the top, then a row per page, each showing how it's set. Tap a row to open its page; the arrow at the top left, or Back, returns.

![Settings home: the overlay running, then a row for each page with how it's set](images/settings.png)

The status at the top says one of:

- **Running**, with the button the menu opens on, and **Stop Service**.
- **Running, but the menu hasn't opened yet**, from the end of setup until the menu first opens. It says whether ES-DE has launched a game since, and if it has, that the menu button wasn't seen.
- **Not ready**, naming the first thing the menu still needs, with **Set Folder** or **Enable** to go where it's fixed.
- **Stopped**, with **Start Service**.

The **Guides** row shows once the ES-DE folder is set.

### Guides

- **Open the menu at the last guide** (on by default) has the menu button open straight into the guide, map or manual you last opened for the game. See [Guides](guides.md).
- **Saved guides → Manage Guides** lists the guides you've saved, by game, and deletes the ones you no longer need. See [Manage Guides](guides.md#manage-guides).

### Capture

- **Screenshot media type** lists ES-DE's image types (default Screenshots). Pick the one your theme shows in the gamelist, so captures show there. The menu's picture is set separately, on the [Menu](#menu) page.
- **Clip length** runs from 5 to 60 s in 5 s steps (default 15 s).
- **Game sound in clips → Enable** records the game's sound in video clips, from its app only. Android calls it audio recording; the microphone is never recorded.
- **Use system screenshots as game images** (off by default) saves a system screenshot you take during a game (Power + Volume down, or the Screenshot tile in quick settings) as that game's image, as a capture would. Turning it on asks Android for **Read screenshots**, and it stays off if you refuse. Leave it off if you take screenshots for other reasons, such as sharing them.
- **If the media file already exists**: **Replace** (the default) puts the new capture in its place, **Ask** asks in the menu whether to replace it, and **Skip** keeps it and drops the new capture. [Capture](use.md#capture) has the details.

### Menu

- **Menu button** is Back or Menu until you choose another. Tap **Change**, then press the controller button you want; the row names it. **Reset** goes back to Back or Menu.
  - The D-pad, **A**, **B**, **X**, **Y**, the shoulder buttons and Home can't be chosen, because the menu, the viewer or Android use them. The row says so if you press one.
  - A trigger that reports as an axis can't be chosen, and some devices keep buttons such as Home or Guide for themselves. If pressing a button shows nothing in the row, your device doesn't pass it on.
  - The setting is a button, not one controller's: the same button on any connected controller opens the menu.
  - Games don't get the chosen button while the app is running.
- **Open Menu** in the service's notification opens the menu over the game from the swipe-down shade, with any controller or none. The notification sits under *Silent*, collapsed, so expand it to see the button. It needs the Notifications permission.
- The **Theme** row shows which ES-DE theme the app follows. See [Theme](theme.md).
- **Text size** scales the theme's text in the menu and guides. The menu takes it from the next game you start.
- **Menu image** picks which of the game's ES-DE images the menu shows. **Same as captures** (the default) follows **Screenshot media type**. Screenshots and title screens fill the picture box, as in ES-DE's gamelist; covers and the other images are scaled to fit it.

### Quitting Games

- **Confirm before quitting** (off by default) makes Quit Game ask first, with **Keep Playing** selected.
- **Quit games left with Home** ends the game when you leave it with Home, as Quit Game does. It needs [Shizuku](shizuku.md); until Shizuku is ready, the page says so, and tapping that line opens it.

With Shizuku, Quit Game also ends a game without showing its App Info page. Over a RetroArch game, both close RetroArch through its own *Quit* hotkey when that's set up: see [RetroArch hotkeys](#retroarch-hotkeys).

### Game Switcher

The [game switcher](use.md#game-switcher) lists the games you played last when you press the menu button in ES-DE, and has ES-DE start the one you pick. On this page, turn on **Switch games from ES-DE**, or tap **Turn On** in setup's Game switcher step; it's off until you do. It opens once every line below the switch is ticked, and ES-DE keeps its button until then. The home page's row says *On · needs 1 thing* while one isn't. A line marked ✗ says how to fix it:

| Line on the page | Where to turn it on |
| --- | --- |
| Shizuku, to send ES-DE its button presses | Set up [Shizuku](shizuku.md); tapping the line opens it |
| Enable Custom Event Scripts, so ES-DE reports what it does | In ES-DE, under *Other Settings* |
| Browsing Custom Events, so it reports the game it's on | In ES-DE, under *Other Settings* |
| Debug Mode, so those reports reach its log | In ES-DE, under *Other Settings* |
| Last Played, the list the switcher shows | In ES-DE, tick *Last Played* in *Automatic Game Collections* under *Game Collection Settings* |

![The Game Switcher page, its switch on and every line of its checklist ticked](images/settings-switcher.png)

If the lines read **ES-DE's settings** with *They can't be read*, set the ES-DE folder first. The three *Other Settings* switches make ES-DE's log grow faster; see [Known limitations](limitations.md#game-switcher).

The rest of the page:

- **How the switcher shows the games**: **Strip of Recent Games** (the default) or **One Game a Screen**.
- **Games the switcher shows, newest first**: 5 to 50 in steps of 5 (default 10).
- **Show each game's system and when it was played** (off by default) adds that line under each game's name.
- **Keep a picture of where you left a game** (on by default): Quit Game, and Home when it ends the game, take a picture of the game's screen first. The switcher shows it unless the emulator starts the game from a save state, whose picture it shows instead, except for a picture kept as RetroArch saved that state. It needs Shizuku, and works whether or not the switcher is on.

A tip for RetroArch: turn on *Save State Thumbnails* in RetroArch, under *Settings > Saving*, and the switcher shows where each RetroArch game was left, from the picture RetroArch saves beside each state. [The pictures](use.md#the-pictures) says which picture shows when.

### Screen Off When Idle

ES-DE keeps the screen on while it's in front, even behind its screensaver, so a handheld left in ES-DE stays lit until the battery runs out. **Turn the screen off when ES-DE is idle** locks the screen like the power button once ES-DE's screensaver has run for **After the screensaver has run for** (At once, or 1 to 30 min; default 9).

- It's on by default when ES-DE is your Home app.
- ES-DE has to report its screensaver: in ES-DE's *Other Settings*, turn on *Custom Event Scripts* and *Debug Mode*. The page tells you while they're off.
- The accessibility service behind **Controller button** does the locking, so it keeps working with the service stopped. It also needs **Usage access**.

### Setup

What setup asked for, with the service's own settings.

- **First-run setup** says *Done* once setup has reached Try It. **Run Setup Again** walks every step from Welcome, the ones already done too.
- Under **Folders**, **ES-DE data folder → Set Folder** and **ROMs folder → Set Folder** change the folders setup picked. Each row shows the same warnings as its setup step.
- Under **Permissions**, grouped as **Required** and **Recommended**, tap **Enable** on a row to go where it's turned on. A row says *Enabled* once it's on. If Android has stopped showing a permission's prompt (after you deny it twice), **Enable** opens the app's App Info page instead, where you can grant it by hand.

| Row on the page | Needed for | Kind |
| --- | --- | --- |
| Display over other apps | The menu, viewer, browser and game switcher windows | Required |
| Usage access | Knowing which app is in front | Required |
| Controller button (accessibility service) | Opening the menu and the game switcher from the controller; also turning the screen off when idle, and Quit Game | Required |
| Notifications | The service's notification with **Open Menu**, and capture results | Recommended |
| Ignore battery optimization | Keeping the service alive in the background; Android can still end it when memory runs short | Recommended |
| Shizuku | Quit Game without the game's App Info page, **Quit games left with Home**, the game switcher, and themes from ES-DE's theme downloader. See [Shizuku](shizuku.md) | Recommended |

The two optional permissions are asked for where they're used: **Game sound in clips** on the [Capture](#capture) page, and **Read screenshots** by its switch there.

**Controller button (accessibility service)** is an accessibility service:

- Android shows it every controller button press. It passes them all through except the menu button (Back or Menu, unless you choose another on the [Menu](#menu) page), and takes that only during a game ES-DE launched, a capture or the open menu.
- Quit Game uses it to show ES-DE afterwards. Without Shizuku, it also presses Force stop on the game's App Info page in Settings.
- It hears which app's window comes to the front, so the game switcher can open again as soon as ES-DE is back after a game.

Under **Service**:

- **Start after boot** (on by default) starts the service when the device starts, once both folders are set, so the menu works without opening the app. If Android refuses the start, you get a *Tap to start ES-DE Overlay* notification instead, which starts it in one tap. Capture still asks for permission the first time.
- **Quick settings tile → Add** puts an *ES-DE Overlay* on/off tile in the swipe-down shade, and the row says *Added* afterwards. Turning the tile on starts the service; turning it off stops it.

**Stop Service**, on the home page, ends the menu and captures. Turning the screen off when ES-DE is idle keeps working, because the accessibility service does it; turn that off on the [Screen Off When Idle](#screen-off-when-idle) page.

## RetroArch hotkeys

With [Shizuku](shizuku.md), the app can press two of RetroArch's own hotkeys for you, as your controller would:

- *Quit*, so [Quit Game](use.md#over-a-retroarch-game), and Home with **Quit games left with Home** on, close RetroArch through its own exit instead of force-closing it.
- *Shaders (Toggle)*, so a [capture](use.md#capture) shows the game without its shader, as does the picture Quit Game keeps of a game RetroArch doesn't save as it closes.

For that, in RetroArch under *Settings > Input > Hotkeys*:

1. Bind *Quit* and *Shaders (Toggle)* to controller buttons. A hotkey bound only to a keyboard key isn't pressed.
2. If you use a *Hotkey Enable* button (Select on the Nova), the app holds it while it taps the hotkey. Each press lets that button reach the game for a few frames, as a press by hand does, so a Hotkey Enable your games don't use avoids surprises. See [Known limitations](limitations.md#retroarch-hotkeys).

There's nothing to turn on in ES-DE Overlay: it reads the bindings from RetroArch's settings each time ES-DE launches a RetroArch game. Without Shizuku, or with a hotkey unbound, the app does what it did before: Quit Game and Home force-close RetroArch, and captures show the shader.

## Updating and uninstalling

- An update from one release to the next keeps your settings, so you don't need to uninstall. An update stops the service, so tap **Start Service** on the settings home page afterwards.
- A build of your own is signed with a different key from the release APK, so Android won't install one over the other. Uninstall first, then set the app up again, because uninstalling clears its settings.
- To uninstall, turn off *ES-DE Overlay* in Android's accessibility settings first, then uninstall it like any app. Your captures and saved guides stay in `downloaded_media`.

## Build from source

Needs JDK 17 and the Android SDK, platform 36.

```sh
./gradlew testDebugUnitTest assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```
