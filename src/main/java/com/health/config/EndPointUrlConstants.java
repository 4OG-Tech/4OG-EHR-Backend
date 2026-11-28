package com.health.config;

public class EndPointUrlConstants {

	private EndPointUrlConstants() {
	}
	
	
	public static final String[] ANONYMOUS_ENDPOINTS = {
			"/v1/auth/generateToken","/v1/auth/verifyCaptcha","/v1/auth/refresh-token","/v1/api/all","/resources/static/**","/swagger-ui/**","/api-docs/**",
			//Home API
			"/v1/auth/signup","/v1/auth/signin","/v1/auth/verify/password","/v1/auth/password","/v1/auth/password/forgot", "/v1/auth/verify/auxiliary/invite",
			"/v1/auth/signup/otp/send", "/v1/auth/signup/otp/re-send", "/v1/auth/signup/otp/verify","/v1/website/save-demo-request-form",
			//patient Intakes form API
			"/v1/patient-intake-form/**",//"/v1/reports/*",
			//Email-Images
			"/v1/common/branding/logo", "/email/**", "/logo/**",
			// WebSocket handshake endpoint
		    "/ws/**","/topic/**",
		    // Chatbot API endpoints (anonymous for help functionality)
			"/v1/api/chat/query","/v1/api/chat/feedback","/v1/api/chat/feedback-with-files","/v1/api/chat/history/**","/v1/api/chat/suggestions","/v1/api/chat/health"
			};
	
	public static final String[] AUTHENTICATED_ENDPOINTS = {
			"/v1/subscription/card/edit","/v1/subscription/plan-details","/v1/subscription/plans","/v1/subscription/details",
			"/v1/subscription/users","/v1/subscription/create/intent","/v1/subscription/card/get","/v1/common/signout",
			"/v1/subscription/upcoming/payment","/v1/subscription/currency/history","/v1/subscription/trialEnd", "/v1/subscription/plan-limit","/v1/common/check-quick-tour",
			"/v1/auth/account/terms"
			};

    protected static final String[] AUTHENTICATED_GET_ENDPOINTS = {"" ,  "" };

    protected static final String[] AUTHENTICATED_POST_ENDPOINTS = {
        "/mpin/*","/analyse/*","/url","/fssai"
    };

    protected static final String[] AUTHENTICATED_PUT_ENDPOINTS = {"/client-address/{clientId}"};

    protected static final String[] ANONYMOUS_PUT_ENDPOINTS = { "/login/otp/refresh", "profile-info/{clientId}" };

    protected static final String[] AUTHENTICATED_DELETE_ENDPOINTS = { "/{entity}/{entityId}/images" };
}
