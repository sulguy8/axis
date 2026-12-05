package dev.axis.security.handler;

import java.io.IOException;
import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import dev.axis.common.response.ApiResponse;
import dev.axis.common.response.JsonResponseWriter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

/**
 * 로그인 성공 시 JSON 응답(ApiResponse 봉투). 프론트가 data.url로 이동한다.
 */
@Component
@RequiredArgsConstructor
public class LoginSuccessHandler implements AuthenticationSuccessHandler {

	private final JsonResponseWriter jsonWriter;

	@Override
	public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
			Authentication authentication) throws IOException {
		jsonWriter.write(response, HttpServletResponse.SC_OK, ApiResponse.ok(Map.of("url", "/")));
	}
}
