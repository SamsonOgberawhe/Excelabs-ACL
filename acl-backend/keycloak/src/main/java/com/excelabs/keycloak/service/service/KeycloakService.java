package com.excelabs.keycloak.service.service;

import com.excelabs.keycloak.service.payloads.request.KeycloakProperties;
import com.excelabs.keycloak.service.payloads.request.TokenRequestDto;
import com.excelabs.keycloak.service.payloads.response.TokenResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

@Service
public class KeycloakService {

    @Autowired
    RestTemplate restTemplate;

    @Autowired
    KeycloakProperties keycloakProperties;

    public TokenResponse getToken(TokenRequestDto tokenRequestDto) {

        String url = keycloakProperties.getUrl() + "/realms/" + keycloakProperties.getRealm() + "/protocol/openid-connect/token";


        return restTemplate.postForEntity(url, tokenRequestDto, TokenResponse.class).getBody();
    }

    public ResponseEntity<String> registerUser(){

    }

}
