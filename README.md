# AXIS

> **AI 협업을 위한 규약 기반 풀스택 템플릿** — 테이블 하나로 백엔드 5종 + 화면 1종이 규약대로 생성되는 Spring Boot 템플릿

Java 21 · Spring Boot 4.2 · MyBatis · Thymeleaf · Spring Session(Redis) · Apache Velocity

---

## 1. 문제 정의 — AI 협업의 진짜 비용

AI 코딩 도구를 실무에 쓰면서 확인한 병목은 모델의 능력이 아니라 **AI가 매번 프로젝트 구조를 다시 파악하는 데 쓰는 컨텍스트**였다.

- 파일이 어디 있는지, 클래스명이 무엇인지 AI가 **탐색**해야 한다 → 세션마다 반복되는 비용
- 컨벤션이 문서(위키)에만 있으면 AI는 그것을 **추측**한다 → 그럴듯하지만 틀린 코드
- 개발자마다 스타일이 다르면 AI는 어느 쪽을 따라야 할지 **흔들린다** → 규약 드리프트 가속

AXIS는 이 세 가지를 기능이 아니라 **설계로** 제거하는 실험이다. 사내 프로젝트 공통화 경험(CRUD 공장으로서의 SI)에서 출발해, AI 시대의 요구에 맞게 다시 세웠다.

## 2. 설계 원칙

**원칙 1 — 예측 가능성: 탐색을 추론으로 바꾼다.**
DB 스키마가 단일 진실 소스다. 테이블명과 3글자 alias(`USER_INFO`/`usi`)만 알면
패키지·클래스명·메서드명·API URL·화면 URL·SQL id가 전부 유도된다.
AI는 파일을 뒤지는 대신 이름을 계산한다 — 컨텍스트 비용이 상수가 된다.

**원칙 2 — 규약은 부탁하지 않고 강제한다.**
컨벤션은 위키가 아니라 실행 가능한 형태로 존재한다:
- 생성 템플릿(`velocity/generate/*.vm`)이 규약의 원본 — 규약을 바꾸려면 템플릿을 바꾼다
- 제너레이터가 검증한다 — alias 형식, PK `{ALIAS}_NUM` 교차검증, 미매핑 DB 타입은 명시적 에러
- 런타임이 보강한다 — 감사 컬럼(누가/언제) 자동 기록, 정렬 컬럼 화이트리스트
사람과 AI 모두, 규약을 어긴 코드가 만들어지기 어려운 구조다.

**원칙 3 — 데이터는 가공 없이, 상태는 한 곳에.**
모든 API는 `ApiResponse{success, data, message}` 봉투 하나. 프론트는 화면마다
`DATA_SET` 객체 하나가 상태의 단일 원천이고, 키 이름은 백엔드 조회 메서드와 1:1
(`selectSATList` → `DATA_SET.satList`), 값은 응답을 재조립 없이 그대로 담는다.
AI가 화면 코드를 열면 최상단 선언부만 읽어도 데이터 의존성 전체가 보인다.

## 3. 주요 의사결정과 트레이드오프

| 결정 | 선택 | 근거와 치른 비용 |
|---|---|---|
| DTO 계층 | **테이블당 VO 하나** (Req/Res 분리 안 함) | 제너레이터가 구조를 보장하므로 단순성 우선. 대신 가드레일을 명문화: VO에 테이블 외 필드 금지, update는 null-스킵, 민감 컬럼은 `[hidden]` 마커로 응답 차단 |
| alias 결정 | **사용자 입력 + 기계 검증** (자동 유도 안 함) | 의미 부여는 사람이, 일관성 강제는 기계가. PK 컬럼명 교차검증이 오입력을 차단 |
| 인증 | **세션(Redis) 기반, JWT 미사용** | SSR 중심 사내형 시스템에 토큰은 과설계. 세션 공유·만료 관리가 더 단순 |
| 프론트 | **빌드 없는 Thymeleaf + 순수 JS** | AI가 생성·수정하기 가장 쉬운 형태(파일 하나 = 화면 하나). 프레임워크 추상화 비용 제거 |
| 분류 규약 위치 | **코드가 아니라 설정** | DB타입→Java타입(`generate.convert`), 감사 컬럼(`generate.ro-columns`) 전부 yml — 규약 변경에 재컴파일 불필요 |
| 범위 | **권한/메뉴·공통코드·엑셀 등 의도적 제외** | 이 저장소의 목적은 범용 프레임워크가 아니라 "AI 협업 규약"이라는 하나의 주장을 증명하는 것 |

