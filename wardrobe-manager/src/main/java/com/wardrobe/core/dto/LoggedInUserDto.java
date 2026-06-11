package com.wardrobe.core.dto;

import java.io.Serializable;

public class LoggedInUserDto implements Serializable {

	private static final long serialVersionUID = 1L;

	private final Long id;
	private final String username;
	private final String role;

	public LoggedInUserDto(Long id, String username, String role) {
		this.id = id;
		this.username = username;
		this.role = role;
	}

	public Long getId() {
		return id;
	}

	public String getUsername() {
		return username;
	}

	public String getRole() {
		return role;
	}
}