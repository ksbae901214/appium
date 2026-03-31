#!/usr/bin/env python3
"""원본 PPT 템플릿 기반으로 개발 결과 보고서 PPTX 생성"""

from pptx import Presentation
from pptx.util import Inches, Pt, Emu, Cm
from pptx.enum.text import PP_ALIGN, MSO_ANCHOR
from pptx.dml.color import RGBColor
from pptx.enum.shapes import MSO_SHAPE
import copy
import datetime
import os

TEMPLATE = "/Users/kyusik/Downloads/00.APP테스트자동화 서비스 프로젝트_ver1.4_260327.pptx"
OUTPUT = "/Users/kyusik/appium/docs/development-report.pptx"

# 색상
NAVY = RGBColor(0x1E, 0x29, 0x3B)
BLUE = RGBColor(0x25, 0x63, 0xEB)
CYAN = RGBColor(0x08, 0x91, 0xB2)
GREEN = RGBColor(0x05, 0x96, 0x69)
PURPLE = RGBColor(0x7C, 0x3A, 0xED)
RED = RGBColor(0xDC, 0x26, 0x26)
AMBER = RGBColor(0xD9, 0x77, 0x06)
GRAY = RGBColor(0x64, 0x74, 0x8B)
DARK = RGBColor(0x1F, 0x29, 0x37)
WHITE = RGBColor(0xFF, 0xFF, 0xFF)
LIGHT_BLUE = RGBColor(0x41, 0x71, 0x9C)


def set_font(run, size=16, bold=False, color=None, name=None):
    run.font.size = Pt(size)
    run.font.bold = bold
    if color:
        run.font.color.rgb = color
    if name:
        run.font.name = name


def add_text(tf, text, size=16, bold=False, color=None, align=PP_ALIGN.LEFT, space_after=Pt(4)):
    p = tf.add_paragraph()
    p.alignment = align
    p.space_after = space_after
    run = p.add_run()
    run.text = text
    set_font(run, size, bold, color)
    return p


def add_bullet(tf, text, size=14, color=DARK, level=0, bold=False):
    p = tf.add_paragraph()
    p.level = level
    p.space_after = Pt(4)
    run = p.add_run()
    run.text = text
    set_font(run, size, bold, color)
    return p


def add_table(slide, left, top, width, height, headers, rows, col_widths=None):
    """테이블 추가"""
    n_rows = len(rows) + 1
    n_cols = len(headers)
    table_shape = slide.shapes.add_table(n_rows, n_cols, left, top, width, height)
    table = table_shape.table

    if col_widths:
        for i, w in enumerate(col_widths):
            table.columns[i].width = w

    # 헤더
    for i, h in enumerate(headers):
        cell = table.cell(0, i)
        cell.text = h
        cell.fill.solid()
        cell.fill.fore_color.rgb = BLUE
        for p in cell.text_frame.paragraphs:
            p.alignment = PP_ALIGN.CENTER
            for r in p.runs:
                set_font(r, 11, True, WHITE)

    # 데이터
    for ri, row in enumerate(rows):
        for ci, val in enumerate(row):
            cell = table.cell(ri + 1, ci)
            cell.text = str(val)
            for p in cell.text_frame.paragraphs:
                for r in p.runs:
                    set_font(r, 10, False, DARK)

    return table_shape


def add_rounded_box(slide, left, top, width, height, text, sub=None, fill_color=BLUE, text_color=WHITE):
    """둥근 사각형 박스 추가"""
    shape = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, left, top, width, height)
    shape.fill.solid()
    shape.fill.fore_color.rgb = fill_color
    shape.line.fill.background()

    tf = shape.text_frame
    tf.word_wrap = True
    tf.paragraphs[0].alignment = PP_ALIGN.CENTER

    run = tf.paragraphs[0].add_run()
    run.text = text
    set_font(run, 12, True, text_color)

    if sub:
        p = tf.add_paragraph()
        p.alignment = PP_ALIGN.CENTER
        r = p.add_run()
        r.text = sub
        set_font(r, 9, False, RGBColor(0xC7, 0xD2, 0xFE))

    return shape


