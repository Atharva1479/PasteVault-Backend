package com.paste.vault.controller;

import com.paste.vault.dto.CreatePasteRequest;
import com.paste.vault.dto.CreatePasteResponse;
import com.paste.vault.dto.PasteResponse;
import com.paste.vault.service.PasteService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pastes")
@RequiredArgsConstructor
public class PasteApiController {

    private static final String TEST_TIME_HEADER = "x-test-now-ms";

    private final PasteService pasteService;

    @PostMapping
    public ResponseEntity<CreatePasteResponse> createPaste(
            @Valid @RequestBody CreatePasteRequest request,
            HttpServletRequest httpRequest) {

        String baseUrl = getBaseUrl(httpRequest);
        Long testTimeMs = getTestTimeMs(httpRequest);

        CreatePasteResponse response = pasteService.createPaste(request, baseUrl, testTimeMs);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PasteResponse> getPaste(
            @PathVariable String id,
            HttpServletRequest httpRequest) {

        Long testTimeMs = getTestTimeMs(httpRequest);
        PasteResponse response = pasteService.getPaste(id, testTimeMs);
        return ResponseEntity.ok(response);
    }

    /**
     * Extracts base URL from request
     */
    private String getBaseUrl(HttpServletRequest request) {
        String scheme = request.getHeader("X-Forwarded-Proto");
        if (scheme == null) {
            scheme = request.getScheme();
        }

        String host = request.getHeader("X-Forwarded-Host");
        if (host == null) {
            host = request.getHeader("Host");
        }
        if (host == null) {
            host = request.getServerName() + ":" + request.getServerPort();
        }

        return scheme + "://" + host;
    }

    /**
     * Extracts test time from header if present
     */
    private Long getTestTimeMs(HttpServletRequest request) {
        String header = request.getHeader(TEST_TIME_HEADER);
        if (header == null || header.isEmpty()) {
            return null;
        }
        try {
            return Long.parseLong(header);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}