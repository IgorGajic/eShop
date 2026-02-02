package com.example.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "users")
public class User extends BaseEntity {

    @Indexed(unique = true)
    private String email;

    private String password; // Will be encrypted

    private String firstName;
    private String lastName;
    private String phoneNumber;

    private Set<Role> roles = new HashSet<>();

    private List<Address> addresses = new ArrayList<>();

    private boolean enabled = true;
    private boolean accountNonLocked = true;
}