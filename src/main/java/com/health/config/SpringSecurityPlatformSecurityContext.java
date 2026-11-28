package com.health.config;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.service.PlatformSecurityContext;
import com.health.model.entity.UserLogin;
import com.health.users.repository.UserLoginRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SpringSecurityPlatformSecurityContext implements PlatformSecurityContext {
	
	
	private final UserLoginRepository userLoginRepository;
	
	  @Override
	    public UserLogin authenticatedUser() {
	        final SecurityContext context = SecurityContextHolder.getContext();
	        
	        if (context != null) {
	        	
	            final Authentication auth = context.getAuthentication();
	            
	            if (auth != null) {
	            	
	                Object principal = auth.getPrincipal();
	                
	                if (principal instanceof String username) {
	                
	                	username = (String) principal;
	                    
	                	return userLoginRepository.findByUserLoginId(username).orElseThrow();
	                    
	                } else if (principal instanceof UserLogin currentUser) {
	                	
	                	currentUser = (UserLogin) principal;
	                    
	                	return currentUser;
	                }
	            }
	        }

	        throw new GlobalException(ResponseMessage.UNAUTHENTICATED);
	    }


	    
	    @Override
	    public UserLogin getAuthenticatedUserIfPresent() {

	    	UserLogin currentUser = null;
	        final SecurityContext context = SecurityContextHolder.getContext();
	        if (context != null) {
	            final Authentication auth = context.getAuthentication();
	            if (auth != null) {
	                currentUser = (UserLogin) auth.getPrincipal();
	            }
	        }

	        if (currentUser == null) {
	            return null;
	        }

	        return currentUser;
	    }

	 


	

}
