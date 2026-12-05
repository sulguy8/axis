package dev.axis.common.advice;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import dev.axis.security.vo.UserInfoVO;

/**
 * 모든 화면 모델에 로그인 사용자를 "me"로 공급한다 (익명이면 null).
 * 개별 화면 컨트롤러는 화면 고유 모델만 책임진다.
 */
@ControllerAdvice
public class CurrentUserAdvice {

	@ModelAttribute("me")
	public UserInfoVO me(@AuthenticationPrincipal UserInfoVO user) {
		return user;
	}
}
