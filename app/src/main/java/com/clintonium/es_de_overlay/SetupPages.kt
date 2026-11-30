package com.clintonium.es_de_overlay

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.storage.StorageManager
import android.provider.DocumentsContract
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.clintonium.es_de_overlay.core.ESDE_FOLDERS
import com.clintonium.es_de_overlay.core.LookSource
import com.clintonium.es_de_overlay.core.SetupStep
import com.clintonium.es_de_overlay.core.SetupStep.CONTROLLER_BUTTON
import com.clintonium.es_de_overlay.core.SetupStep.ESDE_FOLDER
import com.clintonium.es_de_overlay.core.SetupStep.MENU_BUTTON
import com.clintonium.es_de_overlay.core.SetupStep.OVERLAY
import com.clintonium.es_de_overlay.core.SetupStep.ROMS_FOLDER
import com.clintonium.es_de_overlay.core.SetupStep.TRY_IT
import com.clintonium.es_de_overlay.core.SetupStep.USAGE_ACCESS
import com.clintonium.es_de_overlay.core.SetupStep.WELCOME
import com.clintonium.es_de_overlay.core.likelyFolder
import com.clintonium.es_de_overlay.core.storageDocumentId
import java.io.File

// Met while their step shows, these move setup on; the ES-DE folder step waits for Next to show what it found.
private val MOVES_ON = setOf(ROMS_FOLDER, OVERLAY, USAGE_ACCESS, CONTROLLER_BUTTON)

/** The requirements setup has a step for that aren't ready. Reads the folders, so once per refresh. */
fun SettingsActivity.setupNotReady(): Set<SetupStep> = buildSet {
    val esde = prefs.esdeTree
    val roms = prefs.romsTree
    if (esde == null || !hasEsdeLog(esde)) add(ESDE_FOLDER)
    if (roms == null || esde != null && romsWarning(esde, roms) != null) add(ROMS_FOLDER)
    if (!Settings.canDrawOverlays(this@setupNotReady)) add(OVERLAY)
    if (!usageAccess()) add(USAGE_ACCESS)
    if (!menuServiceEnabled()) add(CONTROLLER_BUTTON)
}

/**
 * Each storage volume's [name] folder, with its entries' names. Android shows apps folders before any grant, and
 * ES-DE's and the ROMs folders are often on both volumes, one of them empty.
 */
private fun SettingsActivity.foldersNamed(name: String): Map<String, List<String>> =
    getSystemService(StorageManager::class.java).storageVolumes.mapNotNull { it.directory }
        .associate { File(it, name).let { f -> f.path to f.list().orEmpty().toList() } }

/** Where a folder picker starts for [path]: its document, or null to open where Android likes. */
private fun startAt(path: String?): Uri? =
    path?.let(::storageDocumentId)?.let { DocumentsContract.buildDocumentUri("com.android.externalstorage.documents", it) }

/** A shared-storage document id in words, as the picker names it: "NOVA › ES-DE". */
private fun SettingsActivity.place(docId: String): String {
    val volume = docId.substringBefore(':')
    val name = getSystemService(StorageManager::class.java).storageVolumes
        .firstOrNull { (it.uuid ?: "primary") == volume }?.getDescription(this) ?: volume
    return (listOf(name) + docId.substringAfter(':').split('/').filter(String::isNotEmpty)).joinToString(" › ")
}

private fun SettingsActivity.place(tree: Uri) = place(DocumentsContract.getTreeDocumentId(tree))

/**
 * Setup: [steps] as `setupSteps` gives them, with those already shown this run, so Back returns to them. A requirement
 * met while its step shows moves setup on by itself. [leave] goes to settings.
 */
