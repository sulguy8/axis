package dev.axis.generate.vo;

import dev.axis.common.util.NamingUtils;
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

	// 서비스가 주입 (yml generate.base-package)
	private String basePackage;  // dev.axis

	// 이하 전부 입력에서 파생 — 상태를 들고 다니지 않는다 (Velocity가 getter로 접근)
	public String getPascal() {
		return NamingUtils.toPascal(tableName);        // UserInfo
	}

	public String getAliasUpper() {
		return alias.toUpperCase();                    // USI
	}

	public String getAliasPascal() {
		return NamingUtils.capitalize(alias);          // Usi (롬복 getter/setter 네이밍용)
	}

	public String getDomainPackage() {
		return basePackage + ".domain." + alias;       // dev.axis.domain.usi
	}
}
