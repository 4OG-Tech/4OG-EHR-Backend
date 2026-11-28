package com.health.util;

import java.security.Key;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import com.health.auth.dto.TokenRequestDto;
import com.health.config.JWTConfig;
import com.health.model.entity.UserLogin;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.impl.DefaultClaims;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Component
@EnableConfigurationProperties(JWTConfig.class)
@RequiredArgsConstructor
public class JwtUtils {

	private final JWTConfig jwtConfig;
	private final HttpServletRequest httpRequest;

	private String issuer="75Health";
	
	// Extracts the username (subject) from the given JWT token.
	public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

	// Extracts the expiration timestamp from the given JWT token and converts it to the Asia/Kolkata timezone.
	public LocalDateTime extractExpirationTimestamp(@NonNull final String token) {
	    return extractClaim(token, Claims::getExpiration).toInstant()
	            .atZone(ZoneId.systemDefault())
	            .withZoneSameInstant(ZoneId.of("Asia/Kolkata")) // Chennai time zone
	            .toLocalDateTime();
	}
	
	public LocalDateTime extractTokenExpirationTimestamp(String token) {
        Date expirationDate = Jwts.parserBuilder().setSigningKey(getSignKey()).build()
                .parseClaimsJws(token.replace("Bearer ", "")).getBody().getExpiration();
        return expirationDate.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();
    }

	// Generates an access token containing user ID, role, status, UUID, and platform, with a configurable expiration time.
	public String generateAccessToken(String id,String userName,String statusCode) {
		final Claims claims = new DefaultClaims();
		claims.put("userId", id);
		claims.put("status_code", statusCode);
		return createToken(claims, userName,
				TimeUnit.MINUTES.toMillis(jwtConfig.getJwt().getAccessToken().getValidity()));
	}
	
	// Generates a refresh token for the given user, storing user ID, UUID, and platform, with a longer expiration time.
	public String generateRefreshToken(@NonNull final UserLogin user) {
		final Claims claims = new DefaultClaims();
		claims.put("user_id", user.getPartyId());
		/*
		 * claims.put("uuid",uuid); claims.put("platform",platform);
		 */
		return createToken(claims, user.getUserLoginId(),
				TimeUnit.DAYS.toMillis(jwtConfig.getJwt().getRefreshToken().getValidity()));
	}

	// Validates the JWT token by checking the username, UUID, and expiration status.
	public Boolean validateToken(@NonNull final String token, @NonNull final UserDetails user,final String uuid) {
		final String emailId = extractClaim(token, Claims::getSubject);
		final String tokenUuid = extractUuidFromToken(token);

		return (emailId.equals(user.getUsername())&&tokenUuid.equals(uuid) && !isTokenExpired(token));
	}
	
	// Validates the JWT token by checking the username and expiration status (without UUID verification).
	public Boolean validateToken(@NonNull final String token, @NonNull final UserDetails user) {
		final String emailId = extractClaim(token, Claims::getSubject);

		return (emailId.equals(user.getUsername())&& !isTokenExpired(token));
	}
	
	// Extracts the UUID claim from the given JWT token.
	public  String extractUuidFromToken(String token) {
		final Claims claims = extractAllClaims(token);
		return claims.get("uuid", String.class);

	}
	
	// Extracts the issuedAt date from the given JWT token.
	public Date extractIssuedAt(String token) {
		return extractClaim(token, Claims::getIssuedAt);
	}

	// Checks whether the given JWT token has expired
	public Boolean isTokenExpired(@NonNull final String pToken) {
		final var tokenExpirationDate = extractClaim(pToken, Claims::getExpiration);
		return tokenExpirationDate.before(new Date());
	}

	// Extracts a specific claim from the JWT token using a resolver function.
	private <T> T extractClaim(final String token, final Function<Claims, T> claimsResolver) {
		final Claims claims = extractAllClaims(token);
		return claimsResolver.apply(claims);
	}
	
	// Extracts all claims from the given JWT token.
	private Claims extractAllClaims(final String token) {
		return Jwts.parserBuilder().setSigningKey(jwtConfig.getJwt().getSecretKey()).build()
				.parseClaimsJws(token.replace("Bearer ", "")).getBody();
	}

	public String extractCustomClaim(String token, String claimKey) {
	    return extractAllClaims(token).get(claimKey, String.class);
	}

//	// Creates a JWT token with the given claims, subject, expiration time, and digital signature.
//	private String createToken(final Claims claims, final String subject, final Long expiration) {
//		return Jwts.builder()
//				.setClaims(claims)
//				.setSubject(subject)
//				.setIssuedAt(new Date(System.currentTimeMillis()))
//				.setExpiration(new Date(System.currentTimeMillis() + expiration))
//				.setAudience(httpRequest.getRemoteHost())
//				.setIssuer(issuer)
//				.signWith(getSignKey(), SignatureAlgorithm.HS256)
//				.compact();
//	}
	
	// Generates the signing key from the stored secret key for token encryption.
    private Key getSignKey() {
        byte[] keyBytes= Decoders.BASE64.decode(jwtConfig.getJwt().getSecretKey());
        return Keys.hmacShaKeyFor(keyBytes);
    }

 // Extracts the platform information from the given JWT token.
	public String extractPlatformFromToken(String refreshToken) {
		final Claims claims = extractAllClaims(refreshToken);
		return claims.get("platform", String.class);

	}
	
	private String createToken(Claims claims, String subject, Long expiration) {
        return Jwts.builder()
        		.setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .setAudience(httpRequest.getRemoteHost())
                .setIssuer(issuer)
                .signWith(getSignKey(), SignatureAlgorithm.HS256)
                .compact();
    }
	
	public String generateAccessToken(TokenRequestDto requestDto) {
		final Claims claims = new DefaultClaims();
		claims.put("userId", requestDto.getUserLoginId());
		claims.put("platform", requestDto.getPlatform());
		return createToken(claims, requestDto.getUserLoginId(),
                TimeUnit.MINUTES.toMillis(jwtConfig.getJwt().getAccessToken().getValidity()));
    }
	
	public String generateRefreshToken(TokenRequestDto requestDto) {
	    final Claims claims = new DefaultClaims();
	    claims.put("userId", requestDto.getUserLoginId());
	    claims.put("platform", requestDto.getPlatform());
	    claims.put("type", "refresh");

	    return createToken(claims, requestDto.getUserLoginId(),
	        TimeUnit.MINUTES.toMillis(jwtConfig.getJwt().getRefreshToken().getValidity()));
	}
}
