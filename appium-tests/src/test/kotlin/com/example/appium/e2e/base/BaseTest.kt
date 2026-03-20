package com.example.appium.e2e.base

import io.appium.java_client.android.AndroidDriver
import io.appium.java_client.android.options.UiAutomator2Options
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import java.net.URL
import java.time.Duration

abstract class BaseTest {

    protected lateinit var driver: AndroidDriver

    @BeforeEach
    fun setUp() {
        val options = UiAutomator2Options().apply {
            setPlatformName(TestConfig.platformName)
            setDeviceName(TestConfig.deviceName)
            setAutomationName(TestConfig.automationName)
            setAppPackage(TestConfig.appPackage)
            setAppActivity(TestConfig.appActivity)
        }

        driver = AndroidDriver(URL(TestConfig.appiumUrl), options)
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
