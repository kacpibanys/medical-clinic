package com.github.kacpibanys.medicalclinic.mapper;

import com.github.kacpibanys.medicalclinic.dto.UserDto;
import com.github.kacpibanys.medicalclinic.model.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserDto toDto(User user);
}