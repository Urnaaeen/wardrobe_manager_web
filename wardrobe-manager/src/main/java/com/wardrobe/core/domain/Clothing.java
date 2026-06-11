package com.wardrobe.core.domain;

public class Clothing {

	private ClothingId id;
	private Long userId;
	private String name;
	private String color;
	private Category category;
	private Season season;
	private Status status;
	private byte[] image;

	public Clothing(ClothingId id, Long userId, String name, String color, Category category, Season season,
			Status status, byte[] image) {
		this.id = id;
		this.userId = userId;
		this.name = name;
		this.color = color;
		this.category = category;
		this.season = season;
		this.status = status;
		this.image = image;
	}

	public Clothing(Long userId, String name, String color, Category category, Season season, Status status) {
		this.userId = userId;
		this.name = name;
		this.color = color;
		this.category = category;
		this.season = season;
		this.status = status;
	}

	public Clothing(ClothingId id, Long userId, String name, String color, Category category, Season season,
			Status status) {
		this.id = id;
		this.userId = userId;
		this.name = name;
		this.color = color;
		this.category = category;
		this.season = season;
		this.status = status;
	}

	public ClothingId getId() {
		return id;
	}

	public Long getUserId() {
		return userId;
	}

	public String getName() {
		return name;
	}

	public String getColor() {
		return color;
	}

	public Category getCategory() {
		return category;
	}

	public Season getSeason() {
		return season;
	}

	public Status getStatus() {
		return status;
	}

	public byte[] getImage() {
		return image;
	}

	public void setId(ClothingId id) {
		this.id = id;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public void setName(String name) {
		this.name = name;
	}

	public void setColor(String color) {
		this.color = color;
	}

	public void setCategory(Category category) {
		this.category = category;
	}

	public void setSeason(Season season) {
		this.season = season;
	}

	public void setStatus(Status status) {
		this.status = status;
	}

	public void setImage(byte[] image) {
		this.image = image;
	}

	@Override
	public String toString() {
		return String.format("[%s] %s | %s | %s | %s | %s", id, name, color, category, season, status);
	}
}