package com.health.external.service;

import com.health.model.entity.UserLogin;

public interface PlatformSecurityContext {
    UserLogin authenticatedUser(); 

    UserLogin getAuthenticatedUserIfPresent();
}


