package com.hospital.config;

import com.hospital.entity.*;
import com.hospital.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner seedData(AppUserRepository users, DepartmentRepository departments,
                               DoctorProfileRepository doctors, DoctorScheduleRepository schedules,
                               DoctorTimeSlotRepository slots, PasswordEncoder encoder,
                               @Value("${app.seed.enabled:true}") boolean seedEnabled,
                               @Value("${app.seed.admin-password:Admin@12345}") String adminPassword,
                               @Value("${app.seed.doctor-password:Doctor@12345}") String doctorPassword,
                               @Value("${app.seed.patient-password:Patient@12345}") String patientPassword) {
        return args -> {
            if (!seedEnabled) return;

            AppUser admin = users.findByEmail("admin@hospital.com").orElseGet(() ->
                    users.save(new AppUser("Hospital Admin", "admin@hospital.com", encoder.encode(adminPassword), "9000000001", Role.ADMIN)));
            AppUser patient = users.findByEmail("patient@hospital.com").orElseGet(() ->
                    users.save(new AppUser("Demo Patient", "patient@hospital.com", encoder.encode(patientPassword), "9000000002", Role.PATIENT)));

            Department cardiology = departments.findAllByOrderByNameAsc().stream()
                    .filter(d -> d.getName().equalsIgnoreCase("Cardiology")).findFirst()
                    .orElseGet(() -> departments.save(new Department("Cardiology", "Heart and circulation specialists")));
            Department dermatology = departments.findAllByOrderByNameAsc().stream()
                    .filter(d -> d.getName().equalsIgnoreCase("Dermatology")).findFirst()
                    .orElseGet(() -> departments.save(new Department("Dermatology", "Skin, hair and nail specialists")));
            Department orthopedics = departments.findAllByOrderByNameAsc().stream()
                    .filter(d -> d.getName().equalsIgnoreCase("Orthopedics")).findFirst()
                    .orElseGet(() -> departments.save(new Department("Orthopedics", "Bone, joint and muscle specialists")));

            AppUser doctorUser = users.findByEmail("doctor@hospital.com").orElseGet(() ->
                    users.save(new AppUser("Dr. Anil Kumar", "doctor@hospital.com", encoder.encode(doctorPassword), "9000000003", Role.DOCTOR)));
            DoctorProfile doctor = doctors.findByUser_Id(doctorUser.getId()).orElseGet(() ->
                    doctors.save(new DoctorProfile(doctorUser, cardiology, "MBBS, MD Cardiology", 8,
                            new BigDecimal("600.00"), "Experienced cardiologist providing general consultations.")));

            AppUser secondDoctorUser = users.findByEmail("doctor2@hospital.com").orElseGet(() ->
                    users.save(new AppUser("Dr. Priya Sharma", "doctor2@hospital.com", encoder.encode(doctorPassword), "9000000004", Role.DOCTOR)));
            DoctorProfile secondDoctor = doctors.findByUser_Id(secondDoctorUser.getId()).orElseGet(() ->
                    doctors.save(new DoctorProfile(secondDoctorUser, dermatology, "MBBS, DDVL", 6,
                            new BigDecimal("500.00"), "Dermatology consultations and skin care.")));

            seedScheduleAndSlots(doctor, schedules, slots);
            seedScheduleAndSlots(secondDoctor, schedules, slots);
        };
    }

    private void seedScheduleAndSlots(DoctorProfile doctor, DoctorScheduleRepository schedules, DoctorTimeSlotRepository slots) {
        if (schedules.findByDoctor_IdAndActiveTrueOrderByDayOfWeekAscStartTimeAsc(doctor.getId()).isEmpty()) {
            for (int day = 1; day <= 5; day++) {
                schedules.save(new DoctorSchedule(doctor, day, LocalTime.of(9, 0), LocalTime.of(12, 0), 30));
            }
        }
        LocalDate start = LocalDate.now().plusDays(1);
        for (int offset = 0; offset < 14; offset++) {
            LocalDate date = start.plusDays(offset);
            int day = date.getDayOfWeek().getValue();
            for (DoctorSchedule schedule : schedules.findByDoctor_IdAndDayOfWeekAndActiveTrue(doctor.getId(), day)) {
                LocalTime time = schedule.getStartTime();
                while (!time.plusMinutes(schedule.getSlotDurationMinutes()).isAfter(schedule.getEndTime())) {
                    if (!slots.existsByDoctor_IdAndSlotDateAndStartTime(doctor.getId(), date, time)) {
                        slots.save(new DoctorTimeSlot(doctor, date, time, time.plusMinutes(schedule.getSlotDurationMinutes())));
                    }
                    time = time.plusMinutes(schedule.getSlotDurationMinutes());
                }
            }
        }
    }
}
