package com.paste.vault.service;

import com.paste.vault.dto.CreatePasteRequest;
import com.paste.vault.dto.CreatePasteResponse;
import com.paste.vault.dto.PasteResponse;
import com.paste.vault.entity.Paste;
import com.paste.vault.exception.PasteNotFoundException;
import com.paste.vault.repository.PasteRepository;
import com.paste.vault.util.IdGenerator;
import com.paste.vault.util.TimeProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
@Slf4j
public class PasteService {

    private final PasteRepository pasteRepository;
    private final IdGenerator idGenerator;
    private final TimeProvider timeProvider;
    private final ValidationService validationService;

    /**
     * Creates a new paste
     */
    @Transactional
    public CreatePasteResponse createPaste(CreatePasteRequest request, String baseUrl, Long testTimeMs) {
        // Validate input
        validationService.validateContent(request.getContent());
        validationService.validateTtlSeconds(request.getTtlSeconds());
        validationService.validateMaxViews(request.getMaxViews());

        String id = generateUniqueId();
        Instant expiresAt = timeProvider.calculateExpiryTime(request.getTtlSeconds(), testTimeMs);

        Paste paste = Paste.builder()
                .id(id)
                .content(request.getContent())
                .expiresAt(expiresAt)
                .maxViews(request.getMaxViews())
                .viewCount(0)
                .build();

        pasteRepository.save(paste);
        log.info("Created paste with id: {}", id);

        String url = baseUrl + "/p/" + id;

        return CreatePasteResponse.builder()
                .id(id)
                .url(url)
                .build();
    }

    /**
     * Fetches paste by ID (API call - counts as a view)
     */
    @Transactional
    public PasteResponse getPaste(String id, Long testTimeMs) {
        validatePasteId(id);
        Instant currentTime = timeProvider.getCurrentTime(testTimeMs);

        // Atomically increment view count and check availability
        int updatedRows = pasteRepository.incrementViewCountIfAvailable(id, currentTime);

        if (updatedRows == 0) {
            log.debug("Paste not available: {}", id);
            throw new PasteNotFoundException(id);
        }

        // Fetch updated paste
        Paste paste = pasteRepository.findById(id)
                .orElseThrow(() -> new PasteNotFoundException(id));

        log.debug("Fetched paste: {}, views: {}", id, paste.getViewCount());
        return buildPasteResponse(paste);
    }

    /**
     * Fetches paste for HTML view (counts as a view)
     */
    @Transactional
    public Paste getPasteForView(String id, Long testTimeMs) {
        validatePasteId(id);
        Instant currentTime = timeProvider.getCurrentTime(testTimeMs);

        // Atomically increment view count and check availability
        int updatedRows = pasteRepository.incrementViewCountIfAvailable(id, currentTime);

        if (updatedRows == 0) {
            log.debug("Paste not available for view: {}", id);
            throw new PasteNotFoundException(id);
        }

        return pasteRepository.findById(id)
                .orElseThrow(() -> new PasteNotFoundException(id));
    }

    /**
     * Checks database connectivity for health check
     */
    public boolean isDatabaseHealthy() {
        try {
            pasteRepository.count();
            return true;
        } catch (Exception e) {
            log.error("Database health check failed", e);
            return false;
        }
    }

    /**
     * Validates paste ID format
     */
    private void validatePasteId(String id) {
        if (id == null || id.isBlank() || id.length() > 12) {
            throw new PasteNotFoundException(id);
        }
        // Only allow alphanumeric characters
        if (!id.matches("^[a-zA-Z0-9]+$")) {
            throw new PasteNotFoundException(id);
        }
    }

    /**
     * Generates unique ID, retrying if collision occurs
     */
    private String generateUniqueId() {
        String id;
        int attempts = 0;
        int maxAttempts = 5;

        do {
            id = idGenerator.generateId();
            attempts++;
            if (attempts >= maxAttempts) {
                log.error("Failed to generate unique ID after {} attempts", maxAttempts);
                throw new RuntimeException("Failed to generate unique ID");
            }
        } while (pasteRepository.existsById(id));

        return id;
    }

    /**
     * Builds PasteResponse from entity
     */
    private PasteResponse buildPasteResponse(Paste paste) {
        Integer remainingViews = null;
        if (paste.getMaxViews() != null) {
            remainingViews = paste.getMaxViews() - paste.getViewCount();
            if (remainingViews < 0) {
                remainingViews = 0;
            }
        }

        return PasteResponse.builder()
                .content(paste.getContent())
                .remainingViews(remainingViews)
                .expiresAt(paste.getExpiresAt())
                .build();
    }
}