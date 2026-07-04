package com.security.demo.service;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

@Service
public class DemoService {

    /**
     * Accessible only by users holding the ADMIN role.
     */
    @PreAuthorize("hasRole('ADMIN')")
    public String getAdminReport() {
        return "Confidential Admin Financial Report: Data points look excellent!";
    }

    /**
     * Accessible by users holding either the USER or ADMIN role.
     */
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public String getGeneralUpdates() {
        return "General updates: Next team meeting is on Monday.";
    }

    /**
     * Dynamic Pre-authorization: Checks if the passed username matches the currently
     * authenticated principal's name. A user can only fetch their own profile details.
     */
    @PreAuthorize("#username == authentication.name")
    public String getPersonalMessage(String username) {
        return "Hello " + username + "! This is a personal message secure from other users.";
    }
}
