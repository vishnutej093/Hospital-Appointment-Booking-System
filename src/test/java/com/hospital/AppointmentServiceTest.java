package com.hospital;

import com.hospital.dto.ApiDtos.BookAppointmentRequest;
import com.hospital.entity.*;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.DoctorTimeSlotRepository;
import com.hospital.service.AppointmentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {
    @Mock AppointmentRepository appointments;
    @Mock DoctorTimeSlotRepository slots;

    private AppointmentService service;
    private AppUser patient;
    private DoctorTimeSlot slot;

    @BeforeEach
    void setUp() {
        service = new AppointmentService(appointments, slots);
        patient = new AppUser("Test Patient", "patient@test.local", "hashed-password", "9000000000", Role.PATIENT);
        AppUser doctorUser = new AppUser("Dr. Test", "doctor@test.local", "hashed-password", "9000000001", Role.DOCTOR);
        Department department = new Department("General Medicine", "General consultations");
        DoctorProfile doctor = new DoctorProfile(doctorUser, department, "MBBS", 5, new BigDecimal("400.00"), "Demo doctor");
        slot = new DoctorTimeSlot(doctor, LocalDate.now().plusDays(2), LocalTime.of(10, 0), LocalTime.of(10, 30));
    }

    @Test
    void bookingAnAvailableFutureSlotMarksItBooked() {
        when(slots.findByIdForUpdate(10L)).thenReturn(Optional.of(slot));
        when(appointments.save(any(Appointment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var result = service.book(patient, new BookAppointmentRequest(10L, "Routine consultation"));

        assertEquals("PENDING", result.status());
        assertEquals(SlotStatus.BOOKED, slot.getStatus());
        assertEquals("Dr. Test", result.doctorName());
        verify(appointments).save(any(Appointment.class));
    }

    @Test
    void bookingAnAlreadyBookedSlotIsRejected() {
        slot.setStatus(SlotStatus.BOOKED);
        when(slots.findByIdForUpdate(10L)).thenReturn(Optional.of(slot));

        assertThrows(IllegalStateException.class,
                () -> service.book(patient, new BookAppointmentRequest(10L, "Routine consultation")));
        verify(appointments, never()).save(any(Appointment.class));
    }
}
