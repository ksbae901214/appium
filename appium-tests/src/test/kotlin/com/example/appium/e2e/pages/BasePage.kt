package com.example.appium.e2e.pages

import io.appium.java_client.android.AndroidDriver
import org.openqa.selenium.By
import org.openqa.selenium.WebElement
import org.openqa.selenium.support.ui.ExpectedConditions
import org.openqa.selenium.support.ui.WebDriverWait
import java.time.Duration

abstract class BasePage(protected val driver: AndroidDriver) {

    private val defaultTimeout = Duration.ofSeconds(10)

    protected fun waitForElement(by: By, timeout: Duration = defaultTimeout): WebElement {
        val wait = WebDriverWait(driver, timeout)
        return wait.until(ExpectedConditions.presenceOfElementLocated(by))
    }

    protected fun waitAndClick(by: By, timeout: Duration = defaultTimeout) {
        val element = WebDriverWait(driver, timeout)
            .until(ExpectedConditions.elementToBeClickable(by))
        element.click()
    }

    protected fun waitAndSendKeys(by: By, text: String, timeout: Duration = defaultTimeout) {
        val element = waitForElement(by, timeout)
        element.clear()
        element.sendKeys(text)
    }

    protected fun getText(by: By, timeout: Duration = defaultTimeout): String =
        waitForElement(by, timeout).text

    protected fun isElementPresent(by: By): Boolean =
        try {
            driver.findElement(by)
            true
        } catch (e: org.openqa.selenium.NoSuchElementException) {
            false
        }

    protected fun findById(resourceId: String): By =
        By.id("${driver.capabilities.getCapability("appPackage")}:id/$resourceId")

    protected fun scrollToText(text: String) {
        driver.findElement(
            io.appium.java_client.AppiumBy.androidUIAutomator(
                "new UiScrollable(new UiSelector().scrollable(true)).scrollTextIntoView(\"$text\")"
            )
        )
    }
}
