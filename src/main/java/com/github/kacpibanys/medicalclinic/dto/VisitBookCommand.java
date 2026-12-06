package com.github.kacpibanys.medicalclinic.dto;

import jakarta.validation.constraints.NotNull;

public record VisitBookCommand(
        @NotNull(message = "patient id is required")
        Long patientId
) {
}