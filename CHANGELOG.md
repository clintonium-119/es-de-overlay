# Changelog

What changed in each version of ES-DE Overlay. A release's notes on GitHub are its section here.

## Unreleased

## 1.5.2 - 2026-12-23

- StrategyWiki guides no longer repeat the site's navigation links at the top and bottom of every section, and their contents are in the wiki's order again. The wiki changed how it writes its pages in November. A guide saved with the links in it is fixed by saving it again from **Find Guides**.

## 1.5.1 - 2026-12-01

- Setup offers Shizuku after the menu button, on a screen you can skip. It says where Shizuku stands, with one button to get it further: **Get Shizuku-Next** opens its download page, **Open Shizuku** and **How to Start It** help start it, and **Allow** shows Shizuku's own question. Once Shizuku is ready, setup moves on by itself.
- Then it offers the game switcher: the screen ticks the five things it needs, Shizuku and four ES-DE settings, under the ES-DE menus that hold them. **Turn On** turns the switcher on and **Skip** leaves it off; neither waits for the ticks.
- With the switcher on, Try It lists what ES-DE still needs for it. Welcome says setup offers Shizuku and the game switcher, which you can skip.
- The two show in a first run only while they're not ready, and skipping them never brings setup back. An update over a working install shows no setup and leaves the switcher as it was. **Run Setup Again** walks them too.

## 1.5.0 - 2026-11-30

- A new install opens on a short setup instead of settings: Welcome, then the ES-DE and ROMs folders, Display over other apps, Usage access, the controller button's accessibility service and the menu button, one screen each, saying what each is for. The folder pickers open at the folders the app found. A permission step moves on by itself when you come back from Android's screen with it on, and steps already done are skipped, so an update over a working install shows none.
- Setup ends on Try It, which starts the service and asks once for Notifications; **Open ES-DE** takes you there. The menu's first open then says setup is done and points you to **Guides**, or **Find Guides**. Until it opens, the top of settings says what the overlay has seen, such as a game ES-DE launched without the menu button being seen.
- If something setup asked for is turned off later, such as a permission, opening the app shows that one step again. **Run Setup Again**, on the Setup page, walks every step.
- Settings open on a home page: the overlay's status with **Start Service** or **Stop Service**, or the first thing the menu still needs and where to fix it, then a row for each page with how it's set. The pages are Guides, Capture, Menu, Quitting Games, Game Switcher, Screen Off When Idle and Setup, which holds the folders, permissions, Shizuku and the service options. A page stays open after a visit to Android's settings, and with a controller, **B** returns to the home page on the row you came from.
- **Game sound in clips** is on the Capture page, and **Use system screenshots as game images** asks for Read screenshots when you turn it on, instead of a separate row.

## 1.4.1 - 2026-11-26

