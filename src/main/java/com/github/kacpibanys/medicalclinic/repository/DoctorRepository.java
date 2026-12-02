package com.github.kacpibanys.medicalclinic.repository;

import com.github.kacpibanys.medicalclinic.model.Doctor;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {
    @Override
    @EntityGraph(attributePaths = {"user", "facilities"})
    List<Doctor> findAll();

    @Override
    @EntityGraph(attributePaths = {"user", "facilities"})
    Optional<Doctor> findById(Long id);

    @EntityGraph(attributePaths = "facilities")
    Optional<Doctor> findByUserId(Long userId);
}