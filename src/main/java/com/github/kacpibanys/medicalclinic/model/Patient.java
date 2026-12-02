package com.github.kacpibanys.medicalclinic.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
@Entity
@Table(name="patients")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class Patient {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;
    @Column(nullable = false, unique = true)
    private String idCardNo;
    @Setter
    @Column(nullable = false)
    private String firstName;
    @Setter
    @Column(nullable = false)
    private String lastName;
    @Setter
    @Column(nullable = false)
    private String phoneNumber;
    @Setter
    @Column(nullable = false)
    private LocalDate birthday;

    @Builder
    public Patient(User user, String idCardNo, String firstName, String lastName, String phoneNumber, LocalDate birthday) {
        this.user = user;
        this.idCardNo = idCardNo;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phoneNumber = phoneNumber;
        this.birthday = birthday;
    }
}
