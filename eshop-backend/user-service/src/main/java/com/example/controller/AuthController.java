package com.example.controller;

import com.example.dto.request.LoginRequestDTO;
import com.example.dto.request.UserRequestDTO;
import com.example.dto.response.ApiResponseDTO;
import com.example.dto.response.LoginResponseDTO;
import com.example.dto.response.UserResponseDTO;
import com.example.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST Controller for authentication endpoints
 * Handles user registration and login
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthService authService;

    /**
     * Register a new user
     *
     * @param request User registration data
     * @return ResponseEntity with created user data or error
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponseDTO<UserResponseDTO>> register(@Valid @RequestBody UserRequestDTO request) {
        log.info("Received registration request for email: {}", request.getEmail());

        try {
            UserResponseDTO response = authService.register(request);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponseDTO.success("User registered successfully", response));

        } catch (IllegalArgumentException e) {
            // Email already exists
            log.warn("Registration failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(ApiResponseDTO.error(e.getMessage()));

        } catch (Exception e) {
            log.error("Registration failed", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponseDTO.error("Registration failed: " + e.getMessage()));
        }
    }

    /**
     * Authenticate user and return JWT token
     *
     * @param request Login credentials
     * @return ResponseEntity with JWT token and user data or error
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponseDTO<LoginResponseDTO>> login(@Valid @RequestBody LoginRequestDTO request) {
        log.info("Received login request for email: {}", request.getEmail());

        try {
            LoginResponseDTO response = authService.login(request);
            return ResponseEntity.ok(ApiResponseDTO.success("Login successful", response));

        } catch (BadCredentialsException e) {
            // Invalid credentials
            log.warn("Login failed for {}: Invalid credentials", request.getEmail());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponseDTO.error("Invalid email or password"));

        } catch (Exception e) {
            log.error("Login failed for {}", request.getEmail(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponseDTO.error("Login failed: " + e.getMessage()));
        }
    }
}
