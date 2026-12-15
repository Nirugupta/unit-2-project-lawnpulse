package com.lawnpulse.lawnpulse.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

// Marks this class as a Spring configuration source and enables Spring Security web support.
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * Provides a BCrypt password encoder so user passwords are hashed (never stored in plain text)
     * before being saved to the database or checked during login.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Configures the HTTP security filter chain for incoming requests.
     * - Enables CORS using the corsConfigurationSource bean below so the Vite frontend can call the API.
     * - Disables CSRF protection since this is a stateless/REST-style API setup during local development.
     * - Currently allows all requests under /api/** and other routes (access checks/user scoping are handled
     *   in application/controller logic or can be tightened later).
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(Customizer.withDefaults())
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/**").permitAll()
                        .anyRequest().permitAll()
                );
        return http.build();
    }

    /**
     * Defines Cross-Origin Resource Sharing (CORS) rules so the React app running on
     * http://localhost:5173 can communicate with the Spring Boot backend on http://localhost:8080,
     * including sending cookies/credentials across origins.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        // Allow requests originating from the local Vite React development server
        config.setAllowedOrigins(List.of("http://localhost:5173"));
        // Permit standard REST methods plus preflight OPTIONS requests
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        // Allow all request headers (such as Content-Type)
        config.setAllowedHeaders(List.of("*"));
        // Allow cookies/session credentials to be included in cross-origin requests
        config.setAllowCredentials(true);

        // Apply this CORS policy to all backend paths
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}