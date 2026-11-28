package com.health.auth.service;

import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;
import com.health.auth.dto.UserCacheData;
import com.health.util.Utils;
import lombok.RequiredArgsConstructor;
import java.util.Optional;
import java.util.function.Consumer;

@Service
@RequiredArgsConstructor
public class UserCacheService {

    private final CacheManager cacheManager;
    private static final String CACHE_NAME = "userSessionCache";

    public void cacheUserData(String userId, UserCacheData sessionData) {
        Cache cache = cacheManager.getCache(CACHE_NAME);
        if (!Utils.isEmpty(cache)) {
            cache.put(userId, sessionData);
        }
    }

    public Optional<UserCacheData> getUserData(String userId) {
        Cache cache = cacheManager.getCache(CACHE_NAME);
        if (!Utils.isEmpty(cache)) {
            UserCacheData data = cache.get(userId, UserCacheData.class);
            return Optional.ofNullable(data);
        }
        return Optional.empty();
    }

    public void evictUserData(String userId) {
        Cache cache = cacheManager.getCache(CACHE_NAME);
        if (!Utils.isEmpty(cache)) {
            cache.evict(userId);
        }
    }
    
    public void updateUserCacheData(String userId, Consumer<UserCacheData> updateFunction) {
        Cache cache = cacheManager.getCache(CACHE_NAME);
        if (!Utils.isEmpty(cache)) {
            UserCacheData existing = cache.get(userId, UserCacheData.class);
            if (existing != null) {
                updateFunction.accept(existing);      // apply custom updates
                cache.put(userId, existing);          // save updated cache
                UserContextHolder.setUser(existing);  // optional context update
            }
        }
    }
}