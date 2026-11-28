package com.health.exception;

import com.health.constants.ResponseMessage;

@SuppressWarnings("serial")
public class GlobalException extends RuntimeException {

	private final ResponseMessage uiCode;

	public GlobalException(String message, Long id) {
		super(message + id);
		this.uiCode = ResponseMessage.INTERNAL_SERVICE_ERROR;
	}

	public GlobalException(String msg) {
		super(msg);
		this.uiCode = ResponseMessage.INTERNAL_SERVICE_ERROR;
	}

	public GlobalException(ResponseMessage uiCode) {
		super(uiCode.getMessage());
		this.uiCode = uiCode;
	}
	
	public GlobalException(ResponseMessage uiCode, String msg) {
		super(msg);
		this.uiCode = uiCode;
	}

	public ResponseMessage getUiCode() {
		return uiCode;
	}

}
