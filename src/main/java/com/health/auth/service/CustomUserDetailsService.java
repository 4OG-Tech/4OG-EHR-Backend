package com.health.auth.service;

import java.util.Collections;
import java.util.Optional;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.health.auth.dto.CustomUserDetails;
import com.health.auth.dto.UserLoginCredentials;
import com.health.common.repository.AuxiliaryUserLoginRepository;
import com.health.users.repository.UserLoginRepository;
import com.health.util.Utils;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserLoginRepository userLoginRepository;
    private final AuxiliaryUserLoginRepository auxiliaryUserLoginRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        String partyId = auxiliaryUserLoginRepository.findFirstPartyIdByUserLoginId(username);
        
        // Prefer partyId if available; otherwise use username
        String loginKey = !Utils.isEmpty(partyId) ? partyId : username;

        Optional<UserLoginCredentials> optionalCredentials = userLoginRepository.findUserLoginCredentials(loginKey);

        UserLoginCredentials credentials = optionalCredentials.orElseThrow(() ->
            new UsernameNotFoundException("User not found: " + username)
        );

        return new CustomUserDetails(
            !Utils.isEmpty(partyId) ? username : credentials.getUserLoginId(),
            credentials.getCurrentPassword(),
            Collections.emptyList()
        );
    }

}