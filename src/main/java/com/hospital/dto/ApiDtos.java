package com.hospital.dto;

import com.hospital.entity.AppointmentStatus;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public final class ApiDtos {
    private ApiDtos() {}

    public record RegisterRequest(
            @NotBlank @Size(max = 100) String fullName,
            @NotBlank @Email @Size(max = 150) String email,
            @NotBlank @Size(min = 8, max = 72) String password,
            @Size(max = 20) String phone) {}

    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {}
    public record UserResponse(Long id, String fullName, String email, String phone, String role) {}
    public record MessageResponse(String message) {}
    public record CsrfResponse(String token) {}

    public record DepartmentRequest(@NotBlank @Size(max = 100) String name,
                                    @Size(max = 500) String description) {}
    public record DepartmentResponse(Long id, String name, String description) {}

    public record DoctorRequest(
            @NotBlank @Size(max = 100) String fullName,
            @NotBlank @Email @Size(max = 150) String email,
            @NotBlank @Size(min = 8, max = 72) String password,
            @Size(max = 20) String phone,
            @NotNull Long departmentId,
            @NotBlank @Size(max = 150) String qualification,
            @Min(0) @Max(60) int experienceYears,
            @NotNull @DecimalMin("0.00") BigDecimal consultationFee,
            @Size(max = 500) String bio) {}
    public record DoctorResponse(Long id, Long userId, String fullName, String email, String phone,
                                 String department, Long departmentId, String qualification,
                                 int experienceYears, BigDecimal consultationFee, String bio) {}

    public record ScheduleRequest(@Min(1) @Max(7) int dayOfWeek,
                                  @NotNull LocalTime startTime,
                                  @NotNull LocalTime endTime,
                                  @Min(10) @Max(180) int slotDurationMinutes) {}
    public record ScheduleResponse(Long id, int dayOfWeek, String dayName, LocalTime startTime,
                                   LocalTime endTime, int slotDurationMinutes, boolean active) {}
    public record SlotResponse(Long id, LocalDate date, LocalTime startTime, LocalTime endTime, String status) {}

    public record BookAppointmentRequest(@NotNull Long slotId, @Size(max = 500) String reason) {}
    public record StatusUpdateRequest(@NotNull AppointmentStatus status) {}
    public record AppointmentResponse(Long id, String patientName, String doctorName, String department,
                                      LocalDate date, LocalTime startTime, LocalTime endTime,
                                      String reason, String status, LocalDateTime createdAt) {}
}
