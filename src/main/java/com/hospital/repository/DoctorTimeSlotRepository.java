package com.hospital.repository;

import com.hospital.entity.DoctorTimeSlot;
import com.hospital.entity.SlotStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DoctorTimeSlotRepository extends JpaRepository<DoctorTimeSlot, Long> {
    List<DoctorTimeSlot> findByDoctor_IdAndSlotDateAndStatusOrderByStartTimeAsc(Long doctorId, LocalDate date, SlotStatus status);
    List<DoctorTimeSlot> findByDoctor_IdAndSlotDateOrderByStartTimeAsc(Long doctorId, LocalDate date);
    boolean existsByDoctor_IdAndSlotDateAndStartTime(Long doctorId, LocalDate date, java.time.LocalTime startTime);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from DoctorTimeSlot s where s.id = :id")
    Optional<DoctorTimeSlot> findByIdForUpdate(@Param("id") Long id);
}
