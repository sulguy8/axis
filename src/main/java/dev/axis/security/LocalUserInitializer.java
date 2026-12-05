package dev.axis.security;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import dev.axis.security.mapper.UserInfoMapper;
import dev.axis.security.vo.UserInfoVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * local 프로필 전용. 기동 시 admin 계정이 없으면 생성한다 (admin / admin1234!).
 */
@Slf4j
@Component
@Profile("local")
@RequiredArgsConstructor
public class LocalUserInitializer implements CommandLineRunner {

	private final UserInfoMapper userInfoMapper;
	private final PasswordEncoder passwordEncoder;

	@Override
	public void run(String... args) {
		if (userInfoMapper.selectUSIByUsiId("admin") != null) {
			return;
		}
		UserInfoVO admin = new UserInfoVO();
		admin.setUsiId("admin");
		admin.setUsiPw(passwordEncoder.encode("admin1234!"));
		admin.setUsiName("관리자");
		admin.setUsiRole("ADMIN");
		userInfoMapper.insertUSI(admin);
		log.info("[AXIS] local admin 계정 생성: admin / admin1234!");
	}
}
