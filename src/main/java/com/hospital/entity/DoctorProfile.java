package com.hospital.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "doctor_profiles")
public class DoctorProfile {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private AppUser user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    @Column(nullable = false, length = 150)
    private String qualification;
    @Column(name = "experience_years", nullable = false)
    private int experienceYears;
    @Column(name = "consultation_fee", nullable = false, precision = 10, scale = 2)
    private BigDecimal consultationFee;
    @Column(length = 500)
    private String bio;

    protected DoctorProfile() {}
    public DoctorProfile(AppUser user, Department department, String qualification, int experienceYears,
                         BigDecimal consultationFee, String bio) {
        this.user = user; this.department = department; this.qualification = qualification;
        this.experienceYears = experienceYears; this.consultationFee = consultationFee; this.bio = bio;
    }
    public Long getId() { return id; }
    public AppUser getUser() { return user; }
    public Department getDepartment() { return department; }
    public String getQualification() { return qualification; }
    public int getExperienceYears() { return experienceYears; }
    public BigDecimal getConsultationFee() { return consultationFee; }
    public String getBio() { return bio; }
}
