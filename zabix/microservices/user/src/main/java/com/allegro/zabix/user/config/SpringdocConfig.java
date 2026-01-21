package com.allegro.zabix.user.config;

import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;

@Configuration
@SecurityScheme(type = SecuritySchemeType.HTTP, name = "basicAuth", scheme = "basic")
@SecurityScheme(type = SecuritySchemeType.HTTP, name = "jwtAuth", scheme = "bearer")
public class SpringdocConfig
{
}
