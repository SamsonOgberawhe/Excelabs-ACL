package com.excelabs.keycloak.service.payloads.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RoleDto {
    private String id;
    private String name;
    private String description;
    private boolean composite;
}
