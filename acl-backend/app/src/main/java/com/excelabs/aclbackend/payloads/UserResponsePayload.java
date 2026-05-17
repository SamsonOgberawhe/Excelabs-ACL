package com.excelabs.aclbackend.payloads;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserResponsePayload {

    private Long id;
    private String name;
    private String username;
    private String status;
    private String userType;
//    private UserTypeDetailsResponsePayload detailedUserType;
    private String lastLogin;
    private String profilePic;
    private String googleId;
    private String expirationDate;
    private String createdAt;
    private String updatedAt;
    private String updatedBy;
    private String createdBy;
//    private HRRoleResponsePayload hrRole;

    // Okta extra information
    private String employeeNumber;
    private String costCenter;
    private String organization;
    private String function;
    private String team;
    private String organizationalUnit;
    private String level;
    private String manager;
    private String department;
    private String hrRoleFromOktaProfile;

}
