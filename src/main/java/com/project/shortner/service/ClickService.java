package com.project.shortner.service;

import com.project.shortner.dto.StatsResponse;
import com.project.shortner.model.Click;
import com.project.shortner.repo.ClickRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class ClickService {

    @Autowired
    private ClickRepo clickRepo;

    @Async("clickExecutor")
    public void record(String shortCode, String referrer, String userAgent) {
        try {
            clickRepo.save(new Click(
                    shortCode, Instant.now(),
                    truncate(referrer, 2048), null, truncate(userAgent, 512)));
        } catch (Exception e) {
            System.out.println(">>> Click not recorded: " + e.getMessage());
        }
    }


    public StatsResponse stats(String shortCode) {
        long total = clickRepo.countByShortCode(shortCode);
        List<StatsResponse.ReferrerCount> referrers = clickRepo.topReferrers(shortCode).stream()
                .map(row -> new StatsResponse.ReferrerCount(
                        (String) row[0], ((Number) row[1]).longValue()))
                .toList();
        return new StatsResponse(shortCode, total, referrers);
    }

    private String truncate(String s, int max) {
        return s == null || s.length() <= max ? s : s.substring(0, max);
    }
}