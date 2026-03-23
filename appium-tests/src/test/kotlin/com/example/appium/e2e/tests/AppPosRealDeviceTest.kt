package com.example.appium.e2e.tests

import io.appium.java_client.ios.IOSDriver
import io.appium.java_client.ios.options.XCUITestOptions
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.net.URL
import java.time.Duration

class AppPosRealDeviceTest {

    private lateinit var driver: IOSDriver

    @BeforeEach
    fun setUp() {
        val options = XCUITestOptions().apply {
            setPlatformName("iOS")
            setDeviceName(System.getProperty("device.name") ?: "배규식의 iPhone")
            setAutomationName("XCUITest")
            setCapability("bundleId", System.getProperty("bundle.id") ?: "kr.co.nicevan.apppos.ios")
            setUdid(System.getProperty("device.udid") ?: "00008130-001235842E38001C")
            setPlatformVersion(System.getProperty("ios.version") ?: "18.6")
            setCapability("noReset", true)
            setCapability("autoAcceptAlerts", true)
            setCapability("updatedWDABundleId", "kr.co.nicevan.WebDriverAgentRunner")
            setCapability("usePrebuiltWDA", true)
            setCapability("derivedDataPath",
                "/Users/kyusik/Library/Developer/Xcode/DerivedData/WebDriverAgent-gguzhtsnengoaobeozsgvpjezmcj")
            setCapability("showXcodeLog", true)
            setCapability("wdaLaunchTimeout", 120000)
            setCapability("wdaConnectionTimeout", 120000)
        }

        val appiumUrl = System.getProperty("appium.url") ?: "http://localhost:4723"
        driver = IOSDriver(URL(appiumUrl), options)
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(15))
    }

    @AfterEach
    fun tearDown() {
        if (::driver.isInitialized) {
            driver.quit()
        }
    }

    @Test
    fun `AppPOS launches on real device`() {
        assertNotNull(driver, "Driver should be initialized")

        val pageSource = driver.pageSource
        assertNotNull(pageSource, "Page source should not be null")
        assertTrue(pageSource.isNotEmpty(), "App should have UI elements")

        println("=== AppPOS launched successfully ===")
        println("Page source length: ${pageSource.length}")
    }
}
