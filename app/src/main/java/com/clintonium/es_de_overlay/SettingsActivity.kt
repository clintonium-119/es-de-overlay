package com.clintonium.es_de_overlay

import android.Manifest
import android.annotation.SuppressLint
import android.app.AppOpsManager
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Bundle
import android.provider.DocumentsContract
import android.provider.Settings
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.clintonium.es_de_overlay.core.LookSource
import com.clintonium.es_de_overlay.core.Overwrite
import com.clintonium.es_de_overlay.core.RESERVED_KEYS
import com.clintonium.es_de_overlay.core.mediaDirectory
import com.clintonium.es_de_overlay.core.setupSteps
import com.clintonium.es_de_overlay.core.switcherNeeds
import com.clintonium.es_de_overlay.core.switcherSummary
import rikka.shizuku.Shizuku

/** The pages settings opens from its home page, in the home page's order. */
enum class SettingsPage(val title: String) {
    GUIDES("Guides"),
    CAPTURE("Capture"),
    MENU("Menu"),
    QUITTING("Quitting Games"),
    SWITCHER("Game Switcher"),
    SCREEN_OFF("Screen Off When Idle"),
    SETUP("Setup"),
}

class SettingsActivity : ComponentActivity() {
    // Pages read it so they redraw when a permission, a folder or Shizuku may have changed.
    var refresh by mutableIntStateOf(0)
    private var autoGrant by mutableStateOf(false)

    // Opened by a capture just to grant consent: go back to the game afterwards.
    private var grantOnly = false

