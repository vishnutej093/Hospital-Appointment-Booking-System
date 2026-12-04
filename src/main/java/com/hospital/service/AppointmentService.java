package com.hospital.service;

import com.hospital.dto.ApiDtos.*;
import com.hospital.entity.*;
import com.hospital.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AppointmentService {
    private final AppointmentRepository appointments;
    private final DoctorTimeSlotRepository slots;

    public AppointmentService(AppointmentRepository appointments, DoctorTimeSlotRepository slots) {
        this.appointments = appointments; this.slots = slots;
    }

    @Transactional
    public AppointmentResponse book(AppUser patient, BookAppointmentRequest request) {
        DoctorTimeSlot slot = slots.findByIdForUpdate(request.slotId())
                .orElseThrow(() -> new IllegalArgumentException("Time slot not found"));
        if (slot.getStatus() != SlotStatus.AVAILABLE) throw new IllegalStateException("This time slot is no longer available");
        LocalDateTime appointmentDateTime = LocalDateTime.of(slot.getSlotDate(), slot.getStartTime());
        if (!appointmentDateTime.isAfter(LocalDateTime.now())) throw new IllegalArgumentException("Cannot book an appointment in the past");
        slot.setStatus(SlotStatus.BOOKED);
        Appointment appointment = appointments.save(new Appointment(patient, slot, request.reason()));
        return toResponse(appointment);
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> getPatientAppointments(Long patientId) {
        return appointments.findByPatient_IdOrderByCreatedAtDesc(patientId).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> getDoctorAppointments(Long doctorUserId) {
        return appointments.findBySlot_Doctor_User_IdOrderByCreatedAtDesc(doctorUserId).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> getAllAppointments() {
        return appointments.findAllByOrderByCreatedAtDesc().stream().map(this::toResponse).toList();
    }

    @Transactional
    public AppointmentResponse cancelByPatient(Long appointmentId, Long patientId) {
        Appointment appointment = appointments.findByIdAndPatient_Id(appointmentId, patientId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found"));
        if (appointment.getStatus() != AppointmentStatus.PENDING && appointment.getStatus() != AppointmentStatus.CONFIRMED) {
            throw new IllegalStateException("Only pending or confirmed appointments can be cancelled");
        }
        LocalDateTime start = LocalDateTime.of(appointment.getSlot().getSlotDate(), appointment.getSlot().getStartTime());
        if (!start.isAfter(LocalDateTime.now())) throw new IllegalStateException("Past appointments cannot be cancelled");
        DoctorTimeSlot lockedSlot = slots.findByIdForUpdate(appointment.getSlot().getId())
                .orElseThrow(() -> new IllegalArgumentException("Time slot not found"));
        appointment.setStatus(AppointmentStatus.CANCELLED);
        lockedSlot.setStatus(SlotStatus.AVAILABLE);
        return toResponse(appointment);
    }

    @Transactional
    public AppointmentResponse updateByDoctor(Long appointmentId, Long doctorUserId, AppointmentStatus newStatus) {
        Appointment appointment = appointments.findForDoctor(appointmentId, doctorUserId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found for this doctor"));
        if (appointment.getStatus() != AppointmentStatus.PENDING && appointment.getStatus() != AppointmentStatus.CONFIRMED) {
            throw new IllegalStateException("This appointment can no longer be updated");
        }
        if (newStatus != AppointmentStatus.CONFIRMED && newStatus != AppointmentStatus.REJECTED
                && newStatus != AppointmentStatus.COMPLETED && newStatus != AppointmentStatus.NO_SHOW) {
            throw new IllegalArgumentException("Unsupported doctor status update");
        }
        if (newStatus == AppointmentStatus.REJECTED) {
            DoctorTimeSlot lockedSlot = slots.findByIdForUpdate(appointment.getSlot().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Time slot not found"));
            lockedSlot.setStatus(SlotStatus.AVAILABLE);
        }
        appointment.setStatus(newStatus);
        return toResponse(appointment);
    }

    private AppointmentResponse toResponse(Appointment a) {
        DoctorTimeSlot slot = a.getSlot();
        return new AppointmentResponse(a.getId(), a.getPatient().getFullName(), slot.getDoctor().getUser().getFullName(),
                slot.getDoctor().getDepartment().getName(), slot.getSlotDate(), slot.getStartTime(), slot.getEndTime(),
                a.getReason(), a.getStatus().name(), a.getCreatedAt());
    }
}
