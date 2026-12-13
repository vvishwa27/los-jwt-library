package com.byteone.config;

import java.util.Collection;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import lombok.Data;

@Data
public class UserPrincipal implements UserDetails {
	private static final long serialVersionUID = 1L;

	private String username;
	private String password;
	private String userId;
	private String roleCode;
	private String l1ManagerEmplyeeCode;
	private String businessSourcing;
	private String franchiseId;
	private String roleDescription;
	private String branch;
	private String branchId;
	private String franchiseName;

	private Collection<? extends GrantedAuthority> authorities;

	public UserPrincipal(String username, String userId, String roleCode, String l1ManagerEmplyeeCode,
			String businessSourcing, String franchiseId, String roleDescription, String branch, String branchId,
			String franchiseName) {
		this.username = username;
		this.userId = userId;
		this.roleCode = roleCode;
		this.l1ManagerEmplyeeCode = l1ManagerEmplyeeCode;
		this.businessSourcing = businessSourcing;
		this.franchiseId = franchiseId;
		this.roleDescription = roleDescription;
		this.branch = branch;
		this.branchId = branchId;
		this.franchiseName = franchiseName;
	}

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return authorities;
	}

	@Override
	public boolean isAccountNonExpired() {
		return true;
	}

	@Override
	public boolean isAccountNonLocked() {
		return true;
	}

	@Override
	public boolean isCredentialsNonExpired() {
		return true;
	}

	@Override
	public boolean isEnabled() {
		return true;
	}
}