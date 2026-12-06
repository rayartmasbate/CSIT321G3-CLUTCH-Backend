package com.csit321g3._notfound.clutch.entity;
import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(
        name = "grade_records",
        uniqueConstraints = @UniqueConstraint(columnNames = {"activity_id", "student_id"}))
public class GradeRecordEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "grade_record_id")
    private Long gradeRecordId;
    
    @com.fasterxml.jackson.annotation.JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "activity_id", nullable = false)
    private ActivityEntity activity;

    @com.fasterxml.jackson.annotation.JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private UserEntity student;

    @Column(name = "score_obtained")
    private Double scoreObtained;

    @Column(name = "feedback", columnDefinition = "TEXT")
    private String feedback;

    @com.fasterxml.jackson.annotation.JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "graded_by")
    private UserEntity gradedBy;

    @Column(name = "graded_at")
    private LocalDateTime gradedAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public GradeRecordEntity() {
    }

    public GradeRecordEntity(
            ActivityEntity activity,
            UserEntity student,
            Double scoreObtained,
            String feedback,
            UserEntity gradedBy) {
        this.activity = activity;
        this.student = student;
        this.scoreObtained = scoreObtained;
        this.feedback = feedback;
        this.gradedBy = gradedBy;
    }

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (this.gradedAt == null && this.scoreObtained != null) {
            this.gradedAt = now;
        }
        if (this.updatedAt == null) {
            this.updatedAt = now;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        LocalDateTime now = LocalDateTime.now();
        if (this.scoreObtained != null && this.gradedAt == null) {
            this.gradedAt = now;
        }
        this.updatedAt = now;
    }

    public Long getGradeRecordId() {
        return gradeRecordId;
    }

    public void setGradeRecordId(Long gradeRecordId) {
        this.gradeRecordId = gradeRecordId;
    }

    public ActivityEntity getActivity() {
        return activity;
    }

    public void setActivity(ActivityEntity activity) {
        this.activity = activity;
    }

    public Long getActivityId() {
        return (activity != null) ? activity.getActivityId() : null;
    }

    public UserEntity getStudent() {
        return student;
    }

    public void setStudent(UserEntity student) {
        this.student = student;
    }

    public Long getStudentId() {
        return (student != null) ? student.getUserId() : null;
    }

    public Double getScoreObtained() {
        return scoreObtained;
    }

    public void setScoreObtained(Double scoreObtained) {
        this.scoreObtained = scoreObtained;
    }

    public String getFeedback() {
        return feedback;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }

    public UserEntity getGradedBy() {
        return gradedBy;
    }

    public void setGradedBy(UserEntity gradedBy) {
        this.gradedBy = gradedBy;
    }

    public Long getGradedById() {
        return (gradedBy != null) ? gradedBy.getUserId() : null;
    }

    public LocalDateTime getGradedAt() {
        return gradedAt;
    }

    public void setGradedAt(LocalDateTime gradedAt) {
        this.gradedAt = gradedAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}