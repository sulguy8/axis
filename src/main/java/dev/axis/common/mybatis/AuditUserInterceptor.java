package dev.axis.common.mybatis;

import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.SqlCommandType;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Signature;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import dev.axis.common.vo.CommonVO;
import dev.axis.security.vo.UserInfoVO;

/**
 * 감사 컬럼 중 "누가(CREUSR/LMOUSR)"를 자동 기록하는 단일 메커니즘.
 * 날짜/시각(CREDAT 등)은 SQL(DATE_FORMAT)이, 사용자는 이 인터셉터가 채운다 —
 * 파라미터가 CommonVO면 로그인 사용자의 usiNum을 INSERT 시 creusr+lmousr, UPDATE 시 lmousr에 세팅.
 */
@Component
@Intercepts({@Signature(type = Executor.class, method = "update", args = {MappedStatement.class, Object.class})})
public class AuditUserInterceptor implements Interceptor {

	@Override
	public Object intercept(Invocation invocation) throws Throwable {
		MappedStatement ms = (MappedStatement) invocation.getArgs()[0];
		if (invocation.getArgs()[1] instanceof CommonVO vo) {
			Integer usiNum = currentUsiNum();
			if (usiNum != null) {
				if (ms.getSqlCommandType() == SqlCommandType.INSERT) {
					vo.setCreusr(usiNum);
					vo.setLmousr(usiNum);
				} else if (ms.getSqlCommandType() == SqlCommandType.UPDATE) {
					vo.setLmousr(usiNum);
				}
			}
		}
		return invocation.proceed();
	}

	private Integer currentUsiNum() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth != null && auth.getPrincipal() instanceof UserInfoVO user) {
			return user.getUsiNum();
		}
		return null;
	}
}
