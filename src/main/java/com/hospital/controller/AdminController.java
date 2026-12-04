package com.hospital.controller;

import com.hospital.dto.ApiDtos.*;
import com.hospital.entity.*;
import com.hospital.repository.*;
import com.hospital.service.AppointmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final AppUserRepository users;
    private final DepartmentRepository departments;
    private final DoctorProfileRepository doctors;
    private final PasswordEncoder passwordEncoder;
    private final AppointmentService appointmentService;

    public AdminController(AppUserRepository users, DepartmentRepository departments,
                           DoctorProfileRepository doctors, PasswordEncoder passwordEncoder,
                           AppointmentService appointmentService) {
        this.users = users; this.departments = departments; this.doctors = doctors;
        this.passwordEncoder = passwordEncoder; this.appointmentService = appointmentService;
    }

    @PostMapping("/departments")
    @ResponseStatus(HttpStatus.CREATED)
    public DepartmentResponse createDepartment(@Valid @RequestBody DepartmentRequest request) {
        if (departments.existsByNameIgnoreCase(request.name().trim())) throw new IllegalArgumentException("Department already exists");
        Department d = departments.save(new Department(request.name().trim(), request.description()));
        return new DepartmentResponse(d.getId(), d.getName(), d.getDescription());
    }

    @PostMapping("/doctors")
    @ResponseStatus(HttpStatus.CREATED)
    public DoctorResponse createDoctor(@Valid @RequestBody DoctorRequest request) {
        String email = request.email().toLowerCase().trim();
        if (users.existsByEmail(email)) throw new IllegalArgumentException("An account with this email already exists");
        Department department = departments.findById(request.departmentId())
                .orElseThrow(() -> new IllegalArgumentException("Department not found"));
        AppUser user = users.save(new AppUser(request.fullName().trim(), email,
                passwordEncoder.encode(request.password()), request.phone(), Role.DOCTOR));
        DoctorProfile doctor = doctors.save(new DoctorProfile(user, department, request.qualification(),
                request.experienceYears(), request.consultationFee(), request.bio()));
        return new DoctorResponse(doctor.getId(), user.getId(), user.getFullName(), user.getEmail(), user.getPhone(),
                department.getName(), department.getId(), doctor.getQualification(), doctor.getExperienceYears(),
                doctor.getConsultationFee(), doctor.getBio());
    }

    @GetMapping("/appointments")
    public List<AppointmentResponse> appointments() { return appointmentService.getAllAppointments(); }

    @GetMapping("/doctors")
    @Transactional(readOnly = true)
    public List<DoctorResponse> doctorsList() {
        return doctors.findAllByOrderByUser_FullNameAsc().stream().map(d -> new DoctorResponse(d.getId(),
                d.getUser().getId(), d.getUser().getFullName(), d.getUser().getEmail(), d.getUser().getPhone(),
                d.getDepartment().getName(), d.getDepartment().getId(), d.getQualification(), d.getExperienceYears(),
                d.getConsultationFee(), d.getBio())).toList();
    }
}
