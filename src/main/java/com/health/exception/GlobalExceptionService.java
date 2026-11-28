package com.health.exception;

import org.springframework.stereotype.Service;
import com.health.constants.ResponseMessage;

@Service
public class GlobalExceptionService {

    /**
     * Retrieves error details based on the exception type.
     *
     * @param ex   The exception that occurred.
     * @param path The API request path.
     * @return The error details response.
     */
	public ErrorDetailsDto getErrorDetails(Exception ex, String path) {
		ErrorDetailsDto errorDetails;
		ResponseMessage errCode = ResponseMessage.INTERNAL_SERVICE_ERROR;
		
		if (ex instanceof GlobalException newException) {
			newException = (GlobalException) ex;
			errCode = newException.getUiCode();
		}

		errorDetails = ErrorDetailsDto.setErrorDetails(errCode.getStatusCode(),
				ex.getMessage() , path,errCode.getCode());

		return errorDetails;

	}
}