def add_connector(slide, x1, y1, x2, y2, label=None):
    """화살표 커넥터"""
    connector = slide.shapes.add_connector(1, x1, y1, x2, y2)  # 1 = straight
    connector.line.color.rgb = GRAY
    connector.line.width = Pt(1.5)

    # 화살표 끝
    from pptx.oxml.ns import qn
    ln = connector._element.find(qn('a:ln'))
    if ln is None:
        from lxml import etree
        ln = etree.SubElement(connector._element.find(qn('p:spPr')), qn('a:ln'))
    tail = ln.makeelement(qn('a:tailEnd'), {'type': 'triangle', 'w': 'med', 'len': 'med'})
    ln.append(tail)

    if label:
        # 라벨은 텍스트박스로
        mx = (x1 + x2) // 2
        my = (y1 + y2) // 2
        tb = slide.shapes.add_textbox(mx - Cm(1), my - Cm(0.5), Cm(2), Cm(1))
        tf = tb.text_frame
        p = tf.paragraphs[0]
        p.alignment = PP_ALIGN.CENTER
        r = p.add_run()
        r.text = label
        set_font(r, 8, False, GRAY)


def build_pptx():
    prs = Presentation(TEMPLATE)

    # 기존 슬라이드 모두 삭제 (XML 직접 조작)
    from lxml import etree
    sldIdLst = prs.slides._sldIdLst
    for sldId in list(sldIdLst):
        rId = sldId.get('{http://schemas.openxmlformats.org/officeDocument/2006/relationships}id')
        if rId:
            try:
                prs.part.drop_rel(rId)
            except KeyError:
                pass
        sldIdLst.remove(sldId)

    layout_cover = prs.slide_layouts[0]    # 표지 NAVY
    layout_body = prs.slide_layouts[2]     # 본문 WHITE
    layout_section = prs.slide_layouts[3]  # 간지 GRAY
    layout_end = prs.slide_layouts[5]      # 마지막 NAVY

    # ──────────────────────────────────────────
    # 슬라이드 1: 표지
    # ──────────────────────────────────────────
    slide = prs.slides.add_slide(layout_cover)
    for ph in slide.placeholders:
        if ph.placeholder_format.idx == 0:  # 제목
            ph.text = "개발 결과 보고서"
        elif ph.placeholder_format.idx == 1:  # 부제목
            ph.text = "APP 테스트 자동화 서비스 - Phase 1~3 구현 완료"

    tb = slide.shapes.add_textbox(Cm(22), Cm(15.5), Cm(10), Cm(2))
    tf = tb.text_frame
    add_text(tf, "NICE정보통신 IT본부", 14, False, WHITE)
    add_text(tf, "디지털개발실", 14, False, WHITE)

    tb2 = slide.shapes.add_textbox(Cm(0.7), Cm(0.7), Cm(4), Cm(1))
    tf2 = tb2.text_frame
    add_text(tf2, f"Ver 1.4.1 | {datetime.date.today().strftime('%Y-%m-%d')}", 11, False, WHITE)

    # ──────────────────────────────────────────
    # 슬라이드 2: 목차
    # ──────────────────────────────────────────
    slide = prs.slides.add_slide(layout_body)
    for ph in slide.placeholders:
        if ph.placeholder_format.idx == 0:
            ph.text = "목차"
        elif "텍스트 개체" in ph.name:
            ph.text = "개발 결과 보고서 구성"

    tb = slide.shapes.add_textbox(Cm(1.5), Cm(4), Cm(20), Cm(12))
    tf = tb.text_frame
    tf.word_wrap = True
    items = [
        "1.  시스템 아키텍처",
        "2.  멀티모듈 구조",
        "3.  테스트 시나리오 계층 구조",
        "4.  DB 스키마 (8개 테이블)",
        "5.  API 엔드포인트",
        "6.  풀테스트 결과 (19/19 PASS)",
        "7.  구현 완료 항목 요약",
    ]
    for item in items:
        add_text(tf, item, 18, False, DARK, space_after=Pt(16))

    # ──────────────────────────────────────────
    # 슬라이드 3: 시스템 아키텍처
    # ──────────────────────────────────────────
    slide = prs.slides.add_slide(layout_body)
    for ph in slide.placeholders:
        if ph.placeholder_format.idx == 0:
            ph.text = "시스템 아키텍처"
        elif "텍스트 개체" in ph.name:
            ph.text = "아키텍처 다이어그램"

    # 박스들
    bw, bh = Cm(6), Cm(2.5)

    # Web Browser
    add_rounded_box(slide, Cm(13), Cm(3.5), bw, bh, "Web Browser", None, RGBColor(0x63, 0x66, 0xF1))

    # Script Management
    add_rounded_box(slide, Cm(3), Cm(8), Cm(8), Cm(3), "Script Management", "port 9109 | 스크립트 관리", BLUE)

    # Script Control
    add_rounded_box(slide, Cm(21), Cm(8), Cm(8), Cm(3), "Script Control", "port 9119 | 스크립트 제어", CYAN)

    # PostgreSQL
    add_rounded_box(slide, Cm(10), Cm(14), Cm(7), Cm(2.5), "PostgreSQL", "appium_test DB", GREEN)

    # Appium AP
    add_rounded_box(slide, Cm(22), Cm(14), Cm(7), Cm(2.5), "Appium AP", "(User PC)", RED)

    # 화살표
    add_connector(slide, Cm(14.5), Cm(6), Cm(7), Cm(8), "HTTP")
    add_connector(slide, Cm(17.5), Cm(6), Cm(25), Cm(8), "HTTP")
    add_connector(slide, Cm(7), Cm(11), Cm(12), Cm(14), "JPA")
    add_connector(slide, Cm(25), Cm(11), Cm(15.5), Cm(14), "JPA")
    add_connector(slide, Cm(27), Cm(11), Cm(25.5), Cm(14), "W3C")

    # ──────────────────────────────────────────
    # 슬라이드 4: 서버 역할표
    # ──────────────────────────────────────────
    slide = prs.slides.add_slide(layout_body)
    for ph in slide.placeholders:
        if ph.placeholder_format.idx == 0:
            ph.text = "서버 구성 상세"
        elif "텍스트 개체" in ph.name:
            ph.text = "서버별 역할 및 주요 컴포넌트"

    add_table(slide, Cm(1.5), Cm(4), Cm(29), Cm(5),
        ["서버", "포트", "역할", "주요 컴포넌트"],
        [
            ["script-management", "9109", "스크립트 CRUD, 결과 조회, 웹 UI (대시보드)", "ScriptController, ResultController, ScriptService"],
            ["script-control", "9119", "테스트 실행/중지, 기기 관리, Appium 제어", "ExecutionController, DeviceController, AppiumService"],
            ["common", "- (라이브러리)", "공유 모듈: 엔티티, 리포지토리, DTO, 유틸", "Entity(8), Repository(8), IdGenerator, ScriptQueryService"],
        ],
        [Cm(5.5), Cm(3.5), Cm(10), Cm(10)])

    # HikariCP 설정
    tb = slide.shapes.add_textbox(Cm(1.5), Cm(10), Cm(29), Cm(7))
    tf = tb.text_frame
    tf.word_wrap = True
    add_text(tf, "WAS / DB 풀 설정 (PPT 스펙 준수)", 14, True, BLUE)
    for item in [
        "DB maximum-pool-size: 25  |  minimum-idle: 10  |  connection-timeout: 5초",
        "Flyway 마이그레이션: 관리서버(9109)에서만 실행, 제어서버(9119)는 flyway.enabled=false",
        "JPA: hibernate.ddl-auto=validate (Flyway가 스키마 관리, Hibernate는 검증만)",
        "DB 사용자/비밀번호: 환경변수 관리 (DB_USERNAME, DB_PASSWORD) - 하드코딩 금지",
    ]:
        add_bullet(tf, item, 12, DARK)

    # ──────────────────────────────────────────
    # 슬라이드 5: 멀티모듈 구조
    # ──────────────────────────────────────────
    slide = prs.slides.add_slide(layout_body)
    for ph in slide.placeholders:
        if ph.placeholder_format.idx == 0:
            ph.text = "멀티모듈 구조"
        elif "텍스트 개체" in ph.name:
            ph.text = "Gradle 멀티모듈 프로젝트 구성"

    # 모듈 박스
    add_rounded_box(slide, Cm(1.5), Cm(4), Cm(9), Cm(2.5), "script-management", "port 9109", BLUE)
    add_rounded_box(slide, Cm(12), Cm(4), Cm(9), Cm(2.5), "script-control", "port 9119", CYAN)
    add_rounded_box(slide, Cm(22.5), Cm(4), Cm(7), Cm(2.5), "appium-tests", "E2E 테스트", GRAY)
    add_rounded_box(slide, Cm(3), Cm(9), Cm(16), Cm(2.5), "common", "Entity(8) | Repository(8) | DTO | Model | IdGenerator | ScriptQueryService", PURPLE)

    # 의존성 화살표
    add_connector(slide, Cm(6), Cm(6.5), Cm(9), Cm(9), "depends")
    add_connector(slide, Cm(16.5), Cm(6.5), Cm(13), Cm(9), "depends")

    # 모듈 상세 테이블
    add_table(slide, Cm(1.5), Cm(13), Cm(29), Cm(4.5),
        ["모듈", "유형", "주요 파일", "의존성"],
        [
            ["common", "jar (라이브러리)", "Entity 8개, Repository 8개, DTO, IdGenerator", "spring-data-jpa, postgresql"],
            ["script-management", "Spring Boot App", "ManagementApplication, ScriptService", "common, flyway-core"],
            ["script-control", "Spring Boot App", "ControlApplication, ExecutionService, AppiumService", "common"],
        ],
        [Cm(5), Cm(4.5), Cm(11), Cm(8.5)])

    # ──────────────────────────────────────────
    # 슬라이드 6: 테스트 계층 구조
    # ──────────────────────────────────────────
    slide = prs.slides.add_slide(layout_body)
    for ph in slide.placeholders:
        if ph.placeholder_format.idx == 0:
            ph.text = "테스트 시나리오 구성"
        elif "텍스트 개체" in ph.name:
            ph.text = "Suite > Scenario > Job > Step 4단계 계층"

    # 계층 박스
    boxes = [
        (Cm(1), Cm(4), "Test Suite", "SU000001", BLUE),
        (Cm(9), Cm(4), "Scenario", "SC000001", PURPLE),
        (Cm(17), Cm(4), "Job", "JB000001", CYAN),
        (Cm(25), Cm(4), "Step", "ST000001", GREEN),
    ]
    for x, y, label, sid, color in boxes:
        add_rounded_box(slide, x, y, Cm(6.5), Cm(2.5), label, sid, color)

    # 1:N 화살표
    for i in range(3):
        x1 = boxes[i][0] + Cm(6.5)
        x2 = boxes[i+1][0]
        cy = Cm(5.25)
        add_connector(slide, x1, cy, x2, cy, "1:N")

    # Step 종류 박스
    step_types = [
        (Cm(25), Cm(8), "action", "앱 조작 (TAP, SWIPE, WAIT 등)", GREEN),
        (Cm(25), Cm(10.2), "assert", "결과 검증 (ELEMENT_EXISTS 등)", AMBER),
        (Cm(25), Cm(12.4), "manual", "수동 대기 (카드 리딩 등)", RED),
    ]
    for x, y, label, desc, color in step_types:
        add_rounded_box(slide, x, y, Cm(7), Cm(1.8), label, desc, color)

    # ID 채번 테이블
    add_table(slide, Cm(1), Cm(8), Cm(22), Cm(6),
        ["대상", "접두어", "시퀀스", "예시"],
        [
            ["Suite", "SU", "SEQ_SU", "SU000001, SU000002, ..."],
            ["Scenario", "SC", "SEQ_SC", "SC000001"],
            ["Job", "JB", "SEQ_JB", "JB000001"],
            ["Step", "ST", "SEQ_ST", "ST000001"],
            ["Result", "RS", "SEQ_RESULT", "RS000001"],
            ["Device", "DV", "SEQ_DEVICE", "DV000001"],
        ],
        [Cm(4), Cm(3), Cm(5), Cm(10)])

    # ──────────────────────────────────────────
    # 슬라이드 7~8: DB 스키마
    # ──────────────────────────────────────────
    slide = prs.slides.add_slide(layout_body)
    for ph in slide.placeholders:
        if ph.placeholder_format.idx == 0:
            ph.text = "DB 스키마 (1/2)"
        elif "텍스트 개체" in ph.name:
            ph.text = "원장 테이블 - Flyway V1__init_schema.sql"

    add_table(slide, Cm(1), Cm(3.5), Cm(30), Cm(4),
        ["테이블", "PK", "주요 컬럼", "FK", "비고"],
        [
            ["AT_SU_INFO", "SU_ID", "SU_NAME, PLATFORM, BUNDLE_ID, APP_PACKAGE", "-", "Suite 원장"],
            ["AT_SC_INFO", "SC_ID", "SC_NAME, PLATFORM, SORT_ORDER", "SU_ID CASCADE", "시나리오 원장"],
            ["AT_JOB_INFO", "JOB_ID", "JOB_NAME, SORT_ORDER", "SC_ID CASCADE", "Job 원장"],
            ["AT_STEP", "STEP_ID", "STEP_NAME, STEP_TYPE, STEP_TARGET, STEP_VALUE", "JOB_ID CASCADE", "Step 원장"],
        ],
        [Cm(4.5), Cm(3), Cm(11), Cm(5), Cm(6.5)])

    add_table(slide, Cm(1), Cm(9), Cm(30), Cm(4),
        ["테이블", "PK", "주요 컬럼", "FK", "비고"],
        [
            ["AT_TEST_RESULT", "RESULT_ID", "RESULT_STATUS, EXECUTED_BY, EXEC_DATE", "SU_ID, SC_ID", "실행결과"],
            ["AT_STEP_RESULT", "STEP_RESULT_ID", "STEP_STATUS, DURATION_MS, ERROR_MESSAGE", "RESULT_ID CASCADE", "Step 실행상세"],
            ["AT_DEVICE_INFO", "DEVICE_ID", "DEVICE_NAME, UDID(UNIQUE), STATUS", "-", "기기 관리"],
            ["AT_EXEC_LOG", "LOG_ID", "LOG_LEVEL, LOG_MESSAGE", "RESULT_ID CASCADE", "실행 로그"],
        ],
        [Cm(4.5), Cm(3.5), Cm(10.5), Cm(5), Cm(6.5)])

    # 공통 컬럼
    tb = slide.shapes.add_textbox(Cm(1), Cm(14.5), Cm(30), Cm(3))
    tf = tb.text_frame
    tf.word_wrap = True
    add_text(tf, "공통 사항", 13, True, BLUE)
    for item in [
        "모든 원장 테이블: CREATED_AT, UPDATED_AT, CREATED_BY, UPDATED_BY 포함",
        "인덱스 9개: IDX_SC_SU_ID, IDX_JOB_SC_ID, IDX_STEP_JOB_ID, IDX_RESULT_SU_ID, IDX_RESULT_SC_ID 등",
        "시퀀스 6개: SEQ_SU, SEQ_SC, SEQ_JB, SEQ_ST, SEQ_RESULT, SEQ_DEVICE",
    ]:
        add_bullet(tf, item, 11, DARK)

    # ──────────────────────────────────────────
    # 슬라이드 9: API 엔드포인트 (관리서버)
    # ──────────────────────────────────────────
    slide = prs.slides.add_slide(layout_body)
    for ph in slide.placeholders:
        if ph.placeholder_format.idx == 0:
            ph.text = "API 엔드포인트 (1/2)"
        elif "텍스트 개체" in ph.name:
            ph.text = "스크립트 관리 서버 - port 9109"

    add_table(slide, Cm(1), Cm(3.5), Cm(30), Cm(13),
        ["Method", "Endpoint", "설명"],
        [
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
            ["GET", "/api/health", "헬스체크 (server: script-management)"],
        ],
        [Cm(3), Cm(13), Cm(14)])

    # ──────────────────────────────────────────
    # 슬라이드 10: API 엔드포인트 (제어서버)
    # ──────────────────────────────────────────
    slide = prs.slides.add_slide(layout_body)
    for ph in slide.placeholders:
        if ph.placeholder_format.idx == 0:
            ph.text = "API 엔드포인트 (2/2)"
        elif "텍스트 개체" in ph.name:
            ph.text = "스크립트 제어 서버 - port 9119"

    add_table(slide, Cm(1), Cm(3.5), Cm(30), Cm(10),
        ["Method", "Endpoint", "설명"],
        [
            ["POST", "/api/v1/execution/run", "테스트 실행 시작 (executedBy 기록)"],
            ["POST", "/api/v1/execution/stop/{id}", "실행 중지"],
            ["GET", "/api/v1/execution/results", "실행결과 목록"],
            ["GET", "/api/v1/execution/results/{id}", "실행결과 상세"],
            ["GET", "/api/v1/execution/results/suite/{id}", "Suite별 실행결과"],
            ["GET", "/api/v1/device/simulators", "iOS 시뮬레이터 목록"],
            ["POST", "/api/v1/device/simulator/boot", "시뮬레이터 부팅"],
            ["POST", "/api/v1/device/simulator/install", "앱 설치"],
            ["POST", "/api/v1/device/simulator/launch", "앱 실행"],
            ["GET", "/api/health", "헬스체크 (server: script-control)"],
        ],
        [Cm(3), Cm(13), Cm(14)])

    # ──────────────────────────────────────────
    # 슬라이드 11: 풀테스트 결과
    # ──────────────────────────────────────────
    slide = prs.slides.add_slide(layout_body)
    for ph in slide.placeholders:
        if ph.placeholder_format.idx == 0:
            ph.text = "풀테스트 결과"
        elif "텍스트 개체" in ph.name:
            ph.text = "2026-03-27 실행 | 19/19 PASS"

    add_table(slide, Cm(1), Cm(3.5), Cm(30), Cm(13.5),
        ["#", "테스트 항목", "결과", "비고"],
        [
            ["1", "관리서버 Health Check (9109)", "PASS", "server: script-management"],
            ["2", "제어서버 Health Check (9119)", "PASS", "server: script-control"],
            ["3", "Flyway 마이그레이션 (8 테이블)", "PASS", "V1__init_schema.sql 자동 적용"],
            ["4", "Suite 생성 (SU000001)", "PASS", "createdBy: silver58@nicevan.co.kr"],
            ["5", "Suite 수정 (updatedBy)", "PASS", "updatedBy: admin@nicevan.co.kr"],
            ["6", "Suite 목록/상세 조회", "PASS", "하위 계층 포함 응답"],
            ["7", "Scenario 추가 (SC000001)", "PASS", "FK: SU000001"],
            ["8", "Job 추가 (JB000001)", "PASS", "FK: SC000001"],
            ["9", "Step action/assert/manual", "PASS", "3종 모두 생성 확인"],
            ["10", "Step 수정 + 삭제", "PASS", "updatedBy 기록, 3->2 steps"],
            ["11", "404 에러 처리", "PASS", "존재하지 않는 Suite"],
            ["12", "CASCADE DELETE", "PASS", "Suite 삭제 -> 하위 전체 삭제"],
            ["13", "DB 정합성 (인덱스 9개)", "PASS", "psql \\dt \\di 확인"],
            ["14", "시퀀스 연속성", "PASS", "SEQ_ST=3 (3개 생성)"],
            ["15", "두 서버 동시 실행", "PASS", "9109 + 9119 독립 동작"],
        ],
        [Cm(1.5), Cm(10), Cm(2.5), Cm(16)])

    # ──────────────────────────────────────────
    # 슬라이드 12: 구현 완료 요약
    # ──────────────────────────────────────────
    slide = prs.slides.add_slide(layout_body)
    for ph in slide.placeholders:
        if ph.placeholder_format.idx == 0:
            ph.text = "구현 완료 항목"
        elif "텍스트 개체" in ph.name:
            ph.text = "Phase 1~3 구현 완료 + Phase 4~6 예정"

    add_table(slide, Cm(1), Cm(3.5), Cm(30), Cm(7),
        ["Phase", "항목", "상태", "주요 내용"],
        [
            ["1", "PostgreSQL DB 연동", "완료", "HikariCP (max:25, min:10, timeout:5s)"],
            ["1", "DB 스키마 (8 테이블)", "완료", "Flyway V1 + 시퀀스 6 + 인덱스 9"],
            ["1", "JPA 엔티티 + Repository", "완료", "8개 Entity + 8개 JpaRepository"],
            ["1", "서비스 DB 연동", "완료", "인메모리 -> DB 전환, Step 상세 기록"],
            ["2", "사용자 추적", "완료", "createdBy/updatedBy/executedBy 전 API"],
            ["3", "서버 분리 (9109/9119)", "완료", "management + control + common 멀티모듈"],
        ],
        [Cm(2.5), Cm(7), Cm(2.5), Cm(18)])

    add_table(slide, Cm(1), Cm(12), Cm(30), Cm(5),
        ["Phase", "항목", "우선순위", "설명"],
        [
            ["4", "Manual Step 구현", "중간", "WAITING_MANUAL + 타임아웃 + 완료 API"],
            ["5", "Android 지원", "중간", "UiAutomator2 + 플랫폼별 요소 탐색"],
            ["6", "기기 관리 API", "높음", "AT_DEVICE_INFO CRUD + 상태 관리"],
            ["6", "스크린샷 / 통계 / 복제", "중간", "Step 실패 캡처, 대시보드, Suite 복제"],
        ],
        [Cm(2.5), Cm(6), Cm(3), Cm(18.5)])

    # ──────────────────────────────────────────
    # 슬라이드 13: 마지막
    # ──────────────────────────────────────────
    slide = prs.slides.add_slide(layout_end)

    prs.save(OUTPUT)
    print(f"PPTX: {OUTPUT}")
    print(f"Size: {os.path.getsize(OUTPUT)/1024:.0f} KB")


if __name__ == "__main__":
    build_pptx()
