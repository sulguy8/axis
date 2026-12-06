package dev.axis.common.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * 화면(View) 라우팅 전용. 데이터는 전부 /api/** 가 책임진다.
 * 규약: 생성된 도메인 화면은 GET /view/{alias} → templates/domain/{alias}/{alias}.html
 * (MVC의 View라는 보편 어휘라 구조를 몰라도 추측 가능 — 데이터는 /api, 화면은 /view)
 */
@Controller
public class PageController {

	@GetMapping("/")
	public String home() {
		return "redirect:/generate";
	}

	@GetMapping("/login")
	public String login() {
		return "auth/login";
	}

	@GetMapping("/generate")
	public String generator() {
		return "generate/generator";
	}

	@GetMapping("/view/{alias}")
	public String domainPage(@PathVariable String alias) {
		return "domain/" + alias + "/" + alias;
	}
}
