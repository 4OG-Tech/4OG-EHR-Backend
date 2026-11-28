package com.health.filter;

import java.io.IOException;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import com.jayway.jsonpath.internal.Utils;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
@Order(value = Ordered.HIGHEST_PRECEDENCE)
public class CORSFilter implements Filter  {

	@Override
	public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain chain)
			throws IOException, ServletException {
		HttpServletResponse response = (HttpServletResponse) servletResponse;
		HttpServletRequest request = (HttpServletRequest) servletRequest;
		  String origin = request.getHeader("Origin");
		  if (!	Utils.isEmpty(origin)) {
		        response.setHeader("Access-Control-Allow-Origin", origin);
		        response.setHeader("Access-Control-Allow-Credentials", "true");

		  } else {
		        response.setHeader("Access-Control-Allow-Origin", "*");
		  }
		response.setHeader("Access-Control-Allow-Methods", "POST, PUT, GET, OPTIONS, DELETE");
		response.setHeader("Access-Control-Max-Age", "3600");
		response.setHeader("Access-Control-Expose-Headers", "Content-Disposition, Content-Length, Content-Type, , Sec-WebSocket-Key, Sec-WebSocket-Version, Sec-WebSocket-Extensions, t");
        response.setHeader("Access-Control-Allow-Headers",
                "Authorization,Origin, X-Requested-With, Content-Type, Accept,Action, Sec-WebSocket-Key, Sec-WebSocket-Version, Sec-WebSocket-Extensions, t");
		if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
			response.setStatus(HttpServletResponse.SC_OK);
		} else {
			chain.doFilter(servletRequest, servletResponse);
		}
	}

}
