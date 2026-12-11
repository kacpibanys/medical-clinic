package com.github.kacpibanys.medicalclinic.service;

import com.github.kacpibanys.medicalclinic.dto.PasswordChangeCommand;
import com.github.kacpibanys.medicalclinic.dto.PatientCreateCommand;
import com.github.kacpibanys.medicalclinic.dto.PatientDto;
import com.github.kacpibanys.medicalclinic.dto.PatientUpdateCommand;
import com.github.kacpibanys.medicalclinic.exception.ClinicError;
import com.github.kacpibanys.medicalclinic.exception.ClinicException;
import com.github.kacpibanys.medicalclinic.mapper.PatientMapper;
import com.github.kacpibanys.medicalclinic.model.Patient;
import com.github.kacpibanys.medicalclinic.model.Role;
import com.github.kacpibanys.medicalclinic.model.User;
import com.github.kacpibanys.medicalclinic.repository.PatientRepository;
import com.github.kacpibanys.medicalclinic.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PatientService {

    private final PatientRepository patientRepository;
    private final UserRepository userRepository;
    private final PatientMapper patientMapper;

    @Transactional(readOnly = true)
    public List<PatientDto> getAll() {
        return patientRepository.findAll().stream()
                .map(patientMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public PatientDto findByEmail(String email) {
        return patientMapper.toDto(findPatient(email));
    }

    @Transactional
    public PatientDto add(PatientCreateCommand command) {
        if (userRepository.existsByEmail(command.email())) {
            throw new ClinicException(ClinicError.EMAIL_TAKEN, "User with this email already exists");
        }
        User user = userRepository.save(User.builder()
                .email(command.email())
                .password(command.password())
                .role(Role.PATIENT)
                .build());
        Patient patient = patientMapper.toEntity(command, user);
        return patientMapper.toDto(patientRepository.save(patient));
    }

    @Transactional
    public PatientDto update(String email, PatientUpdateCommand patientUpdateCommand) {
        Patient existing = findPatient(email);
        patientMapper.update(patientUpdateCommand, existing);
        return patientMapper.toDto(existing);
    }

    @Transactional
    public PatientDto changePassword(String email, PasswordChangeCommand passwordChangeCommand) {
        Patient existing = findPatient(email);
        existing.getUser().changePassword(passwordChangeCommand.password());
        return patientMapper.toDto(existing);
    }

    @Transactional
    public void delete(String email) {
        patientRepository.findByUserEmail(email).ifPresent(patient -> {
            patientRepository.delete(patient);
            patientRepository.flush();
            userRepository.delete(patient.getUser());
        });
    }

    private Patient findPatient(String email) {
        return patientRepository.findByUserEmail(email)
                .orElseThrow(() -> new ClinicException(ClinicError.PATIENT_NOT_FOUND, "Patient not found"));
    }
}
