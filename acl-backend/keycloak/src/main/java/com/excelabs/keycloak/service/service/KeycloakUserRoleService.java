package com.excelabs.keycloak.service.service;

import com.excelabs.keycloak.service.payloads.request.RoleDto;
import com.excelabs.keycloak.service.payloads.response.UserRolesResponse;
import jakarta.ws.rs.NotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RoleMappingResource;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.representations.idm.ClientMappingsRepresentation;
import org.keycloak.representations.idm.MappingsRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class KeycloakUserRoleService {

    private final Keycloak keycloak;

    @Value("${keycloak.realm}")
    private String realm;

    public UserRolesResponse getUserRoles(String userId) {
        try {
            UserResource userResource = keycloak.realm(realm).users().get(userId);
            RoleMappingResource roleMappingResource = userResource.roles();

            // Get all role mappings at once
            MappingsRepresentation allMappings = roleMappingResource.getAll();

            // Extract realm roles
            List<RoleRepresentation> realmRoles = allMappings.getRealmMappings();
            if (realmRoles == null) {
                realmRoles = Collections.emptyList();
            }

            // Extract client roles
            Map<String, List<RoleRepresentation>> clientRoles = new HashMap<>();
            Map<String, ClientMappingsRepresentation> clientMappings = allMappings.getClientMappings();
            if (clientMappings != null) {
                for (Map.Entry<String, ClientMappingsRepresentation> entry : clientMappings.entrySet()) {
                    List<RoleRepresentation> mappings = entry.getValue().getMappings();
                    if (mappings != null) {
                        clientRoles.put(entry.getKey(), mappings);
                    }
                }
            }

            return UserRolesResponse.builder()
                    .userId(userId)
                    .realmRoles(mapRoles(realmRoles))
                    .clientRoles(mapClientRoles(clientRoles))
                    .build();

        } catch (NotFoundException e) {
            log.error("User not found in Keycloak: {}", userId);
            throw new RuntimeException("User with ID " + userId + " not found in Keycloak", e);
        } catch (Exception e) {
            log.error("Failed to fetch roles for user {}: {}", userId, e.getMessage());
            throw new RuntimeException("Failed to fetch user roles", e);
        }
    }

    public List<UserRolesResponse> getUsersWithRoles(List<String> userIds) {
        return userIds.stream()
                .map(this::getUserRoles)
                .collect(Collectors.toList());
    }

    public boolean userHasRole(String userId, String roleName) {
        UserRolesResponse userRoles = getUserRoles(userId);
        List<RoleDto> realmRoles = userRoles.getRealmRoles();
        if (realmRoles == null) {
            return false;
        }
        return realmRoles.stream()
                .anyMatch(role -> role.getName().equals(roleName));
    }

    public boolean userHasClientRole(String userId, String clientId, String roleName) {
        UserRolesResponse userRoles = getUserRoles(userId);
        Map<String, List<RoleDto>> clientRoles = userRoles.getClientRoles();
        if (clientRoles == null) {
            return false;
        }
        List<RoleDto> roles = clientRoles.get(clientId);
        if (roles == null) {
            return false;
        }
        return roles.stream()
                .anyMatch(role -> role.getName().equals(roleName));
    }

    private List<RoleDto> mapRoles(List<RoleRepresentation> roles) {
        if (roles == null) {
            return Collections.emptyList();
        }
        return roles.stream()
                .map(role -> RoleDto.builder()
                        .id(role.getId())
                        .name(role.getName())
                        .description(role.getDescription())
                        .composite(role.isComposite())
                        .build())
                .collect(Collectors.toList());
    }

    private Map<String, List<RoleDto>> mapClientRoles(Map<String, List<RoleRepresentation>> clientRoles) {
        if (clientRoles == null || clientRoles.isEmpty()) {
            return Collections.emptyMap();
        }
        return clientRoles.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        e -> mapRoles(e.getValue())
                ));
    }
}
