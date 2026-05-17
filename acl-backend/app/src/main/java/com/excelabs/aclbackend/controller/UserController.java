package com.excelabs.aclbackend.controller;

import com.excelabs.aclbackend.payloads.UserResponsePayload;
import com.excelabs.aclbackend.payloads.request.UserRegistrationRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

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

    @PostMapping
    public UserResponsePayload create(@RequestBody UserRegistrationRequest userRegistrationRequest){


        return UserResponsePayload.builder()
//                .id()
                .build();

    }

}
