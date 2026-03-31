# Task 002: PostgreSQL + HikariCP 연결 설정

- **Phase**: 1-2
- **Status**: pending
- **Priority**: critical
- **Depends on**: 001
- **Blocks**: 003, 004, 005, 006

## 목표

`application.yml`에 PostgreSQL 연결, HikariCP 풀, JPA, Flyway 설정을 추가한다.

## 작업 내용

### 파일: `server/src/main/resources/application.yml`

```yaml
server:
  port: 9090

spring:
  application:
    name: appium-local-server
  jackson:
    default-property-inclusion: non_null
  datasource:
    url: jdbc:postgresql://localhost:5432/appium_test
    username: ${DB_USERNAME:kyusik}
    password: ${DB_PASSWORD:}
    hikari:
      maximum-pool-size: 25
      minimum-idle: 10
      connection-timeout: 5000
      cache-prep-stmts: true
      prep-stmt-cache-size: 250
      prep-stmt-cache-sql-limit: 2048
  jpa:
    hibernate:
      ddl-auto: validate
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
    open-in-view: false
  flyway:
    enabled: true
    locations: classpath:db/migration
```

## 주의사항

- `DB_USERNAME`, `DB_PASSWORD`는 환경변수로 관리 (하드코딩 금지)
- 기본값 `kyusik`은 로컬 개발용 (macOS Homebrew PostgreSQL은 시스템 사용자로 접속)
- HikariCP 설정은 PPT 스펙(섹션 3-5) 준수
- `ddl-auto: validate` — Flyway가 스키마를 관리하므로 Hibernate는 검증만

## 검증

서버 기동 시 PostgreSQL 연결 성공 로그 확인:
```
HikariPool-1 - Start completed.
```
