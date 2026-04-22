-- ============================================================
-- APP 테스트 자동화 서비스 - v0.5 초기 스키마 (Oracle 호환)
-- spec: APPAUTOTEST_DB_ORACLE_테이블정의서_v0.1_260421
-- 개발: H2 MODE=Oracle / 운영: Oracle 19c+
-- ============================================================

-- 시퀀스 (9개)
CREATE SEQUENCE SEQ_USER       START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE SEQ_APP        START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE SEQ_DEVICE     START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE SEQ_LOCATOR    START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE SEQ_SC         START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE SEQ_JOB        START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE SEQ_STEP       START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE SEQ_PLAN_GROUP START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE SEQ_PLAN       START WITH 1 INCREMENT BY 1;

-- ============================================================
-- 1. AT_USER_INFO : 사용자정보 원장
-- ============================================================
CREATE TABLE AT_USER_INFO (
    USER_ID      VARCHAR2(20)  NOT NULL,
    USER_NAME    VARCHAR2(30)  NOT NULL,
    USER_KEY     CHAR(8)       NOT NULL,
    AUTH_TOKEN   CHAR(6),
    USE_YN       CHAR(1)       DEFAULT 'Y' NOT NULL,
    CREATED_BY   CHAR(8),
    CREATED_AT   DATE,
    UPDATED_BY   CHAR(8),
    UPDATED_AT   DATE,
    CONSTRAINT PK_AT_USER_INFO PRIMARY KEY (USER_ID)
);

-- ============================================================
-- 2. AT_APP_INFO : 앱정보 원장
-- ============================================================
CREATE TABLE AT_APP_INFO (
    APP_ID            VARCHAR2(20)  NOT NULL,
    APP_NAME          VARCHAR2(30),
    AOS_PACKAGE_NAME  VARCHAR2(50),
    IOS_PACKAGE_NAME  VARCHAR2(50),
    USE_YN            CHAR(1)       DEFAULT 'Y' NOT NULL,
    CREATED_BY        CHAR(8),
    CREATED_AT        DATE,
    UPDATED_BY        CHAR(8),
    UPDATED_AT        DATE,
    CONSTRAINT PK_AT_APP_INFO PRIMARY KEY (APP_ID)
);

-- ============================================================
-- 3. AT_DEVICE_INFO : 테스트기기 정보
-- OS_TYPE      0:android 1:iOS
-- DEVICE_TYPE  0:폰 1:태블릿
-- ============================================================
CREATE TABLE AT_DEVICE_INFO (
    DEVICE_ID      VARCHAR2(10)  NOT NULL,
    DEVICE_NAME    VARCHAR2(50),
    UDID           VARCHAR2(50),
    OS_TYPE        NUMBER(1),
    DEVICE_TYPE    NUMBER(1),
    OS_VERSION     VARCHAR2(10),
    ONEUI_VERSION  VARCHAR2(10),
    CREATED_BY     CHAR(8),
    CREATED_AT     DATE,
    UPDATED_BY     CHAR(8),
    UPDATED_AT     DATE,
    CONSTRAINT PK_AT_DEVICE_INFO PRIMARY KEY (DEVICE_ID)
);

-- ============================================================
-- 4. AT_LOCATOR_INFO : 구성요소 정보 원장 (One Source 매핑)
-- LOCATOR_TYPE 0:ID 1:XPATH
-- ============================================================
CREATE TABLE AT_LOCATOR_INFO (
    LOCATOR_ID    VARCHAR2(30)  NOT NULL,
    LOCATOR_NAME  VARCHAR2(50),
    APP_ID        VARCHAR2(20)  NOT NULL,
    LOCATOR_TYPE  CHAR(1),
    AOS_VALUE     VARCHAR2(30),
    IOS_VALUE     VARCHAR2(30),
    LOCATOR_DESC  VARCHAR2(300),
    CREATED_BY    CHAR(8),
    CREATED_AT    DATE,
    UPDATED_BY    CHAR(8),
    UPDATED_AT    DATE,
    CONSTRAINT PK_AT_LOCATOR_INFO PRIMARY KEY (LOCATOR_ID),
    CONSTRAINT FK_LOCATOR_APP FOREIGN KEY (APP_ID) REFERENCES AT_APP_INFO(APP_ID)
);

