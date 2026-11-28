package com.health.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

@Configuration
public class OptumRestTemplateConfig {

    @Bean(name = "optumRestTemplate")
    public RestTemplate optumRestTemplate() {
        RestTemplate restTemplate = new RestTemplate();

        restTemplate.getMessageConverters().stream()
            .filter(c -> c instanceof MappingJackson2HttpMessageConverter)
            .map(c -> (MappingJackson2HttpMessageConverter) c)
            .findFirst()
            .ifPresent(converter -> {
                List<MediaType> supported = new ArrayList<>(converter.getSupportedMediaTypes());
                supported.add(new MediaType("text", "json"));
                supported.add(new MediaType("text", "plain"));
                converter.setSupportedMediaTypes(supported);
            });

        return restTemplate;
    }
}