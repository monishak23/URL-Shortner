package com.project.shortner.controller;

import java.net.URI;

import com.project.shortner.dto.CreateLinkRequest;
import com.project.shortner.dto.LinkResponse;
import com.project.shortner.dto.StatsResponse;
import com.project.shortner.service.ClickService;
import com.project.shortner.service.LinkService;
import com.project.shortner.service.RateLimiter;
import org.springframework.beans.factory.annotation.Value;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.time.Duration;

@RestController
public class LinkController {

    @Autowired
    private LinkService service;

    @Autowired
    private ClickService clickService;

    @Autowired
    private RateLimiter rateLimiter;

    @Value("${app.ratelimit.create.limit:10}")
    private int createLimit;

    @Value("${app.ratelimit.create.window-seconds:60}")
    private int createWindowSeconds;


    @PostMapping("/api/links")
    public ResponseEntity<LinkResponse> create(
            @Valid @RequestBody CreateLinkRequest request,
            HttpServletRequest http) {

        RateLimiter.Result limit = rateLimiter.check(
                http.getRemoteAddr(), createLimit, Duration.ofSeconds(createWindowSeconds));

        if (!limit.allowed()) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .header("Retry-After", String.valueOf(limit.retryAfterSeconds()))
                    .build();
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping("/{shortCode}")
    public ResponseEntity<Void> redirect(
            @PathVariable String shortCode,
            @RequestHeader(value = "Referer", required = false) String referrer,
            @RequestHeader(value = "User-Agent", required = false) String userAgent) {

        return service.findDestination(shortCode)
                .map(url -> {
                    clickService.record(shortCode, referrer, userAgent);
                    return ResponseEntity.status(HttpStatus.FOUND)
                            .location(URI.create(url))
                            .<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/api/links/{shortCode}")
    public ResponseEntity<Void> delete(@PathVariable String shortCode) {
        return service.delete(shortCode)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @GetMapping("/api/links/{shortCode}/stats")
    public ResponseEntity<StatsResponse> stats(@PathVariable String shortCode) {
        return service.findDestination(shortCode).isPresent()
                ? ResponseEntity.ok(clickService.stats(shortCode))
                : ResponseEntity.notFound().build();
    }


}
