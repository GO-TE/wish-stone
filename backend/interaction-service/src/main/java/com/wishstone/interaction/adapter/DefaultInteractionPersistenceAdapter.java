package com.wishstone.interaction.adapter;

import com.wishstone.interaction.entity.CheerEntity;
import com.wishstone.interaction.entity.ReportEntity;
import com.wishstone.interaction.repository.CheerJpaRepository;
import com.wishstone.interaction.repository.ReportJpaRepository;
import com.wishstone.interaction.service.CheerCommandService.CheerPersistencePort;
import com.wishstone.interaction.service.CheerCommandService.WishSummary;
import com.wishstone.interaction.service.ReportCommandService.ReportPersistencePort;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/**
 * Sprint 5: interaction-service Spring Data JPA 기반 영속성 어댑터 (cheers / reports 테이블 연동)
 */
@Repository
@Transactional
public class DefaultInteractionPersistenceAdapter
    implements CheerPersistencePort, ReportPersistencePort {

    private final CheerJpaRepository cheerRepository;
    private final ReportJpaRepository reportRepository;
    private final Map<String, WishSummary> wishSummaries = new ConcurrentHashMap<>();

    @org.springframework.beans.factory.annotation.Value("${services.wish-tower.url:http://localhost:8082}")
    private String wishTowerUrl = "http://localhost:8082";
    private final java.net.http.HttpClient httpClient = java.net.http.HttpClient.newBuilder()
        .connectTimeout(java.time.Duration.ofSeconds(2))
        .build();
    private final com.fasterxml.jackson.databind.ObjectMapper objectMapper = new com.fasterxml.jackson.databind.ObjectMapper();

    @Autowired
    public DefaultInteractionPersistenceAdapter(
        CheerJpaRepository cheerRepository,
        ReportJpaRepository reportRepository
    ) {
        this.cheerRepository = cheerRepository;
        this.reportRepository = reportRepository;
    }

    public void registerWishSummary(String wishId, String authorId, int currentCheerCount) {
        wishSummaries.put(wishId, new WishSummary(wishId, authorId, currentCheerCount));
    }

    @Override
    @Transactional(readOnly = true)
    public WishSummary fetchWishSummary(String wishId) {
        if (wishId == null) {
            return null;
        }
        WishSummary cached = wishSummaries.get(wishId);
        if (cached != null) {
            return cached;
        }
        try {
            java.net.http.HttpRequest req = java.net.http.HttpRequest.newBuilder()
                .uri(java.net.URI.create(wishTowerUrl + "/internal/wishes/" + wishId + "/summary"))
                .GET()
                .timeout(java.time.Duration.ofSeconds(3))
                .build();
            java.net.http.HttpResponse<String> res = httpClient.send(req, java.net.http.HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() == 200) {
                com.fasterxml.jackson.databind.JsonNode node = objectMapper.readTree(res.body());
                WishSummary summary = new WishSummary(
                    node.path("wishId").asText(),
                    node.path("authorId").asText(),
                    node.path("currentCheerCount").asInt()
                );
                wishSummaries.put(wishId, summary);
                return summary;
            }
        } catch (Exception ignored) {
            // fallback to null
        }
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsCheer(String wishId, String userId) {
        return cheerRepository.existsByWishIdAndUserId(wishId, userId);
    }

    @Override
    public void saveCheer(String wishId, String userId) {
        cheerRepository.save(new CheerEntity(wishId, userId, Instant.now()));
        wishSummaries.computeIfPresent(
            wishId,
            (k, prev) -> new WishSummary(prev.wishId(), prev.authorId(), prev.currentCheerCount() + 1)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsReport(String wishId, String reporterUserId) {
        return reportRepository.existsByWishIdAndReporterId(wishId, reporterUserId);
    }

    @Override
    public int saveReportAndCount(String wishId, String reporterUserId, String reason) {
        String normalizedReason = reason != null && reason.length() > 30
            ? reason.substring(0, 30)
            : reason;
        reportRepository.save(new ReportEntity(wishId, reporterUserId, normalizedReason, Instant.now()));
        return (int) reportRepository.countByWishId(wishId);
    }
}
