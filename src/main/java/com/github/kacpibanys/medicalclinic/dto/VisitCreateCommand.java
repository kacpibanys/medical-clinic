package com.github.kacpibanys.medicalclinic.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record VisitCreateCommand(
        @NotNull(message = "doctor id is required")
        Long doctorId,

        @NotNull(message = "start time is required")
        LocalDateTime startTime,

        @NotNull(message = "end time is required")
        LocalDateTime endTime
)  {
}
