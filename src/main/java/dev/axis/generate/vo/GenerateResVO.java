package dev.axis.generate.vo;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GenerateResVO {
	/** target(controller/service/vo/mapper/mapper-xml/html) → 생성된 코드 */
	private Map<String, String> codes = new LinkedHashMap<>();
	/** 실제 생성된 파일 경로 (프로젝트 루트 기준 상대 경로) */
	private List<String> writtenPaths = new ArrayList<>();
	/** 덮어쓰기 등 사용자에게 알릴 사항 */
	private List<String> notices = new ArrayList<>();
}
