package com.byteone.config;

import java.io.IOException;
import java.util.ArrayList;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import com.byteone.model.ConfigData;
import com.byteone.model.UserAuthentication;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {
	@SuppressWarnings("unused")
	@Autowired
	private PasswordEncoder bcryptEncoder;

	@Autowired
	private AES aes;

	@Bean
	JwtTokenProvider getJwtTokenProvider() {
		return new JwtTokenProvider();
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		try {
			UserAuthentication userAuthentication = new UserAuthentication();

			String jwt = getJwtFromRequest(request);

			log.info("URI called {}", request.getRequestURI());

			if (StringUtils.hasText(jwt) && getJwtTokenProvider().validateToken(jwt)) {

				Claims claims = getJwtTokenProvider().getLoginDetailsFromJWT(jwt);

				userAuthentication.setUserName(decode((String) claims.get("userName"), ConfigData.jwtSecret));

				UserDetails userDetails = new org.springframework.security.core.userdetails.User(
						userAuthentication.getUserName(), "", new ArrayList<>());

				String userId = decode((String) claims.get("sub"), ConfigData.jwtSecret);
				String userName = decode((String) claims.get("userName"), ConfigData.jwtSecret);
				String roleCode = decode((String) claims.get("roleCode"), ConfigData.jwtSecret);
				String l1ManagerEmplyeeCode = decode((String) claims.get("l1ManagerEmplyeeCode"), ConfigData.jwtSecret);
				String businessSourcing = decode((String) claims.get("businessSourcing"), ConfigData.jwtSecret);
				String franchiseId = decode((String) claims.get("franchiseId"), ConfigData.jwtSecret);
				String roleDescription = decode((String) claims.get("roleDescription"), ConfigData.jwtSecret);
				String branch = decode((String) claims.get("branch"), ConfigData.jwtSecret);
				String branchId = decode((String) claims.get("branchId"), ConfigData.jwtSecret);
				String franchiseName = decode((String) claims.get("franchiseName"), ConfigData.jwtSecret);

				if (userId == null && userName == null) {
					response.sendError(HttpServletResponse.SC_BAD_REQUEST, "");
					return;
				}

				UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
						new UserPrincipal(userName, userId, roleCode, l1ManagerEmplyeeCode, businessSourcing,
								franchiseId, roleDescription, branch, branchId, franchiseName),
						null, userDetails.getAuthorities());

				authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
				SecurityContextHolder.getContext().setAuthentication(authentication);

				filterChain.doFilter(request, response);

			} else if (request.getRequestURI().startsWith("/Api") || request.getRequestURI().startsWith("/profile/auth")
					|| request.getRequestURI().startsWith("/demographapi")
					|| request.getRequestURI().startsWith("/ckycapi")
					|| request.getRequestURI().startsWith("/bureauapi")
					|| request.getRequestURI().startsWith("/ruleengineapi")
					|| request.getRequestURI().startsWith("/finanalysisapi")
					|| request.getRequestURI().startsWith("/matchingapi")
					|| request.getRequestURI().startsWith("/externalutilityapi")
					|| request.getRequestURI().startsWith("/reportapi")
					|| request.getRequestURI().startsWith("/orchestratorapi")
					|| request.getRequestURI().startsWith("/enachapi")
					|| request.getRequestURI().startsWith("/signagreementapi")
					|| request.getRequestURI().startsWith("/sherlockapi")
					|| request.getRequestURI().startsWith("/fiapi") || request.getRequestURI().startsWith("/auth")) {
				filterChain.doFilter(request, response);
			} else if (request.getRequestURI().startsWith("/favicon.ico")) {
			} else {
				filterChain.doFilter(request, response);
			}

		} catch (Exception ex) {
			log.info("API Called :" + request.getRequestURL());
			log.info("API JWT :" + request.getHeader("authentication-token"));

			logger.error("Could not set user authentication in security context", ex);

			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "");
		}
	}

	private String getJwtFromRequest(HttpServletRequest request) throws Exception {
		String bearerToken = request.getHeader("authentication-token");
		if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
			return bearerToken.substring(7, bearerToken.length());
		}
		return null;
	}

	@SuppressWarnings("static-access")
	private String decode(String encryptedData, String jwtSecret) throws Exception {
		return aes.decrypt(encryptedData, jwtSecret);
	}
}
