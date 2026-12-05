package dev.axis.generate.config;

import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Getter;
import lombok.Setter;

/**
 * 제너레이터 설정 (application.yml의 generate.*).
 * 분류 규약(DB 타입 → Java 타입, 감사 컬럼)은 코드가 아니라 여기(설정)가 결정한다.
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "generate")
public class GenerateProperties {

	/** 생성 코드의 베이스 패키지 (도메인 코드는 {base-package}.domain.{alias} 아래 생성) */
	private String basePackage;

	/** 읽기 전용(ro) 감사 컬럼 — VO 선언·insert/update 대상에서 제외, SQL이 자동 기록 */
	private List<String> roColumns = new ArrayList<>();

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
