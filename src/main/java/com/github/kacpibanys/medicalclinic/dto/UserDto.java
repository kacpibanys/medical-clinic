package com.github.kacpibanys.medicalclinic.dto;

import com.github.kacpibanys.medicalclinic.model.Role;

public record UserDto(
        Long id,
        String email,
        Role role
) {
}