package com.security.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity // Enables @PreAuthorize, @PostAuthorize, etc.
public class SecurityConfig {

    /**
     * Configures URL-based authorization, filters, and authentication methods.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Disable CSRF to allow easy POST/PUT testing using curl or Postman without tokens
            .csrf(csrf -> csrf.disable())
            
            // Endpoint-based authorization rules (Checked in order: top-down)
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/public/**").permitAll()             // Free access to public URLs
                .requestMatchers("/admin/**").hasRole("ADMIN")         // Requires ROLE_ADMIN
                .requestMatchers("/user/**").hasAnyRole("USER", "ADMIN") // Requires ROLE_USER or ROLE_ADMIN
                .anyRequest().authenticated()                          // Any other endpoint requires login
            )
            
            // Enable HTTP Basic Authentication (good for REST APIs, sets headers automatically)
            .httpBasic(Customizer.withDefaults())
            
            // Enable Default Form Login (useful for browser tests, generates login UI)
            .formLogin(Customizer.withDefaults());

        return http.build();
    }

    /**
     * Declares the password encoder strategy. BCrypt is standard for secure hashing.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Configures in-memory users for demonstration.
     * Roles are prefixed with "ROLE_" internally by Spring (e.g., USER -> ROLE_USER).
     */
    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
        UserDetails user = User.withUsername("john")
                .password(passwordEncoder.encode("password"))
                .roles("USER")
                .build();

        UserDetails admin = User.withUsername("admin")
                .password(passwordEncoder.encode("admin"))
                .roles("ADMIN")
                .build();

        return new InMemoryUserDetailsManager(user, admin);
    }
}
