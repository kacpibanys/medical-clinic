package com.github.kacpibanys.medicalclinic.service;

import com.github.kacpibanys.medicalclinic.dto.DoctorDto;
import com.github.kacpibanys.medicalclinic.dto.FacilityCreateCommand;
import com.github.kacpibanys.medicalclinic.dto.FacilityDto;
import com.github.kacpibanys.medicalclinic.exception.ClinicError;
import com.github.kacpibanys.medicalclinic.exception.ClinicException;
import com.github.kacpibanys.medicalclinic.mapper.DoctorMapper;
import com.github.kacpibanys.medicalclinic.mapper.FacilityMapper;
import com.github.kacpibanys.medicalclinic.model.Doctor;
import com.github.kacpibanys.medicalclinic.model.Facility;
import com.github.kacpibanys.medicalclinic.repository.DoctorRepository;
import com.github.kacpibanys.medicalclinic.repository.FacilityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FacilityService {

    private final FacilityRepository facilityRepository;
    private final DoctorRepository doctorRepository;
    private final FacilityMapper facilityMapper;
    private final DoctorMapper doctorMapper;

    @Transactional(readOnly = true)
    public List<FacilityDto> findAll() {
        return facilityRepository.findAll().stream()
                .map(facilityMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public FacilityDto findById(Long id) {
        return facilityMapper.toDto(getFacilityOrThrow(id));
    }

    @Transactional
    public FacilityDto add(FacilityCreateCommand command) {
        if (facilityRepository.existsByName(command.name())) {
            throw new ClinicException(ClinicError.FACILITY_NAME_TAKEN, "Facility name already taken: " + command.name());
        }
        Facility facility = facilityMapper.toEntity(command);
        return facilityMapper.toDto(facilityRepository.save(facility));
    }

    @Transactional
    public void delete(Long id) {
        if (!facilityRepository.existsById(id)) {
            throw new ClinicException(ClinicError.FACILITY_NOT_FOUND, "Facility with id " + id + " not found");
        }
        facilityRepository.deleteById(id);
    }

    @Transactional
    public DoctorDto addDoctor(Long facilityId, Long doctorId) {
        Facility facility = getFacilityOrThrow(facilityId);
        Doctor doctor = getDoctorOrThrow(doctorId);
        facility.addDoctor(doctor);
        return doctorMapper.toDto(doctor);
    }

    @Transactional
    public DoctorDto removeDoctor(Long facilityId, Long doctorId) {
        Facility facility = getFacilityOrThrow(facilityId);
        Doctor doctor = getDoctorOrThrow(doctorId);
        facility.removeDoctor(doctor);
        return doctorMapper.toDto(doctor);
    }

    private Facility getFacilityOrThrow(Long id) {
        return facilityRepository.findById(id)
                .orElseThrow(() -> new ClinicException(ClinicError.FACILITY_NOT_FOUND, "Facility with id " + id + " not found"));
    }

    private Doctor getDoctorOrThrow(Long id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new ClinicException(ClinicError.DOCTOR_NOT_FOUND, "Doctor with id " + id + " not found"));
    }
}