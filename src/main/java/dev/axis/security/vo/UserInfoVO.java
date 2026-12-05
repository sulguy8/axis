package dev.axis.security.vo;

import java.io.Serializable;
import java.util.Collection;
import java.util.Collections;

import org.apache.ibatis.type.Alias;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import dev.axis.common.vo.CommonVO;
import lombok.Getter;
import lombok.Setter;

/**
 * USER_INFO (alias: usi) 테이블의 로그인 사용자.
 * AXIS 표준 규약(테이블 alias 접두 컬럼 + CommonVO 공통 컬럼)의 첫 번째 적용 예시이기도 하다.
 * Spring Session(Redis)에 직렬화되어 저장되므로 Serializable을 구현한다.
 */
@Getter
@Setter
@Alias("usi")
public class UserInfoVO extends CommonVO implements UserDetails, Serializable {

	private static final long serialVersionUID = 1L;

	private Integer usiNum;    // USI_NUM   INT PK auto_increment
	private String usiId;      // USI_ID    VARCHAR(50) 로그인 아이디
	@JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
	private String usiPw;      // USI_PW    VARCHAR(100) BCrypt 해시 [hidden]
	private String usiName;    // USI_NAME  VARCHAR(50) 사용자 이름
	private String usiEmail;   // USI_EMAIL VARCHAR(100)
	private String usiRole;    // USI_ROLE  VARCHAR(20) USER | ADMIN

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		String role = usiRole == null ? "USER" : usiRole;
		return Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + role));
	}

	@Override
	@JsonIgnore
	public String getPassword() {
		return this.usiPw;
	}

	@Override
	public String getUsername() {
		return this.usiId;
	}

	@Override
	public boolean isEnabled() {
		return active == null || active == 1;
	}
}
