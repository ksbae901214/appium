package com.example.appium.e2e.base

import io.appium.java_client.ios.IOSDriver
import io.appium.java_client.ios.options.XCUITestOptions
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import java.net.URL
import java.time.Duration

abstract class BaseIosTest {

    protected lateinit var driver: IOSDriver

    @BeforeEach
    fun setUp() {
        val options = XCUITestOptions().apply {
            setPlatformName("iOS")
            setDeviceName(TestConfig.deviceName)
            setAutomationName(TestConfig.automationName)
            if (TestConfig.bundleId.isNotEmpty()) {
                setCapability("bundleId", TestConfig.bundleId)
            }
            if (TestConfig.udid.isNotEmpty()) {
                setUdid(TestConfig.udid)
            }
        }

        driver = IOSDriver(URL(TestConfig.appiumUrl), options)
        driver.manage().timeouts().implicitlyWait(
            Duration.ofSeconds(TestConfig.implicitWaitSeconds)
        )
    }

    @AfterEach
    fun tearDown() {
        if (::driver.isInitialized) {
            driver.quit()
        }
    }
}
