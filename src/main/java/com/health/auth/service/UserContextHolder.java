package com.health.auth.service;

import com.health.auth.dto.UserCacheData;

public class UserContextHolder {
	
	private UserContextHolder() {
	    // Prevent instantiation
	}
	
    private static final ThreadLocal<UserCacheData> context = new ThreadLocal<>();

    public static void setUser(UserCacheData user) {
        context.set(user);
    }

    public static UserCacheData getUser() {
        return context.get();
    }

    public static void clear() {
        context.remove();
    }
}