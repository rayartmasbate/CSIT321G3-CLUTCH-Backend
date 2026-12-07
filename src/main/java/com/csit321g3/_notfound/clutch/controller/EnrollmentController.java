package com.csit321g3._notfound.clutch.controller;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.csit321g3._notfound.clutch.entity.EnrollmentEntity;
import com.csit321g3._notfound.clutch.service.EnrollmentService;

@RestController 
@RequestMapping ("/api/enrollments")
@CrossOrigin(origins = "http://localhost:5173")
public class EnrollmentController {
    @Autowired 
    EnrollmentService eserv;

    public EnrollmentController() {}

    public record EnrollRequest(Long courseId, Long studentId) {}

    @PostMapping("/enrollStudent")
    public EnrollmentEntity enrollStudent(@RequestBody EnrollRequest request) {
        return eserv.addStudentToCourse(request.courseId(), request.studentId());
    }

    @GetMapping("/student/{studentId}/credit-units")
    public Long getStudentSemesterCreditUnits(
        @PathVariable Long studentId,
        @RequestParam String semester
    ) {
        return eserv.getCreditUnitsByStudentIdAndSemester(studentId, semester);
    }

    @GetMapping("/student/{studentId}/course-count")
    public Long getStudentSemesterCourseCount(
        @PathVariable Long studentId,
        @RequestParam String semester
    ) {
        return eserv.getCourseCountByStudentIdAndSemester(studentId, semester);
    }

    //Create
    @PostMapping("/createNewEnrollment")
    public EnrollmentEntity createNewEnrollment(@RequestBody EnrollmentEntity enrollment) {
        return eserv.createEnrollment(enrollment);
    }

    //Read
    @GetMapping("/getAllEnrollments")   
    public List<EnrollmentEntity> getAllEnrollments() {
        return eserv.getAllEnrollments();
    }

    @GetMapping("/student/{studentId}/semesters")
    public List<String> getStudentSemesters(@PathVariable Long studentId) {
        return eserv.getSemestersByStudentId(studentId);
    }

    @GetMapping("/course/{courseId}")
    public List<EnrollmentEntity> getEnrollmentsByCourse(@PathVariable Long courseId) {
        return eserv.getEnrollmentsByCourseId(courseId);
    }

    //Update
    @PutMapping("/updateEnrollment")
    public EnrollmentEntity updateEnrollment(@RequestParam Long enrollmentId, @RequestBody EnrollmentEntity enrollment) {
        return eserv.putEnrollment(enrollmentId, enrollment);
    }

    //Delete
    @DeleteMapping("/deleteEnrollment/{enrollmentId}")
    public String deleteEnrollment(@PathVariable Long enrollmentId) {
        return eserv.deleteEnrollment(enrollmentId);
    }
    
}