@Composable
fun SettingsActivity.Setup(steps: List<SetupStep>, notReady: Set<SetupStep>, leave: () -> Unit) {
    val first = steps.firstOrNull() ?: WELCOME
    var at by rememberSaveable { mutableStateOf(first) }
    var seen by rememberSaveable { mutableStateOf(setOf(first)) }
    // Whether the step's requirement was met when it opened: one met later, while it shows, moves setup on.
    var metOnEntry by rememberSaveable { mutableStateOf(first !in notReady) }
    // Whether the step's button has been to Android's screen, which the Controller button step's help waits for.
    var tried by rememberSaveable { mutableStateOf(false) }
    val all = (steps + seen).distinct().sorted()
    val go = { step: SetupStep? ->
        if (step == null) {
            leave()
        } else {
            at = step
            seen = seen + step
            metOnEntry = step !in notReady
            tried = false
        }
    }
    val next = { go(all.firstOrNull { it > at }) }
    val back = { go(all.lastOrNull { it < at }) }
    // On a first run, Back on its first step leaves the app as Back always did.
    BackHandler(enabled = at != all.first() || prefs.setupDone, onBack = back)
    val met = at !in notReady
    LaunchedEffect(at, met) { if (met && !metOnEntry && at in MOVES_ON) next() }

    val frame = Frame(all.filter { it != WELCOME }.indexOf(at) + 1, all.count { it != WELCOME }, back)
    when (at) {
        WELCOME -> Welcome(next)
        ESDE_FOLDER -> EsdeFolderStep(frame, met, next)
        ROMS_FOLDER -> RomsFolderStep(frame, met, next)
        OVERLAY -> PermissionStep(
            frame, "Display over other apps", "For the menu, the guide viewer and the browser, which open over your game.",
            met, "Allow", next,
        ) { openSettings(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, withPackage = true) }
        USAGE_ACCESS -> PermissionStep(
            frame, "Usage access", "Tells the overlay which app is in front, so the menu opens only over a game ES-DE launched.",
            met, "Allow", next,
        ) { openSettings(Settings.ACTION_USAGE_ACCESS_SETTINGS, withPackage = false) }
        CONTROLLER_BUTTON -> PermissionStep(
            frame,
            "Controller button",
            "An accessibility service, so your menu button works during a game. Android shows it every controller " +
                "press. It takes the menu button only in a game ES-DE launched, a capture or the open menu, and " +
                "passes the rest on.",
            met, "Turn On", next,
            more = "It also brings ES-DE back after Quit Game, turns the screen off when ES-DE is idle, and hears " +
                "which app comes to the front so the game switcher can open again. With Keep a picture of where you " +
                "left a game on, it takes RetroArch's Quit hotkey to keep a picture first.",
            stillOff = tried,
        ) { tried = true; openSettings(Settings.ACTION_ACCESSIBILITY_SETTINGS, withPackage = false) }
        MENU_BUTTON -> MenuButtonStep(frame, next)
        TRY_IT -> TryItStep(frame) {
            leave()
            val esde = packageManager.getLaunchIntentForPackage(ESDE)?.takeUnless { prefs.esdeIsHome() }
                ?: Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
            startActivity(esde.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }
}

/** A step's place among those showing, and where its Back goes. */
private class Frame(val number: Int, val of: Int, val back: () -> Unit)

/** The frame every step but Welcome shares: where setup is, the step's [title] and [content], Back and the step's [buttons]. */
@Composable
private fun StepFrame(
    frame: Frame,
    title: String,
    buttons: @Composable RowScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
        Column(Modifier.padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Set Up ES-DE Overlay", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Step ${frame.number} of ${frame.of}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                repeat(frame.of) {
                    val done = it < frame.number
                    Box(
                        Modifier.weight(1f).height(4.dp).background(
                            if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            RoundedCornerShape(2.dp),
                        ),
                    )
                }
            }
        }
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically),
        ) {
            Text(title, style = MaterialTheme.typography.headlineMedium)
            content()
        }
        Row(Modifier.fillMaxWidth().padding(bottom = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = frame.back) { Text("Back") }
            Spacer(Modifier.weight(1f))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), content = buttons)
        }
    }
}

@Composable
private fun Body(text: String) =
    Text(text, Modifier.widthIn(max = 560.dp), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)

