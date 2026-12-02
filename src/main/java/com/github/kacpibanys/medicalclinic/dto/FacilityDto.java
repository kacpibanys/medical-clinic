package com.github.kacpibanys.medicalclinic.dto;

public record FacilityDto(
        Long id,
        String name,
        String city,
        String postalCode,
        String street,
        String buildingNumber) {
}
