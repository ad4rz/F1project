package com.example.f1project

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class StartTabNavigationTest {
    @get:Rule
    val ui = createAndroidComposeRule<MainActivity>()

    private fun tab(label: Int) = ui.onNode(
        hasText(ui.activity.getString(label)) and
            SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)
    )

    private fun assertHomeVisible() {
        tab(R.string.nav_start).assertIsSelected()
        ui.onNodeWithContentDescription(ui.activity.getString(R.string.app_name)).assertIsDisplayed()
    }

    @Test
    fun startOpensFromEachTab() {
        val otherTabs = listOf(
            R.string.nav_standings, R.string.nav_calendar, R.string.nav_results, R.string.nav_settings
        )
        for (item in otherTabs) {
            tab(item).performClick().assertIsSelected()
            tab(R.string.nav_start).performClick()
            assertHomeVisible()
        }
        tab(R.string.nav_start).performClick()
        assertHomeVisible()
    }

    @Test
    fun switchingTabsPreservesStandingsSelectionAndSystemBackReturnsHome() {
        tab(R.string.nav_standings).performClick()
        tab(R.string.standings_constructors).performClick()
        tab(R.string.nav_calendar).performClick()
        tab(R.string.nav_settings).performClick()
        tab(R.string.nav_start).performClick()
        assertHomeVisible()

        tab(R.string.nav_standings).performClick()
        tab(R.string.standings_constructors).assertIsSelected()
        val dispatcher = ui.activity.onBackPressedDispatcher
        ui.runOnUiThread { dispatcher.onBackPressed() }
        assertHomeVisible()
    }
}
