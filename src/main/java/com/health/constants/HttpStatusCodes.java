package com.health.constants;

public class HttpStatusCodes {

	 public static final int STATUS_OK = 200;
	    public static final String MESSAGE_OK = "OK";
	    
	    public static final int STATUS_ACCEPTED = 201;
	    public static final String MESSAGE_ACCEPTED = "Accepted";

	    // 3xx Redirection
	    public static final int STATUS_MOVED_PERMANENTLY = 301;
	    public static final String MESSAGE_MOVED_PERMANENTLY = "Moved Permanently";

	    // 4xx Client Errors
	    public static final int STATUS_BAD_REQUEST = 400;
	    public static final String MESSAGE_BAD_REQUEST = "Bad Request";

	    public static final int STATUS_UNAUTHORIZED = 401;
	    public static final String MESSAGE_UNAUTHORIZED = "Unauthorized";

	    public static final int STATUS_FORBIDDEN = 403;
	    public static final String MESSAGE_FORBIDDEN = "Forbidden";

	    public static final int STATUS_NOT_FOUND = 404;
	    public static final String MESSAGE_NOT_FOUND = "Not Found";

	    public static final int STATUS_METHOD_NOT_ALLOWED = 405;
	    public static final String MESSAGE_METHOD_NOT_ALLOWED = "Method Not Allowed";

	    public static final int STATUS_CONFLICT = 409;
	    public static final String MESSAGE_CONFLICT = "Conflict";

	    public static final int STATUS_RATE_LIMIT = 429;
	    public static final String MESSAGE_RATE_LIMIT = "Rate limit exceeded. Try again in 60 seconds.";
	    
	    // 5xx Server Errors
	    public static final int STATUS_INTERNAL_SERVER_ERROR = 500;
	    public static final String MESSAGE_INTERNAL_SERVER_ERROR = "Internal Server Error";

	    public static final int STATUS_NOT_IMPLEMENTED = 501;
	    public static final String MESSAGE_NOT_IMPLEMENTED = "Not Implemented";

	    public static final int STATUS_SERVICE_UNAVAILABLE = 503;
	    public static final String MESSAGE_SERVICE_UNAVAILABLE = "Service Unavailable";

	    // Add more status codes and messages as needed
	    
	    public static final String SUCCESS = "Success";
	    public static final String FAILED = "Failed";

	    private HttpStatusCodes() {
	        // Private constructor to prevent instantiation
	    }
}


