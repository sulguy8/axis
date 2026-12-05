package dev.axis.generate.controller;

import java.util.List;

import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import dev.axis.common.response.ApiResponse;
import dev.axis.generate.service.GenerateService;
import dev.axis.generate.vo.GenerateReqVO;
import dev.axis.generate.vo.GenerateResVO;
import dev.axis.generate.vo.GenerateVO;
import lombok.RequiredArgsConstructor;

/**
 * 코드 제너레이터 API. 프로젝트 소스에 파일을 쓰는 개발 도구이므로 local 프로필에서만 활성화된다.
 */
@RestController
@Profile("local")
@RequiredArgsConstructor
public class GenerateController {

	private final GenerateService generateService;

	/** 생성 전 컬럼 메타데이터 미리보기 */
	@GetMapping("/generate/columns")
	public ApiResponse<List<GenerateVO>> columns(@ModelAttribute GenerateReqVO req) {
		return ApiResponse.ok(generateService.selectTableColumns(req));
	}

	/** 전체 생성: 백엔드 5종 + 화면 1종 */
	@PostMapping("/generate/all")
	public ApiResponse<GenerateResVO> generateAll(@RequestBody GenerateReqVO req) {
		return ApiResponse.ok(generateService.generate(req, GenerateService.ALL_TARGETS));
	}

	/** 개별 생성: controller | service | vo | mapper | mapper-xml | html */
	@PostMapping("/generate/{target}")
	public ApiResponse<GenerateResVO> generateOne(@PathVariable String target, @RequestBody GenerateReqVO req) {
		return ApiResponse.ok(generateService.generate(req, List.of(target)));
	}
}
