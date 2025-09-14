package com.caching_proxy.caching_proxy.controller;

import com.caching_proxy.caching_proxy.entity.CacheEntry;
import com.caching_proxy.caching_proxy.service.CacheService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class CacheController {

    @Autowired
    CacheService cacheService;

    @GetMapping("/proxy")
    public ResponseEntity<String> getResponse(@RequestParam String url) {
        String response = cacheService.findResponse(url);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/cache-stats")
    public Map<String, String> getCacheStats() {
        return cacheService.getCacheMetrics();
    }

    @PostMapping("/entry")
    public ResponseEntity<CacheEntry> createCache(@RequestParam String url, @RequestParam String data) {
        CacheEntry entry = cacheService.createCacheEntry(url, data);
        return ResponseEntity.ok(entry);
    }
}
