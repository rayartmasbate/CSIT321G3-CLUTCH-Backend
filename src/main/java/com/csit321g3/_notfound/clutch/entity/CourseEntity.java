package com.csit321g3._notfound.clutch.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "courses")
public class CourseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long courseId;

    @com.fasterxml.jackson.annotation.JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "teacher_id")
    private UserEntity teacher;

    private String courseCode;
    private String courseName;
    private String courseSection;
    private Long creditUnits;
    private String semester;
    private Double gpa;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "enrollment_code")
    private String enrollmentCode;

    public CourseEntity() {}

    public CourseEntity(
            String courseCode,
            String courseName,
            String courseSection,
            Long creditUnits,
            String semester,
            Double gpa) {
        this.courseCode = courseCode;
        this.courseName = courseName;
        this.courseSection = courseSection;
        this.creditUnits = creditUnits;
        this.semester = semester;
        this.gpa = gpa;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }

    public void setTeacher(UserEntity teacher) {
        this.teacher = teacher;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public void setCourseSection(String courseSection) {
        this.courseSection = courseSection;
    }

    public void setCreditUnits(Long creditUnits) {
        this.creditUnits = creditUnits;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }

    public void setGpa(Double gpa) {
        this.gpa = gpa;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public void setEnrollmentCode(String enrollmentCode) {
        this.enrollmentCode = enrollmentCode;
    }

    public Long getCourseId() {
        return courseId;
    }

    public UserEntity getTeacher() {
        return teacher;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public String getCourseName() {
        return courseName;
    }

    public String getCourseSection() {
        return courseSection;
    }

    public Long getCreditUnits() {
        return creditUnits;
    }

    public String getSemester() {
        return semester;
    }

    public Double getGpa() {
        return gpa;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public String getEnrollmentCode() {
        return enrollmentCode;
    }
}