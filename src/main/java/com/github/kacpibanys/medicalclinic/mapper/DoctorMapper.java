package com.github.kacpibanys.medicalclinic.mapper;

import com.github.kacpibanys.medicalclinic.dto.DoctorDto;
import com.github.kacpibanys.medicalclinic.model.Doctor;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR, uses = FacilityMapper.class)
public interface DoctorMapper {

    @Mapping(target = "email", source = "user.email")
    DoctorDto toDto(Doctor doctor);

    List<DoctorDto> toDto(List<Doctor> doctors);
}