package com.clintonium.es_de_overlay

import android.Manifest
import android.app.StatusBarManager
import android.content.ComponentName
import android.content.Intent
import android.graphics.drawable.Icon
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.clintonium.es_de_overlay.core.Overwrite
import com.clintonium.es_de_overlay.core.SwitcherNeed
import com.clintonium.es_de_overlay.core.reportsScreensaver
import com.clintonium.es_de_overlay.core.switcherNeeds

// Settings' pages, each opened from the home page. A page reads [SettingsActivity.refresh] when it shows something
// that can change outside it (a permission, Shizuku, ES-DE's settings), so it redraws after each bump.

@Composable
fun SettingsActivity.GuidesPage() {
    var reopenLastDoc by remember { mutableStateOf(prefs.reopenLastDoc) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("Open the menu at the last guide")
            Text(
                "The menu button opens the guide, map or manual you last opened for the game, where you left " +
                    "it. B goes back to the menu.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = reopenLastDoc, onCheckedChange = { reopenLastDoc = it; prefs.reopenLastDoc = it })
    }
    Setting("Saved guides", "Browse guides by game and delete the ones you no longer need", "Manage Guides") {
        startActivity(Intent(this, GuidesActivity::class.java))
    }
}

@Composable
fun SettingsActivity.CapturePage() {
    refresh
    var mediaType by remember { mutableStateOf(prefs.mediaType) }
    var clip by remember { mutableIntStateOf(prefs.clipSeconds) }
    // Off while Read screenshots isn't allowed, since the setting does nothing then.
    val systemScreenshots = prefs.systemScreenshots && granted(Manifest.permission.READ_MEDIA_IMAGES)
    var overwrite by remember { mutableStateOf(prefs.overwrite) }
    Dropdown(
        "Screenshot media type",
        mediaType,
        SettingsActivity.MEDIA_TYPES.keys.toList(),
        { SettingsActivity.MEDIA_TYPES[it] ?: it },
        "Where screenshots are saved: pick the image type your theme shows in the gamelist, so captures show there.",
    ) { mediaType = it; prefs.mediaType = it }
    Text(
        "Android asks for permission to capture the screen the first time you pick Capture, and again after " +
            "the service or the device restarts.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Dropdown("Clip length", clip, (5..60 step 5).toList(), { "$it s" }) { clip = it; prefs.clipSeconds = it }
    PermissionRow(
        "Game sound in clips",
        Manifest.permission.RECORD_AUDIO,
        granted(Manifest.permission.RECORD_AUDIO),
        "Records the game's sound only. Android calls it audio recording; the microphone is never recorded.",
        ::ask,
    )
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("Use system screenshots as game images")
            Text(
                "A system screenshot you take during a game (Power + Volume down, or the Screenshot tile in quick settings) " +
                    "also becomes that game's image in ES-DE, following the choice below for an existing file " +
                    "(Ask keeps it). Turning it on asks Android for Read screenshots.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = systemScreenshots,
            onCheckedChange = {
                // Android's answer sets the setting.
                if (it && !granted(Manifest.permission.READ_MEDIA_IMAGES)) ask(Manifest.permission.READ_MEDIA_IMAGES) else prefs.systemScreenshots = it
                refresh++
            },
        )
    }
    Text("If the media file already exists")
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        for (o in Overwrite.entries) {
            FilterChip(selected = overwrite == o, onClick = { overwrite = o; prefs.overwrite = o }, label = { Text(o.label) })
        }
    }
    Text(
        "ES-DE only shows the file named exactly like the ROM. Replace puts the new capture in its place. Ask " +
            "keeps the new capture beside it until you choose in the menu. Skip keeps the file and drops the new capture.",
        style = MaterialTheme.typography.bodySmall,
    )
}

