package com.github.kacpibanys.medicalclinic.service;

import com.github.kacpibanys.medicalclinic.dto.DoctorCreateCommand;
import com.github.kacpibanys.medicalclinic.dto.DoctorDto;
import com.github.kacpibanys.medicalclinic.exception.ClinicError;
import com.github.kacpibanys.medicalclinic.exception.ClinicException;
import com.github.kacpibanys.medicalclinic.mapper.DoctorMapper;
import com.github.kacpibanys.medicalclinic.model.Doctor;
import com.github.kacpibanys.medicalclinic.model.Role;
import com.github.kacpibanys.medicalclinic.model.User;
import com.github.kacpibanys.medicalclinic.repository.DoctorRepository;
import com.github.kacpibanys.medicalclinic.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;
    private final DoctorMapper doctorMapper;

    @Transactional(readOnly = true)
    public List<DoctorDto> findAll() {
        return doctorMapper.toDto(doctorRepository.findAll());
    }

    @Transactional(readOnly = true)
    public DoctorDto findById(Long id) {
        return doctorMapper.toDto(getDoctorOrThrow(id));
    }

    @Transactional
    public DoctorDto add(DoctorCreateCommand command) {
        if (userRepository.existsByEmail(command.email())) {
            throw new ClinicException(ClinicError.EMAIL_TAKEN, "User with this email already exists");
        }
        User user = User.builder()
                .email(command.email())
                .password(command.password())
                .role(Role.DOCTOR)
                .build();
        Doctor doctor = Doctor.builder()
                .user(user)
                .firstName(command.firstName())
                .lastName(command.lastName())
                .specialization(command.specialization())
                .build();
        return doctorMapper.toDto(doctorRepository.save(doctor));
    }

    @Transactional
    public void delete(Long id) {
        Doctor doctor = getDoctorOrThrow(id);
        new ArrayList<>(doctor.getFacilities()).forEach(facility -> facility.removeDoctor(doctor));
        doctorRepository.delete(doctor);
    }

    private Doctor getDoctorOrThrow(Long id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new ClinicException(ClinicError.DOCTOR_NOT_FOUND, "Doctor with id " + id + " not found"));
    }
}