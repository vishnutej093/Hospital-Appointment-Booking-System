package com.hospital.controller;

import com.hospital.dto.ApiDtos.*;
import com.hospital.service.DoctorService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {
    private final DoctorService doctorService;
    public DoctorController(DoctorService doctorService) { this.doctorService = doctorService; }

    @GetMapping
    public List<DoctorResponse> list(@RequestParam(required = false) Long departmentId) {
        return doctorService.listDoctors(departmentId);
    }

    @GetMapping("/{id}")
    public DoctorResponse get(@PathVariable Long id) { return doctorService.getDoctor(id); }

    @GetMapping("/{id}/slots")
    public List<SlotResponse> slots(@PathVariable Long id,
             @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return doctorService.getAvailableSlots(id, date);
    }
}
