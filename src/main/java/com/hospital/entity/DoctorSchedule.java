package com.hospital.entity;

import jakarta.persistence.*;
import java.time.LocalTime;

@Entity
@Table(name = "doctor_schedules")
public class DoctorSchedule {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "doctor_id", nullable = false)
    private DoctorProfile doctor;
    @Column(name = "day_of_week", nullable = false)
    private int dayOfWeek;
    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;
    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;
    @Column(name = "slot_duration_minutes", nullable = false)
    private int slotDurationMinutes;
    @Column(nullable = false)
    private boolean active = true;

    protected DoctorSchedule() {}
    public DoctorSchedule(DoctorProfile doctor, int dayOfWeek, LocalTime startTime,
                          LocalTime endTime, int slotDurationMinutes) {
        this.doctor = doctor; this.dayOfWeek = dayOfWeek; this.startTime = startTime;
        this.endTime = endTime; this.slotDurationMinutes = slotDurationMinutes; this.active = true;
    }
    public Long getId() { return id; }
    public DoctorProfile getDoctor() { return doctor; }
    public int getDayOfWeek() { return dayOfWeek; }
    public LocalTime getStartTime() { return startTime; }
    public LocalTime getEndTime() { return endTime; }
    public int getSlotDurationMinutes() { return slotDurationMinutes; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
