package com.github.kacpibanys.medicalclinic.service;

import com.github.kacpibanys.medicalclinic.dto.PasswordChangeCommand;
import com.github.kacpibanys.medicalclinic.dto.PatientCreateCommand;
import com.github.kacpibanys.medicalclinic.dto.PatientDto;
import com.github.kacpibanys.medicalclinic.dto.PatientUpdateCommand;
import com.github.kacpibanys.medicalclinic.exception.ClinicError;
import com.github.kacpibanys.medicalclinic.exception.ClinicException;
import com.github.kacpibanys.medicalclinic.model.Patient;
import com.github.kacpibanys.medicalclinic.repository.PatientRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional
class PatientServiceSpringTest {

    @Autowired
    private PatientService patientService;
    @Autowired
    private PatientRepository patientRepository;

    @Test
    void update_existingPatient_updatesEditableFieldsAndPreservesEmailAndIdCardNo() {
        // given
        patientService.add(new PatientCreateCommand(
                "jan.spring@example.com",
                "Secret123!",
                "ID-SPRING-1",
                "Jan",
                "Kowalski",
                "+48500100200",
                LocalDate.of(1990, 5, 15)
        ));

        PatientUpdateCommand updateCommand = new PatientUpdateCommand(
                "Janusz",
                "Nowak",
                "+48600700800",
                LocalDate.of(1991, 6, 20)
        );

        // when
        PatientDto updated = patientService.update("jan.spring@example.com", updateCommand);

        // then
        Patient persisted = patientRepository.findByUserEmail("jan.spring@example.com").orElseThrow();
        assertEquals("Janusz", updated.firstName());
        assertEquals("Nowak", updated.lastName());
        assertEquals("+48600700800", updated.phoneNumber());
        assertEquals(LocalDate.of(1991, 6, 20), updated.birthday());
        assertEquals("jan.spring@example.com", persisted.getUser().getEmail());
        assertEquals("ID-SPRING-1", persisted.getIdCardNo());
    }

    @Test
    void update_missingPatient_throwsPatientNotFound() {
        // given
        PatientUpdateCommand updateCommand = new PatientUpdateCommand(
                "Janusz", "Nowak", "+48600700800", LocalDate.of(1991, 6, 20));

        // when + then
        ClinicException exception = assertThrows(ClinicException.class,
                () -> patientService.update("missing@example.com", updateCommand));
        assertEquals(ClinicError.PATIENT_NOT_FOUND, exception.getError());
    }

    @Test
    void changePassword_blankPassword_throwsInvalidPasswordAndKeepsOldPassword() {
        // given
        patientService.add(new PatientCreateCommand(
                "jan.pass@example.com", "Secret123!", "ID-SPRING-2",
                "Jan", "Kowalski", "+48500100200", LocalDate.of(1990, 5, 15)));

        // when + then
        ClinicException exception = assertThrows(ClinicException.class,
                () -> patientService.changePassword("jan.pass@example.com", new PasswordChangeCommand("   ")));
        assertEquals(ClinicError.INVALID_PASSWORD, exception.getError());

        Patient persisted = patientRepository.findByUserEmail("jan.pass@example.com").orElseThrow();
        assertEquals("Secret123!", persisted.getUser().getPassword());
    }
}