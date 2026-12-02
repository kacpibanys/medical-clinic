package com.github.kacpibanys.medicalclinic.dto;

import jakarta.validation.constraints.NotBlank;

public record FacilityCreateCommand(
        @NotBlank(message = "Name is required")
        String name,
        @NotBlank(message = "City is required")
        String city,
        @NotBlank(message = "Postal code is required")
        String postalCode,
        @NotBlank(message = "Street is required")
        String street,
        @NotBlank(message = "Building number is required")
        String buildingNumber
) {
}
