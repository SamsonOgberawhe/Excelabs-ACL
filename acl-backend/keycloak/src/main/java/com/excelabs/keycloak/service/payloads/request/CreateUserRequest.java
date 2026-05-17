package com.excelabs.keycloak.service.payloads.request;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class CreateUserRequest {
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private boolean enabled;
    private String password;
    private List<Credential> credentials;
}
