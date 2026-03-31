# Task 010: SampleDataInitializer 제거 / 조건부 전환

- **Phase**: 1-7
- **Status**: pending
- **Priority**: medium
- **Depends on**: 007
- **Blocks**: 011

## 목표

하드코딩된 샘플 데이터 초기화를 제거하고, 필요 시 DB seed 마이그레이션으로 대체한다.

## 작업 내용

### 옵션 A: 완전 삭제 (권장)

```
삭제: server/src/main/kotlin/com/example/appium/config/SampleDataInitializer.kt
```

샘플 데이터가 필요하면 Flyway seed 스크립트로 분리:

**파일**: `server/src/main/resources/db/migration/V2__seed_sample_data.sql`
```sql
-- AppPOS 기본 테스트 Suite
INSERT INTO AT_SU_INFO (SU_ID, SU_NAME, DESCRIPTION, PLATFORM, BUNDLE_ID, CREATED_BY)
VALUES ('SU000001', 'AppPOS 기본 테스트', 'AppPOS 리더기 결제 전체 플로우', 'IOS', 'kr.co.nicevan.apppos.ios', 'system@nicevan.co.kr');

-- 시나리오, Job, Step도 동일하게 INSERT
```

### 옵션 B: 프로필 조건부

```kotlin
@Component
@Profile("sample")  // --spring.profiles.active=sample 일 때만 실행
class SampleDataInitializer(...) : CommandLineRunner { ... }
```

## 검증

```bash
# 서버 기동 시 샘플 데이터 자동 생성 안 됨 확인
./gradlew server:bootRun
curl http://localhost:9090/api/v1/scripts/suites
# → {"suites":[],"total":0}
```
