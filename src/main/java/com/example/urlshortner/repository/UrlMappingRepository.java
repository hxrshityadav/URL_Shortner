package com.example.urlshortner.repository;

import com.example.urlshortner.model.ShortUrl;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class UrlMappingRepository {

    private final Map<String, ShortUrl> storage = new ConcurrentHashMap<>();

    public void save(ShortUrl shortUrl) {
        storage.put(shortUrl.getCode(), shortUrl);
    }

    public Optional<ShortUrl> findByCode(String code) {
        return Optional.ofNullable(storage.get(code));
    }

    public boolean existsByCode(String code) {
        return storage.containsKey(code);
    }

    public List<ShortUrl> findAllNewestFirst(int limit) {
        return storage.values()
                .stream()
                .sorted(Comparator.comparing(ShortUrl::getCreatedAt).reversed())
                .limit(limit)
                .toList();
    }
}
