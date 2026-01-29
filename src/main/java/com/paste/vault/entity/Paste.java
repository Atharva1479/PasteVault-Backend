package com.paste.vault.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "pastes", indexes = {
        @Index(name = "idx_paste_expires_at", columnList = "expiresAt")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Paste {

    @Id
    @Column(length = 12, nullable = false, updatable = false)
    private String id;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column
    private Instant expiresAt;

    @Column
    private Integer maxViews;

    @Column(nullable = false)
    @Builder.Default
    private Integer viewCount = 0;

    @Version
    private Long version;
}