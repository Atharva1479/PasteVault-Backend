package com.paste.vault.controller;

import com.paste.vault.service.PasteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class HealthController {

    private final PasteService pasteService;

    @GetMapping("/healthz")
    public ResponseEntity<Map<String, Boolean>> healthCheck() {
        boolean dbHealthy = pasteService.isDatabaseHealthy();
        return ResponseEntity.ok(Map.of("ok", dbHealthy));
    }
}
