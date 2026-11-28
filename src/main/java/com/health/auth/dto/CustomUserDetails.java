package com.health.auth.dto;

import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.Collection;

@SuppressWarnings("serial")
@Getter
public class CustomUserDetails implements UserDetails {

    private final String userLoginId;
    private final String currentPassword;
    private final Collection<? extends GrantedAuthority> authorities;

    public CustomUserDetails(String userLoginId, String currentPassword, Collection<? extends GrantedAuthority> authorities) {
        this.userLoginId = userLoginId;
        this.currentPassword = currentPassword;
        this.authorities = authorities;
    }

    @Override
    public String getUsername() {
        return userLoginId;
    }

    @Override
    public String getPassword() {
        return currentPassword;
    }

    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return true; }
}