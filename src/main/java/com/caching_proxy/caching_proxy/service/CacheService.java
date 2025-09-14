package com.caching_proxy.caching_proxy.service;

import com.caching_proxy.caching_proxy.entity.CacheEntry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
public class CacheService {

    private final WebClient webClient;

    ConcurrentHashMap<String , CacheEntry > cacheMap = new ConcurrentHashMap<>();

    public CacheService(WebClient webClient) {
        this.webClient = webClient;
    }

    public String findResponse(String key) {
        CacheEntry entry = cacheMap.get(key);
        if(entry != null && !entry.isExpired(300000) ) {
            log.info("CACHE HIT");
            return entry.getData();
        }
        log.info("CACHE MISS");
        String response = getResponseFromServer(key);
        CacheEntry entry1 = new CacheEntry(response , System.currentTimeMillis());
        cacheMap.put(key , entry1);
        return response;
    }

    private String getResponseFromServer(String key) {
       try {
           return webClient.get()
                   .uri(key)
                   .retrieve()
                   .bodyToMono(String.class)
                   .block();
       } catch (Exception e) {
           throw new RuntimeException(e);
       }
    }

    public Map<String, String> getCacheMetrics() {
        Map<String , String>  stats = new HashMap<>();
        stats.put("cacheSize :" , String.valueOf(cacheMap.size()));
        stats.put("cachedURLS : " , String.valueOf(cacheMap.keySet()));
        return stats;
    }

    public CacheEntry createCacheEntry(String url , String data) {
       CacheEntry entry = new CacheEntry(data ,System.currentTimeMillis());
       log.info("CacheEntry Created");
       cacheMap.put(url , entry);
       return entry;
    }

    @Scheduled(cron = "0 */3 * * * *")  //every 3 minutes
    private void cleanCacheAtExpiration() {
        log.info("Removing Expired entries from cache");

        cacheMap.entrySet().removeIf(entry ->
             entry.getValue().isExpired(300000));
    }
}
