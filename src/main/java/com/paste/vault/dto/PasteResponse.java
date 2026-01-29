package com.paste.vault.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PasteResponse {

    private String content;

    @JsonProperty("remaining_views")
    private Integer remainingViews;

    @JsonProperty("expires_at")
    private Instant expiresAt;
}