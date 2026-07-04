package com.security.demo.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/admin")
public class AdminController {

    @GetMapping("/dashboard")
    public Map<String, String> getDashboard() {
        return Map.of(
                "access", "GRANTED",
                "role", "ROLE_ADMIN",
                "secret_key", "SECRET-ADMIN-42",
                "message", "Welcome to the Admin Dashboard. This requires full ADMIN privileges."
        );
    }
}
