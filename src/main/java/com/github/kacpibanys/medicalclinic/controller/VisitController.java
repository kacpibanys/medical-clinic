package com.github.kacpibanys.medicalclinic.controller;

import com.github.kacpibanys.medicalclinic.dto.VisitBookCommand;
import com.github.kacpibanys.medicalclinic.dto.VisitCreateCommand;
import com.github.kacpibanys.medicalclinic.dto.VisitDto;
import com.github.kacpibanys.medicalclinic.dto.VisitReassignCommand;
import com.github.kacpibanys.medicalclinic.service.VisitService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Visits", description = "Available visit slots and patient booking")
@RestController
@RequestMapping("/visits")
@RequiredArgsConstructor
public class VisitController {

    private final VisitService visitService;

    @Operation(summary = "Create an available visit slot")
    @ApiResponse(responseCode = "201", description = "Visit slot created")
    @ApiResponse(responseCode = "400", description = "Invalid time slot",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Time slot overlaps with an existing visit",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VisitDto create(@Valid @RequestBody VisitCreateCommand command) {
        return visitService.create(command);
    }

    @Operation(summary = "List all visits, earliest first")
    @ApiResponse(responseCode = "200", description = "List of visits")
    @GetMapping
    public List<VisitDto> findAll() {
        return visitService.findAll();
    }

    @Operation(summary = "List visits of one patient, earliest first")
    @ApiResponse(responseCode = "200", description = "Patient visits")
    @ApiResponse(responseCode = "404", description = "No patient with this id",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @GetMapping(params = "patientId")
    public List<VisitDto> findByPatient(@RequestParam Long patientId) {
        return visitService.findByPatient(patientId);
    }

    @Operation(summary = "Book an available visit for a patient")
    @ApiResponse(responseCode = "200", description = "Visit booked")
    @ApiResponse(responseCode = "400", description = "Visit is in the past",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Visit or patient not found",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Visit is already booked",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @PatchMapping("/{id}/book")
    public VisitDto book(@PathVariable Long id, @Valid @RequestBody VisitBookCommand command) {
        return visitService.book(id, command);
    }

    @Operation(summary = "List visits of one doctor, earliest first")
    @ApiResponse(responseCode = "200", description = "Doctor visits")
    @ApiResponse(responseCode = "404", description = "No doctor with this id",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @GetMapping(params = "doctorId")
    public List<VisitDto> findByDoctor(@RequestParam Long doctorId) {
        return visitService.findByDoctor(doctorId);
    }

    @Operation(summary = "Reassign upcoming visits from one doctor to a substitute doctor")
    @ApiResponse(responseCode = "200", description = "Visits reassigned")
    @ApiResponse(responseCode = "400", description = "Invalid doctor pair",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Doctor not found",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Substitute doctor has a conflicting visit",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @PostMapping("/reassign")
    public List<VisitDto> reassignVisits(@Valid @RequestBody VisitReassignCommand command) {
        return visitService.reassignVisits(command);
    }
}