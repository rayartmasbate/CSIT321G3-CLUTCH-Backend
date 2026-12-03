package com.csit321g3._notfound.clutch.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.csit321g3._notfound.clutch.entity.GradeRecordEntity;

@Repository
public interface GradeRecordRepository extends JpaRepository<GradeRecordEntity, Long> {
    
}