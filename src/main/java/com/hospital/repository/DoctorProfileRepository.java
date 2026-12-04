package com.hospital.repository;

import com.hospital.entity.DoctorProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface DoctorProfileRepository extends JpaRepository<DoctorProfile, Long> {
    Optional<DoctorProfile> findByUser_Id(Long userId);
    List<DoctorProfile> findAllByOrderByUser_FullNameAsc();
    List<DoctorProfile> findByDepartment_IdOrderByUser_FullNameAsc(Long departmentId);
}
