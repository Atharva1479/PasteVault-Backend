package com.paste.vault.service;

import org.springframework.stereotype.Service;

@Service
public class ValidationService {

    // Max content size: 512 KB
    private static final int MAX_CONTENT_SIZE = 512 * 1024;

    // Max TTL: 30 days
    private static final int MAX_TTL_SECONDS = 30 * 24 * 60 * 60;

    // Max views limit
    private static final int MAX_VIEWS_LIMIT = 10000;

    public void validateContent(String content) {
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("Content is required and must not be empty");
        }

        if (content.length() > MAX_CONTENT_SIZE) {
            throw new IllegalArgumentException("Content exceeds maximum size of 512KB");
        }
    }

    public void validateTtlSeconds(Integer ttlSeconds) {
        if (ttlSeconds != null) {
            if (ttlSeconds < 1) {
                throw new IllegalArgumentException("ttl_seconds must be at least 1");
            }
            if (ttlSeconds > MAX_TTL_SECONDS) {
                throw new IllegalArgumentException("ttl_seconds cannot exceed 30 days");
            }
        }
    }

    public void validateMaxViews(Integer maxViews) {
        if (maxViews != null) {
            if (maxViews < 1) {
                throw new IllegalArgumentException("max_views must be at least 1");
            }
            if (maxViews > MAX_VIEWS_LIMIT) {
                throw new IllegalArgumentException("max_views cannot exceed " + MAX_VIEWS_LIMIT);
            }
        }
    }
}