package com.byteone.config;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import com.byteone.model.ConfigData;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.SignatureException;
import io.jsonwebtoken.UnsupportedJwtException;

@Component("tokenProvider")
public class JwtTokenProvider {
    private static final Logger LOGGER = LogManager.getLogger(JwtTokenProvider.class);

    @Autowired
    private AES aes;

    public String generateToken() throws Exception {

	UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext().getAuthentication()
		.getPrincipal();

	Date now = new Date();
	Date expiryDate = new Date(now.getTime() + ConfigData.jwtExpirationInMs);

	if (userPrincipal != null) {

	    Map<String, Object> claims = new HashMap<>();
	    claims.put("userId", encode(userPrincipal.getUserId(), ConfigData.jwtSecret));
	    claims.put("sessionKey", getUUID());
	    claims.put("userName", encode(userPrincipal.getUsername(), ConfigData.jwtSecret));

	    claims.put("roleCode", encode(userPrincipal.getRoleCode(), ConfigData.jwtSecret));
	    claims.put("l1ManagerEmplyeeCode", encode(userPrincipal.getL1ManagerEmplyeeCode(), ConfigData.jwtSecret));
	    claims.put("businessSourcing", encode(userPrincipal.getBusinessSourcing(), ConfigData.jwtSecret));
	    claims.put("franchiseId", encode(userPrincipal.getFranchiseId(), ConfigData.jwtSecret));
	    claims.put("roleDescription", encode(userPrincipal.getRoleDescription(), ConfigData.jwtSecret));
	    claims.put("branch", encode(userPrincipal.getBranch(), ConfigData.jwtSecret));
	    claims.put("branchId", encode(userPrincipal.getBranchId(), ConfigData.jwtSecret));
	    claims.put("franchiseName", encode(userPrincipal.getFranchiseName(), ConfigData.jwtSecret));

	    return Jwts.builder()
		    .setClaims(claims)
		    .setSubject(encode(userPrincipal.getUserId(), ConfigData.jwtSecret))
		    .setIssuedAt(new Date())
		    .setExpiration(expiryDate)
		    .setIssuer("afx")
		    .signWith(SignatureAlgorithm.HS512, ConfigData.jwtSecret).compact();

	} else {
	    throw new RuntimeException("Can not Provide JWT Token Before Login");
	}
    }

    // public Long getUserIdFromJWT(String token) {
    public Claims getLoginDetailsFromJWT(String token) throws Exception {
	Claims claims = Jwts.parser().setSigningKey(ConfigData.jwtSecret).build().parseClaimsJws(token).getPayload();
	// Claims claims =
	// Jwts.parser().setSigningKey(ConfigData.jwtSecret).parseClaimsJws(token).getBody();
	// return Long.parseLong(claims.getSubject());
	return claims;
    }

    public boolean validateToken(String authToken) {
	try {
	    // Jwts.parser().setSigningKey(ConfigData.jwtSecret).parseClaimsJws(authToken);
	    Jwts.parser().setSigningKey(ConfigData.jwtSecret).build().parseClaimsJws(authToken);
	    return true;
	} catch (SignatureException ex) {
	    LOGGER.error("Invalid JWT signature for token {}", authToken);
	} catch (MalformedJwtException ex) {
	    LOGGER.error("Invalid JWT token");
	} catch (ExpiredJwtException ex) {
	    LOGGER.error("Expired JWT token");
	} catch (UnsupportedJwtException ex) {
	    LOGGER.error("Unsupported JWT token");
	} catch (IllegalArgumentException ex) {
	    LOGGER.error("JWT claims string is empty.");
	}
	return false;
    }

    public String getUUID() {
	return UUID.randomUUID().toString();
    }

    private String encode(String toEncryptData, String jwtSecret) throws Exception {
	return aes.encrypt(toEncryptData, jwtSecret);
    }
}
