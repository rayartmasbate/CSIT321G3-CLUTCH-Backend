package com.csit321g3._notfound.clutch.controller;

import com.csit321g3._notfound.clutch.entity.CourseEntity;
import com.csit321g3._notfound.clutch.service.CourseService;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/courses")
@CrossOrigin(origins = "http://localhost:5173")
public class CourseController {
    @Autowired
    CourseService cserv;

    public CourseController() {}

    @PostMapping("/createNewCourse")
    public CourseEntity createNewCourse(@RequestBody CourseEntity course) {
        return cserv.createCourse(course);
    }

    @GetMapping("/getAllCourses")
    public List<CourseEntity> getAllCourses() {
        return cserv.getAllCourses();
    }

    @GetMapping("/byTeacher/{teacherId}")
    public List<CourseEntity> getCoursesByTeacher(@PathVariable Long teacherId) {
        return cserv.getCoursesByTeacher(teacherId);
    }

    @PutMapping("/updateCourse")
    public CourseEntity updateCourse(@RequestParam Long courseId, @RequestBody CourseEntity course) {
        return cserv.putCourse(courseId, course);
    }

    @DeleteMapping("/deleteCourse/{courseId}")
    public void deleteCourse(@PathVariable Long courseId) {
        cserv.deleteCourse(courseId);
    }
}