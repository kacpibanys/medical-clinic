package com.github.kacpibanys.medicalclinic.controller;

import com.github.kacpibanys.medicalclinic.dto.DoctorDto;
import com.github.kacpibanys.medicalclinic.dto.FacilityCreateCommand;
import com.github.kacpibanys.medicalclinic.dto.FacilityDto;
import com.github.kacpibanys.medicalclinic.service.FacilityService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/facilities")
@RequiredArgsConstructor
public class FacilityController {

    private final FacilityService facilityService;

    @GetMapping
    public List<FacilityDto> findAll() {
        return facilityService.findAll();
    }

    @GetMapping("/{id}")
    public FacilityDto findById(@PathVariable Long id) {
        return facilityService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FacilityDto add(@Valid @RequestBody FacilityCreateCommand command) {
        return facilityService.add(command);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        facilityService.delete(id);
    }

    @PostMapping("/{facilityId}/doctors/{doctorId}")
    public DoctorDto addDoctor(@PathVariable Long facilityId, @PathVariable Long doctorId) {
        return facilityService.addDoctor(facilityId, doctorId);
    }

    @DeleteMapping("/{facilityId}/doctors/{doctorId}")
    public DoctorDto removeDoctor(@PathVariable Long facilityId, @PathVariable Long doctorId) {
        return facilityService.removeDoctor(facilityId, doctorId);
    }
}