package com.github.kacpibanys.medicalclinic.repository;

import com.github.kacpibanys.medicalclinic.model.Visit;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface VisitRepository extends JpaRepository<Visit, Long> {
    @Override
    @EntityGraph(attributePaths = {"doctor", "patient"})
    Optional<Visit> findById(Long id);

    @EntityGraph(attributePaths = {"doctor", "patient"})
    List<Visit> findAllByOrderByStartTime();

    @EntityGraph(attributePaths = {"doctor", "patient"})
    List<Visit> findAllByPatientIdOrderByStartTime(Long patientId);

    @EntityGraph(attributePaths = {"doctor", "patient"})
    List<Visit> findAllByDoctorIdOrderByStartTime(Long doctorId);

    @EntityGraph(attributePaths = {"doctor", "patient"})
    List<Visit> findAllByDoctorIdAndStartTimeGreaterThanEqualOrderByStartTime(
            Long doctorId, LocalDateTime from);

    boolean existsByDoctorIdAndStartTimeLessThanAndEndTimeGreaterThan(
            Long doctorId, LocalDateTime endTime, LocalDateTime startTime);
}
