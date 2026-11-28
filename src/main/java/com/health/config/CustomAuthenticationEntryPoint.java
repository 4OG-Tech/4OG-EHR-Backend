package com.health.config;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import com.google.gson.Gson;
import com.health.constants.AppConstants;
import com.health.constants.HttpStatusCodes;
import com.health.exception.ErrorDetailsDto;
import com.health.constants.ResponseMessage;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint{

		@Override
		public void commence(HttpServletRequest req, HttpServletResponse response, AuthenticationException authException)
				throws IOException, ServletException {

		
			Gson gson = new Gson();
			response.setContentType(AppConstants.MEDIA_TYPE);

			int statusCode;
			
			if (authException instanceof InsufficientAuthenticationException) {
			    // Handle InsufficientAuthenticationException
			    statusCode = HttpStatusCodes.STATUS_UNAUTHORIZED;
			} else {
			    statusCode = HttpStatusCodes.STATUS_FORBIDDEN;
			}

			String path = req.getRequestURI();
			ErrorDetailsDto errorDetails;
			String responseJson = null;

			switch (statusCode) {

			case HttpStatusCodes.STATUS_UNAUTHORIZED:
				// Handle 401 Unauthorized
				response.setStatus(HttpStatusCodes.STATUS_UNAUTHORIZED);
				errorDetails = ErrorDetailsDto.setErrorDetails(HttpStatusCodes.STATUS_UNAUTHORIZED, ResponseMessage.UNAUTHORIZED.getMessage(),
						path,ResponseMessage.UNAUTHORIZED.getCode());
				responseJson = gson.toJson(errorDetails);
				response.getWriter().write(responseJson);
				break;
			case HttpStatusCodes.STATUS_FORBIDDEN:
				// Handle 403 Unauthenticated
				response.setStatus(HttpStatusCodes.STATUS_FORBIDDEN);
				errorDetails = ErrorDetailsDto.setErrorDetails(HttpStatusCodes.STATUS_FORBIDDEN, ResponseMessage.UNAUTHENTICATED.getMessage(),
						path,ResponseMessage.UNAUTHENTICATED.getCode());
				responseJson = gson.toJson(errorDetails);
				response.getWriter().write(responseJson);
				break;
			case HttpStatusCodes.STATUS_NOT_FOUND:
				// Handle 404 Not found
				response.setStatus(HttpStatusCodes.STATUS_NOT_FOUND);
				errorDetails = ErrorDetailsDto.setErrorDetails(HttpStatusCodes.STATUS_NOT_FOUND,
						ResponseMessage.RESOURCE_NOT_FOUND.getMessage(), path,ResponseMessage.RESOURCE_NOT_FOUND.getCode());
				responseJson = gson.toJson(errorDetails);
				response.getWriter().write(responseJson);
				break;
			case HttpStatusCodes.STATUS_SERVICE_UNAVAILABLE:
				// Handle 503 Service unavailable
				response.setStatus(HttpStatusCodes.STATUS_SERVICE_UNAVAILABLE);
				errorDetails = ErrorDetailsDto.setErrorDetails(HttpStatusCodes.STATUS_SERVICE_UNAVAILABLE,
						ResponseMessage.SERVER_UNAVAILABLE.getMessage(), path,ResponseMessage.SERVER_UNAVAILABLE.getCode());
				responseJson = gson.toJson(errorDetails);
				response.getWriter().write(responseJson);
				break;
			default:
				// Handle 500 Internal server error
				response.setStatus(HttpStatusCodes.STATUS_INTERNAL_SERVER_ERROR);
				errorDetails = ErrorDetailsDto.setErrorDetails(HttpStatusCodes.STATUS_INTERNAL_SERVER_ERROR,
						ResponseMessage.INTERNAL_SERVICE_ERROR.getMessage(), path,ResponseMessage.INTERNAL_SERVICE_ERROR.getCode());
				responseJson = gson.toJson(errorDetails);
				response.getWriter().write(responseJson);
				break;
			}

		}
	}



