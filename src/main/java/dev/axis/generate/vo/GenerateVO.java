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
	private String tableSchema;
	private String tableName;
	private String columnName;
	private Integer ordinalPosition;
	private String dataType;
	private Long characterMaximumLength;
	private String columnKey;    // PRI | UNI | MUL | null
	private String isNullable;   // YES | NO
	private String columnComment;

	// 제너레이터 계산 값
	private String varName;      // USI_ID → usiId (Java 필드명)
	private String javaType;     // String | Integer | Long | Double | LocalDateTime
	private String type;         // pk | ro | num | dbl | ed | tx | dt (화면 컨트롤 힌트 겸 생성 제어)
	private boolean hidden;      // COMMENT에 [hidden] → 응답 직렬화 제외 + 화면 미표시
}
