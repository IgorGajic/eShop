package com.example.service;

import com.example.dto.request.LoginRequestDTO;
import com.example.dto.request.UserRequestDTO;
import com.example.dto.response.LoginResponseDTO;
import com.example.dto.response.UserResponseDTO;
import com.example.mapper.UserMapper;
import com.example.model.Role;
import com.example.model.User;
import com.example.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

/**
 * Service layer for authentication operations
 * Handles business logic for user registration and login
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserService userService;
    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    /**
     * Register a new user
     *
     * @param request User registration data
     * @return UserResponseDTO with created user information
     * @throws IllegalArgumentException if email already exists
     */
    @Transactional
    public UserResponseDTO register(UserRequestDTO request) {
        log.info("Processing registration for email: {}", request.getEmail());

        // Validate email uniqueness
        if (userService.existsByEmail(request.getEmail())) {
            log.warn("Registration failed: Email {} already exists", request.getEmail());
            throw new IllegalArgumentException("Email already exists");
        }

        // Map DTO to entity using MapStruct
        User user = userMapper.toEntity(request);

        // Set default role if not provided
        if (user.getRoles() == null || user.getRoles().isEmpty()) {
            Set<Role> defaultRoles = new HashSet<>();
            defaultRoles.add(Role.ROLE_USER);
            user.setRoles(defaultRoles);
            log.debug("Assigned default ROLE_USER to user: {}", request.getEmail());
        }

        // Handle address if provided
        if (request.getAddress() != null) {
            user.getAddresses().add(request.getAddress());
            log.debug("Added address for user: {}", request.getEmail());
        }

        // Save user (password will be encoded in UserService)
        User savedUser = userService.createUser(user);
        log.info("Successfully registered user: {} with ID: {}", savedUser.getEmail(), savedUser.getId());

        // Map to response DTO using MapStruct
        return userMapper.toResponseDTO(savedUser);
    }

    /**
     * Authenticate user and generate JWT token
     *
     * @param request Login credentials
     * @return LoginResponseDTO with JWT token and user information
     * @throws BadCredentialsException if authentication fails
     */
    public LoginResponseDTO login(LoginRequestDTO request) {
        log.info("Processing login attempt for email: {}", request.getEmail());

        try {
            // Authenticate with Spring Security
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );

            // Extract user details
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            log.debug("Authentication successful for user: {}", userDetails.getUsername());

            // Generate JWT token
            String token = jwtUtil.generateToken(userDetails);
            log.debug("Generated JWT token for user: {}", userDetails.getUsername());

            // Fetch complete user information
            User user = userService.getUserByEmail(request.getEmail())
                    .orElseThrow(() -> new RuntimeException("User not found after authentication"));

            // Map to response DTO using MapStruct
            UserResponseDTO userResponse = userMapper.toResponseDTO(user);

            log.info("Login successful for user: {}", request.getEmail());
            return new LoginResponseDTO(token, userResponse);

        } catch (BadCredentialsException e) {
            log.warn("Login failed for user {}: Invalid credentials", request.getEmail());
            throw new BadCredentialsException("Invalid email or password");
        } catch (Exception e) {
            log.error("Login failed for user {}: {}", request.getEmail(), e.getMessage());
            throw new RuntimeException("Authentication failed", e);
        }
    }

    /**
     * Validate if a user exists by email
     *
     * @param email Email to check
     * @return true if user exists, false otherwise
     */
    public boolean existsByEmail(String email) {
        return userService.existsByEmail(email);
    }
}