- The game switcher shows upright arcade games, such as 1941 and 1943, as they were on the screen, not on their side. When RetroArch saves its auto state as it closes, Quit Game, Home and RetroArch's own *Quit* hotkey on the controller now keep a picture of the screen as they're pressed, and the switcher shows it in place of the state's picture. It's the game as it looked, shader and all. Where the shader draws each frame as two sub-frames (RetroArch's *Shader Sub-Frames* at 2), the screen is read three times at once and a bright and a dark sub-frame are blended, so the picture isn't one washed-out or dark sub-frame.
- Home closes a RetroArch game sooner: the app no longer waits before pressing *Quit* when no menu was open.
- The strip's small pictures are shrunk smoothly from the whole picture, so a shader's scanlines or mask don't show as bands in them.
- A game played with the device turned on its side shows on its side in the switcher, so you know to turn the device before you go back to it.
- The game switcher no longer fails now and then with *Couldn't reach … in ES-DE*. When ES-DE had been idle and was slow to take the first key press, the press was sent again and both landed, and the switcher lost count of where ES-DE was. It now waits until ES-DE has logged every press it sent.
- From a list just past Last Played, such as Arcade, the switcher learns to go one list back instead of round every system. It used to learn nothing from a walk that ended with Last Played's cursor already on the game you picked, which is often where it is.
- Under themes whose button prompts have no background of their own, such as TechDweeb and Analogue OS Menu, the switcher's Play, Back and Browse prompts and its game details sit on the theme's background colour, so they read over the game's picture.

## 1.4.0 - 2026-11-23

- A game switcher for ES-DE: with **Switch games from ES-DE** on, under **Game Switcher** in settings, the menu button in ES-DE lists the games you played last, each with a picture of where you left it, and ES-DE starts the one you pick. It's off by default and needs Shizuku and four ES-DE settings, which its section of settings lists.
- With Shizuku and RetroArch's *Quit* hotkey on a controller button, Quit Game closes RetroArch through that hotkey instead of force-closing it, so RetroArch saves its auto state when it's set to. Home does the same with **Quit games left with Home** on.
- With Shizuku and RetroArch's *Shaders (Toggle)* hotkey on a controller button, screenshots and clips of a RetroArch game are taken with the shader off, and it's turned back on afterwards.

## 1.3.3 - 2026-11-17

- With RetroArch's shaders on, the game no longer looks brighter for a moment before a reopened guide appears. RetroArch keeps drawing until the guide covers it.
- In settings, **Notifications**, **Game sound in clips** and **Read screenshots** show Enabled as soon as you allow them. They used to keep saying Disabled until the app was reopened.

## 1.3.2 - 2026-11-17

- The menu button opens straight into the guide, map or manual you last opened for the game, where you left it. **B** goes back to the menu. Turn it off with **Open the menu at the last guide** under **Guides** in settings.
- A picture or map set the viewer can't read is refused with the reason, such as `Couldn't open Maps.cbz: no readable pictures`, instead of opening as a black page. A map set with some readable pictures still opens.

## 1.3.1 - 2026-11-16

- The menu's lists wrap: Up on the first row goes to the last, and Down on the last goes to the first, as in ES-DE's gamelist. A held D-pad stops at the end.
- A guide reopened where you left off no longer shows its top first. It stays hidden until it's at your place.
- The game no longer shows for a moment between two of the menu's lists.

## 1.3.0 - 2026-11-14

- The first Capture after the service starts only asks for Android's permission; pick Capture again to capture. Carrying on after the question recorded a still picture with no sound in Eden, which stays paused behind it, and with **Replace** that clip replaced the game's video.
- The app reports its own version again: 1.2.0 said 1.1.0 in Android's app settings. Releases now check that the app's version matches the tag.
- Clips record sound from the game's app only. Music or video playing in another app is no longer recorded with it. If the overlay can't find the game's app, the clip is silent and the notice says so.
- A guide too large to open safely is refused with the reason, such as `Couldn't open Maps.cbz: more than 2000 pages`, instead of running the viewer out of memory. The limits are several times the largest guides tested.
- The parsers that read ES-DE's files and guide pages are fuzz-tested, and what the fuzzing found is fixed:
  - A web page could hide an event handler, such as `onfocus`, in a link's address, and saving it as a guide could turn it into a real one. (The viewer has no network access and no way into the app.)
  - A theme whose files include each other many times over could stall the overlay. It now reads at most 500 theme files.
  - A garbled time in ES-DE's log, a bad size in a theme archive, a bad `%` escape in a StrategyWiki link and a web page tag cut off inside a quoted value no longer cause errors.
- The [device report](https://github.com/clintonium-119/es-de-overlay/issues/new?template=device-report.yml) form collects how the app works on other devices, and the home page lists each tested version and date.

## 1.2.0 - 2026-11-13

- You choose the menu button in settings: Back or Menu by default, or any one controller button. The service's notification has an **Open Menu** action that works with no button at all.
- The service starts without the screen-capture prompt. The first Capture asks, and carries on once Android allows it.
- **Start after boot** is on by default and starts the service itself, with a tap-to-start notification if Android refuses.
- Settings opens on a readiness checklist and groups permissions as Required, Recommended and Optional.
- **Menu image** sets which of the game's images the menu shows, separately from where captures save. Covers are scaled to fit; screenshots fill the box.
- The ES-DE folder row warns you when ES-DE keeps its media somewhere else.
- System screenshots are filed under the game only when you turn on **Use system screenshots as game images**. It's off by default.
- **If the media file already exists** gains **Ask**, which lets you keep or replace the existing screenshot or video from the menu.
- Captures and guides are written to a temporary file and swapped in once complete, so a failed write leaves the old file in place.
- Quit Game can ask first, with **Confirm before quitting** (off by default), and brings ES-DE back even when it isn't the Home app. Deleting a guide opens on **Keep**.
- The docs are corrected and rewritten, with new Set up, Troubleshooting and Guides pages and a sidebar on every page.
- Releases carry a signed record of how they were built, and their notes give the APK's SHA-256 and signing certificate. [Check a download](https://clintonium-119.github.io/es-de-overlay/privacy.html#check-a-download) says how to use them.

## 1.1.0 - 2026-11-11

- A, B, X and Y work as ES-DE maps them for your controller, including its button swap, and the menu's help names them for ES-DE's controller type.
- In lists, the bumpers move a screenful and the triggers jump to the ends, as in ES-DE.
- Back opens the menu for a game whose launch lines in ES-DE's log crossed a clock second; before, it didn't.
- Themes with a wallpaper backdrop, such as Canvas, give the menu their colour instead of grey.
- Saved guides keep their YouTube links, and the viewer plays them over the guide.
- Saving a guide leaves out site logos and pages the site doesn't have, and keeps IGN's guide pictures.
- A first GameFAQs visit loads the page instead of a blank search form.
- The app has its own icon.
- The website has its own layout with dark mode, and shows the menu under six themes.

## 1.0.0 - 2026-11-10

The first release.

- An in-game menu over the game, opened with the controller's Back or Menu button and drawn in the active ES-DE theme's look.
- Capture saves screenshots and clips with game sound into ES-DE's media, named the way ES-DE expects, so they show in the gamelist.
- The game's scraped manual opens in a viewer with ES-DE's controls (pages, zoom and pan) and reopens where you left it.
- Find Guides gets maps from VGMaps, guides from StrategyWiki, and pages from GameFAQs, Neoseeker, ZeldaDungeon or a web search in a browser over the game, and saves them to read offline.
- Saved guides open in a themed viewer with their contents, sections, pictures and maps. Manage Guides lists and deletes them.
- Game Info shows the game's ES-DE metadata.
- Quit Game leaves the game, and with Shizuku ends it.
- The screen can turn off when ES-DE sits idle.
- A Quick Settings tile turns the service on and off.
- Release APKs are signed and published from version tags.
