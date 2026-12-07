package com.csit321g3._notfound.clutch.dto;

import java.util.List;

public record StudentGpaSummaryDto(
        Long studentId,
        String semester,
        double currentGpa,
        double overallGpa,
        long totalCreditUnits,
        List<CourseStandingDto> courses
) {}