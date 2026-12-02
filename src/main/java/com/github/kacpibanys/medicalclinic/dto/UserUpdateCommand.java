package com.github.kacpibanys.medicalclinic.dto;

import com.github.kacpibanys.medicalclinic.model.Role;
import jakarta.validation.constraints.NotNull;

public record UserUpdateCommand(
        @NotNull Role role
) {
}