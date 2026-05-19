package com.excelabs.aclbackend.payloads.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserRegistrationRequest {
    private String username;
    private String password;
    private String email;
    private String firstname;
    private String lastname;
}
