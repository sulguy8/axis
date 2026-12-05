package dev.axis.common.response;

/**
 * 모든 API 응답의 단일 봉투. 프론트 base.js의 api()가 이 봉투를 벗겨 data만 반환한다.
 */
public record ApiResponse<T>(boolean success, T data, String message) {

	public static <T> ApiResponse<T> ok(T data) {
		return new ApiResponse<>(true, data, null);
	}

	public static <T> ApiResponse<T> error(String message) {
		return new ApiResponse<>(false, null, message);
	}
}
