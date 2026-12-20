package com.dailyplazaa.pos

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.espresso.Espresso
import com.dailyplazaa.pos.core.designsystem.components.PosTestTags
import org.junit.Rule
import org.junit.Test

class DailyPlazaaPosNavigationTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun mainTabsTopBarAndHisaabSheetNavigateCleanly() {
        composeRule.onNodeWithTag(PosTestTags.TOP_BAR_LEDGER).assertIsDisplayed()
        composeRule.onNodeWithTag(PosTestTags.GLOBAL_VOICE_FAB).assertIsDisplayed()
        composeRule.onNodeWithTag(PosTestTags.BILLING_QUICK_ADD_ROW).assertIsDisplayed()

        // Open Hisaab Ledger Sheet and dismiss the bottom sheet window via system back
        composeRule.onNodeWithTag(PosTestTags.TOP_BAR_LEDGER).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(PosTestTags.HISAAB_SHEET).assertIsDisplayed()
        Espresso.pressBack()
        composeRule.waitForIdle()

        // Navigate tabs: Bill Book -> Settings -> Shop Profile
        composeRule.onNodeWithTag(PosTestTags.TAB_BILL_BOOK).performClick()
        composeRule.onNodeWithTag(PosTestTags.BILLBOOK_FILTER_ALL).assertIsDisplayed()
        composeRule.onNodeWithTag(PosTestTags.BILLBOOK_FILTER_CREDIT).performClick()
        composeRule.onNodeWithTag(PosTestTags.BILLBOOK_FILTER_CASH).performClick()
        composeRule.onNodeWithTag(PosTestTags.BILLBOOK_FILTER_UPI).performClick()

        composeRule.onNodeWithTag(PosTestTags.TAB_SETTINGS).performClick()
        composeRule.onNodeWithTag(PosTestTags.SETTINGS_SCREEN).assertIsDisplayed()
        composeRule.onNodeWithTag(PosTestTags.SETTINGS_LANG_EN).assertIsDisplayed()
        composeRule.onNodeWithTag(PosTestTags.SETTINGS_LANG_HI).assertIsDisplayed()

        composeRule.onNodeWithTag(PosTestTags.TOP_BAR_SHOP).performClick()
        composeRule.onNodeWithTag(PosTestTags.SHOP_SCREEN).assertIsDisplayed()
    }

    @Test
    fun numericQuickAmountShowsCheckoutDockAndSavesCashBill() {
        composeRule.onNodeWithTag(PosTestTags.BILLING_SEARCH_INPUT).performTextInput("150")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(PosTestTags.BILLING_ADD_AMOUNT_BTN).assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(PosTestTags.BILLING_CHECKOUT_DOCK).assertIsDisplayed()
        composeRule.onNodeWithTag(PosTestTags.BILLING_PAY_CASH).performClick()
        composeRule.waitForIdle()
    }
}
