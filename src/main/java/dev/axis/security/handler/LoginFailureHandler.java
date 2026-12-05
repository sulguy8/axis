package dev.axis.security.handler;

import java.io.IOException;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import dev.axis.common.response.ApiResponse;
import dev.axis.common.response.JsonResponseWriter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

/**
 * 로그인 실패 시 JSON 응답(ApiResponse 봉투, HTTP 401).
 */
@Component
@RequiredArgsConstructor
public class LoginFailureHandler implements AuthenticationFailureHandler {

	private final JsonResponseWriter jsonWriter;

	@Override
	public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
			AuthenticationException exception) throws IOException {
		String message;
		if (exception instanceof BadCredentialsException || exception instanceof UsernameNotFoundException) {
			message = "아이디 혹은 비밀번호가 일치하지 않습니다.";
		} else if (exception instanceof LockedException) {
			message = "잠긴 계정입니다. 관리자에게 문의하세요.";
		} else if (exception instanceof DisabledException) {
			message = "비활성화된 계정입니다.";
		} else {
			message = "로그인에 실패했습니다. 다시 시도해주세요.";
		}
		jsonWriter.write(response, HttpServletResponse.SC_UNAUTHORIZED, ApiResponse.error(message));
	}
}
