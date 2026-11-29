package com.github.kacpibanys.medicalclinic.mapper;

import com.github.kacpibanys.medicalclinic.dto.PatientCreateCommand;
import com.github.kacpibanys.medicalclinic.dto.PatientDto;
import com.github.kacpibanys.medicalclinic.dto.PatientUpdateCommand;
import com.github.kacpibanys.medicalclinic.model.Patient;
import com.github.kacpibanys.medicalclinic.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface PatientMapper {
    @Mapping(target = "email", source = "user.email")
    PatientDto toDto(Patient patient);

    @Mapping(target = "user", source = "user")
    Patient toEntity(PatientCreateCommand command, User user);

    void update(PatientUpdateCommand command, @MappingTarget Patient patient);
}