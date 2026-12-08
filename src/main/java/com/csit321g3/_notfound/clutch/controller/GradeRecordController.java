package com.csit321g3._notfound.clutch.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.csit321g3._notfound.clutch.dto.ActivityScoreDto;
import com.csit321g3._notfound.clutch.dto.StudentGpaSummaryDto;
import com.csit321g3._notfound.clutch.entity.EnrollmentEntity;
import com.csit321g3._notfound.clutch.entity.GradeRecordEntity;
import com.csit321g3._notfound.clutch.entity.UserEntity;
import com.csit321g3._notfound.clutch.repository.EnrollmentRepository;
import com.csit321g3._notfound.clutch.service.GradeCalculationService;
import com.csit321g3._notfound.clutch.service.GradeRecordService;

@RestController
@RequestMapping("/api/grades")
@CrossOrigin(origins = { "http://localhost:5173", "http://localhost:3000" })
public class GradeRecordController {

    @Autowired
    private GradeRecordService gserv;

    @Autowired
    private EnrollmentRepository erepo;

    @Autowired
    private GradeCalculationService gradeCalculationService;

    public GradeRecordController() {
    }

    @GetMapping("/class/{classId}/students")
    public List<UserEntity> getEnrolledStudentsByClass(@PathVariable Long classId) {
        return erepo.findByCourse_CourseId(classId).stream()
                .map(EnrollmentEntity::getStudent) // or getUser() depending on your EnrollmentEntity getter
                .filter(u -> u != null)
                .toList();
    }

    @GetMapping("/student/{studentId}/gpa")
    public StudentGpaSummaryDto getStudentGpa(
            @PathVariable Long studentId,
            @RequestParam(required = false) String semester) {
        return gradeCalculationService.calculateStudentGpa(studentId, semester);
    }

    @GetMapping("/student/{studentId}/course/{courseId}/scores")
    public List<ActivityScoreDto> getCourseActivityScores(
            @PathVariable Long studentId,
            @PathVariable Long courseId) {
        return gradeCalculationService.getCourseActivityScores(studentId, courseId);
    }

    @PostMapping("/createNewGradeRecord")
    public GradeRecordEntity createNewGradeRecord(@RequestBody GradeRecordEntity record) {
        return gserv.createGradeRecord(record);
    }

    @PutMapping("/saveScore")
    public GradeRecordEntity saveScore(@RequestBody GradeRecordEntity record) {
        return gserv.saveOrUpdateStudentScore(record);
    }

    @GetMapping("/getAllGradeRecords")
    public List<GradeRecordEntity> getAllGradeRecords() {
        return gserv.getAllGradeRecords();
    }

    @GetMapping("/byActivity/{activityId}")
    public List<GradeRecordEntity> getGradeRecordsByActivity(@PathVariable Long activityId) {
        return gserv.getGradeRecordsByActivityId(activityId);
    }

    @GetMapping("/getGradeRecord/{gradeRecordId}")
    public GradeRecordEntity getGradeRecordById(@PathVariable Long gradeRecordId) {
        return gserv.getGradeRecordById(gradeRecordId);
    }

    @PutMapping("/updateGradeRecord")
    public GradeRecordEntity updateGradeRecord(
            @RequestParam Long gradeRecordId,
            @RequestBody GradeRecordEntity record) {
        return gserv.updateGradeRecord(gradeRecordId, record);
    }

    @DeleteMapping("/deleteGradeRecord/{gradeRecordId}")
    public String deleteGradeRecord(@PathVariable Long gradeRecordId) {
        return gserv.deleteGradeRecord(gradeRecordId);
    }
}