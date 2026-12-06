package com.csit321g3._notfound.clutch.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

import com.csit321g3._notfound.clutch.entity.ActivityEntity;
import com.csit321g3._notfound.clutch.entity.CourseEntity;
import com.csit321g3._notfound.clutch.entity.UserEntity;
import com.csit321g3._notfound.clutch.repository.ActivityRepository;
import com.csit321g3._notfound.clutch.repository.CourseRepository;
import com.csit321g3._notfound.clutch.repository.UserRepository;

@Service
public class ActivityService {

    @Autowired
    private ActivityRepository arepo;

    @Autowired
    private CourseRepository crepo;

    @Autowired
    private UserRepository urepo;

    public ActivityService() {
    }

    public ActivityService(ActivityRepository arepo) {
        this.arepo = arepo;
    }

    public ActivityEntity createActivity(ActivityEntity activity) {
        if (activity.getCourse() == null || activity.getCourse().getCourseId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "course.courseId is required");
        }
        CourseEntity course = crepo.findById(activity.getCourse().getCourseId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found"));
        activity.setCourse(course);

        if (activity.getCreatedBy() == null || activity.getCreatedBy().getUserId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "createdBy.userId is required");
        }
        UserEntity user = urepo.findById(activity.getCreatedBy().getUserId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        activity.setCreatedBy(user);

        if (activity.getActivityType() == null) {
            activity.setActivityType(ActivityEntity.ActivityType.ACTIVITY);
        }

        if (activity.getDescription() == null || activity.getDescription().isBlank()) {
            String sectionLabel = (course.getCourseSection() != null && !course.getCourseSection().isBlank())
                    ? course.getCourseSection()
                    : course.getCourseCode();
            activity.setDescription(activity.getActivityType() + " assessment for " + sectionLabel);
        }

        if (activity.getActivityDate() == null) {
            activity.setActivityDate(LocalDateTime.now());
        }

        return arepo.save(activity);
    }

    public List<ActivityEntity> getAllActivities() {
        return arepo.findAll();
    }

    public List<ActivityEntity> getActivitiesByCourseId(Long courseId) {
        return arepo.findByCourse_CourseIdOrderByActivityIdDesc(courseId);
    }

    public ActivityEntity getActivityById(Long id) {
        return arepo.findById(id).orElse(null);
    }

    public ActivityEntity updateActivity(Long id, ActivityEntity newDetails) {
        ActivityEntity existing = arepo.findById(id).orElse(null);
        if (existing == null) {
            return null;
        }
        if (newDetails.getCourse() != null && newDetails.getCourse().getCourseId() != null) {
            CourseEntity course = crepo.findById(newDetails.getCourse().getCourseId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found"));
            existing.setCourse(course);
        }
        if (newDetails.getCreatedBy() != null && newDetails.getCreatedBy().getUserId() != null) {
            UserEntity user = urepo.findById(newDetails.getCreatedBy().getUserId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
            existing.setCreatedBy(user);
        }
        existing.setTitle(newDetails.getTitle());
        existing.setDescription(newDetails.getDescription());
        if (newDetails.getActivityType() != null) {
            existing.setActivityType(newDetails.getActivityType());
        }
        existing.setMaxScore(newDetails.getMaxScore());
        existing.setWeightPercentage(newDetails.getWeightPercentage());
        existing.setActivityDate(newDetails.getActivityDate());
        return arepo.save(existing);
    }

    @Transactional
    public String deleteActivity(Long id) {
        if (!arepo.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Activity not found with id: " + id);
        }
        // If you have a GradeRecordRepository (e.g., grepo):
        // grepo.deleteByActivity_ActivityId(id);
        arepo.deleteById(id);
        return "Activity deleted successfully";
    }
}