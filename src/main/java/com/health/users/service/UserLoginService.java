package com.health.users.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import com.health.model.entity.UserLogin;
import com.health.users.repository.UserLoginRepository;

import java.util.List;
import java.util.Optional;

/**
 * Service layer for handling business logic related to the UserLogin entity.
 */
@Service
@RequiredArgsConstructor
public class UserLoginService {

    private final UserLoginRepository userLoginRepository;

    // Fetch all user logins
    public List<UserLogin> getAllUserLogins() {
        return userLoginRepository.findAll();
    }

    // Fetch a user login by ID
    public Optional<UserLogin> getUserLoginById(String userLoginId) {
        return userLoginRepository.findById(userLoginId);
    }

    // Create a new user login
    public UserLogin saveUserLogin(UserLogin userLogin) {
        return userLoginRepository.save(userLogin);
    }

    // Update an existing user login
    public UserLogin updateUserLogin(String userLoginId,UserLogin userLogin) {
        Optional<UserLogin> optionalUserLogin = userLoginRepository.findById(userLoginId);
        if(optionalUserLogin.isEmpty()) {
        	optionalUserLogin = userLoginRepository.findByUserLoginId(userLoginId);
        }
        if (optionalUserLogin.isPresent()) {
            return userLoginRepository.save(userLogin);
        }
        return null;
    }

    // Delete a user login by ID
    public void deleteUserLogin(String userLoginId) {
        userLoginRepository.deleteById(userLoginId);
    }
    
    public String getRoleByPartyId(String partyId) {
    	String roleName = null;
    	List<String> roleNames = userLoginRepository.findRoleByPartyId(partyId);
    	if(roleNames.size() > 1) {
    		roleName = "HOSPITAL";
    	} else {
    		roleName = roleNames.get(0);
    	}
    	return roleName;
    }
}