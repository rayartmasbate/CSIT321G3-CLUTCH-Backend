package com.csit321g3._notfound.clutch.dto;

public record ActivityScoreDto(
        Long activityId,
        String label,
        double percentage,
        Double weightPercentage
) {}