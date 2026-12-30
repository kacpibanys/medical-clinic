package com.github.kacpibanys.medicalclinic.service;

import com.github.kacpibanys.medicalclinic.dto.VisitBookCommand;
import com.github.kacpibanys.medicalclinic.dto.VisitCreateCommand;
import com.github.kacpibanys.medicalclinic.dto.VisitDto;
import com.github.kacpibanys.medicalclinic.dto.VisitReassignCommand;
import com.github.kacpibanys.medicalclinic.exception.ClinicError;
import com.github.kacpibanys.medicalclinic.exception.ClinicException;
import com.github.kacpibanys.medicalclinic.mapper.VisitMapper;
import com.github.kacpibanys.medicalclinic.model.Doctor;
import com.github.kacpibanys.medicalclinic.model.Patient;
import com.github.kacpibanys.medicalclinic.model.Role;
import com.github.kacpibanys.medicalclinic.model.User;
import com.github.kacpibanys.medicalclinic.model.Visit;
import com.github.kacpibanys.medicalclinic.repository.DoctorRepository;
import com.github.kacpibanys.medicalclinic.repository.PatientRepository;
import com.github.kacpibanys.medicalclinic.repository.VisitRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VisitServiceTest {
    private static final Clock CLOCK =
            Clock.fixed(Instant.parse("2030-06-10T08:00:00Z"), ZoneId.of("Europe/Warsaw"));
    private static final LocalDateTime NOW = LocalDateTime.of(2030, 6, 10, 10, 0);

    @Mock
    private VisitRepository visitRepository;
    @Mock
    private DoctorRepository doctorRepository;
    @Mock
    private PatientRepository patientRepository;

    private VisitService visitService;

    @BeforeEach
    void setUp() {
        visitService = new VisitService(
                visitRepository,
                doctorRepository,
                patientRepository,
                Mappers.getMapper(VisitMapper.class),
                CLOCK
        );
    }

    @Test
    void create_validFutureSlot_savesAndReturnsDto() {
        // given
        Doctor doctor = doctor(1L, "anna@clinic.pl");
        LocalDateTime start = LocalDateTime.of(2030, 6, 11, 9, 0);
        LocalDateTime end = LocalDateTime.of(2030, 6, 11, 9, 30);
        VisitCreateCommand command = new VisitCreateCommand(1L, start, end);

        when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor));
        when(visitRepository.existsByDoctorIdAndStartTimeLessThanAndEndTimeGreaterThan(1L, end, start))
                .thenReturn(false);
        when(visitRepository.save(any(Visit.class))).thenAnswer(inv -> {
            Visit v = inv.getArgument(0);
            ReflectionTestUtils.setField(v, "id", 10L);
            return v;
        });

        // when
        VisitDto result = visitService.create(command);

        // then
        assertEquals(10L, result.id());
        assertEquals(1L, result.doctorId());
        assertEquals(start, result.startTime());
        assertEquals(end, result.endTime());
        assertNull(result.patientId());
    }

    @Test
    void findAll_visitsExist_returnsOrderedDtoList() {
        // given
        Doctor doctor = doctor(1L, "anna@clinic.pl");
        Visit v1 = visit(1L, doctor, LocalDateTime.of(2030, 6, 11, 9, 0), LocalDateTime.of(2030, 6, 11, 9, 30));
        Visit v2 = visit(2L, doctor, LocalDateTime.of(2030, 6, 11, 10, 0), LocalDateTime.of(2030, 6, 11, 10, 30));
        when(visitRepository.findAllByOrderByStartTime()).thenReturn(List.of(v1, v2));

        // when
        List<VisitDto> result = visitService.findAll();

        // then
        assertEquals(2, result.size());
        assertEquals(1L, result.get(0).id());
        assertEquals(2L, result.get(1).id());
    }

    @Test
    void findByPatient_patientExists_returnsPatientVisits() {
        // given
        Doctor doctor = doctor(1L, "anna@clinic.pl");
        Patient patient = patient(5L, "jan@example.com");
        Visit visit = visit(1L, doctor, LocalDateTime.of(2030, 6, 11, 9, 0), LocalDateTime.of(2030, 6, 11, 9, 30));
        visit.assignPatient(patient);

        when(patientRepository.findById(5L)).thenReturn(Optional.of(patient));
        when(visitRepository.findAllByPatientIdOrderByStartTime(5L)).thenReturn(List.of(visit));

        // when
        List<VisitDto> result = visitService.findByPatient(5L);

        // then
        assertEquals(1, result.size());
        assertEquals(5L, result.get(0).patientId());
    }

    @Test
    void findByDoctor_doctorExists_returnsDoctorVisits() {
        // given
        Doctor doctor = doctor(1L, "anna@clinic.pl");
        Visit visit = visit(1L, doctor, LocalDateTime.of(2030, 6, 11, 9, 0), LocalDateTime.of(2030, 6, 11, 9, 30));

        when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor));
        when(visitRepository.findAllByDoctorIdOrderByStartTime(1L)).thenReturn(List.of(visit));

        // when
        List<VisitDto> result = visitService.findByDoctor(1L);

        // then
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).doctorId());
    }

    @Test
    void book_freeFutureVisit_assignsPatientAndReturnsDto() {
        // given
        Doctor doctor = doctor(1L, "anna@clinic.pl");
        Patient patient = patient(5L, "jan@example.com");
        Visit visit = visit(10L, doctor, LocalDateTime.of(2030, 6, 11, 9, 0), LocalDateTime.of(2030, 6, 11, 9, 30));

        when(visitRepository.findById(10L)).thenReturn(Optional.of(visit));
        when(patientRepository.findById(5L)).thenReturn(Optional.of(patient));

        // when
        VisitDto result = visitService.book(10L, new VisitBookCommand(5L));

        // then
        assertEquals(5L, result.patientId());
        assertEquals(patient, visit.getPatient());
    }

    @Test
    void reassignVisits_noOverlap_reassignsUpcomingVisitsToSubstitute() {
        // given
        Doctor original = doctor(1L, "anna@clinic.pl");
        Doctor substitute = doctor(2L, "piotr@clinic.pl");
        LocalDateTime s1 = LocalDateTime.of(2030, 6, 12, 9, 0);
        LocalDateTime e1 = LocalDateTime.of(2030, 6, 12, 9, 30);
        LocalDateTime s2 = LocalDateTime.of(2030, 6, 12, 10, 0);
        LocalDateTime e2 = LocalDateTime.of(2030, 6, 12, 10, 30);
        Visit v1 = visit(1L, original, s1, e1);
        Visit v2 = visit(2L, original, s2, e2);

        when(doctorRepository.findById(1L)).thenReturn(Optional.of(original));
        when(doctorRepository.findById(2L)).thenReturn(Optional.of(substitute));
        when(visitRepository.findAllByDoctorIdAndStartTimeGreaterThanEqualOrderByStartTime(1L, NOW))
                .thenReturn(List.of(v1, v2));
        when(visitRepository.existsByDoctorIdAndStartTimeLessThanAndEndTimeGreaterThan(2L, e1, s1))
                .thenReturn(false);
        when(visitRepository.existsByDoctorIdAndStartTimeLessThanAndEndTimeGreaterThan(2L, e2, s2))
                .thenReturn(false);

        // when
        List<VisitDto> result = visitService.reassignVisits(new VisitReassignCommand(1L, 2L));

        // then
        assertEquals(2, result.size());
        assertEquals(2L, result.get(0).doctorId());
        assertEquals(2L, result.get(1).doctorId());
        assertEquals(substitute, v1.getDoctor());
        assertEquals(substitute, v2.getDoctor());
    }

    @Test
    void create_startTimeInPast_throwsInvalidVisitAndNeverSaves() {
        // given
        VisitCreateCommand command = new VisitCreateCommand(
                1L, LocalDateTime.of(2030, 6, 10, 9, 45), LocalDateTime.of(2030, 6, 10, 10, 15));

        // when + then
        ClinicException exception = assertThrows(ClinicException.class,
                () -> visitService.create(command));
        assertEquals(ClinicError.INVALID_VISIT, exception.getError());
        assertEquals("Visit cannot start in the past", exception.getMessage());
        verify(visitRepository, never()).save(any());
    }

    @Test
    void create_endTimeNotAfterStartTime_throwsInvalidVisitAndNeverSaves() {
        // given
        LocalDateTime time = LocalDateTime.of(2030, 6, 11, 10, 0);
        VisitCreateCommand command = new VisitCreateCommand(1L, time, time);

        // when + then
        ClinicException exception = assertThrows(ClinicException.class,
                () -> visitService.create(command));
        assertEquals(ClinicError.INVALID_VISIT, exception.getError());
        assertEquals("Visit end time must be after start time", exception.getMessage());
        verify(visitRepository, never()).save(any());
    }

    @Test
    void create_timeNotOnFullQuarterHour_throwsInvalidVisitAndNeverSaves() {
        // given
        VisitCreateCommand command = new VisitCreateCommand(
                1L, LocalDateTime.of(2030, 6, 11, 10, 10), LocalDateTime.of(2030, 6, 11, 10, 30));

        // when + then
        ClinicException exception = assertThrows(ClinicException.class,
                () -> visitService.create(command));
        assertEquals(ClinicError.INVALID_VISIT, exception.getError());
        verify(visitRepository, never()).save(any());
    }

    @Test
    void create_doctorMissing_throwsDoctorNotFoundAndNeverSaves() {
        // given
        VisitCreateCommand command = new VisitCreateCommand(
                99L, LocalDateTime.of(2030, 6, 11, 9, 0), LocalDateTime.of(2030, 6, 11, 9, 30));
        when(doctorRepository.findById(99L)).thenReturn(Optional.empty());

        // when + then
        ClinicException exception = assertThrows(ClinicException.class,
                () -> visitService.create(command));
        assertEquals(ClinicError.DOCTOR_NOT_FOUND, exception.getError());
        verify(visitRepository, never()).save(any());
    }

    @Test
    void create_overlappingSlot_throwsVisitOverlapsAndNeverSaves() {
        // given
        Doctor doctor = doctor(1L, "anna@clinic.pl");
        LocalDateTime start = LocalDateTime.of(2030, 6, 11, 9, 0);
        LocalDateTime end = LocalDateTime.of(2030, 6, 11, 9, 30);
        VisitCreateCommand command = new VisitCreateCommand(1L, start, end);

        when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor));
        when(visitRepository.existsByDoctorIdAndStartTimeLessThanAndEndTimeGreaterThan(1L, end, start))
                .thenReturn(true);

        // when + then
        ClinicException exception = assertThrows(ClinicException.class,
                () -> visitService.create(command));
        assertEquals(ClinicError.VISIT_OVERLAPS, exception.getError());
        verify(visitRepository, never()).save(any());
    }

    @Test
    void findByPatient_patientMissing_throwsPatientNotFound() {
        // given
        when(patientRepository.findById(99L)).thenReturn(Optional.empty());

        // when + then
        ClinicException exception = assertThrows(ClinicException.class,
                () -> visitService.findByPatient(99L));
        assertEquals(ClinicError.PATIENT_NOT_FOUND, exception.getError());
        verify(visitRepository, never()).findAllByPatientIdOrderByStartTime(any());
    }

    @Test
    void findByDoctor_doctorMissing_throwsDoctorNotFound() {
        // given
        when(doctorRepository.findById(99L)).thenReturn(Optional.empty());

        // when + then
        ClinicException exception = assertThrows(ClinicException.class,
                () -> visitService.findByDoctor(99L));
        assertEquals(ClinicError.DOCTOR_NOT_FOUND, exception.getError());
        verify(visitRepository, never()).findAllByDoctorIdOrderByStartTime(any());
    }

    @Test
    void book_visitMissing_throwsVisitNotFound() {
        // given
        when(visitRepository.findById(99L)).thenReturn(Optional.empty());

        // when + then
        ClinicException exception = assertThrows(ClinicException.class,
                () -> visitService.book(99L, new VisitBookCommand(1L)));
        assertEquals(ClinicError.VISIT_NOT_FOUND, exception.getError());
    }

    @Test
    void book_visitInPast_throwsInvalidVisit() {
        // given
        Doctor doctor = doctor(1L, "anna@clinic.pl");
        Visit pastVisit = visit(10L, doctor,
                LocalDateTime.of(2030, 6, 10, 9, 30), LocalDateTime.of(2030, 6, 10, 10, 0));
        when(visitRepository.findById(10L)).thenReturn(Optional.of(pastVisit));

        // when + then
        ClinicException exception = assertThrows(ClinicException.class,
                () -> visitService.book(10L, new VisitBookCommand(1L)));
        assertEquals(ClinicError.INVALID_VISIT, exception.getError());
        assertEquals("Cannot book a visit in the past", exception.getMessage());
        assertNull(pastVisit.getPatient());
    }

    @Test
    void book_visitAlreadyBooked_throwsVisitAlreadyBooked() {
        // given
        Doctor doctor = doctor(1L, "anna@clinic.pl");
        Patient firstPatient = patient(1L, "jan@example.com");
        Visit bookedVisit = visit(10L, doctor,
                LocalDateTime.of(2030, 6, 11, 9, 0), LocalDateTime.of(2030, 6, 11, 9, 30));
        bookedVisit.assignPatient(firstPatient);
        when(visitRepository.findById(10L)).thenReturn(Optional.of(bookedVisit));

        // when + then
        ClinicException exception = assertThrows(ClinicException.class,
                () -> visitService.book(10L, new VisitBookCommand(2L)));
        assertEquals(ClinicError.VISIT_ALREADY_BOOKED, exception.getError());
        assertEquals("Visit with id 10 is already booked", exception.getMessage());
        assertEquals(firstPatient, bookedVisit.getPatient());
    }

    @Test
    void book_patientMissing_throwsPatientNotFoundAndLeavesVisitFree() {
        // given
        Doctor doctor = doctor(1L, "anna@clinic.pl");
        Visit freeVisit = visit(10L, doctor,
                LocalDateTime.of(2030, 6, 11, 9, 0), LocalDateTime.of(2030, 6, 11, 9, 30));
        when(visitRepository.findById(10L)).thenReturn(Optional.of(freeVisit));
        when(patientRepository.findById(99L)).thenReturn(Optional.empty());

        // when + then
        ClinicException exception = assertThrows(ClinicException.class,
                () -> visitService.book(10L, new VisitBookCommand(99L)));
        assertEquals(ClinicError.PATIENT_NOT_FOUND, exception.getError());
        assertNull(freeVisit.getPatient());
    }

    @Test
    void reassignVisits_sameDoctor_throwsInvalidVisit() {
        // when + then
        ClinicException exception = assertThrows(ClinicException.class,
                () -> visitService.reassignVisits(new VisitReassignCommand(1L, 1L)));
        assertEquals(ClinicError.INVALID_VISIT, exception.getError());
        assertEquals("Substitute doctor must be different from the original doctor", exception.getMessage());
    }

    @Test
    void reassignVisits_originalDoctorMissing_throwsDoctorNotFound() {
        // given
        when(doctorRepository.findById(99L)).thenReturn(Optional.empty());

        // when + then
        ClinicException exception = assertThrows(ClinicException.class,
                () -> visitService.reassignVisits(new VisitReassignCommand(99L, 2L)));
        assertEquals(ClinicError.DOCTOR_NOT_FOUND, exception.getError());
    }

    @Test
    void reassignVisits_substituteDoctorMissing_throwsDoctorNotFound() {
        // given
        Doctor original = doctor(1L, "anna@clinic.pl");
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(original));
        when(doctorRepository.findById(99L)).thenReturn(Optional.empty());

        // when + then
        ClinicException exception = assertThrows(ClinicException.class,
                () -> visitService.reassignVisits(new VisitReassignCommand(1L, 99L)));
        assertEquals(ClinicError.DOCTOR_NOT_FOUND, exception.getError());
    }

    @Test
    void reassignVisits_substituteHasOverlap_throwsVisitOverlaps() {
        // given
        Doctor original = doctor(1L, "anna@clinic.pl");
        Doctor substitute = doctor(2L, "piotr@clinic.pl");
        LocalDateTime start = LocalDateTime.of(2030, 6, 12, 9, 0);
        LocalDateTime end = LocalDateTime.of(2030, 6, 12, 9, 30);
        Visit upcoming = visit(1L, original, start, end);

        when(doctorRepository.findById(1L)).thenReturn(Optional.of(original));
        when(doctorRepository.findById(2L)).thenReturn(Optional.of(substitute));
        when(visitRepository.findAllByDoctorIdAndStartTimeGreaterThanEqualOrderByStartTime(1L, NOW))
                .thenReturn(List.of(upcoming));
        when(visitRepository.existsByDoctorIdAndStartTimeLessThanAndEndTimeGreaterThan(2L, end, start))
                .thenReturn(true);

        // when + then
        ClinicException exception = assertThrows(ClinicException.class,
                () -> visitService.reassignVisits(new VisitReassignCommand(1L, 2L)));
        assertEquals(ClinicError.VISIT_OVERLAPS, exception.getError());
        assertEquals(original, upcoming.getDoctor());
    }

    private Doctor doctor(Long id, String email) {
        User user = User.builder()
                .email(email)
                .password("DoctorPass123!")
                .role(Role.DOCTOR)
                .build();
        Doctor doctor = Doctor.builder()
                .user(user)
                .firstName("Anna")
                .lastName("Nowak")
                .specialization("Cardiology")
                .build();
        ReflectionTestUtils.setField(doctor, "id", id);
        return doctor;
    }

    private Patient patient(Long id, String email) {
        User user = User.builder()
                .email(email)
                .password("PatientPass123!")
                .role(Role.PATIENT)
                .build();
        Patient patient = Patient.builder()
                .user(user)
                .idCardNo("ID123")
                .firstName("Jan")
                .lastName("Kowalski")
                .phoneNumber("+48500100200")
                .birthday(LocalDate.of(1990, 5, 15))
                .build();
        ReflectionTestUtils.setField(patient, "id", id);
        return patient;
    }

    private Visit visit(Long id, Doctor doctor, LocalDateTime start, LocalDateTime end) {
        Visit visit = new Visit(doctor, start, end);
        ReflectionTestUtils.setField(visit, "id", id);
        return visit;
    }
}