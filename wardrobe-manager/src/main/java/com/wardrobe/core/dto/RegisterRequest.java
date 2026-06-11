package com.wardrobe.core.dto;

public class RegisterRequest {

	private final String username;
	private final String password;
	private final String passwordConfirm;

	public RegisterRequest(String username, String password, String passwordConfirm) {
		this.username = username;
		this.password = password;
		this.passwordConfirm = passwordConfirm;
	}

	public String getUsername() {
		return username;
	}

	public String getPassword() {
		return password;
	}

	public String getPasswordConfirm() {
		return passwordConfirm;
	}
}