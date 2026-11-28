package com.health.filter;

import java.io.IOException;
import java.util.Arrays;
import java.util.Optional;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;
import com.google.gson.Gson;
import com.health.auth.service.CustomUserDetailsService;
import com.health.auth.service.UserCacheService;
import com.health.auth.service.UserContextHolder;
import com.health.common.repository.AuthorizationRepository;
import com.health.config.EndPointUrlConstants;
import com.health.constants.AppConstants;
import com.health.constants.ResponseMessage;
import com.health.exception.ErrorDetailsDto;
import com.health.exception.GlobalException;
import com.health.subscription.repository.PartySubscriptionPlanRepository;
import com.health.subscription.service.SubscriptionService;
import com.health.users.repository.UserLoginRepository;
import com.health.util.CurrentUserUtils;
import com.health.util.JwtUtils;
import com.health.util.Utils;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.security.SignatureException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class JWTAuthenticationFilter extends OncePerRequestFilter {

    private static final String BEARER_PREFIX = "Bearer ";
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    private final JwtUtils jwtUtils;
    private final CustomUserDetailsService customUserDetailsService;
	private final SubscriptionService subscriptionservice;
    private final Gson gson;
    private final UserCacheService userCacheService;
    
    private final UserLoginRepository userLoginRepository;
	private final PartySubscriptionPlanRepository partySubscriptionPlanRepository;
    private final AuthorizationRepository authorizationRepository;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.startsWith("/v1/api/admin");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        try {
            String path = request.getRequestURI();
            if (isAnonymousEndpoint(path)) {
                filterChain.doFilter(request, response);
                return;
            }

            String token = extractToken(request);
            if (Utils.isEmpty(token)) {
                throw new GlobalException(ResponseMessage.JWT);
            }

            String userId = jwtUtils.extractUsername(token);
            if (Utils.isEmpty(userId)) {
                throw new GlobalException(ResponseMessage.UNAUTHENTICATED, "Invalid token: user ID not found.");
            }

            if (SecurityContextHolder.getContext().getAuthentication() == null) {
                authenticateUser(request, token, userId);
            }
            checkForceLogout(token, userId);
            loadUserCache(userId);

            // Optional authorization based on action header
            //String action = extractAction(request);
            
            if(!isAuthenticatedEndpoint(path)) {
	            String action = extractAction(request);
	            //if(!Utils.isEmpty(action)) {
	            	authorizeUser(action);
	            //}
            }

            filterChain.doFilter(request, response);
        } catch (GlobalException ex) {
            sendErrorResponse(response, ex.getUiCode().getStatusCode(), ex.getMessage(), ex.getUiCode().getCode());
        } catch (Exception ex) {
            handleException(response, ex);
        } finally {
            UserContextHolder.clear();
        }
    }

    private boolean isAnonymousEndpoint(String path) {
        return Arrays.stream(EndPointUrlConstants.ANONYMOUS_ENDPOINTS)
                     .anyMatch(pattern -> pathMatcher.match(pattern, path));
    }
    
    private boolean isAuthenticatedEndpoint(String path) {
        return Arrays.stream(EndPointUrlConstants.AUTHENTICATED_ENDPOINTS)
                     .anyMatch(pattern -> pathMatcher.match(pattern, path));
    }

    private String extractToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        return (header != null && header.startsWith(BEARER_PREFIX))
                ? header.substring(BEARER_PREFIX.length())
                : null;
    }

    private void authenticateUser(HttpServletRequest request, String token, String userId) {
        UserDetails userDetails = customUserDetailsService.loadUserByUsername(userId);
        if (!"web".equals(jwtUtils.extractPlatformFromToken(token)) && !jwtUtils.validateToken(token, userDetails)) {
            throw new GlobalException(ResponseMessage.JWT);
        }

        UsernamePasswordAuthenticationToken authenticationToken =
                new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
        authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(authenticationToken);

//        log.info("Authenticated User: {} with Roles: {}", userId, userDetails.getAuthorities());
    }

    /**
     * Checks if the user has been force-logged-out by admin ("Close All Active Sessions").
     * Rejects the request if:
     *   - UserLogin.hasLoggedOut == 'Y'
     *   - Token was issued before UserLogin.forceLogoutAt
     */
    private void checkForceLogout(String token, String userId) {
        userLoginRepository.findByUserLoginId(userId).ifPresent(userLogin -> {
            // Check 1: HAS_LOGGED_OUT flag
            if ("Y".equalsIgnoreCase(userLogin.getHasLoggedOut())) {
                SecurityContextHolder.clearContext();
                throw new GlobalException(ResponseMessage.INVALID_SESSION);
            }

            // Check 2: Token issued before force-logout timestamp
            if (userLogin.getForceLogoutAt() != null) {
                java.util.Date tokenIssuedAt = jwtUtils.extractIssuedAt(token);
                java.util.Date forceLogoutDate = java.sql.Timestamp.valueOf(userLogin.getForceLogoutAt());
                if (tokenIssuedAt != null && tokenIssuedAt.before(forceLogoutDate)) {
                    SecurityContextHolder.clearContext();
                    throw new GlobalException(ResponseMessage.INVALID_SESSION);
                }
            }
        });
    }

    private void loadUserCache(String userId) {
        userCacheService.getUserData(userId).ifPresentOrElse(
                UserContextHolder::setUser,
                () -> { throw new GlobalException(ResponseMessage.INVALID_SESSION); }
        );
    }

    private String extractAction(HttpServletRequest request) {
        String action = request.getHeader("Action");
        if (Utils.isEmpty(action)) {
            throw new GlobalException(ResponseMessage.UNAUTHORIZED, "Missing required action for authorization.");
        }
        return action;
    }
    
    public static boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }


    private void authorizeUser(String action) {
        String userRole = Utils.isValidateRole(CurrentUserUtils.getAdjustedRole());
        String userPlan = Utils.formatSubscriptionPlan(CurrentUserUtils.getPlan());
        String accountStatus = CurrentUserUtils.getAccountStatus();
        String parentId = CurrentUserUtils.getParentId();
        String subscriptionStatus = CurrentUserUtils.getSubscriptionStatus();
        
        Object[] subData = getSubscriptionData(parentId);
        
        if(Utils.currentTimeNow() > Long.parseLong(subData[1].toString()) ) {
    	    subscriptionStatus = subscriptionservice.checkStripeSubscriptionStatus(parentId);
    	}

        if("trial".equalsIgnoreCase(subscriptionStatus) || "trialing".equalsIgnoreCase(subscriptionStatus)) {
        	userPlan = "TRIAL";
        }
        
        String adjustedRole = "HOSPITAL".equalsIgnoreCase(userRole) ? "HOSPITAL_OWNER" : userRole;
        adjustedRole = adjustedRole.replace("-", "_");

        Optional<String> resultOpt = authorizationRepository.checkAuthorization(action, userPlan, adjustedRole);

        String result = resultOpt.orElseThrow(() -> new GlobalException(ResponseMessage.UNAUTHORIZED));

        
	    if (result.equalsIgnoreCase("Allowed")) {
	    	if(isEmpty(accountStatus)) {
	    		throw new GlobalException(ResponseMessage.CONTACT_ADMIN);
	    	}

			if ("canceled".equals(subscriptionStatus)) {
				if (AppConstants.OWNER_ROLES.contains(userRole.trim())) {
					throw new GlobalException(ResponseMessage.UPGRADE_PLAN);
				} else {
					throw new GlobalException(ResponseMessage.PLAN_ENDED);
				}
			}

			if ("past_due".equals(subscriptionStatus) && subData != null) {
				long cycleEnd = Long.parseLong(subData[1].toString());
				long gracePeriodEndTs = cycleEnd + (7L * 24 * 60 * 60);
				if (Utils.currentTimeNow() > gracePeriodEndTs) {
					if (AppConstants.OWNER_ROLES.contains(userRole.trim())) {
						throw new GlobalException(ResponseMessage.UPGRADE_PLAN);
					} else {
						throw new GlobalException(ResponseMessage.PLAN_ENDED);
					}
				}
			}
		}
	    
        switch (result) {
            case "PLAN_DENIED" -> throw new GlobalException(ResponseMessage.PLAN_RESTRICTED);
            case "ROLE_DENIED" -> throw new GlobalException(ResponseMessage.INSUFFICIENT_PRIVILEGES);
//            case "ALLOWED" -> log.info("Authorization successful for action: {}", action);
            case "ALLOWED" -> {}
            default -> throw new GlobalException(ResponseMessage.UNAUTHORIZED, "Authorization check failed.");
        }
    }
     
	private Object[] getSubscriptionData(String subscriptionPartyId) {
	    return partySubscriptionPlanRepository
	        .findSubStatusAndCycleEndByPartyId(subscriptionPartyId)
	        .stream().findFirst().orElse(null);
	}

    private void handleException(HttpServletResponse response, Exception ex) throws IOException {
        ResponseMessage errorCode = switch (ex) {
            case SignatureException ignored -> ResponseMessage.TOKEN_VALIDATION_FAILED;
            case ExpiredJwtException ignored -> ResponseMessage.JWT;
            default -> ResponseMessage.UNAUTHENTICATED;
        };
        sendErrorResponse(response, errorCode.getStatusCode(), errorCode.getMessage(), errorCode.getCode());
    }

    private void sendErrorResponse(HttpServletResponse response, int status, String message, String code) throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(gson.toJson(ErrorDetailsDto.setErrorDetails(status, message, "", code)));
    }
}