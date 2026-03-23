package com.example.appium.e2e.tests

import com.example.appium.e2e.base.BaseIosTest
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Test
import java.time.Duration

@Disabled("Requires running iOS simulator with AppPOS installed + Appium server")
class AppPosLaunchTest : BaseIosTest() {

    @Test
    fun `AppPOS launches successfully`() {
        assertNotNull(driver, "Driver should be initialized")
        val pageSource = driver.pageSource
        assertNotNull(pageSource, "Page source should not be null")
        assertTrue(pageSource.isNotEmpty(), "Page source should not be empty")
    }

    @Test
    fun `AppPOS shows initial screen within 10 seconds`() {
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10))
        val elements = driver.findElements(io.appium.java_client.AppiumBy.iOSClassChain("**/XCUIElementTypeWindow"))
        assertTrue(elements.isNotEmpty(), "Should find at least one window element")
    }
}
