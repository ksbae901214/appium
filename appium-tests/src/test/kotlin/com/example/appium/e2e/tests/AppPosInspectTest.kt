package com.example.appium.e2e.tests

import io.appium.java_client.ios.IOSDriver
import io.appium.java_client.ios.options.XCUITestOptions
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.io.File
import java.net.URL
import java.time.Duration

class AppPosInspectTest {

    private lateinit var driver: IOSDriver

    @BeforeEach
    fun setUp() {
        val options = XCUITestOptions().apply {
            setPlatformName("iOS")
            setDeviceName("배규식의 iPhone")
            setAutomationName("XCUITest")
            setCapability("bundleId", "kr.co.nicevan.apppos.ios")
            setUdid("00008130-001235842E38001C")
            setPlatformVersion("18.6")
            setCapability("noReset", true)
            setCapability("autoAcceptAlerts", true)
            setCapability("updatedWDABundleId", "kr.co.nicevan.WebDriverAgentRunner")
            setCapability("usePrebuiltWDA", true)
            setCapability("derivedDataPath",
                "/Users/kyusik/Library/Developer/Xcode/DerivedData/WebDriverAgent-gguzhtsnengoaobeozsgvpjezmcj")
            setCapability("wdaLaunchTimeout", 120000)
            setCapability("wdaConnectionTimeout", 120000)
        }

        driver = IOSDriver(URL("http://localhost:4723"), options)
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(15))
    }

    @AfterEach
    fun tearDown() {
        if (::driver.isInitialized) {
            driver.quit()
        }
    }

    @Test
    fun `inspect AppPOS UI elements`() {
        Thread.sleep(3000)
        val pageSource = driver.pageSource
        File("/tmp/apppos_page_source.xml").writeText(pageSource)
        println("Page source saved to /tmp/apppos_page_source.xml")
        println("Page source length: ${pageSource.length}")

        // 화면의 모든 버튼 찾기
        val buttons = driver.findElements(io.appium.java_client.AppiumBy.iOSClassChain("**/XCUIElementTypeButton"))
        println("\n=== Buttons (${buttons.size}) ===")
        buttons.take(30).forEach { btn ->
            val name = btn.getAttribute("name") ?: ""
            val label = btn.getAttribute("label") ?: ""
            val visible = btn.isDisplayed
            if (visible) println("  Button: name='$name' label='$label'")
        }

        // 텍스트 필드 찾기
        val textFields = driver.findElements(io.appium.java_client.AppiumBy.iOSClassChain("**/XCUIElementTypeTextField"))
        println("\n=== TextFields (${textFields.size}) ===")
        textFields.forEach { tf ->
            val name = tf.getAttribute("name") ?: ""
            val value = tf.getAttribute("value") ?: ""
            println("  TextField: name='$name' value='$value'")
        }

        // Static Text 찾기
        val texts = driver.findElements(io.appium.java_client.AppiumBy.iOSClassChain("**/XCUIElementTypeStaticText"))
        println("\n=== StaticTexts (${texts.size}) ===")
        texts.take(30).forEach { t ->
            val name = t.getAttribute("name") ?: ""
            val label = t.getAttribute("label") ?: ""
            if (label.isNotEmpty()) println("  Text: '$label'")
        }
    }
}
