package com.example.appium.e2e.base

object TestConfig {
    val serverUrl: String = System.getProperty("server.url") ?: "http://localhost:9090"
    val appiumUrl: String = System.getProperty("appium.url") ?: "http://localhost:4723"
    val platformName: String = System.getProperty("platform.name") ?: "iOS"
    val deviceName: String = System.getProperty("device.name") ?: "iPhone 16"
    val bundleId: String = System.getProperty("bundle.id") ?: "com.example.myapp"
    val appPackage: String = System.getProperty("app.package") ?: "com.example.myapp"
    val appActivity: String = System.getProperty("app.activity") ?: ".MainActivity"
    val automationName: String = System.getProperty("automation.name") ?: "XCUITest"
    val implicitWaitSeconds: Long = System.getProperty("implicit.wait")?.toLongOrNull() ?: 10
    val udid: String = System.getProperty("device.udid") ?: ""
}
