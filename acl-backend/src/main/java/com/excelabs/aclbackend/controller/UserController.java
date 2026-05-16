package com.excelabs.aclbackend.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    @GetMapping("/user")
    @PreAuthorize("hasRole('client_user')")
    public List<String> fetch(){
        return List.of("dummy user");
    }


    @GetMapping("/admin")
    @PreAuthorize("hasRole('client_admin')")
    public String me(){
        return "admin user";
    }

}