@Composable
fun SettingsActivity.MenuPage() {
    val tick = refresh
    var textScale by remember { mutableIntStateOf(prefs.textScale) }
    var menuImageType by remember { mutableStateOf(prefs.menuImageType) }
    // No game, so no system: the theme's own theme.xml.
    val lookSource = remember(tick, menuImageType) { ThemeLook(this, prefs).current("", prefs.menuImage).look.source }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Column(Modifier.weight(1f)) {
            Text("Menu button")
            Text(
                "Opens and closes the menu during a game ES-DE launched. Games don't get this button while the " +
                    "overlay runs. A trigger that reports as an axis can't be chosen, and some devices keep buttons " +
                    "such as Home or Guide for themselves: if pressing one shows nothing here, the device doesn't " +
                    "pass it on.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(if (learning) refused ?: "Press the controller button to use…" else keyName(prefs.menuKey), style = MaterialTheme.typography.bodySmall)
        }
        OutlinedButton(onClick = { learning = !learning; refused = null }) { Text(if (learning) "Cancel" else "Change") }
        if (prefs.menuKey != 0 && !learning) {
            OutlinedButton(onClick = { prefs.menuKey = 0; refresh++ }) { Text("Reset") }
        }
    }
    Setting(
        "Theme",
        describe(lookSource),
        null,
        "The menu, guides and browser use the colours and font of the ES-DE theme in use. Themes from " +
            "ES-DE's theme downloader are read through Shizuku. Put an overlay-theme.xml in the ES-DE folder " +
            "to change any of them; see the docs.",
    ) {}
    Dropdown(
        "Text size",
        textScale,
        listOf(90, 100, 110, 125, 150, 175, 200),
        { if (it == 100) "100 % (the theme's)" else "$it %" },
        "Scales the theme's text in the menu and guides, for themes whose small text fits ES-DE's busy screens. " +
            "The menu takes it from the next game you start.",
    ) { textScale = it; prefs.textScale = it }
    Dropdown(
        "Menu image",
        menuImageType,
        listOf("") + SettingsActivity.MEDIA_TYPES.keys,
        { if (it.isEmpty()) "Same as captures" else SettingsActivity.MEDIA_TYPES[it] ?: it },
        "Which of the game's ES-DE images the menu shows.",
    ) { menuImageType = it; prefs.menuImageType = it }
}

