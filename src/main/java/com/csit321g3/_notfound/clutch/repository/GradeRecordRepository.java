package com.csit321g3._notfound.clutch.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.csit321g3._notfound.clutch.entity.GradeRecordEntity;

@Repository
public interface GradeRecordRepository extends JpaRepository<GradeRecordEntity, Long> {
    List<GradeRecordEntity> findByActivity_ActivityIdOrderByGradeRecordIdAsc(Long activityId);

    @Query("""
        SELECT gr
        FROM GradeRecordEntity gr
        JOIN FETCH gr.activity act
        JOIN FETCH act.course c
        WHERE gr.student.userId = :studentId
        AND gr.scoreObtained IS NOT NULL
        """)
    List<GradeRecordEntity> findGradedRecordsWithCourseByStudentId(@Param("studentId") Long studentId);
    Optional<GradeRecordEntity> findByActivity_ActivityIdAndStudent_UserId(Long activityId, Long studentId);
}