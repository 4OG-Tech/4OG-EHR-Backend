package com.health.config;



import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.health.external.service.CaptchaVerificationService;



@Configuration
@ConditionalOnProperty(name = "captcha.config.enabled", havingValue = "true", matchIfMissing = true)
public class CaptchaConfig {

	  @Value("${captcha.signin.secret.key}")
	  private String cloudflareSigninSecretKey;
	   
	  @Value("${captcha.signup.secret.key}")
	  private String cloudflareSignupSecretKey;

	  @Value("${captcha.site.verify.url}")
	   private String cloudflareUrl;
	
	 @Bean
	  public CaptchaVerificationService captchaService() {
	   return new CaptchaVerificationService(cloudflareSigninSecretKey, cloudflareSignupSecretKey,cloudflareUrl);
	   }
}

