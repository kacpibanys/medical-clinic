package com.github.kacpibanys.medicalclinic.repository;

import com.github.kacpibanys.medicalclinic.model.Visit;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.repository.CrudRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface VisitRepository extends CrudRepository<Visit, Long> {
    @EntityGraph(attributePaths = "patient")
    List<Visit> findAllByOrderByStartTime();

    @EntityGraph(attributePaths = "patient")
    List<Visit> findAllByPatientIdOrderByStartTime(Long patientId);

    boolean existsByStartTimeLessThanAndEndTimeGreaterThan(LocalDateTime endTime, LocalDateTime startTime);
}
