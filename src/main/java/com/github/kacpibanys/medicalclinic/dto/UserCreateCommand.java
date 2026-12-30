package com.github.kacpibanys.medicalclinic.dto;

import com.github.kacpibanys.medicalclinic.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UserCreateCommand(
        @NotBlank @Email String email,
        @NotBlank String password,
        @NotNull Role role
) {
}