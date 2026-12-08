package com.csit321g3._notfound.clutch.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.csit321g3._notfound.clutch.dto.ActivityScoreDto;
import com.csit321g3._notfound.clutch.dto.CourseStandingDto;
import com.csit321g3._notfound.clutch.dto.StudentGpaSummaryDto;
import com.csit321g3._notfound.clutch.entity.ActivityEntity;
import com.csit321g3._notfound.clutch.entity.CourseEntity;
import com.csit321g3._notfound.clutch.entity.EnrollmentEntity;
import com.csit321g3._notfound.clutch.entity.GradeRecordEntity;
import com.csit321g3._notfound.clutch.repository.EnrollmentRepository;
import com.csit321g3._notfound.clutch.repository.GradeRecordRepository;

@Service
public class GradeCalculationService {

    private static final double RISK_GPA_THRESHOLD = 2.9;

    private final GradeRecordRepository gradeRecordRepository;
    private final EnrollmentRepository enrollmentRepository;

    public GradeCalculationService(
            GradeRecordRepository gradeRecordRepository,
            EnrollmentRepository enrollmentRepository) {
        this.gradeRecordRepository = gradeRecordRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    @Transactional(readOnly = true)
    public StudentGpaSummaryDto calculateStudentGpa(Long studentId, String semester) {
        List<EnrollmentEntity> allStudentEnrollments = enrollmentRepository.findAll().stream()
                .filter(e -> e.getStudent() != null && studentId.equals(e.getStudent().getUserId()))
                .filter(e -> e.getCourse() != null)
                .toList();

        Map<Long, CourseEntity> allCoursesById = new LinkedHashMap<>();
        for (EnrollmentEntity enrollment : allStudentEnrollments) {
            CourseEntity course = enrollment.getCourse();
            allCoursesById.putIfAbsent(course.getCourseId(), course);
        }

        List<GradeRecordEntity> allGradedRecords = gradeRecordRepository
                .findGradedRecordsWithCourseByStudentId(studentId).stream()
                .filter(gr -> gr.getActivity() != null && gr.getActivity().getCourse() != null)
                .filter(gr -> allCoursesById.containsKey(gr.getActivity().getCourse().getCourseId()))
                .toList();

        Map<Long, List<GradeRecordEntity>> recordsByCourse = new LinkedHashMap<>();
        for (GradeRecordEntity record : allGradedRecords) {
            Long courseId = record.getActivity().getCourse().getCourseId();
            recordsByCourse.computeIfAbsent(courseId, k -> new ArrayList<>()).add(record);
        }

        List<CourseStandingDto> allCourseStandings = new ArrayList<>();
        double overallWeightedPoints = 0.0;
        long overallUnits = 0L;

        double semesterWeightedPoints = 0.0;
        long semesterUnits = 0L;

        for (CourseEntity course : allCoursesById.values()) {
            List<GradeRecordEntity> courseRecords = recordsByCourse
                    .getOrDefault(course.getCourseId(), List.of());

            List<GradeRecordEntity> classStandingRecords = new ArrayList<>();
            List<GradeRecordEntity> examRecords = new ArrayList<>();

            for (GradeRecordEntity gr : courseRecords) {
                if (gr.getActivity().getActivityType() == ActivityEntity.ActivityType.EXAM) {
                    examRecords.add(gr);
                } else {
                    classStandingRecords.add(gr);
                }
            }

            double classStandingPct = computeWeightedPercentage(classStandingRecords);
            Double examPct = examRecords.isEmpty()
                    ? null
                    : computeWeightedPercentage(examRecords);

            double currentCoursePct = computeCurrentCoursePercentage(
                    classStandingRecords,
                    classStandingPct,
                    examRecords,
                    examPct
            );

            boolean hasGradedWork = !courseRecords.isEmpty();
            double gradePoint = hasGradedWork ? percentageToGradePoint(currentCoursePct) : 0.0;
            long units = course.getCreditUnits() != null ? course.getCreditUnits() : 0L;

            // 1.0 is the lowest and 5.0 is the highest; 2.90 and below (<= 2.9) is at risk
            boolean atRisk = hasGradedWork && gradePoint <= RISK_GPA_THRESHOLD;

            if (units > 0 && hasGradedWork) {
                overallWeightedPoints += gradePoint * units;
                overallUnits += units;

                boolean matchesSemester = semester == null || semester.isBlank()
                        || semester.equalsIgnoreCase(course.getSemester());
                if (matchesSemester) {
                    semesterWeightedPoints += gradePoint * units;
                    semesterUnits += units;
                }
            }

            allCourseStandings.add(new CourseStandingDto(
                    course.getCourseId(),
                    course.getCourseCode(),
                    course.getCourseName(),
                    course.getSemester(),
                    units,
                    round2(classStandingPct),
                    examPct != null ? round2(examPct) : null,
                    round2(currentCoursePct),
                    round2(gradePoint),
                    atRisk
            ));
        }

        double overallGpa = overallUnits > 0 ? round2(overallWeightedPoints / overallUnits) : 0.0;
        double currentGpa = (semester == null || semester.isBlank())
                ? overallGpa
                : (semesterUnits > 0 ? round2(semesterWeightedPoints / semesterUnits) : 0.0);

        List<CourseStandingDto> visibleCourses = (semester == null || semester.isBlank())
                ? allCourseStandings
                : allCourseStandings.stream()
                        .filter(c -> semester.equalsIgnoreCase(c.semester()))
                        .toList();

        return new StudentGpaSummaryDto(
                studentId,
                semester,
                currentGpa,
                overallGpa,
                semesterUnits,
                visibleCourses
        );
    }

    private double computeWeightedPercentage(List<GradeRecordEntity> records) {
        if (records == null || records.isEmpty()) {
            return 0.0;
        }

        double weightedSum = 0.0;
        double totalWeight = 0.0;
        double simpleSum = 0.0;
        int simpleCount = 0;

        for (GradeRecordEntity record : records) {
            ActivityEntity activity = record.getActivity();
            Double score = record.getScoreObtained();
            Double maxScore = activity.getMaxScore();

            if (score == null || maxScore == null || maxScore <= 0.0) {
                continue;
            }

            double activityPct = (score / maxScore) * 100.0;
            Double weight = activity.getWeightPercentage();

            simpleSum += activityPct;
            simpleCount++;

            if (weight != null && weight > 0.0) {
                weightedSum += activityPct * weight;
                totalWeight += weight;
            }
        }

        if (totalWeight > 0.0) {
            return weightedSum / totalWeight;
        }
        return simpleCount > 0 ? (simpleSum / simpleCount) : 0.0;
    }

    private double computeCurrentCoursePercentage(
            List<GradeRecordEntity> classStandingRecords,
            double classStandingPct,
            List<GradeRecordEntity> examRecords,
            Double examPct) {

        boolean hasClassStanding = !classStandingRecords.isEmpty();
        boolean hasExams = !examRecords.isEmpty() && examPct != null;

        if (!hasClassStanding && !hasExams) {
            return 0.0;
        }
        if (hasClassStanding && !hasExams) {
            return classStandingPct;
        }
        if (!hasClassStanding && hasExams) {
            return examPct;
        }

        double classWeight = sumWeights(classStandingRecords);
        double examWeight = sumWeights(examRecords);

        if (classWeight > 0.0 && examWeight > 0.0) {
            return ((classStandingPct * classWeight) + (examPct * examWeight))
                    / (classWeight + examWeight);
        }

        return (classStandingPct * 0.60) + (examPct * 0.40);
    }

    private double sumWeights(List<GradeRecordEntity> records) {
        double sum = 0.0;
        for (GradeRecordEntity record : records) {
            Double w = record.getActivity().getWeightPercentage();
            if (w != null && w > 0.0) {
                sum += w;
            }
        }
        return sum;
    }

    // 1.0 = lowest, 5.0 = highest (75% = 3.0 passing cutoff; <= 2.9 is below threshold)
    private double percentageToGradePoint(double pct) {
        if (pct >= 96.0) return 5.0;
        if (pct >= 91.5) return 4.75;
        if (pct >= 87.0) return 4.5;
        if (pct >= 82.5) return 4.25;
        if (pct >= 78.0) return 4.0;
        if (pct >= 76.5) return 3.5;
        if (pct >= 75.0) return 3.0;
        if (pct >= 72.0) return 2.9;
        if (pct >= 69.0) return 2.5;
        if (pct >= 64.5) return 2.0;
        if (pct >= 60.0) return 1.5;
        return 1.0;
    }

    private double round2(double value) {
        return BigDecimal.valueOf(value)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    @Transactional(readOnly = true)
    public List<ActivityScoreDto> getCourseActivityScores(Long studentId, Long courseId) {
        return gradeRecordRepository.findGradedRecordsWithCourseByStudentId(studentId).stream()
                .filter(gr -> gr.getActivity() != null
                        && gr.getActivity().getCourse() != null
                        && courseId.equals(gr.getActivity().getCourse().getCourseId()))
                .map(gr -> {
                    double max = gr.getActivity().getMaxScore() != null && gr.getActivity().getMaxScore() > 0
                            ? gr.getActivity().getMaxScore()
                            : 100.0;
                    double obtained = gr.getScoreObtained() != null ? gr.getScoreObtained() : 0.0;
                    double pct = round2((obtained / max) * 100.0);
                    String shortLabel = gr.getActivity().getTitle() != null && !gr.getActivity().getTitle().isBlank()
                            ? gr.getActivity().getTitle()
                            : "Activity " + gr.getActivity().getActivityId();

                    return new ActivityScoreDto(
                            gr.getActivity().getActivityId(),
                            shortLabel,
                            pct,
                            gr.getActivity().getWeightPercentage()
                    );
                })
                .toList();
    }
}