@Composable
fun SettingsActivity.QuittingPage() {
    val tick = refresh
    val shizuku = remember(tick) { ShizukuShell.state(this) }
    var confirmQuit by remember { mutableStateOf(prefs.confirmQuit) }
    var quitOnHome by remember { mutableStateOf(prefs.quitOnHome) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("Confirm before quitting")
            Text(
                "Quit Game ends the game's app at once, so progress since the last save is lost. With this on, " +
                    "the menu asks first, with Keep Playing selected.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = confirmQuit, onCheckedChange = { confirmQuit = it; prefs.confirmQuit = it })
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("Quit games left with Home")
            Text(
                "Ends the game's app when you leave it with Home, as Quit Game does, so progress since the last " +
                    "save is lost and the game starts fresh next time, unless it's a RetroArch game closed " +
                    "with RetroArch's own Quit hotkey. ES-DE can then launch a different RetroArch game the " +
                    "first time. Needs Shizuku.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = quitOnHome,
            onCheckedChange = { quitOnHome = it; prefs.quitOnHome = it },
            enabled = shizuku == ShizukuShell.State.READY,
        )
    }
    if (shizuku != ShizukuShell.State.READY) Need("Shizuku, to end the game's app", false, "Tap to set it up.", ::openShizuku)
}

@Composable
fun SettingsActivity.SwitcherPage() {
    val tick = refresh
    val shizuku = remember(tick) { ShizukuShell.state(this) }
    val esde = prefs.esdeTree
    // Null when there's no settings file to read.
    val switcherNeeds = remember(tick, esde) { esde?.let(::esdeSettings) }?.let(::switcherNeeds)
    var switcher by remember { mutableStateOf(prefs.switcher) }
    var switcherStrip by remember { mutableStateOf(prefs.switcherStrip) }
    var switcherGames by remember { mutableIntStateOf(prefs.switcherGames) }
    var switcherDetails by remember { mutableStateOf(prefs.switcherDetails) }
    var keepQuitPicture by remember { mutableStateOf(prefs.keepQuitPicture) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("Switch games from ES-DE")
            Text(
                "The menu button in ES-DE lists the games you played last; pick one and ES-DE starts it. It " +
                    "opens once everything below is ticked, and ES-DE keeps its button until then.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = switcher, onCheckedChange = { switcher = it; prefs.switcher = it })
    }
    Need("Shizuku, to send ES-DE its button presses", shizuku == ShizukuShell.State.READY, "Tap to set it up.", ::openShizuku)
    if (switcherNeeds == null) {
        Need("ES-DE's settings", false, "They can't be read. Tap to set the ES-DE folder.") { pickEsde.launch(null) }
    } else {
        for (need in SwitcherNeed.entries) {
            val (label, how) = when (need) {
                SwitcherNeed.EVENT_SCRIPTS -> "Enable Custom Event Scripts, so ES-DE reports what it does" to
                    "In ES-DE, turn it on under Other Settings."
                SwitcherNeed.BROWSING_EVENTS -> "Browsing Custom Events, so it reports the game it's on" to
                    "In ES-DE, turn it on under Other Settings."
                SwitcherNeed.DEBUG_MODE -> "Debug Mode, so those reports reach its log" to "In ES-DE, turn it on under Other Settings."
                SwitcherNeed.LAST_PLAYED -> "Last Played, the list the switcher shows" to
                    "In ES-DE, tick Last Played in Automatic Game Collections under Game Collection Settings."
            }
            Need(label, need !in switcherNeeds, how)
        }
    }
    Text("How the switcher shows the games")
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        for ((strip, label) in listOf(true to "Strip of Recent Games", false to "One Game a Screen")) {
            FilterChip(
                selected = switcherStrip == strip,
                onClick = { switcherStrip = strip; prefs.switcherStrip = strip },
                label = { Text(label) },
            )
        }
    }
    Dropdown("Games the switcher shows, newest first", switcherGames, (5..50 step 5).toList(), { "$it" }) {
        switcherGames = it
        prefs.switcherGames = it
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("Show each game's system and when it was played", Modifier.weight(1f))
        Switch(checked = switcherDetails, onCheckedChange = { switcherDetails = it; prefs.switcherDetails = it })
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("Keep a picture of where you left a game")
            Text(
                "Quit Game, and Home when it ends the game, take a picture of the game's screen first. The switcher " +
                    "shows it unless the emulator starts the game from a save state, whose picture it shows instead.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = keepQuitPicture, onCheckedChange = { keepQuitPicture = it; prefs.keepQuitPicture = it })
    }
}

@Composable
fun SettingsActivity.ScreenOffPage() {
    val tick = refresh
    val esde = prefs.esdeTree
    // Null when there's no settings file to read, which the folder's own warning covers.
    val screensaverReported = remember(tick, esde) { esde?.let(::esdeSettings) }?.let(::reportsScreensaver)
    var sleepWhenIdle by remember { mutableStateOf(prefs.sleepWhenIdle) }
    var sleepMinutes by remember { mutableIntStateOf(prefs.sleepMinutes) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("Turn the screen off when ES-DE is idle")
            Text(
                "ES-DE keeps the screen on while it's in front, even behind its screensaver. This locks the screen " +
                    "like the power button once ES-DE's screensaver has run for the time below. Needs the " +
                    "accessibility service and usage access. It keeps working when the service is stopped, because the " +
                    "accessibility service does it.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (screensaverReported == false) {
                Text(
                    "In ES-DE, turn on Custom Event Scripts and Debug Mode under Other Settings, so it reports its screensaver.",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
        Switch(checked = sleepWhenIdle, onCheckedChange = { sleepWhenIdle = it; prefs.sleepWhenIdle = it })
    }
    Dropdown("After the screensaver has run for", sleepMinutes, (0..30).toList(), { if (it == 0) "At once" else "$it min" }) {
        sleepMinutes = it
        prefs.sleepMinutes = it
    }
}

/** Folders, permissions and the service; [runSetupAgain] walks the first-run steps again. */
@Composable
fun SettingsActivity.SetupPage(runSetupAgain: () -> Unit) {
    val tick = refresh
    val esde = prefs.esdeTree
    val roms = prefs.romsTree
    // SAF lookups: once per bump, not on every recomposition.
    val esdeWarning = remember(tick, esde) { esde?.let(::esdeWarning) }
    val romsWarning = remember(tick, esde, roms) { if (esde != null && roms != null) romsWarning(esde, roms) else null }
    val shizuku = remember(tick) { ShizukuShell.state(this) }
    var bootStart by remember { mutableStateOf(prefs.bootStart) }
    val overlay = Settings.canDrawOverlays(this)
    val usage = usageAccess()
    val menuService = menuServiceEnabled()
    val battery = getSystemService(PowerManager::class.java).isIgnoringBatteryOptimizations(packageName)

    Setting(
        "First-run setup",
        if (prefs.setupDone) "Done" else "Not done",
        "Run Setup Again",
        "Walks every setup step from Welcome, the ones already done too.",
        onClick = runSetupAgain,
    )

    Section("Folders")
    Setting(
        "ES-DE data folder",
        treeLabel(esde) + esdeWarning?.let { " — $it" }.orEmpty(),
        "Set Folder",
        "The ES-DE folder on your SD card or internal storage, the one that holds downloaded_media, gamelists and " +
            "logs. Captures and guides are saved in its downloaded_media folder.",
    ) { pickEsde.launch(null) }
    Setting(
        "ROMs folder",
        treeLabel(roms) + romsWarning?.let { " — $it" }.orEmpty(),
        "Set Folder",
        "The folder that holds your system folders (snes, gbc…) with the games ES-DE lists. Android can't pick a " +
            "card's root, so it's a separate pick.",
    ) { pickRoms.launch(null) }

    Section("Permissions")
    Group("Required")
    Setting("Display over other apps", overlay.label, overlay.action, "For the in-game menu and the guide viewer.") {
        openSettings(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, withPackage = true)
    }
    Setting("Usage access", usage.label, usage.action, "Tells which app is in front.") {
        openSettings(Settings.ACTION_USAGE_ACCESS_SETTINGS, withPackage = false)
    }
    Setting(
        SettingsActivity.MENU_SERVICE,
        menuService.label,
        menuService.action,
        "Opens the menu on the controller's menu button during a game ES-DE launched, and lets Quit Game end " +
            "the game." + if (menuService) "" else " If Android says the setting is restricted, open this app's " +
            "App Info, tap ⋮, then Allow restricted settings, and try again.",
    ) { openSettings(Settings.ACTION_ACCESSIBILITY_SETTINGS, withPackage = false) }
    Group("Recommended")
    PermissionRow(
        "Notifications",
        Manifest.permission.POST_NOTIFICATIONS,
        granted(Manifest.permission.POST_NOTIFICATIONS),
        "Shows the service's notification with Open Menu, and capture results.",
        ::ask,
    )
    Setting("Ignore battery optimization", battery.label, battery.action, "Keeps the service running in the background.") {
        if (battery) {
            openSettings(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS, withPackage = false)
        } else {
            @Suppress("BatteryLife")
            openSettings(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, withPackage = true)
        }
    }
    Setting(
        "Shizuku",
        when (shizuku) {
            ShizukuShell.State.NOT_INSTALLED -> "Not installed"
            ShizukuShell.State.NOT_RUNNING -> "Not running"
            ShizukuShell.State.NOT_ALLOWED -> "Not allowed"
            ShizukuShell.State.READY -> "Ready"
        },
        when (shizuku) {
            ShizukuShell.State.NOT_RUNNING -> "Open Shizuku"
            ShizukuShell.State.NOT_ALLOWED -> "Allow"
            else -> null
        },
        "Lets Quit Game end a game without opening its App Info page. Quit games left with Home, the game switcher " +
            "and themes from ES-DE's theme downloader need it. Install Shizuku, or a fork that starts on boot such as " +
            "Shizuku-Next.",
        ::openShizuku,
    )

    Section("Service")
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("Start after boot")
            Text(
                "Starts the service when the device starts, so the menu works with no visit here. Capture still " +
                    "asks for permission the first time.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = bootStart, onCheckedChange = { bootStart = it; prefs.bootStart = it })
    }
    Setting(
        "Quick settings tile",
        if (prefs.tileAdded) "Added" else "Not added",
        if (prefs.tileAdded) null else "Add",
        "Turn the overlay on or off from the notification shade",
    ) {
        getSystemService(StatusBarManager::class.java).requestAddTileService(
            ComponentName(this, CaptureTile::class.java),
            "ES-DE Overlay",
            Icon.createWithResource(this, android.R.drawable.ic_menu_camera),
            mainExecutor,
        ) { result ->
            if (result == StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED ||
                result == StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED
            ) {
                prefs.tileAdded = true
            }
            refresh++
        }
    }
}
