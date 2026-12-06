package com.csit321g3._notfound.clutch.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.csit321g3._notfound.clutch.entity.ActivityEntity;
import com.csit321g3._notfound.clutch.entity.GradeRecordEntity;
import com.csit321g3._notfound.clutch.entity.UserEntity;
import com.csit321g3._notfound.clutch.repository.ActivityRepository;
import com.csit321g3._notfound.clutch.repository.GradeRecordRepository;
import com.csit321g3._notfound.clutch.repository.UserRepository;

@Service
public class GradeRecordService {

    @Autowired
    private GradeRecordRepository grepo;

    @Autowired
    private ActivityRepository arepo;

    @Autowired
    private UserRepository urepo;

    public GradeRecordService() {
    }

    public GradeRecordService(GradeRecordRepository grepo) {
        this.grepo = grepo;
    }

    private ActivityEntity resolveActivity(GradeRecordEntity record) {
        if (record.getActivity() == null || record.getActivity().getActivityId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "activity.activityId is required");
        }
        return arepo.findById(record.getActivity().getActivityId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Activity not found"));
    }

    private UserEntity resolveStudent(GradeRecordEntity record) {
        if (record.getStudent() == null || record.getStudent().getUserId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "student.userId is required");
        }
        return urepo.findById(record.getStudent().getUserId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found"));
    }

    private UserEntity resolveGradedBy(GradeRecordEntity record) {
        if (record.getGradedBy() == null || record.getGradedBy().getUserId() == null) {
            return null;
        }
        return urepo.findById(record.getGradedBy().getUserId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Grader user not found"));
    }

    public GradeRecordEntity createGradeRecord(GradeRecordEntity record) {
        record.setActivity(resolveActivity(record));
        record.setStudent(resolveStudent(record));
        record.setGradedBy(resolveGradedBy(record));

        if (record.getScoreObtained() != null && record.getGradedAt() == null) {
            record.setGradedAt(LocalDateTime.now());
        }
        return grepo.save(record);
    }

    public GradeRecordEntity saveOrUpdateStudentScore(GradeRecordEntity incoming) {
        ActivityEntity activity = resolveActivity(incoming);
        UserEntity student = resolveStudent(incoming);
        UserEntity gradedBy = resolveGradedBy(incoming);

        GradeRecordEntity record = grepo
                .findByActivity_ActivityIdAndStudent_UserId(activity.getActivityId(), student.getUserId())
                .orElseGet(GradeRecordEntity::new);

        record.setActivity(activity);
        record.setStudent(student);
        record.setScoreObtained(incoming.getScoreObtained());
        if (incoming.getFeedback() != null) {
            record.setFeedback(incoming.getFeedback());
        }
        if (gradedBy != null) {
            record.setGradedBy(gradedBy);
        }
        if (incoming.getScoreObtained() != null) {
            record.setGradedAt(LocalDateTime.now());
        }

        return grepo.save(record);
    }

    public List<GradeRecordEntity> getAllGradeRecords() {
        return grepo.findAll();
    }

    public List<GradeRecordEntity> getGradeRecordsByActivityId(Long activityId) {
        return grepo.findByActivity_ActivityIdOrderByGradeRecordIdAsc(activityId);
    }

    public GradeRecordEntity getGradeRecordById(Long id) {
        return grepo.findById(id).orElse(null);
    }

    public GradeRecordEntity updateGradeRecord(Long id, GradeRecordEntity newDetails) {
        GradeRecordEntity existing = grepo.findById(id).orElse(null);
        if (existing == null) {
            return null;
        }
        if (newDetails.getActivity() != null && newDetails.getActivity().getActivityId() != null) {
            existing.setActivity(resolveActivity(newDetails));
        }
        if (newDetails.getStudent() != null && newDetails.getStudent().getUserId() != null) {
            existing.setStudent(resolveStudent(newDetails));
        }
        existing.setScoreObtained(newDetails.getScoreObtained());
        existing.setFeedback(newDetails.getFeedback());
        if (newDetails.getGradedBy() != null && newDetails.getGradedBy().getUserId() != null) {
            existing.setGradedBy(resolveGradedBy(newDetails));
        }
        if (newDetails.getScoreObtained() != null) {
            existing.setGradedAt(LocalDateTime.now());
        }
        return grepo.save(existing);
    }

    public String deleteGradeRecord(Long id) {
        if (grepo.existsById(id)) {
            grepo.deleteById(id);
            return "Grade record deleted successfully";
        }
        return "Grade record not found with id: " + id;
    }
}