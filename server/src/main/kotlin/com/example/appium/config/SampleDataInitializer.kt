package com.example.appium.config

import com.example.appium.dto.*
import com.example.appium.model.ActionType
import com.example.appium.model.AssertType
import com.example.appium.model.Platform
import com.example.appium.service.ScriptService
import org.springframework.boot.CommandLineRunner
import org.springframework.stereotype.Component

@Component
class SampleDataInitializer(
    private val scriptService: ScriptService
) : CommandLineRunner {

    override fun run(vararg args: String?) {
        val suite = scriptService.createSuite(
            CreateTestSuiteRequest(
                name = "AppPOS 기본 테스트",
                description = "AppPOS 리더기 결제 전체 플로우",
                platform = Platform.IOS,
                bundleId = "kr.co.nicevan.apppos.ios"
            )
        )

        val withScenario = scriptService.addScenario(
            suite.id,
            CreateScenarioRequest(
                name = "리더기 결제 시나리오",
                description = "1,000원 입력 → 리더기 결제 → 카드 리딩 → 결제 → 메인 복귀",
                platform = Platform.IOS
            )
        )!!
        val scenarioId = withScenario.scenarios[0].id

        // === Job 1: 금액 입력 ===
        val withJob1 = scriptService.addJob(suite.id, scenarioId, CreateJobRequest(name = "금액 입력"))!!
        val job1Id = withJob1.scenarios[0].jobs[0].id

        scriptService.addStep(suite.id, scenarioId, job1Id, CreateStepRequest(
            name = "앱 실행 대기",
            actions = listOf(ActionRequest(type = ActionType.WAIT, value = "500")),
            asserts = listOf(AssertRequest(type = AssertType.ELEMENT_EXISTS, target = "number1 off"))
        ))

        scriptService.addStep(suite.id, scenarioId, job1Id, CreateStepRequest(
            name = "숫자 1 입력",
            actions = listOf(ActionRequest(type = ActionType.TAP, target = "number1 off"))
        ))

        scriptService.addStep(suite.id, scenarioId, job1Id, CreateStepRequest(
            name = "숫자 0 입력",
            actions = listOf(ActionRequest(type = ActionType.TAP, target = "number0 off"))
        ))

        scriptService.addStep(suite.id, scenarioId, job1Id, CreateStepRequest(
            name = "숫자 0 입력 (2)",
            actions = listOf(ActionRequest(type = ActionType.TAP, target = "number0 off"))
        ))

        scriptService.addStep(suite.id, scenarioId, job1Id, CreateStepRequest(
            name = "숫자 0 입력 (3)",
            actions = listOf(ActionRequest(type = ActionType.TAP, target = "number0 off"))
        ))

        scriptService.addStep(suite.id, scenarioId, job1Id, CreateStepRequest(
            name = "금액 입력 확인",
            actions = listOf(ActionRequest(type = ActionType.WAIT, value = "100")),
            asserts = listOf(AssertRequest(type = AssertType.ELEMENT_EXISTS, target = "btn next"))
        ))

        // === Job 2: 결제수단 선택 → 리더기 결제 ===
        val withJob2 = scriptService.addJob(suite.id, scenarioId, CreateJobRequest(name = "결제수단 선택"))!!
        val job2Id = withJob2.scenarios[0].jobs[1].id

        scriptService.addStep(suite.id, scenarioId, job2Id, CreateStepRequest(
            name = "화살표 버튼 클릭",
            actions = listOf(ActionRequest(type = ActionType.TAP, target = "btn next"))
        ))

        scriptService.addStep(suite.id, scenarioId, job2Id, CreateStepRequest(
            name = "결제수단 화면 대기",
            actions = listOf(ActionRequest(type = ActionType.WAIT, value = "1000")),
            asserts = listOf(AssertRequest(type = AssertType.ELEMENT_EXISTS, target = "결제수단 선택"))
        ))

        scriptService.addStep(suite.id, scenarioId, job2Id, CreateStepRequest(
            name = "리더기 결제 선택",
            actions = listOf(ActionRequest(type = ActionType.TAP_COORDINATE, target = "170, 146", description = "리더기 결제 영역 탭"))
        ))

        // === Job 3: 카드 리딩 → 결제 → 메인 복귀 ===
        val withJob3 = scriptService.addJob(suite.id, scenarioId, CreateJobRequest(name = "카드 리딩 및 결제"))!!
        val job3Id = withJob3.scenarios[0].jobs[2].id

        scriptService.addStep(suite.id, scenarioId, job3Id, CreateStepRequest(
            name = "카드 리딩 완료 대기",
            actions = listOf(ActionRequest(type = ActionType.WAIT, value = "30000", description = "카드 리딩 완료까지 최대 30초 대기")),
            asserts = listOf(AssertRequest(type = AssertType.ELEMENT_EXISTS, target = "결제하기", description = "결제하기 버튼 표시 확인"))
        ))

        scriptService.addStep(suite.id, scenarioId, job3Id, CreateStepRequest(
            name = "결제하기 버튼 클릭",
            actions = listOf(ActionRequest(type = ActionType.TAP, target = "결제하기"))
        ))

        scriptService.addStep(suite.id, scenarioId, job3Id, CreateStepRequest(
            name = "결제 완료 대기",
            actions = listOf(ActionRequest(type = ActionType.WAIT, value = "3000", description = "결제 처리 대기"))
        ))

        scriptService.addStep(suite.id, scenarioId, job3Id, CreateStepRequest(
            name = "메인 화면 이동 버튼 클릭",
            actions = listOf(ActionRequest(type = ActionType.TAP, target = "메인 화면 이동", description = "메인으로 돌아가기"))
        ))

        scriptService.addStep(suite.id, scenarioId, job3Id, CreateStepRequest(
            name = "확인 버튼 클릭",
            actions = listOf(ActionRequest(type = ActionType.TAP, target = "확인", description = "확인 버튼 터치"))
        ))

        scriptService.addStep(suite.id, scenarioId, job3Id, CreateStepRequest(
            name = "메인 화면 복귀 확인",
            actions = listOf(ActionRequest(type = ActionType.WAIT, value = "100")),
            asserts = listOf(AssertRequest(type = AssertType.ELEMENT_EXISTS, target = "number1 off", description = "숫자 키패드 표시 확인"))
        ))

        println("=== 샘플 데이터 생성 완료: AppPOS 리더기 결제 전체 플로우 ===")
    }
}
