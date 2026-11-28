package com.health.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.parameters.Parameter;

import io.swagger.v3.oas.models.security.SecurityRequirement;

import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    OpenAPI customOpenAPI() {
        OpenAPI oas = new OpenAPI();
        Info info = new Info().title("75Health PHR API Documentation")
                .description("The 75Health PHR product API provides access to various endpoints for managing personal health records, users, and related operations. "
                        + "It allows you to create user profiles, retrieve health details, manage health-related information, and perform other PHR-related tasks. "
                        + "For more information about 75Health and its services, please visit [75Health](https://www.75health.com).")
                .termsOfService("https://www.75health.com/#/terms")
                .contact(new Contact().email("support@75health.com").name("75Health Support"))
                .license(new License().name("Apache 2.0").url("http://www.apache.org/licenses/LICENSE-2.0.html"))
                .version("1.0.0");
        oas.addSecurityItem(new SecurityRequirement().addList("Bearer Authentication")).
             components(new Components().addSecuritySchemes("Bearer Authentication", createAPIKeyScheme()));
        oas.info(info);
        return oas;
    }

    private SecurityScheme createAPIKeyScheme() {
        return new SecurityScheme().type(SecurityScheme.Type.HTTP)
                .bearerFormat("JWT")
                .scheme("bearer");
    }

    @Bean
    OperationCustomizer addActionHeader() {
        return (operation, handlerMethod) -> {
            Parameter actionHeader = new Parameter()
                    .in("header")
                    .name("Action")
                    .description("Action name for authorization (e.g., VIEW_PATIENT)")
                    .required(false)
                    .schema(new io.swagger.v3.oas.models.media.StringSchema());
            operation.addParametersItem(actionHeader);
            return operation;
        };
    }

}
