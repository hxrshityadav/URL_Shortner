package com.example.urlshortner.model;

import java.time.Instant;

public class ShortUrl {

    private final String code;
    private final String originalUrl;
    private final Instant createdAt;
    private long clickCount;

    public ShortUrl(String code, String originalUrl, Instant createdAt) {
        this.code = code;
        this.originalUrl = originalUrl;
        this.createdAt = createdAt;
        this.clickCount = 0;
    }

    public String getCode() {
        return code;
    }

    public String getOriginalUrl() {
        return originalUrl;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public long getClickCount() {
        return clickCount;
    }

    public void incrementClickCount() {
        clickCount++;
    }
}
