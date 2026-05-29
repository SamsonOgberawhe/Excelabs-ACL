package com.excelabs.aclbackend.service;

import com.excelabs.aclbackend.entity.User;
import com.excelabs.aclbackend.payloads.request.LoginRequest;
import com.excelabs.aclbackend.payloads.response.UserResponsePayload;
import com.excelabs.aclbackend.payloads.request.UserRegistrationRequest;
import com.excelabs.aclbackend.repository.UserRepository;
import com.excelabs.keycloak.service.payloads.request.CreateKeyCloakUserRequest;
import com.excelabs.keycloak.service.payloads.request.KeyCloakCredential;
import com.excelabs.keycloak.service.config.KeycloakConfig;
import com.excelabs.keycloak.service.payloads.request.RoleDto;
import com.excelabs.keycloak.service.payloads.request.TokenRequestDto;
import com.excelabs.keycloak.service.payloads.response.TokenResponse;
import com.excelabs.keycloak.service.payloads.response.UserRolesResponse;
import com.excelabs.keycloak.service.service.KeycloakService;
import com.excelabs.keycloak.service.service.KeycloakUserRoleService;
import org.keycloak.representations.AccessTokenResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UserAuthenticationService {

    @Autowired
    private KeycloakConfig keycloakConfig;

    @Autowired
    private KeycloakService keycloakService;

    @Autowired
    private KeycloakUserRoleService keycloakUserRoleService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder bCryptPasswordEncoder;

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

        // Extract role names from client roles
        Set<String> roleNames = roles.getClientRoles().values().stream()
                .flatMap(List::stream)
                .map(RoleDto::getName)
                .collect(Collectors.toSet());

        User user = User.builder()
                .keycloakUserId(keycloakUserId)
                .username(userRegistrationRequest.getUsername())
                .password(bCryptPasswordEncoder.encode(userRegistrationRequest.getPassword()))
                .firstname(userRegistrationRequest.getFirstname())
                .lastname(userRegistrationRequest.getLastname())
                .email(userRegistrationRequest.getEmail())
                .roles(roleNames)
                .build();

        userRepository.save(user);
        return UserResponsePayload.builder()
                .name(userRegistrationRequest.getFirstname() + "." + userRegistrationRequest.getLastname())
                .username(userRegistrationRequest.getUsername())
                .firstname(user.getFirstname())
                .lastname(user.getLastname())
                .email(user.getEmail())
                .roles(roleNames)
                .build();
    }

    public TokenResponse login(LoginRequest loginRequest){

        AccessTokenResponse tokenResponse = keycloakService.login(loginRequest.getUsername(),
                loginRequest.getPassword(), loginRequest.getOtp());

        return TokenResponse.builder()
                .access_token(tokenResponse.getToken())
                .refresh_token(tokenResponse.getRefreshToken())
                .expires_in(tokenResponse.getExpiresIn())
                .refresh_expires_in(tokenResponse.getRefreshExpiresIn())
                .token_type(tokenResponse.getTokenType())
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
