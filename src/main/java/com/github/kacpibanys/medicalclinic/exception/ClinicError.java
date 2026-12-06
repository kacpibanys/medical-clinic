package com.github.kacpibanys.medicalclinic.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ClinicError {
    PATIENT_NOT_FOUND(HttpStatus.NOT_FOUND),
    USER_NOT_FOUND(HttpStatus.NOT_FOUND),
    EMAIL_TAKEN(HttpStatus.CONFLICT),
    INVALID_PASSWORD(HttpStatus.UNPROCESSABLE_CONTENT),
    FACILITY_NOT_FOUND(HttpStatus.NOT_FOUND),
    FACILITY_NAME_TAKEN(HttpStatus.CONFLICT),
    DOCTOR_NOT_FOUND(HttpStatus.NOT_FOUND),
    VISIT_NOT_FOUND(HttpStatus.NOT_FOUND),
    INVALID_VISIT(HttpStatus.BAD_REQUEST),
    VISIT_OVERLAPS(HttpStatus.CONFLICT),
    VISIT_ALREADY_BOOKED(HttpStatus.CONFLICT);

    private final HttpStatus status;
}
