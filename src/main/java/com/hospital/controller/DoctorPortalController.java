package com.hospital.controller;

import com.hospital.dto.ApiDtos.*;
import com.hospital.entity.AppUser;
import com.hospital.entity.AppointmentStatus;
import com.hospital.service.AppointmentService;
import com.hospital.service.DoctorService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/doctor")
public class DoctorPortalController {
    private final DoctorService doctorService;
    private final AppointmentService appointmentService;
    public DoctorPortalController(DoctorService doctorService, AppointmentService appointmentService) {
        this.doctorService = doctorService; this.appointmentService = appointmentService;
    }

    @GetMapping("/appointments")
    public List<AppointmentResponse> appointments(@AuthenticationPrincipal AppUser doctor) {
        return appointmentService.getDoctorAppointments(doctor.getId());
    }

    @PatchMapping("/appointments/{id}/status")
    public AppointmentResponse updateStatus(@PathVariable Long id, @Valid @RequestBody StatusUpdateRequest request,
                                            @AuthenticationPrincipal AppUser doctor) {
        return appointmentService.updateByDoctor(id, doctor.getId(), request.status());
    }

    @GetMapping("/schedules")
    public List<ScheduleResponse> schedules(@AuthenticationPrincipal AppUser doctor) {
        return doctorService.getSchedules(doctor.getId());
    }

    @PostMapping("/schedules")
    @ResponseStatus(HttpStatus.CREATED)
    public ScheduleResponse addSchedule(@AuthenticationPrincipal AppUser doctor, @Valid @RequestBody ScheduleRequest request) {
        return doctorService.addSchedule(doctor.getId(), request);
    }

    @PostMapping("/slots/generate")
    public Map<String, Object> generateSlots(@AuthenticationPrincipal AppUser doctor,
             @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        int created = doctorService.generateSlots(doctor.getId(), date);
        return Map.of("created", created, "message", created + " available slot(s) generated");
    }
}
