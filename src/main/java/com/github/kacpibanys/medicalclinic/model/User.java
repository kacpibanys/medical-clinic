package com.github.kacpibanys.medicalclinic.model;

import com.github.kacpibanys.medicalclinic.exception.ClinicError;
import com.github.kacpibanys.medicalclinic.exception.ClinicException;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name="users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)

public class User{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    @Column(nullable = false, unique = true)
    String email;
    @Column(nullable = false)
    private String password;

    @Setter
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Builder
    public User(String email, String password, Role role) {
        requireValidPassword(password);
        this.email = email;
        this.password = password;
        this.role = role;
    }

    public void changePassword(String newPassword) {
        requireValidPassword(newPassword);
        this.password = newPassword;
    }

    private void requireValidPassword(String password) {
        if (password == null || password.isBlank()) {
            throw new ClinicException(ClinicError.INVALID_PASSWORD, "Password must not be blank");
        }
    }


}
