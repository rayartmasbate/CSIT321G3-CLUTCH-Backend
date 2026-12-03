package com.csit321g3._notfound.clutch.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.csit321g3._notfound.clutch.entity.ActivityEntity;
import com.csit321g3._notfound.clutch.repository.ActivityRepository;

@Service
public class ActivityService {

    @Autowired
    private ActivityRepository arepo;

    public ActivityService() {
    }

    public ActivityService(ActivityRepository arepo) {
        this.arepo = arepo;
    }

    // Create
    public ActivityEntity createActivity(ActivityEntity activity) {
        return arepo.save(activity);
    }

    // Read all
    public List<ActivityEntity> getAllActivities() {
        return arepo.findAll();
    }

    // Read one by ID
    public ActivityEntity getActivityById(Long id) {
        return arepo.findById(id).orElse(null);
    }

    // Update
    public ActivityEntity updateActivity(Long id, ActivityEntity newDetails) {
        ActivityEntity existing = arepo.findById(id).orElse(null);
        if (existing == null) {
            return null;
        }
        existing.setCourse(newDetails.getCourse());
        existing.setCreatedBy(newDetails.getCreatedBy());
        existing.setTitle(newDetails.getTitle());
        existing.setDescription(newDetails.getDescription());
        existing.setActivityType(newDetails.getActivityType());
        existing.setMaxScore(newDetails.getMaxScore());
        existing.setWeightPercentage(newDetails.getWeightPercentage());
        existing.setActivityDate(newDetails.getActivityDate());
        return arepo.save(existing);
    }

    // Delete
    public String deleteActivity(Long id) {
        if (arepo.existsById(id)) {
            arepo.deleteById(id);
            return "Activity deleted successfully";
        }
        return "Activity not found with id: " + id;
    }
}