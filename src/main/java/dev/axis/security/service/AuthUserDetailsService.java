package dev.axis.security.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import dev.axis.security.mapper.UserInfoMapper;
import dev.axis.security.vo.UserInfoVO;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthUserDetailsService implements UserDetailsService {

	private final UserInfoMapper userInfoMapper;

	@Override
	public UserDetails loadUserByUsername(String usiId) throws UsernameNotFoundException {
		UserInfoVO user = userInfoMapper.selectUSIByUsiId(usiId);
		if (user == null) {
			throw new UsernameNotFoundException("존재하지 않는 사용자입니다: " + usiId);
		}
		return user;
	}
}
