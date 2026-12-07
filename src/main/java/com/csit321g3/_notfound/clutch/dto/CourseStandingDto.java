package com.csit321g3._notfound.clutch.dto;

public record CourseStandingDto(
        Long courseId,
        String courseCode,
        String courseName,
        String semester,
        Long creditUnits,
        double classStandingPercentage,
        Double examPercentage,
        double currentCoursePercentage,
        double gradePoint,
        boolean atRisk
) {}