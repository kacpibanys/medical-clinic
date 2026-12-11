package com.github.kacpibanys.medicalclinic.dto;

import java.time.LocalDateTime;

public record VisitDto(
        Long id,
        Long doctorId,
        LocalDateTime startTime,
        LocalDateTime endTime,
        Long patientId
) {
}