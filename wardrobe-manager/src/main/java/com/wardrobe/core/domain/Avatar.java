package com.wardrobe.core.domain;

public class Avatar {

	private Long userId;
	private String bodyType;
	private String height;
	private String weight;
	private String skinTone;
	private String hairShape;
	private String hairLength;
	private String hairColor;
	private String aiImageUrl;
	private byte[] aiImageBytes;

	public Avatar() {
	}

	public Avatar(Long userId, String bodyType, String height, String weight, String skinTone, String hairShape,
			String hairLength, String hairColor, String aiImageUrl, byte[] aiImageBytes) {
		this.userId = userId;
		this.bodyType = bodyType;
		this.height = height;
		this.weight = weight;
		this.skinTone = skinTone;
		this.hairShape = hairShape;
		this.hairLength = hairLength;
		this.hairColor = hairColor;
		this.aiImageUrl = aiImageUrl;
		this.aiImageBytes = aiImageBytes;
	}

	// Getters
	public Long getUserId() {
		return userId;
	}

	public String getBodyType() {
		return bodyType;
	}

	public String getHeight() {
		return height;
	}

	public String getWeight() {
		return weight;
	}

	public String getSkinTone() {
		return skinTone;
	}

	public String getHairShape() {
		return hairShape;
	}

	public String getHairLength() {
		return hairLength;
	}

	public String getHairColor() {
		return hairColor;
	}

	public String getAiImageUrl() {
		return aiImageUrl;
	}

	public byte[] getAiImageBytes() {
		return aiImageBytes;
	}

	// Setters
	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public void setBodyType(String bodyType) {
		this.bodyType = bodyType;
	}

	public void setHeight(String height) {
		this.height = height;
	}

	public void setWeight(String weight) {
		this.weight = weight;
	}

	public void setSkinTone(String skinTone) {
		this.skinTone = skinTone;
	}

	public void setHairShape(String hairShape) {
		this.hairShape = hairShape;
	}

	public void setHairLength(String hairLength) {
		this.hairLength = hairLength;
	}

	public void setHairColor(String hairColor) {
		this.hairColor = hairColor;
	}

	public void setAiImageUrl(String aiImageUrl) {
		this.aiImageUrl = aiImageUrl;
	}

	public void setAiImageBytes(byte[] aiImageBytes) {
		this.aiImageBytes = aiImageBytes;
	}
}