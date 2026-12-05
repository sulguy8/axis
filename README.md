# AXIS

> **AI-friendly full-stack web template** — 테이블 하나로 백엔드 5종 + 화면 1종이 규약대로 생성되는 Spring Boot 템플릿

AI와 협업할 때 가장 비싼 비용은 "AI가 프로젝트 구조를 파악하는 데 쓰는 컨텍스트"다.
AXIS는 그 비용을 설계로 제거한다:

- **DB 스키마 = 단일 진실 소스.** 테이블명과 3글자 alias만 알면 모든 파일의 위치·이름·URL·SQL id가 예측된다.
- **규약은 문서가 아니라 실행 가능한 템플릿**(`velocity/generate/*.vm`)으로 존재한다. 규약 위반이 구조적으로 불가능하다.
- **반복 CRUD는 제너레이터가 생성**하고, 사람과 AI는 비즈니스 로직 차이분만 작성한다.

## 구성

| 영역 | 내용 |
|---|---|
| 기반 | Java 21 · Spring Boot 4.2 · Gradle 9 |
| 데이터 | MariaDB · MyBatis · PageHelper |
| 인증 | Spring Security (세션) · Spring Session Redis · CSRF |
| 뷰 | Thymeleaf (프레임워크/빌드 없음) · `DATA_SET`/`init()` 패턴 |
| 생성기 | Apache Velocity — 테이블 → Controller/Service/VO/Mapper/XML/화면 |

## 빠른 시작

```bash
docker run -d --name axis-db -e MARIADB_ROOT_PASSWORD=root -e MARIADB_DATABASE=axis \
  -e MARIADB_USER=axis -e MARIADB_PASSWORD=axis -p 3306:3306 mariadb
docker run -d --name axis-redis -p 6379:6379 redis
# src/main/resources/db/schema.sql 적용 후
./gradlew bootRun
```

http://localhost:8081 → `admin / admin1234!` 로그인 → **Generator** 화면에서
`SAMPLE_TEMPLATE` + `sat` 입력 → 전체 생성 → 재기동 → `/d/sat` 에서 생성된 화면 확인.

## 규약 전문

AI/개발자 공용 규약 명세는 [CLAUDE.md](CLAUDE.md) 참고. (AI 에이전트는 이 파일을 자동으로 읽는다.)
