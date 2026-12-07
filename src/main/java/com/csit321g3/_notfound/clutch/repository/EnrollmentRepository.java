package com.csit321g3._notfound.clutch.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.csit321g3._notfound.clutch.entity.EnrollmentEntity;

@Repository
public interface EnrollmentRepository extends JpaRepository<EnrollmentEntity, Long> {
    @Query("""
        SELECT DISTINCT e.course.semester
        FROM EnrollmentEntity e
        WHERE e.student.userId = :studentId
        AND e.course.semester IS NOT NULL
        AND TRIM(e.course.semester) <> ''
        ORDER BY e.course.semester DESC
        """)
    List<String> findDistinctSemestersByStudentId(@Param("studentId") Long studentId);

    @Query("""
        SELECT COALESCE(SUM(e.course.creditUnits), 0)
        FROM EnrollmentEntity e
        WHERE e.student.userId = :studentId
        AND e.course.semester = :semester
        AND e.course.creditUnits IS NOT NULL
        """)
    Long sumCreditUnitsByStudentIdAndSemester(
        @Param("studentId") Long studentId,
        @Param("semester") String semester
    );

    @Query("""
        SELECT COUNT(e)
        FROM EnrollmentEntity e
        WHERE e.student.userId = :studentId
        AND e.course.semester = :semester
        """)
    Long countByStudentIdAndSemester(
        @Param("studentId") Long studentId,
        @Param("semester") String semester
    );
    List<EnrollmentEntity> findByCourse_CourseId(Long courseId);
}