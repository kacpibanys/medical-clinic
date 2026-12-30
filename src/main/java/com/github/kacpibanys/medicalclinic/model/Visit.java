package com.github.kacpibanys.medicalclinic.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(
        name = "visits",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_visits_doctor_start_time",
                columnNames = {"doctor_id", "start_time"}
        )
)
public class Visit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    @Column(nullable = false)
    private LocalDateTime startTime;

    @Column(nullable = false)
    private LocalDateTime endTime;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id")
    private Patient patient;

    @Version
    private Long version;

    public Visit(Doctor doctor, LocalDateTime startTime, LocalDateTime endTime) {
        this.doctor = doctor;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public boolean isBooked() {
        return patient != null;
    }

    public void assignPatient(Patient patient) {
        this.patient = patient;
    }

    public void reassignDoctor(Doctor newDoctor) {
        this.doctor = newDoctor;
    }
}
