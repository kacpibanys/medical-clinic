package com.github.kacpibanys.medicalclinic.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatientUpdateCommandValidationTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void validate_validCommand_noViolations() {
        // given
        PatientUpdateCommand command = new PatientUpdateCommand(
                "Jan",
                "Kowalski",
                "+48500100200",
                LocalDate.of(1990, 5, 15)
        );

        // when
        Set<ConstraintViolation<PatientUpdateCommand>> violations = validator.validate(command);

        // then
        assertTrue(violations.isEmpty());
    }

    @Test
    void validate_blankFirstName_reportsFirstNameWithMessage() {
        // given
        PatientUpdateCommand command = new PatientUpdateCommand(
                "   ", "Kowalski", "+48500100200", LocalDate.of(1990, 5, 15));

        // when
        Set<ConstraintViolation<PatientUpdateCommand>> violations = validator.validate(command);

        // then
        assertEquals(1, violations.size());
        ConstraintViolation<PatientUpdateCommand> violation = violations.iterator().next();
        assertEquals("firstName", violation.getPropertyPath().toString());
        assertEquals("First name is required", violation.getMessage());
    }

    @Test
    void validate_blankLastName_reportsLastNameWithMessage() {
        // given
        PatientUpdateCommand command = new PatientUpdateCommand(
                "Jan", "   ", "+48500100200", LocalDate.of(1990, 5, 15));

        // when
        Set<ConstraintViolation<PatientUpdateCommand>> violations = validator.validate(command);

        // then
        assertEquals(1, violations.size());
        ConstraintViolation<PatientUpdateCommand> violation = violations.iterator().next();
        assertEquals("lastName", violation.getPropertyPath().toString());
        assertEquals("Last name is required", violation.getMessage());
    }

    @Test
    void validate_blankPhoneNumber_reportsPhoneNumberWithMessage() {
        // given
        PatientUpdateCommand command = new PatientUpdateCommand(
                "Jan", "Kowalski", "   ", LocalDate.of(1990, 5, 15));

        // when
        Set<ConstraintViolation<PatientUpdateCommand>> violations = validator.validate(command);

        // then
        assertEquals(1, violations.size());
        ConstraintViolation<PatientUpdateCommand> violation = violations.iterator().next();
        assertEquals("phoneNumber", violation.getPropertyPath().toString());
        assertEquals("Phone number is required", violation.getMessage());
    }

    @Test
    void validate_nullBirthday_reportsBirthdayWithMessage() {
        // given
        PatientUpdateCommand command = new PatientUpdateCommand(
                "Jan", "Kowalski", "+48500100200", null);

        // when
        Set<ConstraintViolation<PatientUpdateCommand>> violations = validator.validate(command);

        // then
        assertEquals(1, violations.size());
        ConstraintViolation<PatientUpdateCommand> violation = violations.iterator().next();
        assertEquals("birthday", violation.getPropertyPath().toString());
        assertEquals("Birthday is required", violation.getMessage());
    }
}