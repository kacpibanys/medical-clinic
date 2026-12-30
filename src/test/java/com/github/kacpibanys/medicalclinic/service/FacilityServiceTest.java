package com.github.kacpibanys.medicalclinic.service;

import com.github.kacpibanys.medicalclinic.dto.DoctorDto;
import com.github.kacpibanys.medicalclinic.dto.FacilityCreateCommand;
import com.github.kacpibanys.medicalclinic.dto.FacilityDto;
import com.github.kacpibanys.medicalclinic.exception.ClinicError;
import com.github.kacpibanys.medicalclinic.exception.ClinicException;
import com.github.kacpibanys.medicalclinic.mapper.DoctorMapper;
import com.github.kacpibanys.medicalclinic.mapper.FacilityMapper;
import com.github.kacpibanys.medicalclinic.model.Doctor;
import com.github.kacpibanys.medicalclinic.model.Facility;
import com.github.kacpibanys.medicalclinic.model.Role;
import com.github.kacpibanys.medicalclinic.model.User;
import com.github.kacpibanys.medicalclinic.repository.DoctorRepository;
import com.github.kacpibanys.medicalclinic.repository.FacilityRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FacilityServiceTest {

    @Mock
    private FacilityRepository facilityRepository;
    @Mock
    private DoctorRepository doctorRepository;
    @Mock
    private DoctorMapper doctorMapper;

    private FacilityService facilityService;

    @BeforeEach
    void setUp() {
        facilityService = new FacilityService(
                facilityRepository,
                doctorRepository,
                Mappers.getMapper(FacilityMapper.class),
                doctorMapper
        );
    }

    @Test
    void findAll_facilitiesExist_returnsDtoList() {
        // given
        Facility clinic = facility(1L, "Central Clinic");
        when(facilityRepository.findAll()).thenReturn(List.of(clinic));

        // when
        List<FacilityDto> result = facilityService.findAll();

        // then
        assertEquals(1, result.size());
        assertEquals("Central Clinic", result.get(0).name());
    }

    @Test
    void findById_facilityExists_returnsDto() {
        // given
        Facility clinic = facility(1L, "Central Clinic");
        when(facilityRepository.findById(1L)).thenReturn(Optional.of(clinic));

        // when
        FacilityDto result = facilityService.findById(1L);

        // then
        assertEquals(1L, result.id());
        assertEquals("Central Clinic", result.name());
        assertEquals("Warsaw", result.city());
    }

    @Test
    void add_newName_savesAndReturnsDto() {
        // given
        FacilityCreateCommand command = new FacilityCreateCommand(
                "North Clinic", "Krakow", "30-001", "Florianska", "5");
        when(facilityRepository.existsByName("North Clinic")).thenReturn(false);
        when(facilityRepository.save(any(Facility.class))).thenAnswer(inv -> {
            Facility f = inv.getArgument(0);
            ReflectionTestUtils.setField(f, "id", 2L);
            return f;
        });

        // when
        FacilityDto result = facilityService.add(command);

        // then
        assertEquals(2L, result.id());
        assertEquals("North Clinic", result.name());
        assertEquals("Krakow", result.city());
    }

    @Test
    void delete_facilityExists_deletesById() {
        // given
        when(facilityRepository.existsById(1L)).thenReturn(true);

        // when
        facilityService.delete(1L);

        // then
        verify(facilityRepository).deleteById(1L);
    }

    @Test
    void addDoctor_facilityAndDoctorExist_linksBothSidesAndReturnsDoctorDto() {
        // given
        Facility clinic = facility(1L, "Central Clinic");
        Doctor doctor = doctor();
        DoctorDto expectedDto = new DoctorDto(1L, "anna@clinic.pl", "Anna", "Nowak", "Cardiology", List.of());

        when(facilityRepository.findById(1L)).thenReturn(Optional.of(clinic));
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor));
        when(doctorMapper.toDto(doctor)).thenReturn(expectedDto);

        // when
        DoctorDto result = facilityService.addDoctor(1L, 1L);

        // then
        assertTrue(clinic.getDoctors().contains(doctor));
        assertTrue(doctor.getFacilities().contains(clinic));
        assertEquals("Anna", result.firstName());
    }

    @Test
    void removeDoctor_facilityAndDoctorExist_unlinksBothSidesAndReturnsDoctorDto() {
        // given
        Facility clinic = facility(1L, "Central Clinic");
        Doctor doctor = doctor();
        clinic.addDoctor(doctor);
        DoctorDto expectedDto = new DoctorDto(1L, "anna@clinic.pl", "Anna", "Nowak", "Cardiology", List.of());

        when(facilityRepository.findById(1L)).thenReturn(Optional.of(clinic));
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor));
        when(doctorMapper.toDto(doctor)).thenReturn(expectedDto);

        // when
        DoctorDto result = facilityService.removeDoctor(1L, 1L);

        // then
        assertFalse(clinic.getDoctors().contains(doctor));
        assertFalse(doctor.getFacilities().contains(clinic));
        assertEquals("Anna", result.firstName());
    }

    @Test
    void findById_facilityMissing_throwsFacilityNotFound() {
        // given
        when(facilityRepository.findById(99L)).thenReturn(Optional.empty());

        // when + then
        ClinicException exception = assertThrows(ClinicException.class,
                () -> facilityService.findById(99L));
        assertEquals(ClinicError.FACILITY_NOT_FOUND, exception.getError());
        assertEquals("Facility with id 99 not found", exception.getMessage());
    }

    @Test
    void add_nameTaken_throwsFacilityNameTakenAndNeverSaves() {
        // given
        FacilityCreateCommand command = new FacilityCreateCommand(
                "Central Clinic", "Warsaw", "00-001", "Marszalkowska", "10A");
        when(facilityRepository.existsByName("Central Clinic")).thenReturn(true);

        // when + then
        ClinicException exception = assertThrows(ClinicException.class,
                () -> facilityService.add(command));
        assertEquals(ClinicError.FACILITY_NAME_TAKEN, exception.getError());
        assertEquals("Facility name already taken: Central Clinic", exception.getMessage());
        verify(facilityRepository, never()).save(any());
    }

    @Test
    void delete_facilityMissing_throwsFacilityNotFoundAndNeverDeletes() {
        // given
        when(facilityRepository.existsById(99L)).thenReturn(false);

        // when + then
        ClinicException exception = assertThrows(ClinicException.class,
                () -> facilityService.delete(99L));
        assertEquals(ClinicError.FACILITY_NOT_FOUND, exception.getError());
        verify(facilityRepository, never()).deleteById(any());
    }

    @Test
    void addDoctor_facilityMissing_throwsFacilityNotFound() {
        // given
        when(facilityRepository.findById(99L)).thenReturn(Optional.empty());

        // when + then
        ClinicException exception = assertThrows(ClinicException.class,
                () -> facilityService.addDoctor(99L, 1L));
        assertEquals(ClinicError.FACILITY_NOT_FOUND, exception.getError());
    }

    @Test
    void addDoctor_doctorMissing_throwsDoctorNotFound() {
        // given
        Facility clinic = facility(1L, "Central Clinic");
        when(facilityRepository.findById(1L)).thenReturn(Optional.of(clinic));
        when(doctorRepository.findById(99L)).thenReturn(Optional.empty());

        // when + then
        ClinicException exception = assertThrows(ClinicException.class,
                () -> facilityService.addDoctor(1L, 99L));
        assertEquals(ClinicError.DOCTOR_NOT_FOUND, exception.getError());
        assertTrue(clinic.getDoctors().isEmpty());
    }

    @Test
    void removeDoctor_facilityMissing_throwsFacilityNotFound() {
        // given
        when(facilityRepository.findById(99L)).thenReturn(Optional.empty());

        // when + then
        ClinicException exception = assertThrows(ClinicException.class,
                () -> facilityService.removeDoctor(99L, 1L));
        assertEquals(ClinicError.FACILITY_NOT_FOUND, exception.getError());
    }

    @Test
    void removeDoctor_doctorMissing_throwsDoctorNotFound() {
        // given
        Facility clinic = facility(1L, "Central Clinic");
        when(facilityRepository.findById(1L)).thenReturn(Optional.of(clinic));
        when(doctorRepository.findById(99L)).thenReturn(Optional.empty());

        // when + then
        ClinicException exception = assertThrows(ClinicException.class,
                () -> facilityService.removeDoctor(1L, 99L));
        assertEquals(ClinicError.DOCTOR_NOT_FOUND, exception.getError());
    }

    private Facility facility(Long id, String name) {
        Facility f = Facility.builder()
                .name(name)
                .city("Warsaw")
                .postalCode("00-001")
                .street("Marszalkowska")
                .buildingNumber("10A")
                .build();
        ReflectionTestUtils.setField(f, "id", id);
        return f;
    }

    private Doctor doctor() {
        User user = User.builder()
                .email("anna@clinic.pl")
                .password("DoctorPass123!")
                .role(Role.DOCTOR)
                .build();
        return Doctor.builder()
                .user(user)
                .firstName("Anna")
                .lastName("Nowak")
                .specialization("Cardiology")
                .build();
    }
}