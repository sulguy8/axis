package dev.axis.generate.config;

import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Getter;
import lombok.Setter;

/**
 * 제너레이터 설정 (application.yml의 generate.*).
 * DB 타입 → Java 타입 매핑은 코드가 아니라 여기(설정)가 결정한다.
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "generate")
public class GenerateProperties {

	/** 생성 코드의 베이스 패키지 (도메인 코드는 {base-package}.domain.{alias} 아래 생성) */
	private String basePackage;

	/** 기본 데이터베이스(스키마)명 */
	private String defaultDatabaseName;

	private Convert convert = new Convert();

	@Getter
	@Setter
	public static class Convert {
		private List<String> stringType = new ArrayList<>(); // → String, 화면타입 ed
		private List<String> textType = new ArrayList<>();   // → String, 화면타입 tx
		private List<String> intType = new ArrayList<>();    // → Integer
		private List<String> longType = new ArrayList<>();   // → Long
		private List<String> doubleType = new ArrayList<>(); // → Double
		private List<String> dateType = new ArrayList<>();   // → LocalDateTime
	}
}
