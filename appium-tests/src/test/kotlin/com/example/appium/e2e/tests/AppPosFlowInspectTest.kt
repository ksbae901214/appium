package com.example.appium.e2e.tests

import io.appium.java_client.AppiumBy
import io.appium.java_client.ios.IOSDriver
import io.appium.java_client.ios.options.XCUITestOptions
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.io.File
import java.net.URL
import java.time.Duration

class AppPosFlowInspectTest {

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
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5))
    }

    @AfterEach
    fun tearDown() {
        if (::driver.isInitialized) driver.quit()
    }

    private fun dumpAll(label: String) {
        val source = driver.pageSource
        File("/tmp/apppos_$label.xml").writeText(source)
        println("=== [$label] saved ===")
    }

    @Test
    fun `inspect full payment flow`() {
        Thread.sleep(2000)

        // 앱 재시작하여 메인 화면으로
        driver.terminateApp("kr.co.nicevan.apppos.ios")
        Thread.sleep(1000)
        driver.activateApp("kr.co.nicevan.apppos.ios")
        Thread.sleep(3000)

        // 1000원 입력
        driver.findElement(AppiumBy.accessibilityId("number1 off")).click()
        Thread.sleep(100)
        driver.findElement(AppiumBy.accessibilityId("number0 off")).click()
        Thread.sleep(100)
        driver.findElement(AppiumBy.accessibilityId("number0 off")).click()
        Thread.sleep(100)
        driver.findElement(AppiumBy.accessibilityId("number0 off")).click()
        Thread.sleep(300)

        // btn next 클릭
        driver.findElement(AppiumBy.accessibilityId("btn next")).click()
        Thread.sleep(1000)

        // 결제수단 화면 로딩 대기
        Thread.sleep(2000)
        dumpAll("payment_ready")

        // 리더기 결제 클릭 (좌표 기반 - 요소가 visible=false이므로)
        println(">>> 리더기 결제 클릭 (좌표 탭)")
        val tapAction = org.openqa.selenium.interactions.PointerInput(
            org.openqa.selenium.interactions.PointerInput.Kind.TOUCH, "finger")
        val tap = org.openqa.selenium.interactions.Sequence(tapAction, 0)
        tap.addAction(tapAction.createPointerMove(java.time.Duration.ZERO, org.openqa.selenium.interactions.PointerInput.Origin.viewport(), 170, 160))
        tap.addAction(tapAction.createPointerDown(org.openqa.selenium.interactions.PointerInput.MouseButton.LEFT.asArg()))
        tap.addAction(tapAction.createPointerUp(org.openqa.selenium.interactions.PointerInput.MouseButton.LEFT.asArg()))
        driver.perform(listOf(tap))
        Thread.sleep(3000)
        dumpAll("after_reader_click")

        // 카드 리딩 화면 확인
        val source = driver.pageSource
        println(">>> 카드 리딩 화면 요소:")
        val lines = source.split("><").filter { it.contains("name=") || it.contains("label=") }
        for (line in lines.take(30)) {
            val nameMatch = Regex("""name="([^"]*?)"""").find(line)
            val labelMatch = Regex("""label="([^"]*?)"""").find(line)
            val n = nameMatch?.groupValues?.get(1) ?: ""
            val l = labelMatch?.groupValues?.get(1) ?: ""
            if (n.isNotEmpty() || l.isNotEmpty()) println("  name='$n' label='$l'")
        }
    }
}
