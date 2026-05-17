package com.excelabs.keycloak.service.payloads.request;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties("keycloak")
public class KeycloakProperties {
    String url;
    String realm;
    String client_id;
    String client_secret;
    String grant_type;
    String admin_username;
    String admin_password;
}
