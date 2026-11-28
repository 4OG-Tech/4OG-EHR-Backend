package com.health.config;

import java.util.Arrays;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.client.RestTemplate;

@Configuration
public class AppConfig {

    @Bean
    public RestTemplate restTemplate() {
    	   RestTemplate restTemplate = new RestTemplate();

           // Add support for `text/html` responses that contain JSON content
           MappingJackson2HttpMessageConverter converter = new MappingJackson2HttpMessageConverter();
           converter.setSupportedMediaTypes(Arrays.asList(
               MediaType.APPLICATION_JSON,
               MediaType.TEXT_HTML
           ));
           restTemplate.getMessageConverters().add(0, converter);

        return new RestTemplate();
    }
}
