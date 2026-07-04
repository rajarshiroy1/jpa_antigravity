package com.security.demo.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/public")
public class PublicController {

    @GetMapping("/info")
    public Map<String, String> getInfo() {
        return Map.of(
                "status", "UP",
                "access", "PUBLIC",
                "message", "Welcome to the Spring Security learning app! This endpoint is anonymous."
        );
    }
}
