package com.project.shortner.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "clicks",
        indexes = @Index(name = "idx_clicks_code_time", columnList = "short_code, clicked_at"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Click {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "short_code", nullable = false, length = 32)
    private String shortCode;

    @Column(name = "clicked_at", nullable = false)
    private Instant clickedAt;

    @Column(length = 2048)
    private String referrer;

    @Column(length = 2)
    private String country;

    @Column(name = "user_agent", length = 512)
    private String userAgent;

    public Click(String shortCode, Instant clickedAt, String referrer,
                 String country, String userAgent) {
        this.shortCode = shortCode;
        this.clickedAt = clickedAt;
        this.referrer = referrer;
        this.country = country;
        this.userAgent = userAgent;
    }
}