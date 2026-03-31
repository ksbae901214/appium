#!/usr/bin/env python3
"""APP 테스트 자동화 서비스 - 개발 결과 보고서 PDF 생성"""

import math
import os
import datetime

from reportlab.lib.pagesizes import A4
from reportlab.lib.units import mm
from reportlab.lib.colors import HexColor, black, white, grey
from reportlab.lib.styles import getSampleStyleSheet, ParagraphStyle
from reportlab.lib.enums import TA_CENTER, TA_LEFT
from reportlab.platypus import (
    SimpleDocTemplate, Paragraph, Spacer, Table, TableStyle, PageBreak
)
from reportlab.graphics.shapes import Drawing, Rect, String, Line, Polygon
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont

# ── 한글 폰트 ──
FONT_PATHS = [
    "/System/Library/Fonts/AppleSDGothicNeo.ttc",
    "/System/Library/Fonts/Supplemental/AppleGothic.ttf",
]
FONT_NAME = "Helvetica"
for fp in FONT_PATHS:
    if os.path.exists(fp):
        try:
            pdfmetrics.registerFont(TTFont("AppleGothic", fp, subfontIndex=0))
            FONT_NAME = "AppleGothic"
            break
        except Exception:
            try:
                pdfmetrics.registerFont(TTFont("AppleGothic", fp))
                FONT_NAME = "AppleGothic"
                break
            except Exception:
                continue

# ── 색상 ──
PRIMARY = HexColor("#2563eb")
SUCCESS = HexColor("#059669")
CYAN = HexColor("#0891b2")
PURPLE = HexColor("#7c3aed")
RED = HexColor("#dc2626")
INDIGO = HexColor("#6366f1")
AMBER = HexColor("#d97706")
GRAY = HexColor("#6b7280")
ARROW_COLOR = HexColor("#64748b")

# ── 스타일 ──
styles = getSampleStyleSheet()

def S(name, fontSize=10, leading=14, textColor=black, alignment=TA_LEFT, spaceAfter=4, spaceBefore=0):
    return ParagraphStyle(name, parent=styles["Normal"], fontName=FONT_NAME,
        fontSize=fontSize, leading=leading, textColor=textColor,
        alignment=alignment, spaceAfter=spaceAfter, spaceBefore=spaceBefore)

title_style = S("T", 24, 30, PRIMARY, TA_CENTER, 8)
subtitle_style = S("ST", 14, 20, HexColor("#475569"), TA_CENTER, 30)
h1 = S("H1", 16, 22, PRIMARY, spaceAfter=10, spaceBefore=16)
h2 = S("H2", 13, 18, HexColor("#1d4ed8"), spaceAfter=8, spaceBefore=12)
h3 = S("H3", 11, 15, HexColor("#374151"), spaceAfter=6, spaceBefore=8)
body = S("B", 9.5, 13.5, HexColor("#374151"))
code = S("C", 8.5, 12, HexColor("#1e293b"))
code.fontName = "Courier"
th = S("TH", 8.5, 11, white)
td = S("TD", 8.5, 11, HexColor("#1f2937"))


def tbl(headers, rows, widths=None):
    data = [[Paragraph(h, th) for h in headers]]
    for r in rows:
        data.append([Paragraph(str(c), td) for c in r])
    t = Table(data, colWidths=widths, repeatRows=1)
    t.setStyle(TableStyle([
        ("BACKGROUND", (0,0), (-1,0), PRIMARY),
        ("TEXTCOLOR", (0,0), (-1,0), white),
        ("FONTNAME", (0,0), (-1,-1), FONT_NAME),
        ("FONTSIZE", (0,0), (-1,-1), 8.5),
        ("BOTTOMPADDING", (0,0), (-1,0), 6),
        ("TOPPADDING", (0,0), (-1,0), 6),
        ("BOTTOMPADDING", (0,1), (-1,-1), 4),
        ("TOPPADDING", (0,1), (-1,-1), 4),
        ("GRID", (0,0), (-1,-1), 0.5, HexColor("#d1d5db")),
        ("ROWBACKGROUNDS", (0,1), (-1,-1), [white, HexColor("#f8fafc")]),
        ("VALIGN", (0,0), (-1,-1), "MIDDLE"),
        ("LEFTPADDING", (0,0), (-1,-1), 6),
        ("RIGHTPADDING", (0,0), (-1,-1), 6),
    ]))
    return t


# ── 다이어그램 헬퍼 ──
def draw_box(d, x, y, w, h, label, sub=None, color=PRIMARY):
    d.add(Rect(x, y, w, h, fillColor=color, strokeColor=None, rx=8, ry=8))
    if sub:
        d.add(String(x+w/2, y+h/2+4, label, fontSize=10, fontName=FONT_NAME, fillColor=white, textAnchor="middle"))
        d.add(String(x+w/2, y+h/2-10, sub, fontSize=7.5, fontName=FONT_NAME, fillColor=HexColor("#e0e7ff"), textAnchor="middle"))
    else:
        d.add(String(x+w/2, y+h/2-4, label, fontSize=10, fontName=FONT_NAME, fillColor=white, textAnchor="middle"))