@Composable
private fun Note(text: String) =
    Text(text, Modifier.widthIn(max = 560.dp), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

/** A boxed result: [title] over [detail], in the error colour when not [ok]. */
@Composable
private fun Found(ok: Boolean, title: String, detail: String?) {
    Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text((if (ok) "✓ " else "✗ ") + title, color = if (ok) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.error)
            detail?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
    }
}

@Composable
private fun Welcome(next: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        ) {
            Text("ES-DE Overlay", style = MaterialTheme.typography.headlineLarge)
            Body("A menu over the games ES-DE launches. One button during a game opens:")
            Column(Modifier.widthIn(max = 520.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                for (pair in listOf("Guides and maps", "The game's manual", "Screenshots and clips", "Quit Game").chunked(2)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        for (item in pair) Text("• $item", Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
            Note("Setup takes two folders and three permissions. Each step says what it's for, and steps that are already done are skipped.")
        }
        Row(Modifier.fillMaxWidth().padding(bottom = 20.dp), horizontalArrangement = Arrangement.End) {
            Button(onClick = next) { Text("Set Up") }
        }
    }
}

@Composable
private fun SettingsActivity.EsdeFolderStep(frame: Frame, good: Boolean, next: () -> Unit) {
    val tick = refresh
    val esde = prefs.esdeTree
    val likely = remember { likelyFolder(foldersNamed("ES-DE"), ESDE_FOLDERS) }
    // What was found, read once per pick: the systems with gamelists, and the theme as the Menu page's Theme row reads it.
    val found = remember(tick, esde) {
        if (esde == null || !good) return@remember null
        val systems = gamelistSystems(esde).size
        val theme = when (val source = ThemeLook(this, prefs).current("", prefs.menuImage).look.source) {
            is LookSource.Theme -> source.name
            is LookSource.File -> (source.underlying as? LookSource.Theme)?.name
            is LookSource.Default -> null
        }
        "This is ES-DE: $systems systems with gamelists" + theme?.let { " · Theme: $it" }.orEmpty()
    }
    val warning = remember(tick, esde) { esde?.let(::esdeWarning) }
    val pick = { pickEsde.launch(startAt(likely)) }
    StepFrame(
        frame,
        "ES-DE folder",
        buttons = {
            if (esde == null) {
                Button(onClick = pick) { Text("Choose ES-DE Folder") }
            } else {
                OutlinedButton(onClick = pick) { Text("Choose Another") }
                if (good) Button(onClick = next) { Text("Next") }
            }
        },
    ) {
        Body(
            "The folder that holds ES-DE's gamelists, logs and downloaded_media." +
                likely?.let(::storageDocumentId)?.let { " The picker opens at ${place(it)}." }.orEmpty(),
        )
        if (esde != null) Found(good, place(esde), if (good) found else warning)
        // ES-DE showing media from elsewhere doesn't stop setup; it's said as the Setup page says it.
        if (good && warning != null) Note(warning)
    }
}

@Composable
private fun SettingsActivity.RomsFolderStep(frame: Frame, good: Boolean, next: () -> Unit) {
    val tick = refresh
    val esde = prefs.esdeTree
    val roms = prefs.romsTree
    val likely = remember(esde) { esde?.let { likelyFolder(foldersNamed("ROMs"), gamelistSystems(it)) } }
    val likelyId = likely?.let(::storageDocumentId)
    val warning = remember(tick, esde, roms) { if (esde != null && roms != null) romsWarning(esde, roms) else null }
    val pick = { pickRoms.launch(startAt(likely)) }
    StepFrame(
        frame,
        "ROMs folder",
        buttons = {
            if (good) {
                OutlinedButton(onClick = pick) { Text("Choose Another") }
                Button(onClick = next) { Text("Next") }
            } else {
                Button(onClick = pick) { Text("Choose ROMs Folder") }
            }
        },
    ) {
        if (likelyId != null) {
            Text(
                buildAnnotatedString {
                    append("ES-DE's games look to be in ")
                    withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurface)) { append(place(likelyId)) }
                    append(". Android hands an app one folder at a time, so this is a second pick.")
                },
                Modifier.widthIn(max = 560.dp),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (!good) Note("The picker opens at that folder. Tap Use This Folder, then Allow.")
        } else {
            Body("Pick the folder that holds your system folders, such as snes and gbc. Android hands an app one folder at a time, so this is a second pick.")
        }
        if (roms != null) Found(good, place(roms), warning)
    }
}

/**
 * A permission's step: what it's for and one button to Android's screen for it. Coming back with it on moves setup
 * on; a step opened with it already on says so and offers Next. [stillOff] adds the Restricted setting help.
 */
@Composable
private fun SettingsActivity.PermissionStep(
    frame: Frame,
    title: String,
    what: String,
    on: Boolean,
    action: String,
    next: () -> Unit,
    more: String? = null,
    stillOff: Boolean = false,
    open: () -> Unit,
) {
    StepFrame(
        frame,
        title,
        buttons = { if (on) Button(onClick = next) { Text("Next") } else Button(onClick = open) { Text(action) } },
    ) {
        Body(what)
        // The help takes its place once it shows: the step has no room for both on a 480 dp screen.
        if (on || !stillOff) more?.let { Note(it) }
        when {
            on -> Found(true, "On", null)
            stillOff -> Surface(
                Modifier.border(1.dp, MaterialTheme.colorScheme.error, RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp),
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text(
                        "Still off. If Android said Restricted setting: open App Info, tap the menu at the top right, " +
                            "then Allow restricted settings, and turn it on again.",
                        Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    OutlinedButton(onClick = { openSettings(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, withPackage = true) }) {
                        Text("Open App Info")
                    }
                }
            }
            else -> Note("Android opens its own screen. Turn on ES-DE Overlay there and come back: this step ticks itself and moves on.")
        }
    }
}

/** Listens for the controller's buttons while it shows; A and the D-pad still work the screen. */
@Composable
private fun SettingsActivity.MenuButtonStep(frame: Frame, next: () -> Unit) {
    DisposableEffect(Unit) {
        heard = null
        learnInSetup = true
        learning = true
        onDispose {
            learning = false
            learnInSetup = false
        }
    }
    val tick = refresh
    val button = remember(tick) { keyName(prefs.menuKey).removeSuffix(" (default)") }
    StepFrame(frame, "Menu button", buttons = { Button(onClick = next) { Text("Next") } }) {
        Body("Press the controller button that should open the menu. Games don't get this button while the overlay runs.")
        Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Box(
                    Modifier.border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(10.dp)).padding(horizontal = 16.dp, vertical = 12.dp),
                ) { Text(heard ?: button, style = MaterialTheme.typography.titleLarge) }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(heard?.let { "Got it: $it opens the menu." } ?: "$button opens the menu now.")
                    Text("Press another button to change it.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

/**
 * Setup's last step, which finishes setup on arrival: the service starts, Notifications are asked for once, and the
 * menu's next open says setup is done.
 */
@Composable
private fun SettingsActivity.TryItStep(frame: Frame, openEsde: () -> Unit) {
    var askedNotifications by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        prefs.setupDone = true
        prefs.menuPending = true
        prefs.pendingLaunch = null
        if (!HelperService.running) startForegroundService(Intent(this@TryItStep, HelperService::class.java))
        if (!askedNotifications && !granted(Manifest.permission.POST_NOTIFICATIONS)) {
            askedNotifications = true
            askOnce(Manifest.permission.POST_NOTIFICATIONS)
        }
        refresh++
    }
    val button = keyName(prefs.menuKey).removeSuffix(" (default)")
    StepFrame(frame, "Try it", buttons = { Button(onClick = openEsde) { Text("Open ES-DE") } }) {
        Body("Setup is done and the overlay is running. Start any game from ES-DE, then press $button.")
        Note("From now on this app opens on your settings. If the menu doesn't open, look there: the top of the screen says what the overlay saw.")
    }
}
