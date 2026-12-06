package com.csit321g3._notfound.clutch.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.csit321g3._notfound.clutch.entity.ActivityEntity;
import com.csit321g3._notfound.clutch.service.ActivityService;

@RestController
@RequestMapping("/api/activities")
@CrossOrigin(origins = "http://localhost:5173")
public class ActivityController {

    @Autowired
    private ActivityService aserv;

    @PostMapping("/createNewActivity")
    public ActivityEntity createNewActivity(@RequestBody ActivityEntity activity) {
        return aserv.createActivity(activity);
    }

    @GetMapping("/getAllActivities")
    public List<ActivityEntity> getAllActivities() {
        return aserv.getAllActivities();
    }

    @GetMapping("/byCourse/{courseId}")
    public List<ActivityEntity> getActivitiesByCourse(@PathVariable Long courseId) {
        return aserv.getActivitiesByCourseId(courseId);
    }

    @GetMapping("/getActivity/{activityId}")
    public ActivityEntity getActivityById(@PathVariable Long activityId) {
        return aserv.getActivityById(activityId);
    }

    @PutMapping("/updateActivity")
    public ActivityEntity updateActivity(
            @RequestParam Long activityId,
            @RequestBody ActivityEntity activity) {
        return aserv.updateActivity(activityId, activity);
    }

    @DeleteMapping("/{activityId}")
    public ResponseEntity<Void> deleteActivity(@PathVariable Long activityId) {
        aserv.deleteActivity(activityId);
        return ResponseEntity.noContent().build();
    }
}