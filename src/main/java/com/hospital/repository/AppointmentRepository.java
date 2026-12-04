package com.hospital.repository;

import com.hospital.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByPatient_IdOrderByCreatedAtDesc(Long patientId);
    List<Appointment> findAllByOrderByCreatedAtDesc();
    List<Appointment> findBySlot_Doctor_User_IdOrderByCreatedAtDesc(Long doctorUserId);
    Optional<Appointment> findByIdAndPatient_Id(Long id, Long patientId);
    @Query("select a from Appointment a where a.id = :id and a.slot.doctor.user.id = :doctorUserId")
    Optional<Appointment> findForDoctor(@Param("id") Long id, @Param("doctorUserId") Long doctorUserId);
}
