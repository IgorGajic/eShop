package com.example.mapper;

import com.example.dto.request.UserRequestDTO;
import com.example.dto.response.UserResponseDTO;
import com.example.model.Role;
import com.example.model.User;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

/**
 * Mapper for User entity and DTOs
 */
@Component
public class UserMapper {

    /**
     * Convert UserRequestDTO to User entity
     * Note: Password should be encoded separately by the service layer
     */
    public User toEntity(UserRequestDTO dto) {
        if (dto == null) {
            return null;
        }

        User user = new User();
        user.setEmail(dto.getEmail());
        user.setPassword(dto.getPassword()); // Will be encoded by service
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setPhoneNumber(dto.getPhoneNumber());

        // Set roles - default to USER if not provided
        Set<Role> roles = dto.getRoles();
        if (roles == null || roles.isEmpty()) {
            roles = new HashSet<>();
            roles.add(Role.ROLE_USER);
        }
        user.setRoles(roles);

        // Set address if provided
        if (dto.getAddress() != null) {
            user.getAddresses().add(dto.getAddress());
        }

        return user;
    }

    /**
     * Convert User entity to UserResponseDTO
     */
    public UserResponseDTO toResponseDTO(User entity) {
        if (entity == null) {
            return null;
        }

        UserResponseDTO dto = new UserResponseDTO();
        dto.setId(entity.getId());
        dto.setEmail(entity.getEmail());
        dto.setFirstName(entity.getFirstName());
        dto.setLastName(entity.getLastName());
        dto.setPhoneNumber(entity.getPhoneNumber());
        dto.setRoles(entity.getRoles());
        dto.setAddresses(entity.getAddresses());
        dto.setEnabled(entity.isEnabled());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());

        return dto;
    }

    /**
     * Update existing User entity with data from DTO
     * Does NOT update email or roles for security reasons
     */
    public void updateEntityFromDTO(User entity, UserRequestDTO dto) {
        if (entity == null || dto == null) {
            return;
        }

        entity.setFirstName(dto.getFirstName());
        entity.setLastName(dto.getLastName());
        entity.setPhoneNumber(dto.getPhoneNumber());

        // Only update password if provided (will be encoded by service)
        if (dto.getPassword() != null && !dto.getPassword().isEmpty()) {
            entity.setPassword(dto.getPassword());
        }

        // Update addresses if provided
        if (dto.getAddress() != null) {
            entity.getAddresses().add(dto.getAddress());
        }
    }
}
