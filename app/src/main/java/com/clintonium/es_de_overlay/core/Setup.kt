package com.clintonium.es_de_overlay.core

/**
 * Setup's screens, in order. The ones between Welcome and Menu button each stand for a requirement; the ones after
 * it, before Try It, are optional.
 */
enum class SetupStep {
    WELCOME,
    ESDE_FOLDER,
    ROMS_FOLDER,
    OVERLAY,
    USAGE_ACCESS,
    CONTROLLER_BUTTON,
    MENU_BUTTON,
    SHIZUKU,
    SWITCHER,
    TRY_IT,
}

private val FIRST_RUN_ONLY = setOf(SetupStep.WELCOME, SetupStep.MENU_BUTTON, SetupStep.TRY_IT)

private val OPTIONAL = setOf(SetupStep.SHIZUKU, SetupStep.SWITCHER)

/**
 * The setup steps to show, in order. A requirement's step shows while it's in [notReady]. A first run, a setup never
 * [walked] through that finds a requirement not ready or has [started], adds Welcome, Menu button and Try It, and the
 * optional steps in [notReady]; [started] keeps them once the last requirement is met mid-run. Optional steps never
 * make a first run, so they never start setup or bring it back. Run Setup [again] shows every step. A setup never
 * walked through with every requirement ready gives none: the install counts as set up.
 */
fun setupSteps(notReady: Set<SetupStep>, walked: Boolean, started: Boolean = false, again: Boolean = false): List<SetupStep> {
    if (again) return SetupStep.entries
    val firstRun = !walked && ((notReady - OPTIONAL).isNotEmpty() || started)
    return SetupStep.entries.filter { it in notReady && (it !in OPTIONAL || firstRun) || firstRun && it in FIRST_RUN_ONLY }
}

/** The ES-DE folder holds these once ES-DE has run; an empty folder of the same name elsewhere doesn't. */
val ESDE_FOLDERS = setOf("gamelists", "settings")

/**
 * The external storage provider's document id for an absolute shared-storage [path], where a folder picker can
 * start (`primary:ES-DE`, `7BEF-E760:ROMs`); null outside shared storage. The reverse of the service's `romRoots`.
 */
fun storageDocumentId(path: String): String? {
    val match = Regex("/storage/(emulated/0|[^/]+)(/.*)?").matchEntire(path.trimEnd('/')) ?: return null
    val volume = when (val v = match.groupValues[1]) {
        "emulated/0" -> "primary"
        "emulated", "self" -> return null
        else -> v
    }
    return "$volume:" + match.groupValues[2].removePrefix("/")
}

/** Of [candidates], each folder's path with its subfolders' names, the one holding most of [wanted]; null when none holds any. */
fun likelyFolder(candidates: Map<String, Collection<String>>, wanted: Set<String>): String? =
    candidates.mapValues { (_, names) -> names.count { it in wanted } }.filterValues { it > 0 }.maxByOrNull { it.value }?.key
