package com.csit321g3._notfound.clutch.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.csit321g3._notfound.clutch.entity.ActivityEntity;

@Repository
public interface ActivityRepository extends JpaRepository<ActivityEntity, Long> {
    List<ActivityEntity> findByCourse_CourseIdOrderByActivityIdDesc(Long courseId);
}