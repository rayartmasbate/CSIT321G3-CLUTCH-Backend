package com.csit321g3._notfound.clutch.controller;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.csit321g3._notfound.clutch.entity.GradeRecordEntity;
import com.csit321g3._notfound.clutch.service.GradeRecordService;

@RestController
@RequestMapping("/api/grades")
@CrossOrigin(origins = "http://localhost:3000")
public class GradeRecordController {

    @Autowired
    private GradeRecordService gserv;

    public GradeRecordController() {
    }

    // Create
    @PostMapping("/createNewGradeRecord")
    public GradeRecordEntity createNewGradeRecord(@RequestBody GradeRecordEntity record) {
        return gserv.createGradeRecord(record);
    }

    // Read all
    @GetMapping("/getAllGradeRecords")
    public List<GradeRecordEntity> getAllGradeRecords() {
        return gserv.getAllGradeRecords();
    }

    // Read by ID
    @GetMapping("/getGradeRecord/{gradeRecordId}")
    public GradeRecordEntity getGradeRecordById(@PathVariable Long gradeRecordId) {
        return gserv.getGradeRecordById(gradeRecordId);
    }

    // Update
    @PutMapping("/updateGradeRecord")
    public GradeRecordEntity updateGradeRecord(
            @RequestParam Long gradeRecordId,
            @RequestBody GradeRecordEntity record) {
        return gserv.updateGradeRecord(gradeRecordId, record);
    }

    // Delete
    @DeleteMapping("/deleteGradeRecord/{gradeRecordId}")
    public String deleteGradeRecord(@PathVariable Long gradeRecordId) {
        return gserv.deleteGradeRecord(gradeRecordId);
    }
}