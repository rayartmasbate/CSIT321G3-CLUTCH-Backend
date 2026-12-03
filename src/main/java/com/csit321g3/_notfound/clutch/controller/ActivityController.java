package com.csit321g3._notfound.clutch.controller;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.csit321g3._notfound.clutch.entity.ActivityEntity;
import com.csit321g3._notfound.clutch.service.ActivityService;

@RestController
@RequestMapping("/api/activities")
@CrossOrigin(origins = "http://localhost:3000")
public class ActivityController {

    @Autowired
    private ActivityService aserv;

    public ActivityController() {
    }

    // Create
    @PostMapping("/createNewActivity")
    public ActivityEntity createNewActivity(@RequestBody ActivityEntity activity) {
        return aserv.createActivity(activity);
    }

    // Read all
    @GetMapping("/getAllActivities")
    public List<ActivityEntity> getAllActivities() {
        return aserv.getAllActivities();
    }

    // Read by ID
    @GetMapping("/getActivity/{activityId}")
    public ActivityEntity getActivityById(@PathVariable Long activityId) {
        return aserv.getActivityById(activityId);
    }

    // Update
    @PutMapping("/updateActivity")
    public ActivityEntity updateActivity(
            @RequestParam Long activityId,
            @RequestBody ActivityEntity activity) {
        return aserv.updateActivity(activityId, activity);
    }

    // Delete
    @DeleteMapping("/deleteActivity/{activityId}")
    public String deleteActivity(@PathVariable Long activityId) {
        return aserv.deleteActivity(activityId);
    }
}