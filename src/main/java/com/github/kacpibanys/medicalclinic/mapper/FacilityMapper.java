package com.github.kacpibanys.medicalclinic.mapper;

import com.github.kacpibanys.medicalclinic.dto.FacilityCreateCommand;
import com.github.kacpibanys.medicalclinic.dto.FacilityDto;
import com.github.kacpibanys.medicalclinic.model.Facility;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface FacilityMapper {
    FacilityDto toDto(Facility facility);

    Facility toEntity(FacilityCreateCommand command);
}
