package com.excelabs.aclbackend.payloads.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LoginRequest {

    private String username;
    private String password;
}
