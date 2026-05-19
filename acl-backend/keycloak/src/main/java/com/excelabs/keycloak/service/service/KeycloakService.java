package com.excelabs.keycloak.service.service;

import com.excelabs.keycloak.service.payloads.request.CreateKeyCloakUserRequest;
import com.excelabs.keycloak.service.config.KeycloakConfig;
import com.excelabs.keycloak.service.payloads.request.TokenRequestDto;
import com.excelabs.keycloak.service.payloads.response.TokenResponse;
import jakarta.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;
import org.keycloak.admin.client.CreatedResponseUtil;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@Slf4j
public class KeycloakService {

    @Autowired
    RestTemplate restTemplate;

    @Autowired
    KeycloakConfig keycloakConfig;

    @Autowired
    Keycloak keycloak;

    private final String CLIENT_USER_ROLE = "client-user";

    public TokenResponse getToken(TokenRequestDto tokenRequestDto) {

        String url = keycloakConfig.getUrl() + "/realms/" + keycloakConfig.getRealm() + "/protocol/openid-connect/token";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
        formData.add("grant_type", tokenRequestDto.getGrantType());
        formData.add("client_id", tokenRequestDto.getClient_id());
        formData.add("client_secret", tokenRequestDto.getClient_secret());
        formData.add("username", tokenRequestDto.getUsername());
        formData.add("password", tokenRequestDto.getPassword());

        HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(formData, headers);

        return restTemplate.postForEntity(url, entity, TokenResponse.class).getBody();
    }

    public ResponseEntity<Void> registerUser(CreateKeyCloakUserRequest request, String token) {
        try {
            String url = keycloakConfig.getUrl() + "/admin/realms/" + keycloakConfig.getRealm() + "/users";

            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + token);

            HttpEntity<CreateKeyCloakUserRequest> entity = new HttpEntity<>(request, headers);

            ResponseEntity<Void> response = restTemplate.postForEntity(url, entity, Void.class);
            return response;
        } catch (Exception e){
            log.error("Error registering user", e);
            throw new RuntimeException(e);
        }
    }


    public String createUser(CreateKeyCloakUserRequest request) {
        UserRepresentation user = new UserRepresentation();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEnabled(true);
        user.setEmailVerified(false);
        user.setClientRoles(Map.of("", List.of(CLIENT_USER_ROLE)));

        // Set initial password
        CredentialRepresentation credential = new CredentialRepresentation();
        credential.setType(CredentialRepresentation.PASSWORD);
        credential.setValue(request.getCredentials().get(0).getValue());
        credential.setTemporary(true);
        user.setCredentials(List.of(credential));

        Response response = keycloak.realm(keycloakConfig.getRealm()).users().create(user);

        if (response.getStatus() != 201) {
            String error = response.readEntity(String.class);
            log.error("Failed to create user: status={}, error={}", response.getStatus(), error);
//            throw new KeycloakServiceException("User creation failed: " + error);
        }

        // SDK utility that parses the Location header for you
        String userId = CreatedResponseUtil.getCreatedId(response);
        log.info("Created user {} with ID {}", request.getUsername(), userId);

        return userId;
    }

}
