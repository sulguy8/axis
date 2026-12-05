package dev.axis.generate.vo;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class GenerateReqVO {
	// 사용자 입력
	private String tableSchema;  // 비우면 현재 DATABASE()
	private String tableName;    // 예: USER_INFO
	private String alias;        // 예: usi — 소문자 3글자, PK 컬럼({ALIAS}_NUM)과 일치해야 함

	// 서비스가 계산해서 채우는 값 (템플릿에서 사용)
	private String basePackage;    // dev.axis
	private String domainPackage;  // dev.axis.domain.usi
	private String pascal;         // UserInfo
	private String aliasUpper;     // USI
	private String aliasPascal;    // Usi (롬복 getter/setter 네이밍용)
}
