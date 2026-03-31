# APP 테스트 자동화 서비스 - Task Index

> Generated: 2026-03-27
> Total: 20 tasks (Phase 1~6)

---

## 의존성 그래프

```
Phase 1: DB 연동                    Phase 2: 사용자 추적
  001 ─┬─► 002 ─► 003 ─► 004 ─► 005 ─┐    008 ──┐
       │                               │          │
       │                               ▼          ▼
       │                          006 ─────► 007 ─────► 009 ─► 010
       │
       │   Phase 3: 서버 분리
       │   010 ─► 011 ─► 012 ─► 013 ─► 014
       │
       │   Phase 4~6: 후속 기능
       │   014 ─┬─► 015 (Manual Step)
       │        ├─► 016 (Android)
       │        ├─► 017 (기기 관리)
       │        ├─► 018 (스크린샷)
       │        ├─► 019 (통계 대시보드)
       │        └─► 020 (스크립트 복제)
```

---

## Phase 1: DB 연동 + 스키마 (critical)

| # | Task | Status | Priority | Depends on |
|---|------|--------|----------|------------|
| 001 | [Gradle 의존성 추가](001-gradle-dependencies.md) | pending | critical | - |
| 002 | [PostgreSQL + HikariCP 설정](002-db-config.md) | pending | critical | 001 |
| 003 | [Flyway 마이그레이션 스크립트](003-flyway-migration.md) | pending | critical | 001, 002 |
| 004 | [JPA 엔티티 8개 생성](004-jpa-entities.md) | pending | critical | 003 |
| 005 | [Repository 8개 생성](005-repositories.md) | pending | critical | 004 |
| 006 | [포맷 ID 생성 유틸](006-id-generator.md) | pending | critical | 003, 005 |
| 007 | [ScriptService DB 리팩토링](007-service-refactor.md) | pending | critical | 005, 006, 008 |
| 009 | [ExecutionService DB 리팩토링](009-execution-service-refactor.md) | pending | critical | 005, 006, 007, 008 |
| 010 | [SampleDataInitializer 제거](010-remove-sample-data.md) | pending | medium | 007 |

## Phase 2: 사용자/생성자 추적

| # | Task | Status | Priority | Depends on |
|---|------|--------|----------|------------|
| 008 | [DTO/Model 사용자 필드 추가](008-dto-user-tracking.md) | pending | high | 001 |

## Phase 3: 서버 분리 (9109 / 9119)

| # | Task | Status | Priority | Depends on |
|---|------|--------|----------|------------|
| 011 | [멀티모듈 구조 생성](011-multimodule-setup.md) | pending | high | 007, 009, 010 |
| 012 | [기존 코드 모듈 이관](012-code-migration.md) | pending | high | 011 |
| 013 | [실행 스크립트 업데이트](013-startup-scripts.md) | pending | medium | 012 |

## 검증

| # | Task | Status | Priority | Depends on |
|---|------|--------|----------|------------|
| 014 | [전체 빌드 검증 + 통합 테스트](014-build-verify.md) | pending | critical | 012, 013 |

## Phase 4~6: 후속 기능

| # | Task | Status | Priority | Depends on |
|---|------|--------|----------|------------|
| 015 | [Manual Step 구현](015-manual-step.md) | pending | medium | 014 |
| 016 | [Android 플랫폼 지원](016-android-support.md) | pending | medium | 014 |
| 017 | [기기 관리 API](017-device-management.md) | pending | high | 014 |
| 018 | [스크린샷 자동 캡처](018-screenshot-capture.md) | pending | high | 014 |
| 019 | [실행 통계 대시보드](019-stats-dashboard.md) | pending | medium | 014 |
| 020 | [스크립트 복제 기능](020-script-clone.md) | pending | medium | 014 |

---

## 우선순위 요약

**Critical Path** (최소 실행 가능 제품):
```
001 → 002 → 003 → 004 → 005 → 006 → 008 → 007 → 009 → 010 → 011 → 012 → 013 → 014
```

**Phase 1+2 완료 후 바로 검증 가능** (서버 분리 전):
```
001 → 002 → 003 → 004 → 005 → 006 → 008 → 007 → 009 → 010
→ 단일 서버(port 9090)에서 DB 연동 검증
```
