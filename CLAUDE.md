# AXIS — AI 협업 친화 웹 프로젝트 템플릿

Spring Boot 4.2 / Java 21 / MyBatis / Thymeleaf. **DB 스키마가 단일 진실 소스**이고,
테이블명 + alias 하나로 전 계층(Controller/Service/VO/Mapper/XML/화면)의 이름·위치·URL이 결정된다.
이 문서의 규약만 알면 코드를 읽지 않아도 파일 위치와 이름을 예측할 수 있다.

## 핵심 규칙 (요약)

1. 테이블마다 **소문자 3글자 alias**가 있다. 예: `USER_INFO → usi`, `SAMPLE_TEMPLATE → sat` (2단어: 2+1글자), `REPORT_SET_INFO → rsi` (3단어: 1+1+1글자)
2. PK는 `{ALIAS}_NUM` (AUTO_INCREMENT). alias가 맞는지는 PK 컬럼명으로 교차 검증된다.
3. 업무 컬럼은 `{ALIAS}_` 접두사, 모든 컬럼에 COMMENT 필수 (화면 라벨·코드 주석으로 쓰임).
4. 공통 컬럼(모든 테이블): `ACTIVE`(1=사용, 0=삭제. DELETE 문 금지, 소프트 딜리트만),
   `CREUSR/CREDAT/CRETIM`, `LMOUSR/LMODAT/LMOTIM` — 전부 자동 기록:
   날짜/시각(YYYYMMDD/HHMMSS 문자열)은 공용 SQL 프래그먼트(`CommonSql.xml`)가,
   사용자(CREUSR/LMOUSR)는 `AuditUserInterceptor`가 로그인 세션에서 채운다. 손으로 쓰지 않는다.
5. 반복 CRUD는 손으로 쓰지 않는다 — **제너레이터로 생성**하고, 비즈니스 로직 차이분만 수정한다.
6. 응답에 노출하면 안 되는 컬럼(비밀번호 등)은 COMMENT에 `[hidden]` 마커 —
   생성 VO에 `@JsonProperty(WRITE_ONLY)`(입력은 받고 응답에서 제외), 생성 화면에서 미표시.

## alias가 결정하는 것들 (예: USER_INFO / usi)

| 용도 | 값 |
|---|---|
| 도메인 패키지 | `dev.axis.domain.usi` |
| 클래스 | `UserInfoController / UserInfoService / UserInfoVO / UserInfoMapper` (테이블명 Pascal) |
| 필드/변수 | `usiService`, `usiMapper`, 컬럼 `USI_ID → usiId` |
| 메서드 | `selectUSIList / selectUSI / insertUSI / updateUSI / deleteUSI` (alias 대문자 acronym) |
| API URL | `GET /api/usis`(목록) `GET /api/usi/{usiNum}`(단건) `POST /api/usi`(등록) `POST /api/usi/mod`(수정) `POST /api/usi/del`(삭제) |
| 화면 URL | `GET /view/usi` → `templates/domain/usi/usi.html` (MVC의 View — 데이터는 `/api/**`, 화면은 `/view/**`로 분리. 시스템 경로(/login, /generate)와 alias 충돌도 방지) |
| MyBatis | `@Alias("usi")`, XML의 `resultType="usi"`, SQL 테이블 alias `FROM USER_INFO usi` |
| Mapper XML | `resources/mappers/domain/UserInfoMapper.xml` |

## 계층 책임 (생성 코드가 이 형태를 강제한다)

- **Controller**: 바인딩과 위임만. 모든 응답은 `ApiResponse.ok(data)` 봉투.
- **Service**: 트랜잭션 경계. 실패는 `BizException(메시지)` — 전역 핸들러가 `{success:false, message}`로 변환.
- **Mapper XML**: 문자열(ed) 컬럼은 LIKE 동적 검색 조건, 목록은 `ACTIVE=1` 고정, 감사 컬럼은
  `CommonSql.xml` 프래그먼트 include(수기 매퍼도 동일), 삭제는 IN절 일괄 소프트 딜리트, 페이징은 PageHelper(`PageInfo` 반환).
  정렬 `orders`는 생성된 Service가 `SortUtil.whitelist(orders, SORTABLE_COLUMNS)`로 자동 검증 — 원문이 SQL에 닿지 않는다.
- **VO**: `CommonVO` 상속, 업무 컬럼만 선언. **의도된 단순화: 테이블당 VO 하나가 요청/응답/DB행을 겸한다**
  - 용어 주의: 여기서 VO는 DDD의 Value Object(불변·무식별자)가 아니라 **한국 MyBatis 생태계 관용어**(테이블 1:1 데이터 홀더)다.
    Entity(JPA 오연상)·DTO(테이블 대응 은폐) 대신 택한 이름이며, 접미사는 VO 하나만 쓴다 — DTO/Entity 접미사 혼용 금지.
  (Req/Res DTO 분리 없음 — 제너레이터가 구조를 보장하는 템플릿 특성상 단순성을 택함). 이를 지키기 위한 불변 규칙:
  - **VO에 테이블 컬럼 외 필드를 추가하지 않는다.** 조인·집계·화면 전용 데이터가 필요해지면 그때 별도 DTO를 만든다 (VO에 얹지 말 것).
  - **update는 null 스킵(부분 수정) 방식이다.** null 필드는 "변경 안 함"을 의미하며, 값을 빈 값으로 지우는 수정은 지원하지 않는다 — 필요하면 전용 API를 만든다.

