package com.csit321g3._notfound.clutch.service;

import com.csit321g3._notfound.clutch.entity.CourseEntity;
import com.csit321g3._notfound.clutch.entity.UserEntity;
import com.csit321g3._notfound.clutch.repository.CourseRepository;
import com.csit321g3._notfound.clutch.repository.UserRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CourseService {
    @Autowired
    CourseRepository crepo;

    @Autowired
    UserRepository urepo;

    public CourseService() {}

    public CourseService(CourseRepository crepo) {
        this.crepo = crepo;
    }

    public CourseEntity createCourse(CourseEntity course) {
        if (course.getTeacher() != null && course.getTeacher().getUserId() != null) {
            UserEntity owner = urepo.findById(course.getTeacher().getUserId()).orElse(null);
            if (owner != null) {
                course.setTeacher(owner);
            }
        }
        return crepo.save(course);
    }

    public List<CourseEntity> getAllCourses() {
        return crepo.findAll();
    }

    public List<CourseEntity> getCoursesByTeacher(Long teacherId) {
        return crepo.findByTeacher_UserId(teacherId);
    }

    public CourseEntity putCourse(Long id, CourseEntity newCourseDetails) {
        CourseEntity course = new CourseEntity();

        try {
            course = crepo.findById(id).get();
            course.setCourseCode(newCourseDetails.getCourseCode());
            course.setCourseName(newCourseDetails.getCourseName());
            course.setCourseSection(newCourseDetails.getCourseSection());
            course.setCreditUnits(newCourseDetails.getCreditUnits());
            course.setSemester(newCourseDetails.getSemester());
            return crepo.save(course);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
            return null;
        }
    }

    public String deleteCourse(Long id) {
        if (crepo.existsById(id)) {
            crepo.deleteById(id);
            return "Course deleted successfully";
        } else {
            return "Course not found with id: " + id;
        }
    }
}