def draw_arrow(d, x1, y1, x2, y2, label=None, color=None):
    """깔끔한 직선 화살표 (삼각형 화살촉)"""
    c = color or ARROW_COLOR
    d.add(Line(x1, y1, x2, y2, strokeColor=c, strokeWidth=1.5))
    # 화살촉 (삼각형)
    angle = math.atan2(y2 - y1, x2 - x1)
    size = 7
    ax = x2 - size * math.cos(angle - 0.4)
    ay = y2 - size * math.sin(angle - 0.4)
    bx = x2 - size * math.cos(angle + 0.4)
    by = y2 - size * math.sin(angle + 0.4)
    d.add(Polygon([x2, y2, ax, ay, bx, by], fillColor=c, strokeColor=None))
    if label:
        mx, my = (x1+x2)/2, (y1+y2)/2
        d.add(String(mx+4, my+4, label, fontSize=7, fontName=FONT_NAME, fillColor=GRAY))


def draw_arrow_down(d, x, y1, y2, label=None):
    draw_arrow(d, x, y1, x, y2, label)


def draw_arrow_bent(d, x1, y1, mid_y, x2, y2, label=None):
    """꺾이는 화살표: (x1,y1) -> (x1, mid_y) -> (x2, mid_y) -> (x2, y2)"""
    c = ARROW_COLOR
    d.add(Line(x1, y1, x1, mid_y, strokeColor=c, strokeWidth=1.5))
    d.add(Line(x1, mid_y, x2, mid_y, strokeColor=c, strokeWidth=1.5))
    # 마지막 수직 구간 + 화살촉
    draw_arrow(d, x2, mid_y, x2, y2)
    if label:
        d.add(String((x1+x2)/2, mid_y+5, label, fontSize=7, fontName=FONT_NAME, fillColor=GRAY))


# ── 시스템 아키텍처 ──
def arch_diagram():
    d = Drawing(480, 310)

    # 박스 위치
    bw, bh = 160, 48
    browser_x, browser_y = 160, 255
    mgmt_x, mgmt_y = 20, 145
    ctrl_x, ctrl_y = 300, 145
    db_x, db_y = 160, 30
    appium_x, appium_y = 340, 30

    draw_box(d, browser_x, browser_y, bw, bh, "Web Browser", None, INDIGO)
    draw_box(d, mgmt_x, mgmt_y, bw, bh, "Script Management", "port 9109", PRIMARY)
    draw_box(d, ctrl_x, ctrl_y, bw, bh, "Script Control", "port 9119", CYAN)
    draw_box(d, db_x, db_y, bw, bh, "PostgreSQL", "appium_test", SUCCESS)
    draw_box(d, appium_x, appium_y, 130, bh, "Appium AP", "(User PC)", RED)

    # Browser -> Management (왼쪽 아래로)
    draw_arrow(d, browser_x + 30, browser_y, mgmt_x + bw/2, mgmt_y + bh, "HTTP")
    # Browser -> Control (오른쪽 아래로)
    draw_arrow(d, browser_x + bw - 30, browser_y, ctrl_x + bw/2, ctrl_y + bh, "HTTP")
    # Management -> DB
    draw_arrow(d, mgmt_x + bw/2, mgmt_y, db_x + 40, db_y + bh, "JPA")
    # Control -> DB
    draw_arrow(d, ctrl_x + bw/2, ctrl_y, db_x + bw - 40, db_y + bh, "JPA")
    # Control -> Appium
    draw_arrow(d, ctrl_x + bw - 20, ctrl_y, appium_x + 65, appium_y + bh, "W3C")

    return d


# ── 테스트 계층 구조 ──
def hierarchy_diagram():
    d = Drawing(480, 160)

    boxes = [
        (10, 80, "Test Suite", "SU000001", PRIMARY),
        (130, 80, "Scenario", "SC000001", PURPLE),
        (250, 80, "Job", "JB000001", CYAN),
        (370, 80, "Step", "ST000001", SUCCESS),
    ]
    bw, bh = 105, 55

    for x, y, label, sid, color in boxes:
        draw_box(d, x, y, bw, bh, label, sid, color)

    # 1:N 화살표
    for i in range(3):
        x1 = boxes[i][0] + bw
        x2 = boxes[i+1][0]
        cy = 80 + bh/2
        draw_arrow(d, x1, cy, x2, cy, "1:N")

    # Step 종류 표시
    types = [("action", SUCCESS, 10), ("assert", AMBER, 48), ("manual", RED, 86)]
    for label, color, offset in types:
        x = 370 + offset
        d.add(Rect(x, 40, 34, 22, fillColor=color, strokeColor=None, rx=4, ry=4))
        d.add(String(x+17, 47, label, fontSize=7, fontName=FONT_NAME, fillColor=white, textAnchor="middle"))

    d.add(String(405, 28, "Step Types", fontSize=7, fontName=FONT_NAME, fillColor=GRAY, textAnchor="middle"))
    return d


