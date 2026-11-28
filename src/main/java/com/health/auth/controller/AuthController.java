package com.health.auth.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.health.auth.dto.OtpDTO;
import com.health.auth.dto.PasswordDTO;
import com.health.auth.dto.RefreshTokenParam;
import com.health.auth.dto.SignInDTO;
import com.health.auth.dto.SignupDTO;
import com.health.auth.dto.TermsUpdateDTO;
import com.health.auth.service.HomeService;
import com.health.auth.service.JwtService;
import com.health.external.service.CaptchaVerificationService;
import com.health.users.service.PasswordService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {
	
	private final JwtService jwtService;
	private final CaptchaVerificationService captchaService;
	private final HomeService homeService;
	private final PasswordService passwordService; 
	
	@PostMapping("/signup")
	public ResponseEntity<Object> signUp(HttpServletRequest httpRequest,@RequestBody SignupDTO request) throws JsonProcessingException {
       return homeService.signUp(httpRequest,request);
	}
	@PostMapping("/signin")
	public ResponseEntity<Object> signIn(@RequestBody SignInDTO request) {
	    return homeService.signIn(request); 
	}
	  
	@GetMapping("/verify/password")
	public ResponseEntity<Object> verifyEncriptedPassword(@RequestParam("token") String encriptedURl) {
	    return passwordService.verifyEncryptedPassword(encriptedURl); 
	}
	  
	@PostMapping("/password")
	public ResponseEntity<Object> setPassword(@RequestBody PasswordDTO request) {
	    return passwordService.setPassword(request); 
	}
	  
	@PostMapping("password/forgot")
	public ResponseEntity<Object> forgotPassword(@RequestBody PasswordDTO request) {
	    return passwordService.forgotPassword(request); 
	}
	  
	@PostMapping("/refresh-token")
    public ResponseEntity<Object> refreshAccessToken(@Valid @RequestBody RefreshTokenParam refreshTokenParam) {
        return jwtService.refreshAccessToken(refreshTokenParam);
    }
	  
	@GetMapping("/verifyCaptcha")
	public ResponseEntity<Boolean> verifyCaptcha(
			@RequestParam(name = "type") String type,
			@RequestParam(name = "token") String token
			) {
	
	    try {	    	
	        boolean isValid = captchaService.verifyToken(token, type);	       
	        return ResponseEntity.ok(isValid);
	    } catch (Exception e) {
	        e.printStackTrace();
	        return ResponseEntity.status(500).body(false);
	    }
	}
	
	@GetMapping("/verify/auxiliary/invite")
	public ResponseEntity<Object> verifyAuxiliaryInvite(@RequestParam("verify") String verify) {
	    return passwordService.verifyAuxiliaryInvite(verify); 
	}
	
	@PostMapping("/signup/otp/send")
	public ResponseEntity<Object> signUpOtpSend(HttpServletRequest httpRequest, @RequestBody OtpDTO otp) throws JsonProcessingException {
       return homeService.signUpOtpSend(httpRequest, otp);
	}

	@PostMapping("/signup/otp/re-send")
	public ResponseEntity<Object> resendSignUpOtp(@RequestBody OtpDTO otp) {
       return homeService.resendSignUpOtp(otp);
	}

	@PostMapping("/signup/otp/verify")
	public ResponseEntity<Object> signUpOtpVerify(@RequestBody OtpDTO otp) {
       return homeService.signUpOtpVerify(otp);
	}

	@PutMapping("/account/terms")
	public ResponseEntity<Object> updateTerms(HttpServletRequest httpRequest, @RequestBody TermsUpdateDTO request) throws JsonProcessingException {
	    return homeService.updateTerms(httpRequest, request);
	}
}