    // The permission the dialog was last launched for: its result only says whether it was granted.
    private var asked = ""
    private val askPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        // Once Android stops showing the dialog (after repeated denials), App Info is the only place left to enable it.
        if (!ok && !shouldShowRequestPermissionRationale(asked)) {
            openSettings(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, withPackage = true)
        }
        // Only the switch that needs it asks for it: allowed turns it on, refused leaves it off.
        if (asked == Manifest.permission.READ_MEDIA_IMAGES) prefs.systemScreenshots = ok
        refresh++
    }

    // Setup's own ask: refused there, it stays refused rather than opening App Info.
    private val askQuietly = registerForActivityResult(ActivityResultContracts.RequestPermission()) { refresh++ }

    // While set, the next controller button pressed becomes the menu button; [refused] says why the last one wasn't.
    var learning by mutableStateOf(false)
    var refused by mutableStateOf<String?>(null)

    // Setup's Menu button step: it keeps listening, leaves the buttons that work the screen alone, and names the
    // button it [heard].
    var learnInSetup = false
    var heard by mutableStateOf<String?>(null)
    // The down time of the last key setup passed on to the screen.
    private var passedOn = -1L

    // Setup was left with Back while something isn't ready: settings show until the app is next left.
    var setupLeft by mutableStateOf(false)

    val prefs by lazy { Prefs(this) }
    val pickEsde = treePicker { prefs.esdeTree = it }
    val pickRoms = treePicker { prefs.romsTree = it }

    // Shizuku's row changes while settings are open: Shizuku starts or stops, or its permission dialog is answered.
    private val shizukuStarted = Shizuku.OnBinderReceivedListener { refresh++ }
    private val shizukuStopped = Shizuku.OnBinderDeadListener { refresh++ }
    private val shizukuAnswered = Shizuku.OnRequestPermissionResultListener { _, _ -> refresh++ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Shizuku.addBinderReceivedListenerSticky(shizukuStarted)
        Shizuku.addBinderDeadListener(shizukuStopped)
        Shizuku.addRequestPermissionResultListener(shizukuAnswered)
        autoGrant = intent.getBooleanExtra(EXTRA_GRANT, false)
        grantOnly = autoGrant
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface(Modifier.fillMaxSize()) { Screen() }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        autoGrant = intent.getBooleanExtra(EXTRA_GRANT, false)
        grantOnly = autoGrant
        refresh++
    }

    override fun onResume() {
        super.onResume()
        refresh++
    }

    override fun onStop() {
        super.onStop()
        setupLeft = false
    }

    /**
     * While [learning], takes the controller's buttons: the first one the menu can use becomes the menu button. Here
     * rather than in Compose, which moves focus on the D-pad before anything else sees it.
     */
    // Activity.dispatchKeyEvent is public; androidx marks only its own override of it as restricted.
    @SuppressLint("RestrictedApi")
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (!learning || !event.isFromSource(InputDevice.SOURCE_GAMEPAD)) return super.dispatchKeyEvent(event)
        // So is the Back that follows a B the screen didn't use, which goes back, as B does on every page. Android
        // sends it with the B's down time and no fallback flag; a Back button press has its own.
        if (learnInSetup && (event.keyCode in RESERVED_KEYS || event.downTime == passedOn)) {
            passedOn = event.downTime
            return super.dispatchKeyEvent(event)
        }
        if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
            when {
                event.keyCode in RESERVED_KEYS -> refused = refusal(keyName(event.keyCode))
                // Back or Menu is the default, which opens the menu on either.
                learnInSetup && (event.keyCode == KeyEvent.KEYCODE_BACK || event.keyCode == KeyEvent.KEYCODE_MENU) -> {
                    prefs.menuKey = 0
                    heard = keyName(event.keyCode)
                    refresh++
                }
                else -> {
                    prefs.menuKey = event.keyCode
                    heard = keyName(event.keyCode)
                    learning = learnInSetup
                    refresh++
                }
            }
        }
        return true
    }

    /** While [learning], a D-pad that reports as a hat axis (the Nova's) is refused as one sending keys would be. */
    override fun dispatchGenericMotionEvent(event: MotionEvent): Boolean {
        if (!learning || learnInSetup || !event.isFromSource(InputDevice.SOURCE_JOYSTICK)) return super.dispatchGenericMotionEvent(event)
        if (event.getAxisValue(MotionEvent.AXIS_HAT_X) != 0f || event.getAxisValue(MotionEvent.AXIS_HAT_Y) != 0f) refused = refusal("The D-pad")
        return true
    }

    private fun refusal(button: String) = "$button can't be the menu button: the menu, the viewer or Home use it. Press another."

    override fun onDestroy() {
        Shizuku.removeBinderReceivedListener(shizukuStarted)
        Shizuku.removeBinderDeadListener(shizukuStopped)
        Shizuku.removeRequestPermissionResultListener(shizukuAnswered)
        super.onDestroy()
    }

    @Composable
    private fun Screen() {
        // Saved, so the page stays open after a visit to Android's settings or a rotation.
        var page by rememberSaveable { mutableStateOf<SettingsPage?>(null) }
        // The page last opened, whose row takes the controller's focus back on the home page.
        var last by rememberSaveable { mutableStateOf<SettingsPage?>(null) }
        val consent = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { r ->
            val data = r.data
            if (r.resultCode == RESULT_OK && data != null) {
                startForegroundService(
                    Intent(this, HelperService::class.java)
                        .putExtra(HelperService.EXTRA_CODE, r.resultCode)
                        .putExtra(HelperService.EXTRA_DATA, data),
                )
            }
            this.refresh++
            if (grantOnly) finish()
        }
        if (autoGrant) {
            // After composition: launchers can't be used until they're registered.
            LaunchedEffect(Unit) {
                autoGrant = false
                consent.launch(getSystemService(MediaProjectionManager::class.java).createScreenCaptureIntent())
            }
        }
        // Setup shows while it has steps, and once shown stays until it's left; Run Setup Again shows every step.
        var setupAgain by rememberSaveable { mutableStateOf(false) }
        var setupShowing by rememberSaveable { mutableStateOf(false) }
        val tick = refresh
        val notReady = remember(tick) { setupNotReady() }
        val steps = setupSteps(notReady, prefs.setupDone, started = setupShowing, again = setupAgain)
        // Everything ready, as after an update over a working install: set up, without showing it.
        if (steps.isEmpty() && !prefs.setupDone) SideEffect { prefs.setupDone = true }
        if (!grantOnly && (setupShowing || !setupLeft && steps.isNotEmpty())) {
            LaunchedEffect(Unit) { setupShowing = true }
            Setup(steps, notReady) {
                setupShowing = false
                setupAgain = false
                setupLeft = true
                page = null
            }
            return
        }
        val open = page
        if (open == null) {
            Home(last) { last = it; page = it }
        } else {
            // Leaving the Menu page while it waits for a button stops the wait, which would take the controller's buttons.
            val back = { page = null; learning = false }
            BackHandler(onBack = back)
            Column(Modifier.fillMaxSize()) {
                PageHeader(open.title, back)
                Column(
                    Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    when (open) {
                        SettingsPage.GUIDES -> GuidesPage()
                        SettingsPage.CAPTURE -> CapturePage()
                        SettingsPage.MENU -> MenuPage()
                        SettingsPage.QUITTING -> QuittingPage()
                        SettingsPage.SWITCHER -> SwitcherPage()
                        SettingsPage.SCREEN_OFF -> ScreenOffPage()
                        // Asked for, setup shows even if it was left during this visit.
                        SettingsPage.SETUP -> SetupPage { setupAgain = true; setupLeft = false }
                    }
                }
            }
        }
    }

    /** A page's header: a back arrow to the home page, then the page's name. */
    @Composable
    private fun PageHeader(title: String, back: () -> Unit) {
        Row(Modifier.padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = back) {
                Text("←", Modifier.clearAndSetSemantics { contentDescription = "Back" }, style = MaterialTheme.typography.titleLarge)
            }
            Text(title, style = MaterialTheme.typography.titleLarge)
        }
    }

    /**
     * Settings' first page: the overlay's status with Start or Stop Service, then a row per page showing its state.
     * Coming back [from] a page focuses its row; rows take focus only after controller or key input, so touch shows none.
     */
    @Composable
    private fun Home(from: SettingsPage?, open: (SettingsPage) -> Unit) {
        val returnTo = remember { FocusRequester() }
        if (from != null) LaunchedEffect(Unit) { returnTo.requestFocus() }
        // Reading the counter subscribes this page, so the service's and the pages' states are re-read after each bump.
        val tick = refresh
        val esde = prefs.esdeTree
        val roms = prefs.romsTree
        val shizukuReady = remember(tick) { ShizukuShell.state(this) == ShizukuShell.State.READY }
        // Null when there's no settings file to read.
        val switcherNeeds = remember(tick, esde) { esde?.let(::esdeSettings) }?.let(::switcherNeeds)
        // What the menu can't work without, with where it's fixed.
        val missing = listOf(
            Triple("Folders", esde != null && roms != null) { if (esde == null) pickEsde.launch(null) else pickRoms.launch(null) },
            Triple("Display over other apps", Settings.canDrawOverlays(this)) {
                openSettings(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, withPackage = true)
            },
            Triple("Usage access", usageAccess()) { openSettings(Settings.ACTION_USAGE_ACCESS_SETTINGS, withPackage = false) },
            Triple(MENU_SERVICE, menuServiceEnabled()) { openSettings(Settings.ACTION_ACCESSIBILITY_SETTINGS, withPackage = false) },
        ).firstOrNull { !it.second }
        val menuButton = keyName(prefs.menuKey).removeSuffix(" (default)")

        // Sized to fit the Nova's 432 dp under its system bars; scrolls only with a larger font.
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(start = 16.dp, top = 8.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("ES-DE Overlay", style = MaterialTheme.typography.headlineSmall)
            Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Column(Modifier.weight(1f)) {
                        when {
                            // Until the menu first opens after setup, what the service has seen since.
                            HelperService.running && prefs.menuPending -> {
                                Text("Running, but the menu hasn't opened yet")
                                Text(
                                    prefs.pendingLaunch?.let {
                                        "ES-DE launched $it and the menu button wasn't seen. Choose another under Menu, " +
                                            "or tap Open Menu in the notification."
                                    } ?: "Start a game from ES-DE and press $menuButton.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            HelperService.running -> {
                                Text("Running")
                                Text(
                                    "The menu opens on $menuButton during a game",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            missing != null -> Text("Not ready: ${missing.first}", color = MaterialTheme.colorScheme.error)
                            else -> Text("Stopped")
                        }
                    }
                    when {
                        HelperService.running -> OutlinedButton(onClick = { stopService(Intent(this@SettingsActivity, HelperService::class.java)); refresh++ }) {
                            Text("Stop Service")
                        }
                        missing != null -> OutlinedButton(onClick = missing.third) { Text(if (missing.first == "Folders") "Set Folder" else "Enable") }
                        else -> Button(onClick = { startForegroundService(Intent(this@SettingsActivity, HelperService::class.java)); refresh++ }) {
                            Text("Start Service")
                        }
                    }
                }
            }
            Column {
                for (page in SettingsPage.entries) {
                    val state = when (page) {
                        // Guides need the ES-DE folder, where they're saved.
                        SettingsPage.GUIDES -> if (esde == null) continue else if (prefs.reopenLastDoc) "Opens at the last guide" else "Opens at the menu"
                        SettingsPage.CAPTURE -> "${MEDIA_TYPES[prefs.mediaType] ?: prefs.mediaType} · ${prefs.clipSeconds} s clips"
                        SettingsPage.MENU -> "$menuButton · text ${prefs.textScale} %"
                        SettingsPage.QUITTING -> if (prefs.confirmQuit) "Asks first" else "Quits without asking"
                        // ES-DE's settings unread count as one need, as on the page.
                        SettingsPage.SWITCHER -> switcherSummary(prefs.switcher, (switcherNeeds?.size ?: 1) + if (shizukuReady) 0 else 1)
                        SettingsPage.SCREEN_OFF -> when {
                            !prefs.sleepWhenIdle -> "Off"
                            prefs.sleepMinutes == 0 -> "When the screensaver starts"
                            else -> "After ${prefs.sleepMinutes} min of screensaver"
                        }
                        SettingsPage.SETUP -> "Folders, permissions, Shizuku"
                    }
                    Row(
                        Modifier.fillMaxWidth().height(44.dp).then(if (page == from) Modifier.focusRequester(returnTo) else Modifier)
                            .clickable { open(page) }.padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(page.title, Modifier.weight(1f))
                        Text(state, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("›", color = MaterialTheme.colorScheme.outline, style = MaterialTheme.typography.titleLarge)
                    }
                }
            }
        }
    }

    /**
     * A runtime permission's row: [ask] requests it, or App Info turns it off once it's [on]. The screen reads [on]
     * and passes it in: Compose skips a row whose arguments haven't changed, so a state read in here would go stale.
     */
    @Composable
    fun PermissionRow(title: String, permission: String, on: Boolean, description: String, ask: (String) -> Unit) {
        Setting(title, on.label, on.action, description) {
            if (on) openSettings(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, withPackage = true) else ask(permission)
        }
    }

    fun openShizuku() {
        // After "Deny and don't ask again", Shizuku's own app list is the only place left to allow it.
        if (ShizukuShell.state(this) == ShizukuShell.State.NOT_ALLOWED && !Shizuku.shouldShowRequestPermissionRationale()) {
            ShizukuShell.requestPermission()
        } else {
            packageManager.getLaunchIntentForPackage(ShizukuShell.PACKAGE)?.let(::startActivity)
        }
    }

    fun ask(permission: String) {
        asked = permission
        askPermission.launch(permission)
    }

    fun askOnce(permission: String) = askQuietly.launch(permission)

    private fun treePicker(save: (Uri) -> Unit) =
        registerForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
            if (uri != null) {
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
                )
                save(uri)
            }
            refresh++
        }

    @Composable
    fun Section(title: String) {
        Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
    }

    /** How much a group of rows in a section matters: Required, Recommended or Optional. */
    @Composable
    fun Group(title: String) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
    }

    /**
     * One thing a feature needs, ticked when [ready], else marked not ready with [how] to fix it; a tap runs [fix].
     * The screen reads [ready] and passes it in: Compose skips a row whose arguments haven't changed.
     */
    @Composable
    fun Need(label: String, ready: Boolean, how: String, fix: (() -> Unit)? = null) {
        Text(
            (if (ready) "✓ " else "✗ Not ready: ") + label,
            Modifier.fillMaxWidth().clickable(enabled = !ready && fix != null) { fix?.invoke() },
            color = if (ready) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error,
        )
        if (!ready) Text(how, style = MaterialTheme.typography.bodySmall)
    }

    /** A row with a button labelled [action], or none when [action] is null. */
    @Composable
    fun Setting(title: String, status: String, action: String?, description: String? = null, onClick: () -> Unit) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title)
                description?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(status, style = MaterialTheme.typography.bodySmall)
            }
            if (action != null) OutlinedButton(onClick = onClick) { Text(action) }
        }
    }

    fun describe(source: LookSource): String = when (source) {
        is LookSource.Theme -> "Follows ES-DE's theme: ${source.name}" + source.scheme.takeIf { it.isNotEmpty() }?.let { " — $it" }.orEmpty()
        is LookSource.Default -> "Default look (Linear): ${source.reason}"
        is LookSource.File -> "overlay-theme.xml over " + when (val under = source.underlying) {
            is LookSource.Default -> "the default look (Linear)"
            else -> describe(under).removePrefix("Follows ES-DE's theme: ")
        }
    }

    /**
     * A button showing [value] that opens a menu of [options]; a [value] not among them still shows.
     * Not ExposedDropdownMenuBox: its read-only field keeps D-pad focus, so the controller can't leave it.
     */
    @Composable
    fun <T> Dropdown(
        title: String,
        value: T,
        options: List<T>,
        text: (T) -> String,
        description: String? = null,
        onPick: (T) -> Unit,
    ) {
        var open by remember { mutableStateOf(false) }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title)
                description?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Box {
                OutlinedButton(onClick = { open = true }) { Text("${text(value)} ▾") }
                DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                    for (o in options) DropdownMenuItem(text = { Text(text(o)) }, onClick = { open = false; onPick(o) })
                }
            }
        }
    }

    fun keyName(code: Int) = when (code) {
        0 -> "Back or Menu (default)"
        KeyEvent.KEYCODE_BUTTON_THUMBL -> "L3"
        KeyEvent.KEYCODE_BUTTON_THUMBR -> "R3"
        KeyEvent.KEYCODE_BUTTON_MODE -> "Guide"
        else -> KeyEvent.keyCodeToString(code).removePrefix("KEYCODE_").removePrefix("BUTTON_").replace('_', ' ')
            .lowercase().replaceFirstChar(Char::uppercase)
    }

    fun treeLabel(uri: Uri?) = uri?.let { DocumentsContract.getTreeDocumentId(it) } ?: "Not set"

    /**
     * The service reads ES-DE's log to see launches, so a folder without it isn't the ES-DE folder. And ES-DE shows
     * game media from its MediaDirectory when that's set, where captures and guides saved here don't show.
     */
    fun esdeWarning(esde: Uri): String? {
        if (!hasEsdeLog(esde)) return "No ES-DE log here; set the ES-DE folder"
        val media = runCatching {
            contentResolver.openInputStream(treeChild(esde, "settings/es_settings.xml"))!!.use(::mediaDirectory)
        }.getOrDefault("")
        if (media.isEmpty() || media.trimEnd('/') == romRoots(esde).first() + "/downloaded_media") return null
        return "ES-DE shows media from $media, so captures and guides saved in this folder won't show in ES-DE"
    }

    fun esdeSettings(esde: Uri) = runCatching {
        contentResolver.openInputStream(treeChild(esde, "settings/es_settings.xml"))!!.use { it.reader().readText() }
    }.getOrNull()

    fun hasEsdeLog(esde: Uri) = runCatching { contentResolver.openInputStream(treeChild(esde, "logs/es_log.txt"))!!.close() }.isSuccess

    private fun names(tree: Uri, path: String) = runCatching { children(this, tree, DocumentsContract.getTreeDocumentId(tree) + path).keys }
        .getOrDefault(emptySet())

    /** The systems ES-DE has gamelists for, by their folder names. */
    fun gamelistSystems(esde: Uri) = names(esde, "/gamelists")

    // Skipped while the ES-DE folder has no gamelists, which its own warning already covers.
    fun romsWarning(esde: Uri, roms: Uri): String? {
        val systems = gamelistSystems(esde)
        return if (systems.isNotEmpty() && (systems intersect names(roms, "")).isEmpty()) "No ES-DE system folders here" else null
    }

    fun granted(permission: String) = checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED

    fun usageAccess() = getSystemService(AppOpsManager::class.java)
        .unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, applicationInfo.uid, packageName) == AppOpsManager.MODE_ALLOWED

    // ButtonService itself: an update keeps the entry of the service's old name, which no longer exists.
    fun menuServiceEnabled() =
        Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES).orEmpty().split(':')
            .any { ComponentName.unflattenFromString(it) == ComponentName(this, ButtonService::class.java) }

    fun openSettings(action: String, withPackage: Boolean) {
        startActivity(Intent(action).apply { if (withPackage) data = Uri.parse("package:$packageName") })
    }

    val Boolean.label get() = if (this) "Enabled" else "Disabled"

    val Boolean.action get() = if (this) "Disable" else "Enable"

    val Overwrite.label
        get() = when (this) {
            Overwrite.REPLACE -> "Replace"
            Overwrite.ASK -> "Ask"
            Overwrite.SKIP -> "Skip"
        }

    companion object {
        const val EXTRA_GRANT = "grant"
        const val MENU_SERVICE = "Controller button (accessibility service)"

        // ES-DE's image folders under downloaded_media/<system>/, labelled as its scraper menu names them.
        val MEDIA_TYPES = linkedMapOf(
            "screenshots" to "Screenshots",
            "titlescreens" to "Title Screens",
            "miximages" to "Miximages",
            "covers" to "Box Covers",
            "backcovers" to "Box Back Covers",
            "3dboxes" to "3D Boxes",
            "fanart" to "Fan Art",
            "marquees" to "Marquees",
            "physicalmedia" to "Physical Media",
        )
    }
}
