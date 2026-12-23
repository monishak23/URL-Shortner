package com.project.shortner.dto;

import java.util.List;

public record StatsResponse(
        String shortCode,
        long totalClicks,
        List<ReferrerCount> topReferrers) {

    public record ReferrerCount(String referrer, long clicks) {}
}