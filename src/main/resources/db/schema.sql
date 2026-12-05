-- ============================================================
-- AXIS 스키마 규약
--   1. 테이블마다 소문자 3글자 alias를 정한다 (USER_INFO → usi)
--   2. PK는 {ALIAS}_NUM INT/BIGINT AUTO_INCREMENT
--   3. 업무 컬럼은 {ALIAS}_ 접두사
--   4. 공통 컬럼: ACTIVE(소프트 딜리트), CREUSR/CREDAT/CRETIM, LMOUSR/LMODAT/LMOTIM
--   5. 날짜/시간 감사 컬럼은 문자열(YYYYMMDD / HHMMSS)
--   6. 모든 컬럼에 COMMENT를 단다 (제너레이터가 화면 라벨과 코드 주석으로 사용)
--   7. 응답에 노출하면 안 되는 컬럼은 COMMENT에 [hidden] 마커를 단다
--      → 생성 VO에 @JsonProperty(WRITE_ONLY), 생성 화면에서 미표시
-- ============================================================

CREATE DATABASE IF NOT EXISTS axis DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE axis;

-- 사용자 (alias: usi) — 로그인/시큐리티가 사용하는 기본 테이블
CREATE TABLE IF NOT EXISTS USER_INFO (
	USI_NUM    INT          NOT NULL AUTO_INCREMENT COMMENT '사용자 번호',
	USI_ID     VARCHAR(50)  NOT NULL                COMMENT '로그인 아이디',
	USI_PW     VARCHAR(100) NOT NULL                COMMENT '비밀번호(BCrypt) [hidden]',
	USI_NAME   VARCHAR(50)  NOT NULL                COMMENT '이름',
	USI_EMAIL  VARCHAR(100) NULL                    COMMENT '이메일',
	USI_ROLE   VARCHAR(20)  NOT NULL DEFAULT 'USER' COMMENT '권한(USER/ADMIN)',
	ACTIVE     TINYINT      NOT NULL DEFAULT 1      COMMENT '사용 여부(0=삭제)',
	CREUSR     INT          NULL                    COMMENT '등록자',
	CREDAT     VARCHAR(8)   NULL                    COMMENT '등록일(YYYYMMDD)',
	CRETIM     VARCHAR(6)   NULL                    COMMENT '등록시각(HHMMSS)',
	LMOUSR     INT          NULL                    COMMENT '수정자',
	LMODAT     VARCHAR(8)   NULL                    COMMENT '수정일(YYYYMMDD)',
	LMOTIM     VARCHAR(6)   NULL                    COMMENT '수정시각(HHMMSS)',
	PRIMARY KEY (USI_NUM),
	UNIQUE KEY UK_USER_INFO_ID (USI_ID)
) COMMENT='사용자';

-- 샘플 (alias: sat) — 제너레이터 데모용 테이블 (ed/tx/num/dbl/dt 타입 전부 포함)
CREATE TABLE IF NOT EXISTS SAMPLE_TEMPLATE (
	SAT_NUM     INT           NOT NULL AUTO_INCREMENT COMMENT '샘플 번호',
	SAT_TITLE   VARCHAR(100)  NOT NULL                COMMENT '제목',
	SAT_CONTENT TEXT          NULL                    COMMENT '내용',
	SAT_TAG     VARCHAR(20)   NULL                    COMMENT '태그',
	SAT_COUNT   INT           NULL                    COMMENT '카운트',
	SAT_PRICE   DECIMAL(10,2) NULL                    COMMENT '가격',
	SAT_OPEN_AT DATETIME      NULL                    COMMENT '공개 시각',
	ACTIVE      TINYINT       NOT NULL DEFAULT 1      COMMENT '사용 여부(0=삭제)',
	CREUSR      INT           NULL                    COMMENT '등록자',
	CREDAT      VARCHAR(8)    NULL                    COMMENT '등록일(YYYYMMDD)',
	CRETIM      VARCHAR(6)    NULL                    COMMENT '등록시각(HHMMSS)',
	LMOUSR      INT           NULL                    COMMENT '수정자',
	LMODAT      VARCHAR(8)    NULL                    COMMENT '수정일(YYYYMMDD)',
	LMOTIM      VARCHAR(6)    NULL                    COMMENT '수정시각(HHMMSS)',
	PRIMARY KEY (SAT_NUM)
) COMMENT='샘플 템플릿';
