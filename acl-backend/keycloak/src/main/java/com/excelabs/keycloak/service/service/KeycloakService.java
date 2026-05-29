package com.excelabs.keycloak.service.service;

import com.excelabs.keycloak.service.payloads.request.CreateKeyCloakUserRequest;
import com.excelabs.keycloak.service.config.KeycloakConfig;
import com.excelabs.keycloak.service.payloads.request.TokenRequestDto;
import com.excelabs.keycloak.service.payloads.response.TokenResponse;
import jakarta.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;
import org.keycloak.OAuth2Constants;
import org.keycloak.admin.client.CreatedResponseUtil;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.keycloak.representations.AccessTokenResponse;
import org.keycloak.representations.idm.ClientRepresentation;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service
@Slf4j
public class KeycloakService {

    @Autowired
    RestTemplate restTemplate;

    @Autowired
    KeycloakConfig keycloakConfig;

    @Autowired
    Keycloak keycloak;

    private final String CLIENT_USER_ROLE = "client_user";
    private final String UPDATE_PASSWORD = "UPDATE_PASSWORD";
    private final String CONFIGURE_TOTP = "CONFIGURE_TOTP";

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
        user.setTotp(false);
        user.setRequiredActions(List.of(CONFIGURE_TOTP, UPDATE_PASSWORD));

        //todo: update
//        user.setEmailVerified(false);

        // Set initial password
        CredentialRepresentation credential = new CredentialRepresentation();
        credential.setType(CredentialRepresentation.PASSWORD);
        credential.setValue(request.getCredentials().get(0).getValue());

        //todo: allow user to set password
//        credential.setTemporary(true);
        user.setCredentials(List.of(credential));

        Response response = keycloak.realm(keycloakConfig.getRealm()).users().create(user);

        if (response.getStatus() != 201) {
            String error = response.readEntity(String.class);
            log.error("Failed to create user: status={}, error={}", response.getStatus(), error);
            throw new RuntimeException("User creation failed: " + error);
        }

        // SDK utility that parses the Location header for you
        String userId = CreatedResponseUtil.getCreatedId(response);
        log.info("Created user {} with ID {}", request.getUsername(), userId);

        // Assign default client role after user creation
        assignClientRole(userId, keycloakConfig.getClient_id(), CLIENT_USER_ROLE);

        keycloak.realm(keycloakConfig.getRealm())
                .users()
                .get(userId)
                .executeActionsEmail(List.of(
                        CONFIGURE_TOTP,
                        UPDATE_PASSWORD
                ));

        return userId;
    }

    public void assignClientRole(String userId, String clientId, String roleName) {
        String realm = keycloakConfig.getRealm();
        log.info("Assigning role '{}' to user '{}' for client '{}' in realm '{}'", roleName, userId, clientId, realm);

        // Get the client's internal UUID by clientId
        List<ClientRepresentation> clients = keycloak.realm(realm)
                .clients()
                .findByClientId(clientId);

        if (clients.isEmpty()) {
            log.error("Client '{}' not found in realm '{}'", clientId, realm);
            throw new RuntimeException("Client not found: " + clientId);
        }

        String clientUuid = clients.get(0).getId();
        log.info("Found client '{}' with UUID '{}'", clientId, clientUuid);

        // Get or create the role
        RoleRepresentation role = getOrCreateClientRole(realm, clientUuid, roleName);

        // Assign the role to the user
        keycloak.realm(realm)
                .users()
                .get(userId)
                .roles()
                .clientLevel(clientUuid)
                .add(List.of(role));

        log.info("Assigned role '{}' from client '{}' to user '{}'", roleName, clientId, userId);
    }

    private RoleRepresentation getOrCreateClientRole(String realm, String clientUuid, String roleName) {
        try {
            return keycloak.realm(realm)
                    .clients()
                    .get(clientUuid)
                    .roles()
                    .get(roleName)
                    .toRepresentation();
        } catch (jakarta.ws.rs.NotFoundException e) {
            log.info("Role '{}' not found, creating it...", roleName);
            
            RoleRepresentation newRole = new RoleRepresentation();
            newRole.setName(roleName);
            newRole.setDescription("Auto-created role: " + roleName);
            
            keycloak.realm(realm)
                    .clients()
                    .get(clientUuid)
                    .roles()
                    .create(newRole);
            
            log.info("Created role '{}'", roleName);
            
            // Fetch and return the created role
            return keycloak.realm(realm)
                    .clients()
                    .get(clientUuid)
                    .roles()
                    .get(roleName)
                    .toRepresentation();
        }
    }

    public AccessTokenResponse login(String username, String password, String totp) {
        log.info("Attempting login for user '{}' with client '{}' in realm '{}'",
                username, keycloakConfig.getClient_id(), keycloakConfig.getRealm());

        String url = keycloakConfig.getUrl() + "/realms/" + keycloakConfig.getRealm() + "/protocol/openid-connect/token";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
        formData.add("grant_type", "password");
        formData.add("client_id", keycloakConfig.getClient_id());
        formData.add("client_secret", keycloakConfig.getClient_secret());
        formData.add("username", username);
        formData.add("password", password);
        formData.add("totp", totp);

        HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(formData, headers);

        try {
            ResponseEntity<AccessTokenResponse> response = restTemplate.postForEntity(url, entity, AccessTokenResponse.class);
            return response.getBody();
        } catch (Exception e) {
            log.error("Login failed for user '{}': {}", username, e.getMessage());
            throw new RuntimeException("Login failed: " + e.getMessage(), e);
        }
    }
}
