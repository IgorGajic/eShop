package com.example.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Address {

    private String street;
    private String city;
    private String state;
    private String country;
    private String zipCode;
    private boolean isDefault = false;
    private AddressType type;

    public enum AddressType {
        SHIPPING,
        BILLING,
        BOTH
    }
}