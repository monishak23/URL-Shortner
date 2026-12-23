package com.project.shortner.repo;

import com.project.shortner.model.Click;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ClickRepo extends JpaRepository<Click, Long> {

    long countByShortCode(String shortCode);

    @Query(value = """
            SELECT COALESCE(referrer, 'direct') AS referrer, COUNT(*) AS clicks
            FROM clicks
            WHERE short_code = :code
            GROUP BY COALESCE(referrer, 'direct')
            ORDER BY clicks DESC
            LIMIT 5
            """, nativeQuery = true)
    List<Object[]> topReferrers(@Param("code") String code);
}