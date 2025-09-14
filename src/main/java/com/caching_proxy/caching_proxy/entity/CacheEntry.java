package com.caching_proxy.caching_proxy.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CacheEntry {
    private String data;
    private long time;

    public boolean isExpired(long ttlMs) {
        return System.currentTimeMillis() - time > ttlMs;
    }
}