-- ============================================================
-- 5. AT_SC_INFO : 테스트 시나리오 원장 (App 직속)
-- OS_TYPE 0:android 1:iOS
-- ============================================================
CREATE TABLE AT_SC_INFO (
    SC_ID         VARCHAR2(30)  NOT NULL,
    SC_NAME       VARCHAR2(50),
    APP_ID        VARCHAR2(20)  NOT NULL,
    DEVICE_ID     VARCHAR2(10)  NOT NULL,
    OS_TYPE       NUMBER(1),
    APP_ACTIVITY  VARCHAR2(30),
    CREATED_BY    CHAR(8),
    CREATED_AT    DATE,
    UPDATED_BY    CHAR(8),
    UPDATED_AT    DATE,
    CONSTRAINT PK_AT_SC_INFO PRIMARY KEY (SC_ID),
    CONSTRAINT FK_SC_APP    FOREIGN KEY (APP_ID)    REFERENCES AT_APP_INFO(APP_ID),
    CONSTRAINT FK_SC_DEVICE FOREIGN KEY (DEVICE_ID) REFERENCES AT_DEVICE_INFO(DEVICE_ID)
);

-- ============================================================
-- 6. AT_JOB_INFO : 테스트 JOB 원장
-- ============================================================
CREATE TABLE AT_JOB_INFO (
    JOB_ID      VARCHAR2(30) NOT NULL,
    JOB_NAME    VARCHAR2(50),
    SC_ID       VARCHAR2(30) NOT NULL,
    CREATED_BY  CHAR(8),
    CREATED_AT  DATE,
    UPDATED_BY  CHAR(8),
    UPDATED_AT  DATE,
    CONSTRAINT PK_AT_JOB_INFO PRIMARY KEY (JOB_ID),
    CONSTRAINT FK_JOB_SC FOREIGN KEY (SC_ID) REFERENCES AT_SC_INFO(SC_ID)
);

-- ============================================================
-- 7. AT_STEP_INFO : 테스트 STEP 원장
-- STEP_TYPE : TAP / INPUT / MANUAL / CHECK
-- LOCATOR_ID : 대상 로케이터 FK (One Source)
-- ============================================================
CREATE TABLE AT_STEP_INFO (
    STEP_ID      VARCHAR2(30)  NOT NULL,
    STEP_NAME    VARCHAR2(50),
    JOB_ID       VARCHAR2(30)  NOT NULL,
    STEP_TYPE    VARCHAR2(20),
    LOCATOR_ID   VARCHAR2(30),
    INPUT_VALUE  VARCHAR2(30),
    STEP_SEQ     NUMBER(3),
    STEP_DESC    VARCHAR2(300),
    CREATED_BY   CHAR(8),
    CREATED_AT   DATE,
    UPDATED_BY   CHAR(8),
    UPDATED_AT   DATE,
    CONSTRAINT PK_AT_STEP_INFO PRIMARY KEY (STEP_ID),
    CONSTRAINT FK_STEP_JOB     FOREIGN KEY (JOB_ID)     REFERENCES AT_JOB_INFO(JOB_ID),
    CONSTRAINT FK_STEP_LOCATOR FOREIGN KEY (LOCATOR_ID) REFERENCES AT_LOCATOR_INFO(LOCATOR_ID)
);

