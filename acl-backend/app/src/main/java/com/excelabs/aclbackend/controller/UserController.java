package com.excelabs.aclbackend.controller;

import com.excelabs.aclbackend.payloads.request.LoginRequest;
import com.excelabs.aclbackend.payloads.response.UserResponsePayload;
import com.excelabs.aclbackend.payloads.request.UserRegistrationRequest;
import com.excelabs.aclbackend.service.UserAuthenticationService;
import com.excelabs.keycloak.service.payloads.response.TokenResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    @Autowired
    private UserAuthenticationService userAuthenticationService;

//    @GetMapping()
//    @PreAuthorize("hasRole('client_user')")
//    public List<String> fetch(){
//        return List.of("dummy user");
//    }
//
//
//    @GetMapping("/admin")
//    @PreAuthorize("hasRole('client_admin')")
//    public String me(){
//        return "admin user";
//    }

    @PostMapping("/login")
    private TokenResponse login(@RequestBody LoginRequest loginRequest){
        return userAuthenticationService.login(loginRequest);
    }

    @PostMapping("/register")
//    @PreAuthorize("hasRole('client_admin')")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponsePayload create(@RequestBody UserRegistrationRequest userRegistrationRequest){

        return userAuthenticationService.register(userRegistrationRequest);
    }
}
