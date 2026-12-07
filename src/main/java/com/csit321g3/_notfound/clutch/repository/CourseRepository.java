package com.csit321g3._notfound.clutch.repository;

import com.csit321g3._notfound.clutch.entity.CourseEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CourseRepository extends JpaRepository<CourseEntity, Long> {
    List<CourseEntity> findByTeacher_UserId(Long userId);
}