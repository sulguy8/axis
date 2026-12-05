package dev.axis.common.util;

/**
 * AXIS 네이밍 규약 변환의 단일 구현. (USER_INFO → UserInfo / userInfo, usi → Usi)
 */
public final class NamingUtils {

	private NamingUtils() {
	}

	/** USER_INFO → UserInfo */
	public static String toPascal(String snake) {
		StringBuilder sb = new StringBuilder();
		for (String part : snake.toLowerCase().split("_")) {
			if (part.isEmpty()) continue;
			sb.append(capitalize(part));
		}
		return sb.toString();
	}

	/** USI_ID → usiId */
	public static String toCamel(String snake) {
		String pascal = toPascal(snake);
		return Character.toLowerCase(pascal.charAt(0)) + pascal.substring(1);
	}

	/** usi → Usi */
	public static String capitalize(String s) {
		return Character.toUpperCase(s.charAt(0)) + s.substring(1);
	}
}
