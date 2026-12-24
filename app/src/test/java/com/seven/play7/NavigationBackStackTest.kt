package com.seven.play7

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.seven.play7.nav.openPlayer
import com.seven.play7.nav.toTab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Back behaviour on the real navigation helpers. Zeko's report was that back kept
 * walking through every screen he had visited before the app closed: that is a
 * stack that only ever grows. These fail on the code he has.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class NavigationBackStackTest {

    @get:Rule
    val compose = createComposeRule()

    private lateinit var nav: NavHostController

    private fun launchGraph() {
        compose.setContent {
            nav = rememberNavController()
            Graph(nav)
        }
    }

    @Composable
    private fun Graph(controller: NavHostController) {
        NavHost(navController = controller, startDestination = "home") {
            composable("home") { Text("home") }
            composable("search") { Text("search") }
            composable("library") { Text("library") }
            composable("more") { Text("more") }
            composable("now_playing") { Text("player") }
        }
    }

    private val route: String? get() = nav.currentBackStackEntry?.destination?.route

    @Test
    fun switchingTabsDoesNotBuildUpABackStack() {
        launchGraph()

        compose.runOnIdle { nav.toTab("search") }
        compose.runOnIdle { nav.toTab("library") }
        compose.runOnIdle { nav.toTab("search") }
        compose.runOnIdle { assertEquals("search", route) }

        // One back from a tab goes straight home, not to the previous tab.
        compose.runOnIdle { assertTrue(nav.popBackStack()) }
        compose.runOnIdle { assertEquals("home", route) }

        // At home there is nothing left to go back to, which is what lets the
        // system back gesture leave the app instead of walking through it.
        compose.runOnIdle { assertEquals(null, nav.previousBackStackEntry) }
    }

    @Test
    fun tappingTheTabYouAreAlreadyOnDoesNotRebuildTheScreen() {
        var built = 0
        var tornDown = 0
        compose.setContent {
            nav = rememberNavController()
            NavHost(navController = nav, startDestination = "home") {
                composable("home") { Text("home") }
                composable("search") { Text("search") }
                composable("library") {
                    // Counts how many times the screen is actually built and thrown
                    // away. A re-navigation pops it and builds a fresh one, which is
                    // the white flash between the two.
                    androidx.compose.runtime.DisposableEffect(Unit) {
                        built++
                        onDispose { tornDown++ }
                    }
                    Text("library")
                }
                composable("more") { Text("more") }
                composable("now_playing") { Text("player") }
            }
        }

        compose.runOnIdle { nav.toTab("library") }
        compose.runOnIdle { assertEquals(1, built) }

        compose.runOnIdle { nav.toTab("library") }
        compose.runOnIdle {
            assertEquals("the current screen was rebuilt on reselect", 1, built)
            assertEquals("the current screen was torn down on reselect", 0, tornDown)
        }
    }

    @Test
    fun thePlayerOpensOnceAndBackReturnsToWhereItWasOpened() {
        launchGraph()

        compose.runOnIdle { nav.toTab("library") }
        compose.runOnIdle { nav.openPlayer() }
        compose.runOnIdle { nav.openPlayer() }
        compose.runOnIdle { assertEquals("now_playing", route) }

        compose.runOnIdle { assertTrue(nav.popBackStack()) }
        compose.runOnIdle { assertEquals("library", route) }
    }
}
