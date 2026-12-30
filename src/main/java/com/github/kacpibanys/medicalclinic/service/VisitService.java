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
import com.github.kacpibanys.medicalclinic.model.Visit;
import com.github.kacpibanys.medicalclinic.repository.DoctorRepository;
import com.github.kacpibanys.medicalclinic.repository.PatientRepository;
import com.github.kacpibanys.medicalclinic.repository.VisitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VisitService {

    private final VisitRepository visitRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final VisitMapper visitMapper;
    private final Clock clock;

    @Transactional
    public VisitDto create(VisitCreateCommand command) {
        validateSlot(command.startTime(), command.endTime());
        Doctor doctor = findDoctor(command.doctorId());
        checkOverlap(doctor.getId(), command.startTime(), command.endTime());
        Visit visit = new Visit(doctor, command.startTime(), command.endTime());
        return visitMapper.toDto(visitRepository.save(visit));
    }

    @Transactional(readOnly = true)
    public List<VisitDto> findAll() {
        return visitMapper.toDto(visitRepository.findAllByOrderByStartTime());
    }

    @Transactional(readOnly = true)
    public List<VisitDto> findByPatient(Long patientId) {
        findPatient(patientId);
        return visitMapper.toDto(visitRepository.findAllByPatientIdOrderByStartTime(patientId));
    }

    @Transactional(readOnly = true)
    public List<VisitDto> findByDoctor(Long doctorId) {
        findDoctor(doctorId);
        return visitMapper.toDto(visitRepository.findAllByDoctorIdOrderByStartTime(doctorId));
    }

    @Transactional
    public VisitDto book(Long visitId, VisitBookCommand command) {
        Visit visit = findVisit(visitId);
        if (visit.getStartTime().isBefore(LocalDateTime.now(clock))) {
            throw new ClinicException(ClinicError.INVALID_VISIT, "Cannot book a visit in the past");
        }
        if (visit.isBooked()) {
            throw new ClinicException(ClinicError.VISIT_ALREADY_BOOKED,
                    "Visit with id " + visitId + " is already booked");
        }
        Patient patient = findPatient(command.patientId());
        visit.assignPatient(patient);
        return visitMapper.toDto(visit);
    }

    @Transactional
    public List<VisitDto> reassignVisits(VisitReassignCommand command) {
        if (command.fromDoctorId().equals(command.toDoctorId())) {
            throw new ClinicException(ClinicError.INVALID_VISIT,
                    "Substitute doctor must be different from the original doctor");
        }
        findDoctor(command.fromDoctorId());
        Doctor substitute = findDoctor(command.toDoctorId());
        List<Visit> upcomingVisits = visitRepository
                .findAllByDoctorIdAndStartTimeGreaterThanEqualOrderByStartTime(
                        command.fromDoctorId(), LocalDateTime.now(clock));
        for (Visit visit : upcomingVisits) {
            checkOverlap(substitute.getId(), visit.getStartTime(), visit.getEndTime());
            visit.reassignDoctor(substitute);
        }
        return visitMapper.toDto(upcomingVisits);
    }

    private void validateSlot(LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime.isBefore(LocalDateTime.now(clock))) {
            throw new ClinicException(ClinicError.INVALID_VISIT, "Visit cannot start in the past");
        }
        if (!endTime.isAfter(startTime)) {
            throw new ClinicException(ClinicError.INVALID_VISIT, "Visit end time must be after start time");
        }
        if (!isFullQuarterHour(startTime) || !isFullQuarterHour(endTime)) {
            throw new ClinicException(ClinicError.INVALID_VISIT,
                    "Visit start and end time must be on a full quarter-hour (:00, :15, :30, :45)");
        }
    }

    private boolean isFullQuarterHour(LocalDateTime dateTime) {
        return dateTime.getMinute() % 15 == 0
                && dateTime.getSecond() == 0
                && dateTime.getNano() == 0;
    }

    private void checkOverlap(Long doctorId, LocalDateTime startTime, LocalDateTime endTime) {
        if (visitRepository.existsByDoctorIdAndStartTimeLessThanAndEndTimeGreaterThan(
                doctorId, endTime, startTime)) {
            throw new ClinicException(ClinicError.VISIT_OVERLAPS,
                    "Doctor with id " + doctorId + " already has a visit in the given time range");
        }
    }

    private Visit findVisit(Long id) {
        return visitRepository.findById(id)
                .orElseThrow(() -> new ClinicException(ClinicError.VISIT_NOT_FOUND,
                        "Visit with id " + id + " not found"));
    }

    private Doctor findDoctor(Long id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new ClinicException(ClinicError.DOCTOR_NOT_FOUND,
                        "Doctor with id " + id + " not found"));
    }

    private Patient findPatient(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new ClinicException(ClinicError.PATIENT_NOT_FOUND,
                        "Patient with id " + id + " not found"));
    }
}