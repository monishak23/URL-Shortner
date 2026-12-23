package com.project.shortner.dto;

import java.time.Instant;

public record LinkResponse(
        String shortCode,
        String shortUrl,
        String destination,
        Instant createdAt
) { }
