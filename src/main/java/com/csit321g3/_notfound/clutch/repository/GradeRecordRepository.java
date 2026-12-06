package com.csit321g3._notfound.clutch.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.csit321g3._notfound.clutch.entity.GradeRecordEntity;

@Repository
public interface GradeRecordRepository extends JpaRepository<GradeRecordEntity, Long> {
    List<GradeRecordEntity> findByActivity_ActivityIdOrderByGradeRecordIdAsc(Long activityId);
    Optional<GradeRecordEntity> findByActivity_ActivityIdAndStudent_UserId(Long activityId, Long studentId);
}