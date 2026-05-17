package com.excelabs.aclbackend.service;

import com.excelabs.aclbackend.payloads.UserResponsePayload;
import com.excelabs.aclbackend.payloads.request.UserRegistrationRequest;
import com.excelabs.keycloak.service.payloads.request.KeycloakProperties;
import com.excelabs.keycloak.service.payloads.request.TokenRequestDto;
import com.excelabs.keycloak.service.service.KeycloakService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@RequiredArgsConstructor
@Service
public class UserAuthenticationService {

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private KeycloakProperties keycloakProperties;

    @Autowired
    private KeycloakService keycloakService;

    public UserResponsePayload register(UserRegistrationRequest userRegistrationRequest){

        String token = getToken();


        return UserResponsePayload.builder().build();
    }

    public String getToken(){
        TokenRequestDto tokenRequestDto = TokenRequestDto.builder()
                .username(keycloakProperties.getAdmin_username())
                .password(keycloakProperties.getAdmin_password())
                .grantType(keycloakProperties.getGrant_type())
                .client_id(keycloakProperties.getClient_id())
                .build();

        return keycloakService.getToken(tokenRequestDto).getAccess_token();
    }

}
