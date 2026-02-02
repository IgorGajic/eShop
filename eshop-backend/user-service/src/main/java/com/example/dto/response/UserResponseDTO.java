package com.example.dto.response;

import com.example.model.Address;
import com.example.model.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserResponseDTO {

    private String id;
    private String email;
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private Set<Role> roles = new HashSet<>();
    private List<Address> addresses = new ArrayList<>();
    private boolean enabled;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}