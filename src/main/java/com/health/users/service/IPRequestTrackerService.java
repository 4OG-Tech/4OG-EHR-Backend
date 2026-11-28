package com.health.users.service;

import java.util.LinkedList;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.auth.dto.OtpDTO;
import com.health.auth.dto.SignupDTO;
import com.health.common.service.CommonService;
import com.health.model.entity.IpBlockedAccount;
import com.health.users.repository.IpBlockedAccountRepository;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class IPRequestTrackerService {

    private static final Map<String, LinkedList<Long>> ipRequestMap = new ConcurrentHashMap<>();
    private static final int MAX_REQUESTS = 2;
    private static final long ONE_MINUTE_IN_MILLIS = 60000L;

    private final IpBlockedAccountRepository ipBlockedAccountRepository;
    private final CommonService commonService;

    public boolean verifyBlockedIpAddress(HttpServletRequest request) {
        String ipAddress = request.getRemoteAddr();
        // Check if the IP address is localhost, a private IP, or whitelisted
        if (ipAddress.equalsIgnoreCase("0:0:0:0:0:0:0:1") || ipAddress.startsWith("192.168") || ipAddress.equalsIgnoreCase("127.0.0.1") || ipAddress.equalsIgnoreCase("65.98.91.125")) {
            return false;
        }

        // Check if the IP address is blocked in the database
        Optional<IpBlockedAccount> blockedAccount = ipBlockedAccountRepository.findByIpAddress(ipAddress);
        if(blockedAccount.isPresent()) {
            return true;
        }
        return false;
    }

//    public boolean isBlocked(HttpServletRequest request,SignupDTO signupDTO) throws JsonProcessingException {
//        String ipAddress = request.getRemoteAddr();
//        long currentTime = System.currentTimeMillis();
//
//        LinkedList<Long> timestamps = ipRequestMap.getOrDefault(ipAddress, new LinkedList<>());
//        timestamps.removeIf(timestamp -> currentTime - timestamp > ONE_MINUTE_IN_MILLIS);
//
//        if (timestamps.size() >= MAX_REQUESTS) {
//        	ObjectMapper objectMapper = new ObjectMapper();
//        	String geoLocationJson = objectMapper.writeValueAsString(signupDTO.getGeoLocation());
//            String userAgent = request.getHeader("User-Agent");
//            String userLoginId = signupDTO.getUserLoginId();
//
//            // Create and save the IpBlockedAccount entity
//            IpBlockedAccount blockedAccount = new IpBlockedAccount();
//            blockedAccount.setTrackId( commonService.getNextSequenceValue("TRACK_ID"));
//            blockedAccount.setUserLoginId(userLoginId);
//            blockedAccount.setIpAddress(ipAddress);
//            blockedAccount.setGeoLocation(geoLocationJson);
//            blockedAccount.setUserAgent(userAgent);
//            ipBlockedAccountRepository.save(blockedAccount);
//
//            return true; // IP is blocked
//        }
//
//        timestamps.add(currentTime);
//        ipRequestMap.put(ipAddress, timestamps);
//
//        return false; // IP is not blocked
//    }
    
    public boolean isBlocked(HttpServletRequest request, OtpDTO otp) throws JsonProcessingException {
        String ipAddress = request.getRemoteAddr();
        long currentTime = System.currentTimeMillis();

        LinkedList<Long> timestamps = ipRequestMap.getOrDefault(ipAddress, new LinkedList<>());
        timestamps.removeIf(timestamp -> currentTime - timestamp > ONE_MINUTE_IN_MILLIS);

        if (timestamps.size() >= MAX_REQUESTS) {
        	ObjectMapper objectMapper = new ObjectMapper();
        	String geoLocationJson = objectMapper.writeValueAsString(otp.getGeoLocation());
            String userAgent = request.getHeader("User-Agent");
            String userLoginId = otp.getUserLoginId();

            // Create and save the IpBlockedAccount entity
            IpBlockedAccount blockedAccount = new IpBlockedAccount();
            blockedAccount.setTrackId( commonService.getNextSequenceValue("TRACK_ID"));
            blockedAccount.setUserLoginId(userLoginId);
            blockedAccount.setIpAddress(ipAddress);
            blockedAccount.setGeoLocation(geoLocationJson);
            blockedAccount.setUserAgent(userAgent);
            ipBlockedAccountRepository.save(blockedAccount);

            return true; // IP is blocked
        }

        timestamps.add(currentTime);
        ipRequestMap.put(ipAddress, timestamps);

        return false; // IP is not blocked
    }
}