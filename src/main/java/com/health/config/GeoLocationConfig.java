package com.health.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.health.external.service.GeoLocationService;

@Configuration
@ConditionalOnProperty(name = "geo.config.enabled", havingValue = "true", matchIfMissing = true)
public class GeoLocationConfig {
	
	  @Value("${geo.accessKey}")
	    private String accessKey;

	    @Value("${geo.baseUrl}")
	    private String baseUrl;


	    @Bean
	    public GeoLocationService geoLocationService() {
	        return new GeoLocationService(accessKey, baseUrl);
	    }	

}
