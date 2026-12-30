package com.github.kacpibanys.medicalclinic.service;

import com.github.kacpibanys.medicalclinic.dto.UserCreateCommand;
import com.github.kacpibanys.medicalclinic.dto.UserDto;
import com.github.kacpibanys.medicalclinic.dto.UserUpdateCommand;
import com.github.kacpibanys.medicalclinic.exception.ClinicError;
import com.github.kacpibanys.medicalclinic.exception.ClinicException;
import com.github.kacpibanys.medicalclinic.mapper.UserMapper;
import com.github.kacpibanys.medicalclinic.model.Doctor;
import com.github.kacpibanys.medicalclinic.model.Facility;
import com.github.kacpibanys.medicalclinic.model.Patient;
import com.github.kacpibanys.medicalclinic.model.Role;
import com.github.kacpibanys.medicalclinic.model.User;
import com.github.kacpibanys.medicalclinic.repository.DoctorRepository;
import com.github.kacpibanys.medicalclinic.repository.PatientRepository;
import com.github.kacpibanys.medicalclinic.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private DoctorRepository doctorRepository;
    @Mock
    private PatientRepository patientRepository;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(
                userRepository,
                doctorRepository,
                patientRepository,
                Mappers.getMapper(UserMapper.class)
        );
    }

    @Test
    void findAll_usersExist_returnsDtoList() {
        // given
        User admin = user(1L, "admin@clinic.pl", Role.ADMIN);
        User doctor = user(2L, "doctor@clinic.pl", Role.DOCTOR);
        when(userRepository.findAll()).thenReturn(List.of(admin, doctor));

        // when
        List<UserDto> result = userService.findAll();

        // then
        assertEquals(2, result.size());
        assertEquals("admin@clinic.pl", result.get(0).email());
        assertEquals(Role.DOCTOR, result.get(1).role());
    }

    @Test
    void findById_userExists_returnsDto() {
        // given
        User admin = user(1L, "admin@clinic.pl", Role.ADMIN);
        when(userRepository.findById(1L)).thenReturn(Optional.of(admin));

        // when
        UserDto result = userService.findById(1L);

        // then
        assertEquals(1L, result.id());
        assertEquals("admin@clinic.pl", result.email());
        assertEquals(Role.ADMIN, result.role());
    }

    @Test
    void add_newEmail_savesAndReturnsDto() {
        // given
        UserCreateCommand command = new UserCreateCommand("new@clinic.pl", "Secret123!", Role.ADMIN);
        when(userRepository.existsByEmail("new@clinic.pl")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            ReflectionTestUtils.setField(u, "id", 10L);
            return u;
        });

        // when
        UserDto result = userService.add(command);

        // then
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals("new@clinic.pl", captor.getValue().getEmail());
        assertEquals(Role.ADMIN, captor.getValue().getRole());

        assertEquals(10L, result.id());
        assertEquals("new@clinic.pl", result.email());
        assertEquals(Role.ADMIN, result.role());
    }

    @Test
    void update_userExists_updatesRoleAndReturnsDto() {
        // given
        User existing = user(1L, "user@clinic.pl", Role.PATIENT);
        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));

        // when
        UserDto result = userService.update(1L, new UserUpdateCommand(Role.ADMIN));

        // then
        assertEquals(Role.ADMIN, existing.getRole());
        assertEquals(Role.ADMIN, result.role());
    }

    @Test
    void changePassword_userExists_updatesPassword() {
        // given
        User existing = user(1L, "user@clinic.pl", Role.PATIENT);
        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));

        // when
        userService.changePassword(1L, "NewSecret999!");

        // then
        assertEquals("NewSecret999!", existing.getPassword());
    }

    @Test
    void delete_userWithoutProfiles_deletesUser() {
        // given
        User existing = user(1L, "admin@clinic.pl", Role.ADMIN);
        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(doctorRepository.findByUserId(1L)).thenReturn(Optional.empty());
        when(patientRepository.findByUserId(1L)).thenReturn(Optional.empty());

        // when
        userService.delete(1L);

        // then
        verify(userRepository).delete(existing);
    }

    @Test
    void delete_userWithDoctorProfile_unlinksFacilitiesAndDeletesDoctorAndUser() {
        // given
        User existing = user(2L, "doctor@clinic.pl", Role.DOCTOR);
        Doctor doctor = Doctor.builder()
                .user(existing)
                .firstName("Anna")
                .lastName("Nowak")
                .specialization("Cardiology")
                .build();
        Facility facility = Facility.builder()
                .name("Central Clinic")
                .city("Warsaw")
                .postalCode("00-001")
                .street("Main")
                .buildingNumber("1")
                .build();
        facility.addDoctor(doctor);

        when(userRepository.findById(2L)).thenReturn(Optional.of(existing));
        when(doctorRepository.findByUserId(2L)).thenReturn(Optional.of(doctor));
        when(patientRepository.findByUserId(2L)).thenReturn(Optional.empty());

        // when
        userService.delete(2L);

        // then
        assertTrue(facility.getDoctors().isEmpty());
        verify(doctorRepository).delete(doctor);
        verify(doctorRepository).flush();
        verify(userRepository).delete(existing);
    }

    @Test
    void delete_userWithPatientProfile_deletesPatientAndUser() {
        // given
        User existing = user(3L, "patient@example.com", Role.PATIENT);
        Patient patient = Patient.builder()
                .user(existing)
                .idCardNo("ID999")
                .firstName("Jan")
                .lastName("Kowalski")
                .phoneNumber("+48500100200")
                .birthday(LocalDate.of(1990, 1, 1))
                .build();

        when(userRepository.findById(3L)).thenReturn(Optional.of(existing));
        when(doctorRepository.findByUserId(3L)).thenReturn(Optional.empty());
        when(patientRepository.findByUserId(3L)).thenReturn(Optional.of(patient));

        // when
        userService.delete(3L);

        // then
        verify(patientRepository).delete(patient);
        verify(patientRepository).flush();
        verify(userRepository).delete(existing);
    }

    @Test
    void findById_userMissing_throwsUserNotFound() {
        // given
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        // when + then
        ClinicException exception = assertThrows(ClinicException.class,
                () -> userService.findById(99L));
        assertEquals(ClinicError.USER_NOT_FOUND, exception.getError());
        assertEquals("User with id 99 not found", exception.getMessage());
    }

    @Test
    void add_emailTaken_throwsEmailTakenAndNeverSaves() {
        // given
        UserCreateCommand command = new UserCreateCommand("taken@clinic.pl", "Secret123!", Role.ADMIN);
        when(userRepository.existsByEmail("taken@clinic.pl")).thenReturn(true);

        // when + then
        ClinicException exception = assertThrows(ClinicException.class,
                () -> userService.add(command));
        assertEquals(ClinicError.EMAIL_TAKEN, exception.getError());
        assertEquals("Email already taken: taken@clinic.pl", exception.getMessage());
        verify(userRepository, never()).save(any());
    }

    @Test
    void add_blankPassword_throwsInvalidPasswordAndNeverSaves() {
        // given
        UserCreateCommand command = new UserCreateCommand("new@clinic.pl", "   ", Role.ADMIN);
        when(userRepository.existsByEmail("new@clinic.pl")).thenReturn(false);

        // when + then
        ClinicException exception = assertThrows(ClinicException.class,
                () -> userService.add(command));
        assertEquals(ClinicError.INVALID_PASSWORD, exception.getError());
        assertEquals("Password must not be blank", exception.getMessage());
        verify(userRepository, never()).save(any());
    }

    @Test
    void update_userMissing_throwsUserNotFound() {
        // given
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        // when + then
        ClinicException exception = assertThrows(ClinicException.class,
                () -> userService.update(99L, new UserUpdateCommand(Role.ADMIN)));
        assertEquals(ClinicError.USER_NOT_FOUND, exception.getError());
    }

    @Test
    void changePassword_userMissing_throwsUserNotFound() {
        // given
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        // when + then
        ClinicException exception = assertThrows(ClinicException.class,
                () -> userService.changePassword(99L, "NewPass456!"));
        assertEquals(ClinicError.USER_NOT_FOUND, exception.getError());
    }

    @Test
    void changePassword_blankPassword_throwsInvalidPasswordAndKeepsOldPassword() {
        // given
        User existing = user(1L, "user@clinic.pl", Role.PATIENT);
        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));

        // when + then
        ClinicException exception = assertThrows(ClinicException.class,
                () -> userService.changePassword(1L, "   "));
        assertEquals(ClinicError.INVALID_PASSWORD, exception.getError());
        assertEquals("Pass123!", existing.getPassword());
    }

    @Test
    void delete_userMissing_throwsUserNotFoundAndNeverDeletes() {
        // given
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        // when + then
        ClinicException exception = assertThrows(ClinicException.class,
                () -> userService.delete(99L));
        assertEquals(ClinicError.USER_NOT_FOUND, exception.getError());
        verify(doctorRepository, never()).delete(any());
        verify(patientRepository, never()).delete(any());
        verify(userRepository, never()).delete(any());
    }

    private User user(Long id, String email, Role role) {
        User u = User.builder()
                .email(email)
                .password("Pass123!")
                .role(role)
                .build();
        ReflectionTestUtils.setField(u, "id", id);
        return u;
    }


}