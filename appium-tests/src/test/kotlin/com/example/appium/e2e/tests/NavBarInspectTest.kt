package com.example.appium.e2e.tests

import io.appium.java_client.AppiumBy
import io.appium.java_client.ios.IOSDriver
import io.appium.java_client.ios.options.XCUITestOptions
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.net.URL
import java.time.Duration

class NavBarInspectTest {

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
    fun `inspect navigation bar elements`() {
        Thread.sleep(3000)

        println("=== 네비게이션 바 요소 탐색 ===")

        // 1. NavigationBar 요소
        val navBars = driver.findElements(AppiumBy.iOSClassChain("**/XCUIElementTypeNavigationBar"))
        println("\n--- NavigationBar (${navBars.size}) ---")
        navBars.forEach { nb ->
            val name = nb.getAttribute("name") ?: ""
            val label = nb.getAttribute("label") ?: ""
            println("  NavBar: name='$name' label='$label'")
        }

        // 2. NavigationBar 안의 버튼들
        val navButtons = driver.findElements(AppiumBy.iOSClassChain("**/XCUIElementTypeNavigationBar/**/XCUIElementTypeButton"))
        println("\n--- NavigationBar 내 버튼 (${navButtons.size}) ---")
        navButtons.forEach { btn ->
            val name = btn.getAttribute("name") ?: ""
            val label = btn.getAttribute("label") ?: ""
            val rect = btn.rect
            println("  Button: name='$name' label='$label' rect=(${rect.x},${rect.y},${rect.width},${rect.height})")
        }

        // 3. gnb_menu 이름으로 검색
        println("\n--- gnb_menu 검색 ---")
        try {
            val gnbMenu = driver.findElement(AppiumBy.accessibilityId("gnb_menu"))
            val rect = gnbMenu.rect
            println("  FOUND by accessibilityId: rect=(${rect.x},${rect.y},${rect.width},${rect.height})")
        } catch (_: Exception) {
            println("  accessibilityId 'gnb_menu' 없음")
        }

        try {
            val gnbMenu = driver.findElement(AppiumBy.iOSClassChain("**/XCUIElementTypeButton[`@name == 'gnb_menu'`]"))
            val rect = gnbMenu.rect
            println("  FOUND by iOSClassChain name: rect=(${rect.x},${rect.y},${rect.width},${rect.height})")
        } catch (_: Exception) {
            println("  iOSClassChain name 'gnb_menu' 없음")
        }

        // 4. 모든 버튼 중 상단에 위치한 것들 (y < 120)
        println("\n--- 상단 영역 버튼 (y < 120) ---")
        val allButtons = driver.findElements(AppiumBy.iOSClassChain("**/XCUIElementTypeButton"))
        allButtons.forEach { btn ->
            try {
                val rect = btn.rect
                if (rect.y < 120) {
                    val name = btn.getAttribute("name") ?: ""
                    val label = btn.getAttribute("label") ?: ""
                    println("  Button: name='$name' label='$label' rect=(${rect.x},${rect.y},${rect.width},${rect.height})")
                }
            } catch (_: Exception) {}
        }

        // 5. BarButtonItem 관련
        println("\n--- 전체 화면 요소 중 'menu' 또는 'gnb' 포함 ---")
        val pageSource = driver.pageSource
        val lines = pageSource.split("\n").filter {
            it.lowercase().contains("menu") || it.lowercase().contains("gnb")
        }
        lines.take(20).forEach { println("  $it") }
    }
}
