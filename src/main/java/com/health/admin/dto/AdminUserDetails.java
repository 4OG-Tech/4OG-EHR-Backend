package com.health.admin.dto;

import java.util.Collection;
import java.util.Collections;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.health.model.entity.AdminUserList;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * UserDetails implementation for admin users
 * Used for Spring Security authentication
 */
@Getter
@AllArgsConstructor
public class AdminUserDetails implements UserDetails {

    private static final long serialVersionUID = 1L;

    private final AdminUserList adminUser;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singletonList(
            new SimpleGrantedAuthority("ROLE_ADMIN")
        );
    }

    @Override
    public String getPassword() {
        return adminUser.getPassword();
    }

    @Override
    public String getUsername() {
        return adminUser.getUserLoginId();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return isAuthorized();
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return isAuthorized();
    }

    /**
     * Check if admin user is authorized
     */
    public boolean isAuthorized() {
        return "Y".equalsIgnoreCase(adminUser.getAuthorizeStatus());
    }

    public String getUserLoginId() {
        return adminUser.getUserLoginId();
    }

    public String getAuthorizeStatus() {
        return adminUser.getAuthorizeStatus();
    }
}
