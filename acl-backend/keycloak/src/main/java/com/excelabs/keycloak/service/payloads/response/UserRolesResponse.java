package com.excelabs.keycloak.service.payloads.response;

import com.excelabs.keycloak.service.payloads.request.RoleDto;
import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@Builder
public class UserRolesResponse {
    private String userId;
    private List<RoleDto> realmRoles;
    private Map<String, List<RoleDto>> clientRoles; // keyed by clientId
}
