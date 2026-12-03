package com.csit321g3._notfound.clutch.service;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.csit321g3._notfound.clutch.entity.GradeRecordEntity;
import com.csit321g3._notfound.clutch.repository.GradeRecordRepository;

@Service
public class GradeRecordService {

    @Autowired
    private GradeRecordRepository grepo;

    public GradeRecordService() {
    }

    public GradeRecordService(GradeRecordRepository grepo) {
        this.grepo = grepo;
    }

    // Create
    public GradeRecordEntity createGradeRecord(GradeRecordEntity record) {
        if (record.getScoreObtained() != null && record.getGradedAt() == null) {
            record.setGradedAt(LocalDateTime.now());
        }
        return grepo.save(record);
    }

    // Read all
    public List<GradeRecordEntity> getAllGradeRecords() {
        return grepo.findAll();
    }

    // Read one by ID
    public GradeRecordEntity getGradeRecordById(Long id) {
        return grepo.findById(id).orElse(null);
    }

    // Update
    public GradeRecordEntity updateGradeRecord(Long id, GradeRecordEntity newDetails) {
        GradeRecordEntity existing = grepo.findById(id).orElse(null);
        if (existing == null) {
            return null;
        }
        existing.setActivity(newDetails.getActivity());
        existing.setStudent(newDetails.getStudent());
        existing.setScoreObtained(newDetails.getScoreObtained());
        existing.setFeedback(newDetails.getFeedback());
        existing.setGradedBy(newDetails.getGradedBy());
        if (newDetails.getScoreObtained() != null) {
            existing.setGradedAt(LocalDateTime.now());
        }
        return grepo.save(existing);
    }

    // Delete
    public String deleteGradeRecord(Long id) {
        if (grepo.existsById(id)) {
            grepo.deleteById(id);
            return "Grade record deleted successfully";
        }
        return "Grade record not found with id: " + id;
    }
}