package com.excelabs.aclbackend.service;

import com.excelabs.aclbackend.entity.User;
import com.excelabs.aclbackend.payloads.UserResponsePayload;
import com.excelabs.aclbackend.payloads.request.UserRegistrationRequest;
import com.excelabs.keycloak.service.payloads.request.CreateKeyCloakUserRequest;
import com.excelabs.keycloak.service.payloads.request.KeyCloakCredential;
import com.excelabs.keycloak.service.config.KeycloakConfig;
import com.excelabs.keycloak.service.payloads.request.TokenRequestDto;
import com.excelabs.keycloak.service.payloads.response.UserRolesResponse;
import com.excelabs.keycloak.service.service.KeycloakService;
import com.excelabs.keycloak.service.service.KeycloakUserRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Set;

@Service
public class UserAuthenticationService {

    @Autowired
    private KeycloakConfig keycloakConfig;

    @Autowired
    private KeycloakService keycloakService;

    @Autowired
    private KeycloakUserRoleService keycloakUserRoleService;

    private final String PASSWORD_CREDENTIAL_TYPE = "password";

    public UserResponsePayload register(UserRegistrationRequest userRegistrationRequest){

//        String token = getToken();
        CreateKeyCloakUserRequest keyCloakUserRequest = CreateKeyCloakUserRequest.builder()
                .username(userRegistrationRequest.getUsername())
                .email(userRegistrationRequest.getEmail())
                .firstName(userRegistrationRequest.getFirstname())
                .lastName(userRegistrationRequest.getLastname())
                .enabled(true)
                .credentials(List.of(KeyCloakCredential.builder()
                        .type(PASSWORD_CREDENTIAL_TYPE)
                        .value(userRegistrationRequest.getPassword())
                        .temporary(false)
                        .build()))
                .build();

//        keycloakService.registerUser(keyCloakUserRequest, token);
        String keycloakUserId = keycloakService.createUser(keyCloakUserRequest);

        UserRolesResponse roles = keycloakUserRoleService.getUserRoles(keycloakUserId);

        User user = User.builder()
                .keycloakUserId(keycloakUserId)
                .username(userRegistrationRequest.getUsername())
                .email(userRegistrationRequest.getEmail())
//                .roles(Set.of(roles.getClientRoles()))
//                .firstName(userRegistrationRequest.getFirstname())
//                .lastName(userRegistrationRequest.getLastname())
                .build();


        return UserResponsePayload.builder()
                .name(userRegistrationRequest.getFirstname() + "." + userRegistrationRequest.getLastname())
                .username(userRegistrationRequest.getUsername())
                .build();

    }

    public String getToken(){
        TokenRequestDto tokenRequestDto = TokenRequestDto.builder()
                .username(keycloakConfig.getAdmin_username())
                .password(keycloakConfig.getAdmin_password())
                .grantType(PASSWORD_CREDENTIAL_TYPE)
                .client_id(keycloakConfig.getClient_id())
                .build();

        return keycloakService.getToken(tokenRequestDto).getAccess_token();
    }

}
