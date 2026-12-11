package com.github.kacpibanys.medicalclinic.dto;

import jakarta.validation.constraints.NotNull;

public record VisitReassignCommand(
        @NotNull(message = "fromDoctorId is required")
        Long fromDoctorId,

        @NotNull(message = "toDoctorId is required")
        Long toDoctorId
) {
}