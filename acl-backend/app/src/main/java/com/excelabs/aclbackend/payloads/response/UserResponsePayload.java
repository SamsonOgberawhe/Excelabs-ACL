package com.excelabs.aclbackend.payloads.response;

import lombok.Builder;
import lombok.Data;

import java.util.Date;
import java.util.Set;

@Data
@Builder
public class UserResponsePayload {

    private Long id;
    private String name;
    private String username;
    private String firstname;
    private String lastname;
    private Set<String> roles;
    private String email;
    private String status;
    private String lastLogin;
    private String profilePic;
    private String googleId;
    private String expirationDate;
    private Date createdAt;
    private String updatedAt;
    private String updatedBy;
    private String createdBy;
}
