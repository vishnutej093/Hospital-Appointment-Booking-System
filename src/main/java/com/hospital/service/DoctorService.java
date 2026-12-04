package com.hospital.service;

import com.hospital.dto.ApiDtos.*;
import com.hospital.entity.*;
import com.hospital.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
public class DoctorService {
    private final DoctorProfileRepository doctors;
    private final DoctorScheduleRepository schedules;
    private final DoctorTimeSlotRepository slots;

    public DoctorService(DoctorProfileRepository doctors, DoctorScheduleRepository schedules,
                         DoctorTimeSlotRepository slots) {
        this.doctors = doctors; this.schedules = schedules; this.slots = slots;
    }

    @Transactional(readOnly = true)
    public List<DoctorResponse> listDoctors(Long departmentId) {
        List<DoctorProfile> list = departmentId == null
                ? doctors.findAllByOrderByUser_FullNameAsc()
                : doctors.findByDepartment_IdOrderByUser_FullNameAsc(departmentId);
        return list.stream().map(this::toDoctorResponse).toList();
    }

    @Transactional(readOnly = true)
    public DoctorResponse getDoctor(Long id) {
        return toDoctorResponse(doctors.findById(id).orElseThrow(() -> new IllegalArgumentException("Doctor not found")));
    }

    @Transactional(readOnly = true)
    public List<SlotResponse> getAvailableSlots(Long doctorId, LocalDate date) {
        if (date.isBefore(LocalDate.now())) throw new IllegalArgumentException("Please choose today or a future date");
        if (!doctors.existsById(doctorId)) throw new IllegalArgumentException("Doctor not found");
        return slots.findByDoctor_IdAndSlotDateAndStatusOrderByStartTimeAsc(doctorId, date, SlotStatus.AVAILABLE)
                .stream()
                .filter(s -> date.isAfter(LocalDate.now()) || s.getStartTime().isAfter(LocalTime.now()))
                .map(s -> new SlotResponse(s.getId(), s.getSlotDate(), s.getStartTime(), s.getEndTime(), s.getStatus().name())).toList();
    }

    @Transactional
    public ScheduleResponse addSchedule(Long userId, ScheduleRequest request) {
        DoctorProfile doctor = doctors.findByUser_Id(userId)
                .orElseThrow(() -> new IllegalArgumentException("Doctor profile not found"));
        if (!request.endTime().isAfter(request.startTime())) throw new IllegalArgumentException("End time must be after start time");
        long totalMinutes = java.time.Duration.between(request.startTime(), request.endTime()).toMinutes();
        if (totalMinutes < request.slotDurationMinutes()) throw new IllegalArgumentException("Schedule must contain at least one complete slot");
        List<DoctorSchedule> existing = schedules.findByDoctor_IdAndDayOfWeekAndActiveTrue(doctor.getId(), request.dayOfWeek());
        boolean overlaps = existing.stream().anyMatch(item -> request.startTime().isBefore(item.getEndTime())
                && request.endTime().isAfter(item.getStartTime()));
        if (overlaps) throw new IllegalArgumentException("This schedule overlaps an existing schedule for that day");
        DoctorSchedule schedule = schedules.save(new DoctorSchedule(doctor, request.dayOfWeek(), request.startTime(),
                request.endTime(), request.slotDurationMinutes()));
        return toScheduleResponse(schedule);
    }

    @Transactional(readOnly = true)
    public List<ScheduleResponse> getSchedules(Long userId) {
        DoctorProfile doctor = doctors.findByUser_Id(userId)
                .orElseThrow(() -> new IllegalArgumentException("Doctor profile not found"));
        return schedules.findByDoctor_IdAndActiveTrueOrderByDayOfWeekAscStartTimeAsc(doctor.getId())
                .stream().map(this::toScheduleResponse).toList();
    }

    @Transactional
    public int generateSlots(Long userId, LocalDate date) {
        if (date.isBefore(LocalDate.now())) throw new IllegalArgumentException("Cannot generate slots in the past");
        DoctorProfile doctor = doctors.findByUser_Id(userId)
                .orElseThrow(() -> new IllegalArgumentException("Doctor profile not found"));
        int day = date.getDayOfWeek().getValue();
        List<DoctorSchedule> daySchedules = schedules.findByDoctor_IdAndDayOfWeekAndActiveTrue(doctor.getId(), day);
        int created = 0;
        for (DoctorSchedule schedule : daySchedules) {
            LocalTime start = schedule.getStartTime();
            while (!start.plusMinutes(schedule.getSlotDurationMinutes()).isAfter(schedule.getEndTime())) {
                LocalTime end = start.plusMinutes(schedule.getSlotDurationMinutes());
                if ((!date.equals(LocalDate.now()) || start.isAfter(LocalTime.now()))
                        && !slots.existsByDoctor_IdAndSlotDateAndStartTime(doctor.getId(), date, start)) {
                    slots.save(new DoctorTimeSlot(doctor, date, start, end));
                    created++;
                }
                start = end;
            }
        }
        return created;
    }

    public DoctorProfile requireDoctor(Long userId) {
        return doctors.findByUser_Id(userId).orElseThrow(() -> new IllegalArgumentException("Doctor profile not found"));
    }

    private DoctorResponse toDoctorResponse(DoctorProfile d) {
        return new DoctorResponse(d.getId(), d.getUser().getId(), d.getUser().getFullName(), d.getUser().getEmail(),
                d.getUser().getPhone(), d.getDepartment().getName(), d.getDepartment().getId(), d.getQualification(),
                d.getExperienceYears(), d.getConsultationFee(), d.getBio());
    }

    private ScheduleResponse toScheduleResponse(DoctorSchedule s) {
        DayOfWeek day = DayOfWeek.of(s.getDayOfWeek());
        return new ScheduleResponse(s.getId(), s.getDayOfWeek(), day.name(), s.getStartTime(), s.getEndTime(),
                s.getSlotDurationMinutes(), s.isActive());
    }
}
