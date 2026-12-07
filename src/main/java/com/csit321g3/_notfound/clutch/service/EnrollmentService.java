package com.csit321g3._notfound.clutch.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

import com.csit321g3._notfound.clutch.entity.CourseEntity;
import com.csit321g3._notfound.clutch.entity.EnrollmentEntity;
import com.csit321g3._notfound.clutch.entity.UserEntity;
import com.csit321g3._notfound.clutch.repository.EnrollmentRepository;
import com.csit321g3._notfound.clutch.repository.CourseRepository;
import com.csit321g3._notfound.clutch.repository.UserRepository;

@Service 
public class EnrollmentService {
    @Autowired
    EnrollmentRepository erepo; 

    @Autowired
    CourseRepository crepo;

    @Autowired 
    UserRepository urepo;

    public EnrollmentService() {
    }

    public EnrollmentService(EnrollmentRepository erepo) {
        this.erepo = erepo;
    }

    @Transactional(readOnly = true)
    public List<String> getSemestersByStudentId(Long studentId) {
        return erepo.findDistinctSemestersByStudentId(studentId);
    }

    @Transactional(readOnly = true)
    public Long getCreditUnitsByStudentIdAndSemester(Long studentId, String semester) {
        if (studentId == null || semester == null || semester.isBlank()) {
            return 0L;
        }
        Long total = erepo.sumCreditUnitsByStudentIdAndSemester(studentId, semester);
        return total != null ? total : 0L;
    }

    @Transactional(readOnly = true)
    public Long getCourseCountByStudentIdAndSemester(Long studentId, String semester) {
        if (studentId == null || semester == null || semester.isBlank()) {
            return 0L;
        }
        Long count = erepo.countByStudentIdAndSemester(studentId, semester);
        return count != null ? count : 0L;
    }

    //Create
    public EnrollmentEntity createEnrollment(EnrollmentEntity enrollment) {
        return erepo.save(enrollment);
    }
    
    public EnrollmentEntity addStudentToCourse(Long courseId, Long studentId) {
        CourseEntity course = crepo.findById(courseId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found"));
        UserEntity student = urepo.findById(studentId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found"));

        EnrollmentEntity enrollment = new EnrollmentEntity();
        enrollment.setCourse(course);
        enrollment.setStudent(student);
        enrollment.setStatus("ACTIVE");

        return erepo.save(enrollment);
    }

    //Read 
    public List<EnrollmentEntity> getAllEnrollments() {
        return erepo.findAll();
    }

    public List<EnrollmentEntity> getEnrollmentsByCourseId(Long courseId) {
        return erepo.findByCourse_CourseId(courseId);
    }

    //Update
    public EnrollmentEntity putEnrollment(Long id, EnrollmentEntity newEnrollmentDetails) {
        EnrollmentEntity enrollment = new EnrollmentEntity();

        try {
            enrollment = erepo.findById(id).get();
            enrollment.setCourse(newEnrollmentDetails.getCourse());
            enrollment.setStudent(newEnrollmentDetails.getStudent());
            enrollment.setStatus(newEnrollmentDetails.getStatus());
            return erepo.save(enrollment);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
            return null;
        }
    }

    //Delete
    public String deleteEnrollment(Long id){
        String msg = "";
        if(erepo.existsById(id)) {
            erepo.deleteById(id);
            msg = "Enrollment deleted successfully";
        } else {
            msg = "Enrollment not found with id: " + id;
        }
        return msg;
    }
    
}