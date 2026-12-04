package com.hospital.controller;

import com.hospital.dto.ApiDtos.*;
import com.hospital.entity.AppUser;
import com.hospital.service.AppointmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/patient")
public class PatientController {
    private final AppointmentService appointmentService;
    public PatientController(AppointmentService appointmentService) { this.appointmentService = appointmentService; }

    @PostMapping("/appointments")
    @ResponseStatus(HttpStatus.CREATED)
    public AppointmentResponse book(@AuthenticationPrincipal AppUser patient,
                                    @Valid @RequestBody BookAppointmentRequest request) {
        return appointmentService.book(patient, request);
    }

    @GetMapping("/appointments")
    public List<AppointmentResponse> appointments(@AuthenticationPrincipal AppUser patient) {
        return appointmentService.getPatientAppointments(patient.getId());
    }

    @PatchMapping("/appointments/{id}/cancel")
    public AppointmentResponse cancel(@PathVariable Long id, @AuthenticationPrincipal AppUser patient) {
        return appointmentService.cancelByPatient(id, patient.getId());
    }
}
