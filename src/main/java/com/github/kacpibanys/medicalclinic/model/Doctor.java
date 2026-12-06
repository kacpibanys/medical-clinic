package com.github.kacpibanys.medicalclinic.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "doctors")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Doctor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToOne(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;
    @Column(nullable = false)
    private String firstName;
    @Column(nullable = false)
    private String lastName;
    @Column(nullable = false)
    private String specialization;

    @ManyToMany(mappedBy = "doctors")
    private Set<Facility> facilities = new HashSet<>();

    @Builder
    public Doctor(User user, String firstName, String lastName, String specialization) {
        this.user = user;
        this.firstName = firstName;
        this.lastName = lastName;
        this.specialization = specialization;
    }
}
