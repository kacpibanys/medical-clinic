package com.github.kacpibanys.medicalclinic.service;

import com.github.kacpibanys.medicalclinic.dto.DoctorCreateCommand;
import com.github.kacpibanys.medicalclinic.dto.DoctorDto;
import com.github.kacpibanys.medicalclinic.exception.ClinicError;
import com.github.kacpibanys.medicalclinic.exception.ClinicException;
import com.github.kacpibanys.medicalclinic.mapper.DoctorMapper;
import com.github.kacpibanys.medicalclinic.model.Doctor;
import com.github.kacpibanys.medicalclinic.model.Facility;
import com.github.kacpibanys.medicalclinic.model.Role;
import com.github.kacpibanys.medicalclinic.model.User;
import com.github.kacpibanys.medicalclinic.repository.DoctorRepository;
import com.github.kacpibanys.medicalclinic.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DoctorServiceTest {

    @Mock
    private DoctorRepository doctorRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private DoctorMapper doctorMapper;

    @InjectMocks
    private DoctorService doctorService;

    @Test
    void findAll_doctorsExist_returnsDtoList() {
        // given
        Doctor anna = doctor("anna@clinic.pl", "Anna", "Nowak", "Cardiology");
        List<Doctor> doctors = List.of(anna);
        List<DoctorDto> dtos = List.of(doctorDto(1L, "anna@clinic.pl", "Anna", "Nowak", "Cardiology"));
        when(doctorRepository.findAll()).thenReturn(doctors);
        when(doctorMapper.toDto(doctors)).thenReturn(dtos);

        // when
        List<DoctorDto> result = doctorService.findAll();

        // then
        assertEquals(1, result.size());
        assertEquals("Anna", result.get(0).firstName());
    }

    @Test
    void findById_doctorExists_returnsDto() {
        // given
        Doctor anna = doctor("anna@clinic.pl", "Anna", "Nowak", "Cardiology");
        DoctorDto dto = doctorDto(1L, "anna@clinic.pl", "Anna", "Nowak", "Cardiology");
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(anna));
        when(doctorMapper.toDto(anna)).thenReturn(dto);

        // when
        DoctorDto result = doctorService.findById(1L);

        // then
        assertEquals(1L, result.id());
        assertEquals("Cardiology", result.specialization());
    }

    @Test
    void add_newEmail_savesDoctorWithDoctorRoleAndReturnsDto() {
        // given
        DoctorCreateCommand command = new DoctorCreateCommand(
                "anna@clinic.pl", "DoctorPass123!", "Anna", "Nowak", "Cardiology");
        Doctor saved = doctor("anna@clinic.pl", "Anna", "Nowak", "Cardiology");
        DoctorDto dto = doctorDto(1L, "anna@clinic.pl", "Anna", "Nowak", "Cardiology");

        when(userRepository.existsByEmail("anna@clinic.pl")).thenReturn(false);
        when(doctorRepository.save(any(Doctor.class))).thenReturn(saved);
        when(doctorMapper.toDto(saved)).thenReturn(dto);

        // when
        DoctorDto result = doctorService.add(command);

        // then
        ArgumentCaptor<Doctor> captor = ArgumentCaptor.forClass(Doctor.class);
        verify(doctorRepository).save(captor.capture());
        assertEquals(Role.DOCTOR, captor.getValue().getUser().getRole());
        assertEquals("anna@clinic.pl", captor.getValue().getUser().getEmail());
        assertEquals("Cardiology", captor.getValue().getSpecialization());

        assertEquals(1L, result.id());
        assertEquals("Anna", result.firstName());
    }

    @Test
    void delete_doctorAssignedToFacility_removesFromFacilityAndDeletesDoctor() {
        // given
        Doctor anna = doctor("anna@clinic.pl", "Anna", "Nowak", "Cardiology");
        Facility facility = Facility.builder()
                .name("Central Clinic")
                .city("Warsaw")
                .postalCode("00-001")
                .street("Main")
                .buildingNumber("1")
                .build();
        facility.addDoctor(anna);
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(anna));

        // when
        doctorService.delete(1L);

        // then
        assertTrue(facility.getDoctors().isEmpty());
        assertTrue(anna.getFacilities().isEmpty());
        verify(doctorRepository).delete(anna);
    }

    @Test
    void findById_doctorMissing_throwsDoctorNotFound() {
        // given
        when(doctorRepository.findById(99L)).thenReturn(Optional.empty());

        // when + then
        ClinicException exception = assertThrows(ClinicException.class,
                () -> doctorService.findById(99L));
        assertEquals(ClinicError.DOCTOR_NOT_FOUND, exception.getError());
        assertEquals("Doctor with id 99 not found", exception.getMessage());
    }

    @Test
    void add_emailTaken_throwsEmailTakenAndNeverSaves() {
        // given
        DoctorCreateCommand command = new DoctorCreateCommand(
                "taken@clinic.pl", "DoctorPass123!", "Anna", "Nowak", "Cardiology");
        when(userRepository.existsByEmail("taken@clinic.pl")).thenReturn(true);

        // when + then
        ClinicException exception = assertThrows(ClinicException.class,
                () -> doctorService.add(command));
        assertEquals(ClinicError.EMAIL_TAKEN, exception.getError());
        assertEquals("User with this email already exists", exception.getMessage());
        verify(doctorRepository, never()).save(any());
    }

    @Test
    void add_blankPassword_throwsInvalidPasswordAndNeverSaves() {
        // given
        DoctorCreateCommand command = new DoctorCreateCommand(
                "anna@clinic.pl", "   ", "Anna", "Nowak", "Cardiology");
        when(userRepository.existsByEmail("anna@clinic.pl")).thenReturn(false);

        // when + then
        ClinicException exception = assertThrows(ClinicException.class,
                () -> doctorService.add(command));
        assertEquals(ClinicError.INVALID_PASSWORD, exception.getError());
        verify(doctorRepository, never()).save(any());
    }

    @Test
    void delete_doctorMissing_throwsDoctorNotFoundAndNeverDeletes() {
        // given
        when(doctorRepository.findById(99L)).thenReturn(Optional.empty());

        // when + then
        ClinicException exception = assertThrows(ClinicException.class,
                () -> doctorService.delete(99L));
        assertEquals(ClinicError.DOCTOR_NOT_FOUND, exception.getError());
        verify(doctorRepository, never()).delete(any());
    }

    private Doctor doctor(String email, String firstName, String lastName, String specialization) {
        User user = User.builder()
                .email(email)
                .password("DoctorPass123!")
                .role(Role.DOCTOR)
                .build();
        return Doctor.builder()
                .user(user)
                .firstName(firstName)
                .lastName(lastName)
                .specialization(specialization)
                .build();
    }

    private DoctorDto doctorDto(Long id, String email, String firstName, String lastName, String specialization) {
        return new DoctorDto(id, email, firstName, lastName, specialization, List.of());
    }
}