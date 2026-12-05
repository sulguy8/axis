package dev.axis.generate.vo;

import lombok.Getter;
import lombok.Setter;

/**
 * INFORMATION_SCHEMA.COLUMNS 한 행 + 제너레이터가 계산한 매핑 결과.
 */
@Getter
@Setter
public class GenerateVO {
	// INFORMATION_SCHEMA 원본
	private String columnName;
	private String dataType;
	private String columnKey;    // PRI | UNI | MUL | null
	private String columnComment;

	// 제너레이터 계산 값
	private String varName;      // USI_ID → usiId (Java 필드명)
	private String javaType;     // String | Integer | Long | Double | LocalDateTime
	private String type;         // pk | ro | num | dbl | ed | tx | dt (화면 컨트롤 힌트 겸 생성 제어)
	private boolean hidden;      // COMMENT에 [hidden] → 응답 직렬화 제외 + 화면 미표시

	// 템플릿 판별용 — "무엇이 어디에 포함되는가"의 단일 원천 (GenerateService.enrich가 계산)
	private boolean voField;     // VO 필드로 선언 (ro·ACTIVE 제외)
	private boolean writable;    // insert/update 대상 (ro·pk·ACTIVE 제외)
	private boolean displayed;   // 목록 화면 표시 (ro·ACTIVE·hidden 제외)
	private boolean searchable;  // 검색 조건 입력 (ed 타입이면서 hidden 아님)
}
