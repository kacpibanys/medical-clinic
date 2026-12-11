package com.github.kacpibanys.medicalclinic.service;

import com.github.kacpibanys.medicalclinic.dto.UserCreateCommand;
import com.github.kacpibanys.medicalclinic.dto.UserDto;
import com.github.kacpibanys.medicalclinic.dto.UserUpdateCommand;
import com.github.kacpibanys.medicalclinic.exception.ClinicError;
import com.github.kacpibanys.medicalclinic.exception.ClinicException;
import com.github.kacpibanys.medicalclinic.mapper.UserMapper;
import com.github.kacpibanys.medicalclinic.model.User;
import com.github.kacpibanys.medicalclinic.repository.DoctorRepository;
import com.github.kacpibanys.medicalclinic.repository.PatientRepository;
import com.github.kacpibanys.medicalclinic.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final UserMapper userMapper;

    @Transactional(readOnly = true)
    public List<UserDto> findAll() {
        return userRepository.findAll().stream()
                .map(userMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public UserDto findById(Long id) {
        return userMapper.toDto(getUserOrThrow(id));
    }

    @Transactional
    public UserDto add(UserCreateCommand command) {
        if (userRepository.existsByEmail(command.email())) {
            throw new ClinicException(ClinicError.EMAIL_TAKEN, "Email already taken: " + command.email());
        }
        User user = User.builder()
                .email(command.email())
                .password(command.password())
                .role(command.role())
                .build();
        return userMapper.toDto(userRepository.save(user));
    }

    @Transactional
    public UserDto update(Long id, UserUpdateCommand command) {
        User user = getUserOrThrow(id);
        user.setRole(command.role());
        return userMapper.toDto(user);
    }

    @Transactional
    public void changePassword(Long id, String newPassword) {
        User user = getUserOrThrow(id);
        user.changePassword(newPassword);
    }

    @Transactional
    public void delete(Long id) {
        User user = getUserOrThrow(id);
        doctorRepository.findByUserId(id).ifPresent(doctor -> {
            new ArrayList<>(doctor.getFacilities()).forEach(facility -> facility.removeDoctor(doctor));
            doctorRepository.delete(doctor);
            doctorRepository.flush();
        });
        patientRepository.findByUserId(id).ifPresent(patient -> {
            patientRepository.delete(patient);
            patientRepository.flush();
        });
        userRepository.delete(user);
    }

    private User getUserOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ClinicException(ClinicError.USER_NOT_FOUND, "User with id " + id + " not found"));
    }
}