# ── 멀티모듈 구조 ──
def module_diagram():
    d = Drawing(480, 190)

    bw = 190
    bh = 48

    # common (하단)
    draw_box(d, 50, 10, 380, bh, "common", "Entity(8) / Repository(8) / DTO / Model / IdGenerator", PURPLE)
    # management (좌상)
    draw_box(d, 20, 90, bw, bh, "script-management", "port 9109 | ScriptController", PRIMARY)
    # control (우상)
    draw_box(d, 270, 90, bw, bh, "script-control", "port 9119 | ExecutionController", CYAN)

    # 의존성 화살표 (아래로)
    draw_arrow_down(d, 115, 90, 10 + bh, "depends")
    draw_arrow_down(d, 365, 90, 10 + bh, "depends")

    # appium-tests (좌상 작게)
    draw_box(d, 20, 155, 120, 30, "appium-tests", None, GRAY)

    return d


# ── PDF 빌드 ──
def build_pdf():
    path = "/Users/kyusik/appium/docs/development-report.pdf"
    doc = SimpleDocTemplate(path, pagesize=A4,
        leftMargin=20*mm, rightMargin=20*mm, topMargin=20*mm, bottomMargin=20*mm)

    el = []

    # ── 표지 ──
    el.append(Spacer(1, 60))
    el.append(Paragraph("APP 테스트 자동화 서비스", title_style))
    el.append(Paragraph("개발 결과 보고서", subtitle_style))
    el.append(Spacer(1, 20))

    cover = [
        ["항목", "내용"],
        ["프로젝트", "APPIUM 기반 APP 테스트 자동화 서비스"],
        ["버전", "Phase 1~3 완료 (ver 1.4.1)"],
        ["작성일", datetime.date.today().strftime("%Y-%m-%d")],
        ["조직", "NICE정보통신 IT본부 디지털개발실"],
        ["기술 스택", "Kotlin 1.9.25 + Spring Boot 3.5.0 + PostgreSQL 16"],
    ]
    t = Table(cover, colWidths=[120, 300])
    t.setStyle(TableStyle([
        ("BACKGROUND", (0,0), (-1,0), PRIMARY), ("TEXTCOLOR", (0,0), (-1,0), white),
        ("FONTNAME", (0,0), (-1,-1), FONT_NAME), ("FONTSIZE", (0,0), (-1,-1), 10),
        ("GRID", (0,0), (-1,-1), 0.5, HexColor("#d1d5db")),
        ("BOTTOMPADDING", (0,0), (-1,-1), 8), ("TOPPADDING", (0,0), (-1,-1), 8),
        ("LEFTPADDING", (0,0), (-1,-1), 10),
        ("BACKGROUND", (0,1), (0,-1), HexColor("#eff6ff")),
        ("ROWBACKGROUNDS", (0,1), (-1,-1), [white, HexColor("#f8fafc")]),
    ]))
    el.append(t)
    el.append(PageBreak())

    # ── 목차 ──
    el.append(Paragraph("목차", h1))
    for item in [
        "1. 시스템 아키텍처",
        "2. 멀티모듈 구조",
        "3. 테스트 시나리오 계층 구조",
        "4. DB 스키마 (8개 테이블)",
        "5. API 엔드포인트",
        "6. 풀테스트 결과",
        "7. 구현 완료 항목 요약",
    ]:
        el.append(Paragraph(item, S("TOC", 11, 20, HexColor("#1e40af"))))
    el.append(PageBreak())

    # ── 1. 아키텍처 ──
    el.append(Paragraph("1. 시스템 아키텍처", h1))
    el.append(Paragraph(
        "PPT 기획서(ver 1.4)에 따라 스크립트 관리 서버(port 9109)와 스크립트 제어 서버(port 9119)를 분리하였습니다. "
        "두 서버는 common 모듈의 JPA Entity/Repository를 공유하며, 동일한 PostgreSQL DB에 접속합니다. "
        "Flyway 마이그레이션은 관리 서버에서만 실행됩니다.", body))
    el.append(Spacer(1, 10))
    el.append(arch_diagram())
    el.append(Spacer(1, 10))
    el.append(tbl(
        ["서버", "포트", "역할", "주요 컴포넌트"],
        [
            ["script-management", "9109", "스크립트 CRUD, 결과 조회, 웹 UI", "ScriptController, ResultController"],
            ["script-control", "9119", "테스트 실행/중지, 기기 관리", "ExecutionController, DeviceController"],
            ["common", "-", "공유 라이브러리 모듈", "Entity(8), Repository(8), IdGenerator"],
        ], [100, 40, 160, 170]))
    el.append(PageBreak())

    # ── 2. 멀티모듈 ──
    el.append(Paragraph("2. 멀티모듈 구조", h1))
    el.append(Paragraph(
        "Gradle 멀티모듈로 구성하였습니다. common은 라이브러리(jar) 모듈이고, "
        "script-management와 script-control은 각각 독립 Spring Boot 애플리케이션입니다.", body))
    el.append(Spacer(1, 10))
    el.append(module_diagram())
    el.append(Spacer(1, 10))
    el.append(tbl(
        ["모듈", "유형", "주요 파일", "의존성"],
        [
            ["common", "jar (라이브러리)", "Entity 8개, Repository 8개, DTO, IdGenerator, ScriptQueryService", "spring-data-jpa, postgresql"],
            ["script-management", "Spring Boot App", "ManagementApplication, ScriptService, ScriptController", "common, flyway"],
            ["script-control", "Spring Boot App", "ControlApplication, ExecutionService, AppiumService", "common"],
            ["appium-tests", "테스트 모듈", "E2E 테스트 (BaseTest, Page Objects)", "appium-java-client"],
        ], [95, 80, 190, 105]))
    el.append(Spacer(1, 10))
    el.append(Paragraph("디렉토리 구조:", h3))
    for line in [
        "appium/",
        "  common/src/main/kotlin/.../common/{entity,repository,model,dto,util,service}/",
        "  script-management/src/main/kotlin/.../management/{config,controller,service}/",
        "  script-control/src/main/kotlin/.../control/{config,controller,service}/",
        "  appium-tests/src/test/kotlin/.../e2e/{base,pages,tests}/",
        "  scripts/{start-management.sh, start-control.sh, start-all.sh}",
    ]:
        el.append(Paragraph(line, code))
    el.append(PageBreak())

    # ── 3. 테스트 계층 ──
    el.append(Paragraph("3. 테스트 시나리오 계층 구조", h1))
    el.append(Paragraph(
        "PPT Slide 7에 정의된 Suite > Scenario > Job > Step 4단계 계층을 구현하였습니다. "
        "Step은 action(앱 조작), assert(검증), manual(수동 대기) 3종을 지원합니다.", body))
    el.append(Spacer(1, 10))
    el.append(hierarchy_diagram())
    el.append(Spacer(1, 10))
    el.append(tbl(
        ["Step 종류", "설명", "예시"],
        [
            ["action", "앱에 대한 실행 동작 (TAP, SEND_KEYS, SWIPE, WAIT 등)", "버튼 탭, 텍스트 입력, 스와이프"],
            ["assert", "예상 결과 검증 (ELEMENT_EXISTS, ELEMENT_TEXT 등)", "요소 존재 확인, 텍스트 일치"],
            ["manual", "사용자 수동 개입 대기", "카드 리딩 대기 (타임아웃 300초)"],
        ], [70, 250, 150]))
    el.append(Spacer(1, 10))
    el.append(Paragraph("ID 채번 규칙 (PostgreSQL 시퀀스 기반):", h3))
    el.append(tbl(
        ["대상", "접두어", "시퀀스", "예시"],
        [
            ["Suite", "SU", "SEQ_SU", "SU000001, SU000002, ..."],
            ["Scenario", "SC", "SEQ_SC", "SC000001"],
            ["Job", "JB", "SEQ_JB", "JB000001"],
            ["Step", "ST", "SEQ_ST", "ST000001"],
            ["Result", "RS", "SEQ_RESULT", "RS000001"],
            ["Device", "DV", "SEQ_DEVICE", "DV000001"],
        ], [80, 60, 100, 130]))
    el.append(PageBreak())

    # ── 4. DB 스키마 ──
    el.append(Paragraph("4. DB 스키마 (8개 테이블)", h1))
    el.append(Paragraph(
        "Flyway V1__init_schema.sql로 자동 생성. CASCADE DELETE 적용. 인덱스 9개 포함.", body))

    schemas = [
        ("AT_SU_INFO (Suite 원장)", [
            ["SU_ID", "VARCHAR(20)", "PK", "SU000001 형식"],
            ["SU_NAME", "VARCHAR(255)", "NOT NULL", "Suite 명"],
            ["DESCRIPTION", "TEXT", "", "설명"],
            ["APP_PACKAGE", "VARCHAR(255)", "", "Android 패키지명"],
            ["BUNDLE_ID", "VARCHAR(255)", "", "iOS Bundle ID"],
            ["PLATFORM", "VARCHAR(10)", "DEFAULT 'IOS'", "IOS / ANDROID"],
            ["CREATED_AT / UPDATED_AT", "TIMESTAMP", "", "생성/수정 일시"],
            ["CREATED_BY / UPDATED_BY", "VARCHAR(100)", "NOT NULL / NULL", "생성자/수정자 이메일"],
        ]),
        ("AT_SC_INFO (시나리오 원장)", [
            ["SC_ID", "VARCHAR(20)", "PK", "SC000001 형식"],
            ["SC_NAME", "VARCHAR(255)", "NOT NULL", "시나리오명"],
            ["SU_ID", "VARCHAR(20)", "FK CASCADE", "Suite 참조"],
            ["SORT_ORDER", "INT", "DEFAULT 0", "정렬순서"],
        ]),
        ("AT_JOB_INFO (Job 원장)", [
            ["JOB_ID", "VARCHAR(20)", "PK", "JB000001 형식"],
            ["JOB_NAME", "VARCHAR(255)", "NOT NULL", "Job명"],
            ["SC_ID", "VARCHAR(20)", "FK CASCADE", "Scenario 참조"],
        ]),
        ("AT_STEP (Step 원장)", [
            ["STEP_ID", "VARCHAR(20)", "PK", "ST000001 형식"],
            ["STEP_NAME", "VARCHAR(255)", "NOT NULL", "Step 명"],
            ["STEP_TYPE", "VARCHAR(20)", "NOT NULL", "action / assert / manual"],
            ["STEP_ACTION", "TEXT", "", "행동 (TAP, ELEMENT_EXISTS 등)"],
            ["STEP_TARGET", "VARCHAR(500)", "", "대상 요소/좌표"],
            ["STEP_VALUE", "VARCHAR(500)", "", "입력값/대기시간"],
            ["STEP_EXPECTED", "VARCHAR(500)", "", "기대값 (assert용)"],
            ["JOB_ID", "VARCHAR(20)", "FK CASCADE", "Job 참조"],
        ]),
        ("AT_TEST_RESULT (실행결과)", [
            ["RESULT_ID", "VARCHAR(20)", "PK", "RS000001 형식"],
            ["SU_ID / SC_ID / JOB_ID", "VARCHAR(20)", "FK", "Suite/Scenario/Job 참조"],
            ["RESULT_STATUS", "VARCHAR(20)", "NOT NULL", "RUNNING / S / F / ERROR / STOPPED"],
            ["LAST_STEP_ID", "VARCHAR(20)", "", "실패시 마지막 Step"],
            ["DEVICE_NAME", "VARCHAR(100)", "", "실행 기기명"],
            ["EXEC_DATE", "DATE", "", "실행일"],
            ["EXEC_START_TIME / EXEC_END_TIME", "TIMESTAMP", "", "시작/종료 시각"],
            ["EXECUTED_BY", "VARCHAR(100)", "NOT NULL", "실행자 이메일"],
        ]),
        ("AT_STEP_RESULT (Step 실행상세)", [
            ["STEP_RESULT_ID", "VARCHAR(20)", "PK", "Step 결과 ID"],
            ["RESULT_ID", "VARCHAR(20)", "FK CASCADE", "실행결과 참조"],
            ["STEP_STATUS", "VARCHAR(10)", "NOT NULL", "S / F / E"],
            ["DURATION_MS", "BIGINT", "", "소요시간(ms)"],
            ["SCREENSHOT_PATH", "VARCHAR(500)", "", "스크린샷 경로 (후속)"],
        ]),
        ("AT_DEVICE_INFO (기기 관리)", [
            ["DEVICE_ID", "VARCHAR(20)", "PK", "DV000001 형식"],
            ["DEVICE_NAME", "VARCHAR(100)", "NOT NULL", "기기명"],
            ["UDID", "VARCHAR(100)", "UNIQUE", "기기 고유 ID"],
            ["STATUS", "VARCHAR(20)", "DEFAULT", "AVAILABLE / IN_USE / OFFLINE"],
        ]),
        ("AT_EXEC_LOG (실행 로그)", [
            ["LOG_ID", "VARCHAR(36)", "PK", "UUID 기반"],
            ["RESULT_ID", "VARCHAR(20)", "FK CASCADE", "실행결과 참조"],
            ["LOG_LEVEL", "VARCHAR(10)", "", "INFO / WARN / ERROR"],
        ]),
    ]
    for name, rows in schemas:
        el.append(Paragraph(name, h3))
        el.append(tbl(["컬럼", "타입", "제약", "설명"], rows, [130, 80, 100, 160]))
        el.append(Spacer(1, 4))

    el.append(PageBreak())

    # ── 5. API ──
    el.append(Paragraph("5. API 엔드포인트", h1))
    el.append(Paragraph("스크립트 관리 서버 (port 9109)", h2))
    el.append(tbl(["Method", "Endpoint", "설명"], [
        ["GET", "/api/v1/scripts/suites", "Suite 목록 조회"],
        ["GET", "/api/v1/scripts/suites/{id}", "Suite 상세 (하위 계층 포함)"],
        ["POST", "/api/v1/scripts/suites", "Suite 생성 (createdBy 필수)"],
        ["PUT", "/api/v1/scripts/suites/{id}", "Suite 수정 (updatedBy 기록)"],
        ["DELETE", "/api/v1/scripts/suites/{id}", "Suite 삭제 (CASCADE)"],
        ["POST", ".../suites/{id}/scenarios", "Scenario 추가"],
        ["POST", ".../scenarios/{id}/jobs", "Job 추가"],
        ["POST", ".../jobs/{id}/steps", "Step 추가 (action/assert/manual)"],
        ["PUT", ".../steps/{id}", "Step 수정"],
        ["DELETE", ".../steps/{id}", "Step 삭제"],
        ["GET", "/api/v1/results", "실행결과 목록"],
        ["GET", "/api/v1/results/{id}", "실행결과 상세"],
        ["GET", "/api/health", "헬스체크"],
    ], [50, 210, 210]))

    el.append(Spacer(1, 10))
    el.append(Paragraph("스크립트 제어 서버 (port 9119)", h2))
    el.append(tbl(["Method", "Endpoint", "설명"], [
        ["POST", "/api/v1/execution/run", "테스트 실행 (executedBy 기록)"],
        ["POST", "/api/v1/execution/stop/{id}", "실행 중지"],
        ["GET", "/api/v1/execution/results", "실행결과 목록"],
        ["GET", "/api/v1/execution/results/{id}", "실행결과 상세"],
        ["GET", "/api/v1/execution/results/suite/{id}", "Suite별 실행결과"],
        ["GET", "/api/v1/device/simulators", "iOS 시뮬레이터 목록"],
        ["POST", "/api/v1/device/simulator/boot", "시뮬레이터 부팅"],
        ["POST", "/api/v1/device/simulator/install", "앱 설치"],
        ["POST", "/api/v1/device/simulator/launch", "앱 실행"],
        ["GET", "/api/health", "헬스체크"],
    ], [50, 210, 210]))
    el.append(PageBreak())

    # ── 6. 풀테스트 ──
    el.append(Paragraph("6. 풀테스트 결과", h1))
    el.append(Paragraph(
        "2026-03-27 실행. PostgreSQL DB 초기화(DROP SCHEMA CASCADE) 후 클린 상태에서 전체 테스트 수행. "
        "Flyway 마이그레이션 자동 적용 확인.", body))
    el.append(Spacer(1, 8))
    el.append(tbl(["#", "테스트 항목", "결과", "비고"], [
        ["1", "관리서버 Health Check (9109)", "PASS", 'server: script-management'],
        ["2", "제어서버 Health Check (9119)", "PASS", 'server: script-control'],
        ["3", "Flyway 마이그레이션 (8 테이블)", "PASS", "V1__init_schema.sql 자동 적용"],
        ["4", "Suite 생성 (SU000001)", "PASS", "createdBy: silver58@nicevan.co.kr"],
        ["5", "Suite 수정 (updatedBy)", "PASS", "updatedBy: admin@nicevan.co.kr"],
        ["6", "Suite 목록 조회", "PASS", "Total: 1"],
        ["7", "Suite 상세 조회", "PASS", "하위 Scenario/Job/Step 포함"],
        ["8", "Scenario 추가 (SC000001)", "PASS", "FK: SU000001"],
        ["9", "Job 추가 (JB000001)", "PASS", "FK: SC000001"],
        ["10", "Step 추가 - action (ST000001)", "PASS", "TAP / number1 off"],
        ["11", "Step 추가 - assert (ST000002)", "PASS", "ELEMENT_EXISTS / btn next"],
        ["12", "Step 추가 - manual (ST000003)", "PASS", "대기 30000ms"],
        ["13", "Step 수정 (updatedBy 기록)", "PASS", "target: number1 on"],
        ["14", "Step 삭제 (ST000003)", "PASS", "3 -> 2 steps"],
        ["15", "존재하지 않는 Suite 조회", "PASS", "HTTP 404"],
        ["16", "CASCADE DELETE", "PASS", "Suite 삭제 시 하위 전체 삭제"],
        ["17", "DB 정합성 (FK, 인덱스 9개)", "PASS", "psql \\dt \\di 확인"],
        ["18", "시퀀스 연속성", "PASS", "SEQ_ST=3 (3개 생성 확인)"],
        ["19", "두 서버 동시 실행", "PASS", "9109 + 9119 독립 동작"],
    ], [25, 175, 38, 232]))
    el.append(PageBreak())

    # ── 7. 요약 ──
    el.append(Paragraph("7. 구현 완료 항목 요약", h1))
    el.append(tbl(["Phase", "항목", "상태", "주요 내용"], [
        ["1", "PostgreSQL DB 연동", "완료", "HikariCP (max:25, min:10, timeout:5s)"],
        ["1", "DB 스키마 (8 테이블)", "완료", "Flyway V1 마이그레이션 + 시퀀스 6 + 인덱스 9"],
        ["1", "JPA 엔티티 8개", "완료", "Suite ~ ExecLog, CASCADE 관계 설정"],
        ["1", "Repository 8개", "완료", "Spring Data JPA + 커스텀 정렬 쿼리"],
        ["1", "포맷 ID 생성", "완료", "SU000001 형식, PostgreSQL 시퀀스 기반"],
        ["1", "ScriptService DB 연동", "완료", "ConcurrentHashMap -> JPA Repository"],
        ["1", "ExecutionService DB 연동", "완료", "AT_TEST_RESULT + AT_STEP_RESULT 저장"],
        ["2", "사용자 추적 (createdBy/updatedBy)", "완료", "모든 CRUD API에 생성자/수정자 필드"],
        ["3", "서버 분리 (9109/9119)", "완료", "management + control + common 모듈"],
        ["3", "멀티모듈 Gradle", "완료", "settings.gradle.kts 4개 모듈"],
        ["3", "실행 스크립트", "완료", "start-management.sh, start-control.sh, start-all.sh"],
    ], [40, 150, 40, 240]))

    el.append(Spacer(1, 15))
    el.append(Paragraph("후속 개발 예정 (Phase 4~6)", h2))
    el.append(tbl(["Phase", "항목", "우선순위", "설명"], [
        ["4", "Manual Step 구현", "중간", "WAITING_MANUAL + 타임아웃 + 완료 API"],
        ["5", "Android 지원", "중간", "UiAutomator2 + 플랫폼별 요소 탐색"],
        ["6", "기기 관리 API", "높음", "AT_DEVICE_INFO CRUD + 상태 관리"],
        ["6", "스크린샷 캡처", "높음", "Step 실패 시 자동 캡처"],
        ["6", "실행 통계 대시보드", "중간", "일별/주별 성공률 추이"],
        ["6", "스크립트 복제", "중간", "Suite/Scenario deep copy"],
    ], [40, 120, 60, 250]))

    el.append(PageBreak())

    # ── 8. 기획서 대비 구현 현황 ──
    el.append(Paragraph("8. PPT 기획서(ver 1.4) 대비 구현 현황", h1))
    el.append(Paragraph(
        "PPT 기획서 14장과 DB 스키마 문서의 모든 요구사항을 항목별로 대조하여 구현 상태를 정리하였습니다.", body))
    el.append(Spacer(1, 8))

    el.append(Paragraph("8-1. 기획서 요구사항별 구현 상태", h2))
    el.append(tbl(
        ["Slide", "기획 요구사항", "구현 상태", "상세"],
        [
            ["4", "스크립트 관리서버 1ea", "완료", "script-management (port 9109)"],
            ["4", "테스트 제어서버 1ea", "완료", "script-control (port 9119)"],
            ["4", "테스트 AP (사용자PC) win/mac", "부분", "Mac Appium 연동 완료. Windows 미구현"],
            ["4", "스크립트 구성 3개 APP", "부분", "AppPOS 1개 샘플만. 나머지 2개 미작성"],
            ["7", "Suite > Scenario > Job > Step", "완료", "4단계 계층 CRUD API + 웹 UI"],
            ["7", "Step: action / assert / manual", "부분", "action/assert 동작. manual은 DB만 (실행로직 Phase 4)"],
            ["8", "One Source: Android + iOS", "미완료", "iOS만 지원. Android(UiAutomator2) Phase 5 예정"],
            ["9", "통합 DB", "완료", "PostgreSQL 16 + 8 테이블 + Flyway"],
            ["10", "스크립트 관리 웹", "완료", "대시보드, Suite CRUD, Step 편집 UI"],
            ["10", "테스트결과 확인 웹", "완료", "결과 목록/상세 API + UI"],
            ["10", "할당된 테스트 확인", "미완료", "AP별 테스트 할당/조회 기능 없음"],
            ["10", "테스트결과 전송 (json)", "부분", "DB 저장 완료. AP→서버 전송 프로토콜 미확정"],
            ["10", "APPIUM AP 연동", "완료", "REST API + JSON, Appium W3C WebDriver"],
            ["12-13", "운영/개발 서버 배포", "미완료", "로컬 개발환경만. 운영서버 배포 미진행"],
            ["12-13", "2중화 (wa01 + wa02)", "미완료", "단일 인스턴스"],
            ["12-13", "집계서버 (9091/9094)", "미완료", "집계 기능 미구현"],
            ["14", "Apache + Tomcat (AJP)", "미완료", "내장 Tomcat 사용. Apache 앞단 미구성"],
            ["14", "HikariCP 설정값", "완료", "max:25, min:10, timeout:5s 적용"],
        ],
        [30, 145, 38, 257]))

    el.append(Spacer(1, 10))
    el.append(Paragraph("8-2. 구현 현황 요약", h2))
    el.append(tbl(
        ["구분", "건수", "항목"],
        [
            ["완료", "8건", "관리서버, 제어서버, 4단계 계층, 통합 DB, 웹 UI, 결과확인, Appium 연동, HikariCP"],
            ["부분 완료", "4건", "AP 연동(Mac만), manual step(타입만), 결과전송(DB만), 스크립트(1개 앱)"],
            ["미완료", "6건", "Android, 테스트 할당, 운영서버 배포, 2중화, 집계서버, Apache 앞단"],
        ],
        [60, 40, 370]))

    el.append(Spacer(1, 10))
    el.append(Paragraph("8-3. 기획서에 없었으나 추가 보강한 사항 (16건)", h2))
    el.append(Paragraph(
        "PPT 기획서를 분석한 결과 운영에 필요하지만 누락된 항목 16건을 도출하여 보강하였습니다. "
        "이 중 8건은 이미 구현 완료, 8건은 후속 Phase에서 구현 예정입니다.", body))
    el.append(Spacer(1, 6))
    el.append(tbl(
        ["#", "보강 항목", "분류", "상태", "설명"],
        [
            ["1", "AT_STEP_RESULT 테이블", "DB", "구현완료", "Step별 성공/실패, 소요시간, 에러메시지 기록"],
            ["2", "AT_DEVICE_INFO 테이블", "DB", "구현완료", "기기 목록 관리, UDID, 상태(AVAILABLE/IN_USE)"],
            ["3", "AT_EXEC_LOG 테이블", "DB", "구현완료", "Appium 세션 로그, 디버깅용"],
            ["4", "UPDATED_AT / UPDATED_BY", "DB", "구현완료", "전 원장 테이블에 수정 추적 컬럼"],
            ["5", "STEP_EXPECTED 컬럼", "DB", "구현완료", "assert step의 기대값 저장"],
            ["6", "CASCADE DELETE 정책", "DB", "구현완료", "Suite 삭제 시 하위 전체 자동 정리"],
            ["7", "인덱스 9개", "DB", "구현완료", "FK 컬럼 조회 성능 최적화"],
            ["8", "포맷 ID (SU000001)", "DB", "구현완료", "PostgreSQL 시퀀스 기반 자동 채번"],
            ["9", "Manual Step 동작방식", "설계", "Phase 4", "WAITING_MANUAL + 타임아웃 300초 + 완료 API"],
            ["10", "AP-서버 통신 프로토콜", "설계", "Phase 4", "REST + SSE 실시간 진행상황 전달"],
            ["11", "기기 관리 API", "기능", "Phase 6", "AT_DEVICE_INFO CRUD + 상태 관리"],
            ["12", "스크린샷 캡처", "기능", "Phase 6", "Step 실패 시 Appium 자동 캡처"],
            ["13", "실행 통계 대시보드", "기능", "Phase 6", "일별/주별 성공률 추이 차트"],
            ["14", "스크립트 복제", "기능", "Phase 6", "Suite/Scenario deep copy"],
            ["15", "Step 템플릿", "기능", "Phase 6", "반복 패턴 저장/재사용"],
            ["16", "결과 내보내기", "기능", "Phase 6", "Excel/PDF 내보내기"],
        ],
        [18, 115, 28, 48, 261]))

    el.append(Spacer(1, 10))
    el.append(Paragraph("8-4. 다음 단계 우선순위", h2))
    el.append(tbl(
        ["우선순위", "항목", "근거"],
        [
            ["1", "Android 지원 (Slide 8 One Source)", "기획서 핵심 요구사항. UiAutomator2 + 플랫폼별 요소 탐색"],
            ["2", "Manual Step 실행 로직 (Slide 7)", "카드 리딩 대기 등 실제 테스트에 필수"],
            ["3", "테스트 할당 기능 (Slide 10)", "AP가 자신에게 할당된 테스트 조회 API"],
            ["4", "나머지 2개 APP 스크립트 (Slide 4)", "3개 APP 각각 시나리오 구성"],
            ["5", "운영 서버 배포 (Slide 12-13)", "Apache + WAS 구성, L4 설정, 2중화"],
            ["6", "집계 서버 (Slide 12-13)", "9091/9094 포트 집계 기능"],
        ],
        [55, 175, 240]))

    doc.build(el)
    print(f"PDF: {path}")
    print(f"Size: {os.path.getsize(path)/1024:.0f} KB")


if __name__ == "__main__":
    build_pdf()
