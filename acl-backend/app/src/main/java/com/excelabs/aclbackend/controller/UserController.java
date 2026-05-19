package com.excelabs.aclbackend.controller;

import com.excelabs.aclbackend.payloads.UserResponsePayload;
import com.excelabs.aclbackend.payloads.request.UserRegistrationRequest;
import com.excelabs.aclbackend.service.UserAuthenticationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    @Autowired
    private UserAuthenticationService userAuthenticationService;

    @GetMapping()
    @PreAuthorize("hasRole('client_user')")
    public List<String> fetch(){
        return List.of("dummy user");
    }


    @GetMapping("/admin")
    @PreAuthorize("hasRole('client_admin')")
    public String me(){
        return "admin user";
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponsePayload create(@RequestBody UserRegistrationRequest userRegistrationRequest){

        return userAuthenticationService.register(userRegistrationRequest);
    }

}
