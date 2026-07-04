package com.security.demo.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/user")
public class UserController {

    /**
     * Demonstrates obtaining the current user's security context.
     * Option A: Injected Authentication object.
     * Option B: Injected @AuthenticationPrincipal.
     */
    @GetMapping("/profile")
    public Map<String, Object> getProfile(
            Authentication authentication,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        return Map.of(
                "username_from_auth", authentication.getName(),
                "username_from_principal", userDetails.getUsername(),
                "authorities", authentication.getAuthorities().stream()
                        .map(auth -> auth.getAuthority())
                        .collect(Collectors.toList()),
                "authenticated", authentication.isAuthenticated(),
                "description", "This endpoint requires ROLE_USER or ROLE_ADMIN."
        );
    }
}
