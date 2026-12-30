package com.github.kacpibanys.medicalclinic.service;

import com.github.kacpibanys.medicalclinic.dto.PasswordChangeCommand;
import com.github.kacpibanys.medicalclinic.dto.PatientCreateCommand;
import com.github.kacpibanys.medicalclinic.dto.PatientDto;
import com.github.kacpibanys.medicalclinic.dto.PatientUpdateCommand;
import com.github.kacpibanys.medicalclinic.exception.ClinicError;
import com.github.kacpibanys.medicalclinic.exception.ClinicException;
import com.github.kacpibanys.medicalclinic.mapper.PatientMapper;
import com.github.kacpibanys.medicalclinic.model.Patient;
import com.github.kacpibanys.medicalclinic.model.Role;
import com.github.kacpibanys.medicalclinic.model.User;

import com.github.kacpibanys.medicalclinic.repository.PatientRepository;
import com.github.kacpibanys.medicalclinic.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class PatientServiceTest {

    @Mock
    private PatientRepository patientRepository;
    @Mock
    private UserRepository userRepository;

    private PatientService patientService;

    @BeforeEach
    void setUp() {
        patientService = new PatientService(
                patientRepository,
                userRepository,
                Mappers.getMapper(PatientMapper.class)
        );
    }

    @Test
    void getAll_patientsExist_returnsDtoList() {
        // given
        Patient jan = patient("jan@example.com", "ID111", "Jan", "Kowalski");
        Patient anna = patient("anna@example.com", "ID222", "Anna", "Nowak");
        when(patientRepository.findAll()).thenReturn(List.of(jan, anna));

        // when
        List<PatientDto> result = patientService.getAll();

        // then
        assertEquals(2, result.size());
        assertEquals("jan@example.com", result.get(0).email());
        assertEquals("anna@example.com", result.get(1).email());
    }

    @Test
    void findByEmail_patientExists_returnsDto() {
        // given
        Patient jan = patient("jan@example.com", "ID111", "Jan", "Kowalski");
        when(patientRepository.findByUserEmail("jan@example.com")).thenReturn(Optional.of(jan));

        // when
        PatientDto result = patientService.findByEmail("jan@example.com");

        // then
        assertEquals("jan@example.com", result.email());
        assertEquals("Jan", result.firstName());
        assertEquals("Kowalski", result.lastName());
    }

    @Test
    void add_newEmail_savesUserAndPatientAndReturnsDto() {
        // given
        PatientCreateCommand command = new PatientCreateCommand(
                "jan@example.com",
                "Secret123!",
                "ID111",
                "Jan",
                "Kowalski",
                "+48500100200",
                LocalDate.of(1990, 5, 15)
        );
        when(userRepository.existsByEmail("jan@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
        when(patientRepository.save(any(Patient.class))).thenAnswer(inv -> inv.getArgument(0));

        // when
        PatientDto result = patientService.add(command);

        // then
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        assertEquals(Role.PATIENT, userCaptor.getValue().getRole());
        assertEquals("jan@example.com", userCaptor.getValue().getEmail());

        ArgumentCaptor<Patient> patientCaptor = ArgumentCaptor.forClass(Patient.class);
        verify(patientRepository).save(patientCaptor.capture());
        assertEquals("ID111", patientCaptor.getValue().getIdCardNo());

        assertEquals("jan@example.com", result.email());
        assertEquals("Jan", result.firstName());
        assertEquals("Kowalski", result.lastName());
    }

    @Test
    void update_patientExists_updatesEditableFieldsAndPreservesEmailAndIdCardNo() {
        // given
        Patient existing = patient("jan@example.com", "ID111", "Jan", "Kowalski");
        PatientUpdateCommand command = new PatientUpdateCommand(
                "Janusz",
                "Nowak",
                "+48600700800",
                LocalDate.of(1991, 6, 20)
        );
        when(patientRepository.findByUserEmail("jan@example.com")).thenReturn(Optional.of(existing));

        // when
        PatientDto result = patientService.update("jan@example.com", command);

        // then
        assertEquals("Janusz", result.firstName());
        assertEquals("Nowak", result.lastName());
        assertEquals("+48600700800", result.phoneNumber());
        assertEquals(LocalDate.of(1991, 6, 20), result.birthday());
        assertEquals("jan@example.com", existing.getUser().getEmail());
        assertEquals("ID111", existing.getIdCardNo());
    }

    @Test
    void changePassword_patientExists_updatesUserPassword() {
        // given
        Patient existing = patient("jan@example.com", "ID111", "Jan", "Kowalski");
        when(patientRepository.findByUserEmail("jan@example.com")).thenReturn(Optional.of(existing));

        // when
        PatientDto result = patientService.changePassword("jan@example.com", new PasswordChangeCommand("NewPass456!"));

        // then
        assertEquals("NewPass456!", existing.getUser().getPassword());
        assertEquals("jan@example.com", result.email());
    }

    @Test
    void delete_patientExists_deletesPatientAndUser() {
        // given
        Patient existing = patient("jan@example.com", "ID111", "Jan", "Kowalski");
        when(patientRepository.findByUserEmail("jan@example.com")).thenReturn(Optional.of(existing));

        // when
        patientService.delete("jan@example.com");

        // then
        verify(patientRepository).delete(existing);
        verify(patientRepository).flush();
        verify(userRepository).delete(existing.getUser());
    }

    @Test
    void findByEmail_patientMissing_throwsPatientNotFound() {
        // given
        when(patientRepository.findByUserEmail("missing@example.com")).thenReturn(Optional.empty());

        // when + then
        ClinicException exception = assertThrows(ClinicException.class,
                () -> patientService.findByEmail("missing@example.com"));
        assertEquals(ClinicError.PATIENT_NOT_FOUND, exception.getError());
        assertEquals("Patient not found", exception.getMessage());
    }

    @Test
    void add_emailTaken_throwsEmailTakenAndNeverSaves() {
        // given
        PatientCreateCommand command = new PatientCreateCommand(
                "taken@example.com", "Secret123!", "ID111", "Jan", "Kowalski",
                "+48500100200", LocalDate.of(1990, 5, 15));
        when(userRepository.existsByEmail("taken@example.com")).thenReturn(true);

        // when + then
        ClinicException exception = assertThrows(ClinicException.class,
                () -> patientService.add(command));
        assertEquals(ClinicError.EMAIL_TAKEN, exception.getError());
        assertEquals("User with this email already exists", exception.getMessage());
        verify(userRepository, never()).save(any());
        verify(patientRepository, never()).save(any());
    }

    @Test
    void add_blankPassword_throwsInvalidPasswordAndNeverSaves() {
        // given
        PatientCreateCommand command = new PatientCreateCommand(
                "jan@example.com", "   ", "ID111", "Jan", "Kowalski",
                "+48500100200", LocalDate.of(1990, 5, 15));
        when(userRepository.existsByEmail("jan@example.com")).thenReturn(false);

        // when + then
        ClinicException exception = assertThrows(ClinicException.class,
                () -> patientService.add(command));
        assertEquals(ClinicError.INVALID_PASSWORD, exception.getError());
        assertEquals("Password must not be blank", exception.getMessage());
        verify(userRepository, never()).save(any());
        verify(patientRepository, never()).save(any());
    }

    @Test
    void update_patientMissing_throwsPatientNotFound() {
        // given
        PatientUpdateCommand command = new PatientUpdateCommand(
                "Janusz", "Nowak", "+48600700800", LocalDate.of(1991, 6, 20));
        when(patientRepository.findByUserEmail("missing@example.com")).thenReturn(Optional.empty());

        // when + then
        ClinicException exception = assertThrows(ClinicException.class,
                () -> patientService.update("missing@example.com", command));
        assertEquals(ClinicError.PATIENT_NOT_FOUND, exception.getError());
    }

    @Test
    void changePassword_patientMissing_throwsPatientNotFound() {
        // given
        when(patientRepository.findByUserEmail("missing@example.com")).thenReturn(Optional.empty());

        // when + then
        ClinicException exception = assertThrows(ClinicException.class,
                () -> patientService.changePassword("missing@example.com", new PasswordChangeCommand("NewPass456!")));
        assertEquals(ClinicError.PATIENT_NOT_FOUND, exception.getError());
    }

    @Test
    void changePassword_blankPassword_throwsInvalidPasswordAndKeepsOldPassword() {
        // given
        Patient existing = patient("jan@example.com", "ID111", "Jan", "Kowalski");
        when(patientRepository.findByUserEmail("jan@example.com")).thenReturn(Optional.of(existing));

        // when + then
        ClinicException exception = assertThrows(ClinicException.class,
                () -> patientService.changePassword("jan@example.com", new PasswordChangeCommand("   ")));
        assertEquals(ClinicError.INVALID_PASSWORD, exception.getError());
        assertEquals("Pass123!", existing.getUser().getPassword());
    }

    @Test
    void delete_patientMissing_neverDeletes() {
        // given
        when(patientRepository.findByUserEmail("missing@example.com")).thenReturn(Optional.empty());

        // when
        patientService.delete("missing@example.com");

        // then
        verify(patientRepository, never()).delete(any());
        verify(patientRepository, never()).flush();
        verify(userRepository, never()).delete(any());
    }

    private Patient patient(String email, String idCardNo, String firstName, String lastName) {
        User user = User.builder()
                .email(email)
                .password("Pass123!")
                .role(Role.PATIENT)
                .build();
        return Patient.builder()
                .user(user)
                .idCardNo(idCardNo)
                .firstName(firstName)
                .lastName(lastName)
                .phoneNumber("+48500100200")
                .birthday(LocalDate.of(1990, 5, 15))
                .build();
    }


}