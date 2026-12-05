package dev.axis.common.exception;

/**
 * 업무 예외. 메시지가 그대로 ApiResponse.error(message)로 변환되어 프론트에 노출된다.
 */
public class BizException extends RuntimeException {

	public BizException(String message) {
		super(message);
	}

	public BizException(String message, Throwable cause) {
		super(message, cause);
	}
}