-- ============================================================
-- 8. AT_PLAN_GROUP : 실행플랜 그룹 원장
-- ============================================================
CREATE TABLE AT_PLAN_GROUP (
    PLAN_GROUP_ID    VARCHAR2(30)  NOT NULL,
    PLAN_GROUP_NAME  VARCHAR2(50),
    PLAN_COUNT       NUMBER(3),
    PLAN_GROUP_DESC  VARCHAR2(300),
    CREATED_BY       CHAR(8),
    CREATED_AT       DATE,
    UPDATED_BY       CHAR(8),
    UPDATED_AT       DATE,
    CONSTRAINT PK_AT_PLAN_GROUP PRIMARY KEY (PLAN_GROUP_ID)
);

-- ============================================================
-- 9. AT_PLAN_STATUS : 실행플랜 원장 (상태 + 결과)
-- PLAN_STATUS : init / testing / done
-- PLAN_RESULT : S (성공) / F (실패)
-- ============================================================
CREATE TABLE AT_PLAN_STATUS (
    PLAN_ID           VARCHAR2(30)  NOT NULL,
    PLAN_GROUP_ID     VARCHAR2(30),
    SC_ID             VARCHAR2(30),
    PLAN_GROUP_DESC   VARCHAR2(300),
    APP_ID            VARCHAR2(20),
    DEVICE_ID         VARCHAR2(10),
    JOB_ID            VARCHAR2(30),
    PLAN_STATUS       VARCHAR2(10)  DEFAULT 'init',
    PLAN_RESULT       CHAR(1),
    FAIL_LAST_STEP    VARCHAR2(30),
    EXE_DATE          CHAR(6),
    EXE_START_TIME    CHAR(6),
    EXE_END_TIME      CHAR(6),
    PLAN_BY           CHAR(8),
    CREATED_BY        CHAR(8),
    CREATED_AT        DATE,
    UPDATED_BY        CHAR(8),
    UPDATED_AT        DATE,
    CONSTRAINT PK_AT_PLAN_STATUS PRIMARY KEY (PLAN_ID),
    CONSTRAINT FK_PLAN_GROUP  FOREIGN KEY (PLAN_GROUP_ID) REFERENCES AT_PLAN_GROUP(PLAN_GROUP_ID),
    CONSTRAINT FK_PLAN_SC     FOREIGN KEY (SC_ID)         REFERENCES AT_SC_INFO(SC_ID),
    CONSTRAINT FK_PLAN_APP    FOREIGN KEY (APP_ID)        REFERENCES AT_APP_INFO(APP_ID),
    CONSTRAINT FK_PLAN_DEVICE FOREIGN KEY (DEVICE_ID)     REFERENCES AT_DEVICE_INFO(DEVICE_ID),
    CONSTRAINT FK_PLAN_JOB    FOREIGN KEY (JOB_ID)        REFERENCES AT_JOB_INFO(JOB_ID)
);

-- ============================================================
-- 인덱스
-- ============================================================
CREATE INDEX IDX_LOCATOR_APP   ON AT_LOCATOR_INFO(APP_ID);
CREATE INDEX IDX_SC_APP        ON AT_SC_INFO(APP_ID);
CREATE INDEX IDX_SC_DEVICE     ON AT_SC_INFO(DEVICE_ID);
CREATE INDEX IDX_JOB_SC        ON AT_JOB_INFO(SC_ID);
CREATE INDEX IDX_STEP_JOB      ON AT_STEP_INFO(JOB_ID);
CREATE INDEX IDX_STEP_LOCATOR  ON AT_STEP_INFO(LOCATOR_ID);
CREATE INDEX IDX_STEP_SEQ      ON AT_STEP_INFO(JOB_ID, STEP_SEQ);
CREATE INDEX IDX_PLAN_GROUP    ON AT_PLAN_STATUS(PLAN_GROUP_ID);
CREATE INDEX IDX_PLAN_STATUS   ON AT_PLAN_STATUS(PLAN_STATUS);
CREATE INDEX IDX_PLAN_DEVICE   ON AT_PLAN_STATUS(DEVICE_ID);
CREATE INDEX IDX_PLAN_EXE_DATE ON AT_PLAN_STATUS(EXE_DATE);
