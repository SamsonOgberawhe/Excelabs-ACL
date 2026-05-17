package com.excelabs.keycloak.service.payloads.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class TokenResponse {

    private String access_token;
    private String token_type;
    private int expires_in;
    private String refresh_token;
    private String scope;
}
