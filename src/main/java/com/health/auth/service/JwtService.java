package com.health.auth.service;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import com.health.auth.dto.JwtTokenDto;
import com.health.auth.dto.RefreshTokenParam;
import com.health.auth.dto.TokenRequestDto;
import com.health.constants.ResponseMessage;
import com.health.external.dto.ResponseDTO;
import com.health.util.JwtUtils;
import com.health.util.Utils;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class JwtService {
	
	private final JwtUtils jwtUtil;
	private final CustomUserDetailsService customUserDetailsService;
	 
	public JwtTokenDto generateTokens(TokenRequestDto requestDto) {
		String accessToken = "Bearer " + jwtUtil.generateAccessToken(requestDto);
		String refreshToken = "Bearer " + jwtUtil.generateRefreshToken(requestDto);
		
		return JwtTokenDto.builder()
		        .accessToken(accessToken)
		        .refreshToken(refreshToken)
		        .build();
	}
   
	public ResponseEntity<Object> refreshAccessToken(@NonNull final RefreshTokenParam refreshTokenReqObj) {
        String refreshToken = refreshTokenReqObj.getRefreshToken();

        if(Utils.isEmpty(refreshToken)) {
            return ResponseDTO.gsonResponse(ResponseDTO.error(ResponseMessage.JWT_REFRESH_FAILD));
        }

        String userLoginId = jwtUtil.extractUsername(refreshToken);
        UserDetails user = customUserDetailsService.loadUserByUsername(userLoginId);

        if(!userLoginId.equals(user.getUsername())) {
            return ResponseDTO.gsonResponse(ResponseDTO.error(ResponseMessage.JWT_REFRESH_FAILD));
        }

        TokenRequestDto tokenRequest = TokenRequestDto.builder()
                .userLoginId(userLoginId)
                .platform("web") // or extract from token
                .build();

        JwtTokenDto newTokens = generateTokens(tokenRequest);
        return ResponseDTO.gsonResponse(ResponseDTO.success(newTokens, ResponseMessage.JWT_REFRESH_SUCCESS));
    }
}
