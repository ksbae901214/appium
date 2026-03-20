package com.example.appium.e2e.base

object TestConfig {
    val serverUrl: String = System.getProperty("server.url") ?: "http://localhost:9090"
    val appiumUrl: String = System.getProperty("appium.url") ?: "http://localhost:4723"
    val platformName: String = System.getProperty("platform.name") ?: "Android"
    val deviceName: String = System.getProperty("device.name") ?: "emulator-5554"
    val appPackage: String = System.getProperty("app.package") ?: "com.example.myapp"
    val appActivity: String = System.getProperty("app.activity") ?: ".MainActivity"
    val automationName: String = System.getProperty("automation.name") ?: "UiAutomator2"
    val implicitWaitSeconds: Long = System.getProperty("implicit.wait")?.toLongOrNull() ?: 10
}
