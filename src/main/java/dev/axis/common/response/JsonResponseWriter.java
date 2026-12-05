package dev.axis.common.response;

import java.io.IOException;

import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.ObjectMapper;

/**
 * MessageConverter 밖(시큐리티 핸들러 등)에서 ApiResponse 봉투를 직렬화하는 단일 창구.
 * 봉투 구조의 원천은 ApiResponse 레코드 하나다 — JSON을 손으로 조립하지 않는다.
 */
@Component
@RequiredArgsConstructor
public class JsonResponseWriter {

	private final ObjectMapper objectMapper;

	public void write(HttpServletResponse response, int status, ApiResponse<?> body) throws IOException {
		response.setStatus(status);
		response.setContentType("application/json;charset=UTF-8");
		response.getWriter().print(objectMapper.writeValueAsString(body));
	}
}
