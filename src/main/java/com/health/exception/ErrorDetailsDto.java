package com.health.exception;

import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ErrorDetailsDto {
	
	private Date timeStamp;
	private Integer httpStatusCode;
	private String responseCode;
	private String message;
	private String path;
	

	public static ErrorDetailsDto setErrorDetails(Integer httpStatusCode, String message,String path,String responseCode) {
		return new ErrorDetailsDto(new Date(), httpStatusCode, responseCode , message, path);
	}

}