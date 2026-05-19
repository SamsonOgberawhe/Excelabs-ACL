package com.excelabs.keycloak.service.config;

import lombok.Data;
import org.keycloak.OAuth2Constants;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties("keycloak")
public class KeycloakConfig {
    String url;
    String realm;
    String client_id;
    String client_secret;
    String grant_type;
    String admin_username;
    String admin_password;

    @Bean
    public Keycloak keycloak() {
        return KeycloakBuilder.builder()
                .serverUrl(url)
                .realm(realm)
                .grantType(OAuth2Constants.PASSWORD)
                .clientId(client_id)
                .username(admin_username)
                .password(admin_password)
                .clientSecret(client_secret)
                .build();
    }
}
