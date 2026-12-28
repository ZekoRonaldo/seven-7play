package com.seven.play7

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Guards the two defects a frame cannot see and a compiler cannot either.
 *
 * 1.0.23 shipped with three of the same shape: the equalizer drew its bands and changed no
 * sound, the Audio header appeared twice, and Settings had a door that could not be found.
 * A screenshot of each of those looked fine. These checks catch the parts of that family
 * that are visible in the source, so they cannot ship again by accident:
 *
 *  - a control wired to a handler that is literally empty (the dead three-dots button);
 *  - a route that exists in the nav graph but has no door pointing at it, which is exactly
 *    how Settings ended up unreachable when it came off More;
 *  - a route constant that no screen in the graph actually registers.
 *
 * What this cannot catch: a handler that is present, non-empty, and still produces no
 * observable effect (the equalizer itself, whose controller was never attached). Only the
 * tap-walk before a build catches those, and for anything that makes a sound only the ear does.
 */
class DeadControlTest {

    private val main = File("src/main/java/com/seven/play7")
    private val ui = File(main, "ui")
    private val routesFile = File(main, "nav/Routes.kt")
    private val graphFile = File(main, "nav/SevenNavHost.kt")

    private fun ktFiles(root: File): List<File> =
        root.walkTopDown().filter { it.isFile && it.extension == "kt" }.toList()

    /**
     * `onSomething = {}` or `onSomething = { }` or the same spread over lines. A parameter
     * default such as `onPlay: (Int) -> Unit = {}` does not match: the colon and the type sit
     * between the name and the equals sign, and a default that does nothing is a test seam,
     * not a button.
     */
    private val emptyHandler = Regex("""\bon[A-Z][A-Za-z0-9]*\s*=\s*\{\s*}""")

    /** A handler whose whole body is comments, which is the same nothing with an excuse. */
    private val commentedHandler = Regex(
        """\bon[A-Z][A-Za-z0-9]*\s*=\s*\{\s*(?://[^\n]*\n\s*)+}""",
    )

    @Test
    fun noControlIsWiredToAnEmptyHandler() {
        val offenders = mutableListOf<String>()
        ktFiles(main).forEach { file ->
            val text = file.readText()
            listOf(emptyHandler, commentedHandler).forEach { pattern ->
                pattern.findAll(text).forEach { match ->
                    val line = text.substring(0, match.range.first).count { it == '\n' } + 1
                    offenders += "${file.path}:$line  ${match.value.replace('\n', ' ')}"
                }
            }
        }
        assertTrue(
            "These click handlers do nothing, so the control they belong to does nothing. " +
                "Wire it, or take the control off the screen:\n" + offenders.joinToString("\n"),
            offenders.isEmpty(),
        )
    }

    /** Every route the graph knows about, taken from Routes.kt itself rather than a list here. */
    private fun routeConstants(): Map<String, String> =
        Regex("""const val ([A-Z_]+) = "([^"]*)"""")
            .findAll(routesFile.readText())
            .associate { it.groupValues[1] to it.groupValues[2] }

    /** AUDIO_INFO -> audioInfo, which is the builder a screen with an argument is opened with. */
    private fun builderName(route: String): String =
        route.split('_').mapIndexed { index, part ->
            if (index == 0) part.lowercase() else part.lowercase().replaceFirstChar { it.uppercase() }
        }.joinToString("")

    @Test
    fun everyRouteInTheGraphHasADoor() {
        val graph = graphFile.readText()
        val doors = ktFiles(ui).joinToString("\n") { it.readText() }
        val openPlayerIsADoor = doors.contains("openPlayer()")

        val stranded = routeConstants().filter { (route, _) ->
            // Splash is the start destination: the app opens on it, nothing navigates to it.
            if (route == "SPLASH") return@filter false
            // An unregistered route is a different defect, and the next test owns it.
            if (!graph.contains("composable(Routes.$route")) return@filter false
            val named = doors.contains("Routes.$route")
            // Screens with an argument are opened through the builder, Routes.audioInfo(id).
            val built = doors.contains("Routes.${builderName(route)}(")
            // The player is opened by the shared helper so back always returns where it came from.
            val helper = route == "NOW_PLAYING" && openPlayerIsADoor
            !(named || built || helper)
        }
        assertTrue(
            "These screens are registered but nothing opens them. That is how Settings was " +
                "lost when it came off More:\n" + stranded.keys.joinToString("\n"),
            stranded.isEmpty(),
        )
    }

    /**
     * Pins the 1.0.23 regression. Settings came off More and kept only the Home top-bar button,
     * which he does not use, so the screen everything moved into could not be found. Both doors
     * are now a decision, not an accident: More has the row, and Home keeps its button.
     */
    @Test
    fun settingsKeepsItsTwoDoors() {
        val more = File(ui, "screens/MoreScreen.kt").readText()
        val home = File(ui, "screens/HomeScreen.kt").readText()
        assertTrue(
            "More no longer opens Settings. That is the door he looks for.",
            more.contains("navigate(Routes.SETTINGS)"),
        )
        assertTrue(
            "Home lost its Settings button",
            home.contains("navigate(Routes.SETTINGS)"),
        )
    }

    /**
     * Pins the opening's once-per-process rule. The flag lives in a Kotlin object, so it
     * survives an Activity recreation; the overlay is gated on it, not on a fresh `true`.
     * A future edit that turns this into `mutableStateOf(true)` replays the opening on every
     * rotation and every return from the background, which is exactly what he asked it not to
     * do.
     */
    @Test
    fun theOpeningPlaysOncePerProcess() {
        val activity = File(main, "MainActivity.kt").readText()
        assertTrue(
            "MainActivity no longer gates the opening on the process-level flag",
            activity.contains("mutableStateOf(!LaunchIntroState.played)"),
        )
        assertTrue(
            "MainActivity no longer marks the opening as played",
            activity.contains("LaunchIntroState.played = true"),
        )
    }

    @Test
    fun everyRegisteredRouteIsDeclared() {
        val declared = routeConstants().keys
        val registered = Regex("""composable\(Routes\.([A-Z_]+)""")
            .findAll(graphFile.readText())
            .map { it.groupValues[1] }
            .toSet()
        val undeclared = registered - declared
        assertTrue(
            "The graph registers routes that Routes.kt does not declare: $undeclared",
            undeclared.isEmpty(),
        )
        val unregistered = declared - registered - setOf("SPLASH")
        assertTrue(
            "Routes.kt declares routes the graph never registers, so navigating to one crashes: " +
                "$unregistered",
            unregistered.isEmpty(),
        )
    }
}
