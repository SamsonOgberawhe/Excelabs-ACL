package com.excelabs.aclbackend.payloads;

import lombok.Builder;
import lombok.Data;

import java.util.Date;

@Data
@Builder
public class UserResponsePayload {

    private Long id;
    private String name;
    private String username;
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
