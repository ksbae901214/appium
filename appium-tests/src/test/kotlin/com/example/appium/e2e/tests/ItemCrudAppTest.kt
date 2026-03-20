package com.example.appium.e2e.tests

import com.example.appium.e2e.base.BaseTest
import com.example.appium.e2e.pages.MainPage
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Test

@Disabled("Requires running Android emulator with target app installed")
class ItemCrudAppTest : BaseTest() {

    @Test
    fun `app launches and shows item list`() {
        val mainPage = MainPage(driver)
        assertTrue(mainPage.isItemListVisible())
    }

    @Test
    fun `create item flow`() {
        val mainPage = MainPage(driver)

        mainPage.createItem(
            name = "Test Item",
            description = "Created via Appium",
            price = "29.99"
        )

        val title = mainPage.getFirstItemTitle()
        assertEquals("Test Item", title)
    }

    @Test
    fun `delete item flow`() {
        val mainPage = MainPage(driver)

        mainPage.createItem(name = "To Delete")
        mainPage.tapDelete()

        assertTrue(!mainPage.isItemTitlePresent())
    }
}
