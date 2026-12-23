package com.project.shortner.service;

import com.project.shortner.dto.CreateLinkRequest;
import com.project.shortner.dto.LinkResponse;
import com.project.shortner.model.Link;
import com.project.shortner.repo.LinkRepo;
import com.project.shortner.util.Base62;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.beans.factory.annotation.Value;

import java.net.URI;
import java.time.Duration;
import java.util.Optional;

@Service
public class LinkService {

    private static final String KEY_PREFIX = "link:";
    private static final String NOT_FOUND = "__NOT_FOUND__";
    private static final Duration TTL = Duration.ofHours(24);
    private static final Duration NEGATIVE_TTL = Duration.ofSeconds(60);

    @Autowired
    private LinkRepo repo;

    @Autowired
    private StringRedisTemplate redis;

    @Value("${app.cache.enabled:true}")
    private boolean cacheEnabled;

    private final String baseUrl = "http://localhost:8080";

    @Transactional
    public LinkResponse create(CreateLinkRequest request) {

        validateDestination(request.destination());

        Link link;

        if (request.customCode() != null && !request.customCode().isBlank()) {
            if (repo.existsByShortCode(request.customCode())) {
                throw new IllegalStateException("Short code already taken");
            }
            link = repo.save(new Link(request.customCode(), request.destination()));
        } else {
            // temporary unique placeholder, replaced once we know the id
            Link saved = repo.save(
                    new Link("tmp-" + System.nanoTime(), request.destination()));
            saved.setShortCode(Base62.encodeId(saved.getId()));
            link = repo.save(saved);
        }

        // remove any stale "not found" entry for this code
        evictCache(link.getShortCode());

        return toResponse(link);
    }

    @Transactional(readOnly = true)
    public Optional<String> findDestination(String shortCode) {
        String key = KEY_PREFIX + shortCode;

        // 1. Try the cache first
        String cached = readCache(key);
        if (cached != null) {
            return NOT_FOUND.equals(cached) ? Optional.empty() : Optional.of(cached);
        }

        // 2. Cache miss: ask Postgres
        Optional<String> destination = repo.findByShortCode(shortCode).map(Link::getDestination);

        // 3. Save the answer (including "not found") for next time
        if (destination.isPresent()) {
            writeCache(key, destination.get(), TTL);
        } else {
            writeCache(key, NOT_FOUND, NEGATIVE_TTL);
        }
        return destination;
    }

    @Transactional
    public boolean delete(String shortCode) {
        long deleted = repo.deleteByShortCode(shortCode);
        if (deleted == 0) {
            return false;
        }

        // evict only AFTER the database transaction commits
        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        evictCache(shortCode);
                    }
                });
        return true;
    }

    // ---------- Redis helpers ----------

    private String readCache(String key) {
        if (!cacheEnabled) return null;
        try {
            return redis.opsForValue().get(key);
        } catch (DataAccessException e) {
            return null; // Redis problem: treat as a miss and use Postgres
        }
    }

    private void writeCache(String key, String value, Duration ttl) {
        if (!cacheEnabled) return ;
        try {
            redis.opsForValue().set(key, value, ttl);
        } catch (DataAccessException e) {
            // ignore: the cache is an optimization, not a requirement
        }
    }

    private void evictCache(String shortCode) {
        if (!cacheEnabled) return ;
        try {
            redis.delete(KEY_PREFIX + shortCode);
        } catch (DataAccessException e) {
            // ignore
        }
    }

    // ---------- existing helpers ----------

    private void validateDestination(String destination) {
        try {
            URI uri = URI.create(destination);
            String scheme = uri.getScheme();
            if (scheme == null
                    || !(scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https"))
                    || uri.getHost() == null) {
                throw new IllegalArgumentException("destination must be a valid http/https URL");
            }
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("destination must be a valid http/https URL");
        }
    }

    private LinkResponse toResponse(Link link) {
        return new LinkResponse(link.getShortCode(), baseUrl + "/" + link.getShortCode(),
                link.getDestination(), link.getCreatedAt());
    }
}