package com.excelabs.keycloak.service.payloads.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TokenRequestDto {
    private String username;
    private String password;
    private String grantType;
    private String client_id;
    private String client_secret;
}
