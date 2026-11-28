package com.health.external.dto;

import java.util.Date;

import org.springframework.http.ResponseEntity;

import com.google.gson.Gson;
import com.health.constants.ResponseMessage;
import com.health.constants.HttpStatusCodes;
import lombok.Data;

@Data
public class ResponseDTO<T> {

    // Use a singleton Gson instance
    private static final Gson gson = new Gson();
    
    private Date timeStamp;
    private Integer httpStatusCode;
    private String responseCode;
    private String message;
    private T result;   

    // Constructor to initialize all the fields
    public ResponseDTO(Date timeStamp, Integer httpStatusCode, String responseCode, String message, T result) {
        this.timeStamp = timeStamp;
        this.httpStatusCode = httpStatusCode;
        this.message = message;
        this.result = result;
        this.responseCode = responseCode;
    }

    // Success response
    public static <T> ResponseDTO<T> success(T result, ResponseMessage uiCodes) {
        return new ResponseDTO<>(new Date(), HttpStatusCodes.STATUS_OK, uiCodes.getCode(), uiCodes.getMessage(), result);
    }
    
    public static <T> ResponseDTO<T> success(T result, ResponseMessage uiCodes, String successMsg) {
        return new ResponseDTO<>(new Date(), HttpStatusCodes.STATUS_OK, uiCodes.getCode(), successMsg, result);
    }

    // Created response
    public static <T> ResponseDTO<T> created(T result, ResponseMessage uiCodes) {
        return new ResponseDTO<>(new Date(), HttpStatusCodes.STATUS_ACCEPTED, uiCodes.getCode(), uiCodes.getMessage(), result);
    }

    // Error response
    public static <T> ResponseDTO<T> error(ResponseMessage uiCodes) {
        return new ResponseDTO<>(new Date(), uiCodes.getStatusCode(), uiCodes.getCode(), uiCodes.getMessage(), null);
    }
    
    public static <T> ResponseDTO<T> error(T result, ResponseMessage uiCodes) {
        return new ResponseDTO<>(new Date(), uiCodes.getStatusCode(), uiCodes.getCode(), uiCodes.getMessage(), result);
    }

    // Convert ResponseDTO to a ResponseEntity with a JSON body
    public static ResponseEntity<Object> gsonResponse(ResponseDTO<Object> responseData) {
        return ResponseEntity.status(responseData.getHttpStatusCode()).body(gson.toJson(responseData)); // Convert responseData to JSON
    }
}
