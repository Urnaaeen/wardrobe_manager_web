package com.wardrobe.core.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Outfit {

	private Long id;
	private Long userId;
	private String name;
	private LocalDate date;
	private LocalDateTime createdAt;
	private List<OutfitItem> items = new ArrayList<>();

	public Outfit() {
	}

	public Outfit(Long id, Long userId, String name, LocalDate date, LocalDateTime createdAt) {
		this.id = id;
		this.userId = userId;
		this.name = name;
		this.date = date;
		this.createdAt = createdAt;
	}

	public Outfit(Long userId, String name, LocalDate date) {
		this.userId = userId;
		this.name = name;
		this.date = date;
	}

	// Getters
	public Long getId() {
		return id;
	}

	public Long getUserId() {
		return userId;
	}

	public String getName() {
		return name;
	}

	public LocalDate getDate() {
		return date;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public List<OutfitItem> getItems() {
		return items;
	}

	// Setters
	public void setId(Long id) {
		this.id = id;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public void setName(String name) {
		this.name = name;
	}

	public void setDate(LocalDate date) {
		this.date = date;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public void setItems(List<OutfitItem> items) {
		this.items = items;
	}
}