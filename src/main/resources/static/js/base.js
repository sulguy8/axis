/*
 * AXIS 공용 fetch 래퍼. 모든 API 호출은 api()를 통한다.
 * - 모든 응답은 ApiResponse 봉투 {success, data, message} — 성공 시 data만 반환
 * - 실패는 삼키지 않고 throw (fail-loud)
 * - 쓰기 요청은 CSRF 토큰(meta 태그) 자동 동봉
 * - 401이면 로그인 화면으로 리다이렉트
 *
 * 사용:
 *   const list = await api('/api/usis?pageNum=1');
 *   await api('/api/usi', { method: 'POST', body: { usiName: '...' } });
 *   await api('/api/auth/login', { method: 'POST', form: { usiId: 'a', usiPw: 'b' } });
 */
async function api(url, opts) {
	opts = opts || {};
	const method = (opts.method || 'GET').toUpperCase();
	const headers = Object.assign({}, opts.headers);
	let body;

	if (method !== 'GET') {
		const csrf = document.querySelector('meta[name="_csrf"]');
		const csrfHeader = document.querySelector('meta[name="_csrf_header"]');
		if (csrf && csrfHeader && csrf.content) {
			headers[csrfHeader.content] = csrf.content;
		}
		if (opts.form) {
			body = new URLSearchParams(opts.form);
		} else if (opts.body !== undefined) {
			headers['Content-Type'] = 'application/json;charset=UTF-8';
			body = JSON.stringify(opts.body);
		}
	}

	const res = await fetch(url, { method: method, headers: headers, body: body });

	if (res.status === 401) {
		let msg = '로그인이 필요합니다.';
		try {
			const env = await res.json();
			if (env && env.message) msg = env.message;
		} catch (ignore) { /* empty body */ }
		if (location.pathname !== '/login') {
			location.href = '/login';
		}
		throw new Error(msg);
	}

	const envelope = await res.json();
	if (!envelope.success) {
		throw new Error(envelope.message || 'API 오류가 발생했습니다.');
	}
	return envelope.data;
}
