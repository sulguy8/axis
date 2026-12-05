package dev.axis.common.util;

import java.util.ArrayList;
import java.util.List;

/**
 * orders("COL ASC, COL2 DESC") 문자열을 허용 컬럼 화이트리스트로 정제한다.
 * 생성된 Service가 목록 조회 전에 반드시 통과시킨다 — ${orders} 원문이 SQL에 닿지 않게.
 */
public final class SortUtil {

	private SortUtil() {
	}

	/** 허용 컬럼만 남긴 ORDER BY 절을 돌려준다. 유효한 항목이 없으면 null (= 정렬 없음) */
	public static String whitelist(String orders, List<String> allowedColumns) {
		if (orders == null || orders.isBlank()) {
			return null;
		}
		List<String> out = new ArrayList<>();
		for (String token : orders.split(",")) {
			String[] parts = token.trim().split("\\s+");
			if (parts.length == 0 || parts[0].isEmpty()) {
				continue;
			}
			String column = parts[0].toUpperCase();
			if (!allowedColumns.contains(column)) {
				continue;
			}
			String direction = parts.length > 1 && "desc".equalsIgnoreCase(parts[1]) ? "DESC" : "ASC";
			out.add(column + " " + direction);
		}
		return out.isEmpty() ? null : String.join(", ", out);
	}
}
