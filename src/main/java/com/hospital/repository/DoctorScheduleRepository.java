package com.hospital.repository;

import com.hospital.entity.DoctorSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DoctorScheduleRepository extends JpaRepository<DoctorSchedule, Long> {
    List<DoctorSchedule> findByDoctor_IdAndActiveTrueOrderByDayOfWeekAscStartTimeAsc(Long doctorId);
    List<DoctorSchedule> findByDoctor_IdAndDayOfWeekAndActiveTrue(Long doctorId, int dayOfWeek);
}