## API 응답 봉투

모든 `/api/**` 응답: `{"success": bool, "data": T, "message": string|null}`.
프론트는 반드시 `base.js`의 `api()`로 호출한다 — 봉투 해제, 실패 throw(fail-loud), CSRF 자동, 401 → /login.

## 프론트 규약 (Thymeleaf, 프레임워크/빌드 없음)

- 레이아웃은 데코레이터가 아니라 **조각**: 페이지가 `<html><body>` 셸을 소유하고
  `th:replace="~{common/layout :: head('제목')}"`, `:: header('활성메뉴')`만 가져온다.
- 페이지 전용 스크립트 구조 (순서 고정):
  1. `<script th:src="@{/js/base.js}">` — body 끝에서 로드
  2. (필요시) **짧은 `th:inline="javascript"` 블록** — 서버 주입 값은 여기서만: `const X = /*[[${model}]]*/ '기본값';`
  3. **`th:inline="none"` 로직 블록**: 최상단 `const DATA_SET = {...}` (화면 상태의 단일 객체, 키를 미리 선언하고 주석으로 데이터 출처 명시) → `function init() {...}` → **블록 마지막 줄 `init();`** (DOMContentLoaded 쓰지 않음 — 스크립트가 마크업 뒤에 있으므로)
- 업무 데이터는 서버 모델 주입이 아니라 init()에서 `api()`로 가져와 `DATA_SET`에 채운다.
- **DATA_SET이 화면 데이터의 단일 원천(SSOT)이다.** 백엔드 응답을 새 변수에 담아 쓰지 않는다 —
  반드시 DATA_SET의 키에 할당하고, 렌더링·로직은 전부 DATA_SET에서 읽는다.
- **DATA_SET 키는 백엔드 조회 메서드와 1:1 대응하고, 응답을 가공 없이 그대로 할당한다.**
  화면이 쓸 키는 최상단에 전부 선언하며, 선언 초기값이 곧 첫 요청의 페이징 파라미터를 겸한다:
  ```js
  const DATA_SET = {
      satList: { list: [], total: 0, pageNum: 1, pageSize: 20, pages: 0 },  /* selectSATList 응답(PageInfo) 그대로 */
      sat: {}                                                               /* selectSAT 응답(VO) 그대로 */
  };
  DATA_SET.satList = await api('/api/sats?' + params);  // 재조립 금지 — 응답 통째로
  ```
  페이징은 목록 키 안에 있다(화면에 목록이 여러 개면 각자 자기 페이징을 가진다).
  다음 페이지 이동은 `DATA_SET.satList.pageNum`을 바꿔 재조회하면 응답이 서버 에코로 갱신한다.

## 제너레이터 (local 프로필 전용)

- 화면: `GET /generate` · API: `GET /generate/columns`, `POST /generate/all`, `POST /generate/{target}`
- 입력: 테이블명 + alias. 출력: controller / service / vo / mapper / mapper-xml / html 6종이
  위 표의 경로에 **파일로 생성**된다 (기존 파일 덮어씀 — 응답 notices로 경고).
- 분류 규약은 전부 설정: 타입 매핑은 `generate.convert`, 감사(ro) 컬럼 목록은 `generate.ro-columns`
  (매핑 없는 타입은 명시적 에러). 분류코드: `pk`(PK) `ro`(감사컬럼, 생성 제외) `num`(정수) `dbl`(실수) `dt`(일시) `ed`(한줄입력) `tx`(여러줄).
- 규약의 원본은 `resources/velocity/generate/*.vm` — **규약을 바꾸려면 이 템플릿을 바꾼다.**

## 시큐리티 / 세션

- 세션 기반(Spring Session + Redis). JWT 없음.
- 로그인: `POST /api/auth/login` (form: `usiId`, `usiPw`) → JSON 봉투, 성공 시 `data.url`로 이동.
- 로그아웃: `POST /api/auth/logout` → /login 리다이렉트.
- CSRF 활성: 토큰은 layout head의 meta(`_csrf`, `_csrf_header`)로 노출, `api()`가 쓰기 요청에 자동 동봉.
- 비로그인 허용 경로는 `application.yml`의 `security.permit-all`.
- 미인증 접근: 화면은 /login 리다이렉트, `/api/**`는 401 JSON.
- local 프로필 기동 시 `admin / admin1234!` 계정 자동 생성.

## 새 기능을 추가할 때 (AI 작업 절차)

1. `resources/db/schema.sql` 규약대로 테이블 설계 (alias 결정, PK=`{ALIAS}_NUM`, COMMENT 필수)
2. DB에 테이블 생성 후 `/generate`에서 전체 생성 (또는 `POST /generate/all`)
3. 생성된 파일에 비즈니스 로직 차이분만 추가 — 구조·네이밍은 바꾸지 않는다
4. 규약 자체를 바꿔야 하면 `.vm` 템플릿과 이 문서를 함께 수정한다

## 로컬 실행

```bash
# 1. MariaDB + Redis (docker 예시)
docker run -d --name axis-db -e MARIADB_ROOT_PASSWORD=root -e MARIADB_DATABASE=axis \
  -e MARIADB_USER=axis -e MARIADB_PASSWORD=axis -p 3306:3306 mariadb
docker run -d --name axis-redis -p 6379:6379 redis
# 2. 스키마 적용: src/main/resources/db/schema.sql
# 3. 기동 (Java 21)
./gradlew bootRun
# → http://localhost:8081 (admin / admin1234!)
```
