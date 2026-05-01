package com.example.urlshortner.service;

import com.example.urlshortner.model.ShortUrl;
import com.example.urlshortner.repository.UrlMappingRepository;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URISyntaxException;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;

@Service
public class UrlShortenerService {

    private static final String CHARACTERS = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final int SHORT_CODE_LENGTH = 7;

    private final UrlMappingRepository repository;
    private final RandomGenerator random = RandomGenerator.getDefault();

    public UrlShortenerService(UrlMappingRepository repository) {
        this.repository = repository;
    }

    public String createShortCode(String inputUrl) {
        String normalizedUrl = normalizeUrl(inputUrl);

        for (int i = 0; i < 10_000; i++) {
            String candidate = generateCode();
            if (!repository.existsByCode(candidate)) {
                repository.save(new ShortUrl(candidate, normalizedUrl, Instant.now()));
                return candidate;
            }
        }

        throw new IllegalStateException("Unable to allocate a unique short code");
    }

    public Optional<String> resolveUrl(String code) {
        Optional<ShortUrl> shortUrl = repository.findByCode(code);
        shortUrl.ifPresent(ShortUrl::incrementClickCount);
        return shortUrl.map(ShortUrl::getOriginalUrl);
    }

    public List<ShortUrl> listRecent(int limit) {
        return repository.findAllNewestFirst(limit);
    }

    public boolean isValidUrl(String inputUrl) {
        try {
            URI uri = new URI(normalizeUrl(inputUrl));
            return uri.getHost() != null && !uri.getHost().isBlank();
        } catch (IllegalArgumentException | URISyntaxException ex) {
            return false;
        }
    }

    private String normalizeUrl(String inputUrl) {
        String url = inputUrl == null ? "" : inputUrl.trim();
        if (url.isBlank()) {
            throw new IllegalArgumentException("URL is required");
        }

        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            return "https://" + url;
        }

        return url;
    }

    private String generateCode() {
        StringBuilder builder = new StringBuilder(SHORT_CODE_LENGTH);
        for (int i = 0; i < SHORT_CODE_LENGTH; i++) {
            int index = random.nextInt(CHARACTERS.length());
            builder.append(CHARACTERS.charAt(index));
        }
        return builder.toString();
    }
}
