package com.excelabs.aclbackend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.oauth2.server.resource.OAuth2ResourceServerConfigurer;
import org.springframework.stereotype.Component;

@Component
public class OAuth2ResourceServerConfig {

    @Bean
    public Customizer<OAuth2ResourceServerConfigurer<HttpSecurity>.JwtConfigurer> oAuth2ResourceServerConfigurer(){
        return Customizer.withDefaults();
    }
}