## 4. 무엇이 생성되는가

Generator 화면에서 `SAMPLE_TEMPLATE` + `sat`를 입력하면:

```
src/main/java/dev/axis/domain/sat/
├── controller/SampleTemplateController.java   # /api/sats, /api/sat/{num}, /mod, /del — ApiResponse 봉투
├── service/SampleTemplateService.java         # 트랜잭션, BizException, 정렬 화이트리스트 내장
├── vo/SampleTemplateVO.java                   # CommonVO 상속, 컬럼 COMMENT가 주석으로
└── mapper/SampleTemplateMapper.java
src/main/resources/mappers/domain/SampleTemplateMapper.xml   # LIKE 동적검색, IN절 일괄 소프트딜리트, 감사 프래그먼트 include
src/main/resources/templates/domain/sat/sat.html             # DATA_SET/init() 규약의 목록 화면 → GET /view/sat
```

컬럼 COMMENT는 화면 라벨·코드 주석이 되고, `[hidden]` 마커가 붙은 컬럼은
응답 직렬화와 화면에서 자동 제외된다. 스키마에 쓴 것이 곧 명세다.

## 5. 빠른 시작

```bash
docker run -d --name axis-db -e MARIADB_ROOT_PASSWORD=root -e MARIADB_DATABASE=axis \
  -e MARIADB_USER=axis -e MARIADB_PASSWORD=axis -p 3306:3306 mariadb
docker run -d --name axis-redis -p 6379:6379 redis
# src/main/resources/db/schema.sql 적용 후
./gradlew bootRun
```

http://localhost:8081 → `admin / admin1234!` → **Generator**에서 `SAMPLE_TEMPLATE` + `sat`
→ 전체 생성 → 재기동 → `/view/sat` 에서 생성된 화면 확인.

## 6. 사람 + AI 혼성 팀에서의 운영

이 템플릿은 AI 전용이 아니라 혼성 팀을 전제한다. 운영 규칙은 세 가지다.

1. **작업 단위**: AI에게 맡기는 단위는 "테이블 설계 → 생성 → 비즈니스 로직 차이분"이다.
   생성물의 구조·네이밍을 바꾸는 작업은 AI에게 시키지 않는다 — 그건 규약 변경이고, 사람이 결정한다.
2. **규약 확장 절차**: 규약 밖의 첫 예외(조인 DTO, 복잡 쿼리 등)를 만나면 그 자리에서
   규칙을 정해 `CLAUDE.md`에 한 줄 추가한다. 규약이 침묵하는 영역이 드리프트의 시작점이다.
3. **리뷰 기준**: PR 리뷰의 첫 질문은 "이 코드가 생성물과 같은 모양인가"다.
   규약 위반은 스타일 지적이 아니라 결함으로 다룬다 — AI가 그 코드를 학습 표본으로 삼기 때문이다.

## 7. 규약 전문

AI/개발자 공용 규약 명세는 **[CLAUDE.md](CLAUDE.md)** — AI 에이전트는 이 파일을 세션마다 자동으로 읽는다.
alias 체계, 표준 컬럼, 계층 책임, DATA_SET/init() 프론트 규약, 제너레이터 사용법이 전부 여기 있다.

---

*이 저장소 자체가 AI(Claude)와의 협업으로 만들어졌고, 커밋 히스토리가 규약이 진화한 과정이다 —
초기 구성 → E2E 검증 → DATA_SET 키 규약 → 페이징 무가공 규약 → 4각 리뷰 리팩토링.*
