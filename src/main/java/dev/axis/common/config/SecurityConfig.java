package dev.axis.common.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

import dev.axis.common.response.ApiResponse;
import dev.axis.common.response.JsonResponseWriter;
import dev.axis.security.handler.LoginFailureHandler;
import dev.axis.security.handler.LoginSuccessHandler;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

/**
 * 세션 기반 시큐리티. 세션 저장소는 Spring Session(Redis).
 * - 로그인: POST /api/auth/login (usiId / usiPw) → JSON 응답
 * - 미인증: 화면은 /login 리다이렉트, /api/** 는 401 JSON
 * - CSRF: 활성. 토큰은 layout의 meta 태그로 노출되고 base.js가 쓰기 요청에 헤더로 동봉한다.
 */
@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

	@Value("${security.permit-all}")
	private String[] permitAlls;

	private final LoginSuccessHandler loginSuccessHandler;
	private final LoginFailureHandler loginFailureHandler;
	private final JsonResponseWriter jsonWriter;

	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
			.authorizeHttpRequests(auth -> auth
				.requestMatchers(permitAlls).permitAll()
				.anyRequest().authenticated())
			.csrf(Customizer.withDefaults())
			.formLogin(form -> form
				.loginPage("/login")
				.loginProcessingUrl("/api/auth/login")
				.usernameParameter("usiId")
				.passwordParameter("usiPw")
				.successHandler(loginSuccessHandler)
				.failureHandler(loginFailureHandler))
			.logout(logout -> logout
				.logoutUrl("/api/auth/logout")
				.logoutSuccessUrl("/login"))
			.exceptionHandling(e -> e.defaultAuthenticationEntryPointFor(
				(request, response, ex) -> jsonWriter.write(response, HttpServletResponse.SC_UNAUTHORIZED,
					ApiResponse.error("로그인이 필요합니다.")),
				PathPatternRequestMatcher.withDefaults().matcher("/api/**")));
		return http.build();
	}
}
