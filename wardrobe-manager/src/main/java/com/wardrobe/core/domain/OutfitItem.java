package com.wardrobe.core.domain;

public class OutfitItem {

	private Long id;
	private Long outfitId;
	private Integer clothingId;
	private String slot;

	public OutfitItem() {
	}

	public OutfitItem(Long id, Long outfitId, Integer clothingId, String slot) {
		this.id = id;
		this.outfitId = outfitId;
		this.clothingId = clothingId;
		this.slot = slot;
	}

	public OutfitItem(Long outfitId, Integer clothingId, String slot) {
		this.outfitId = outfitId;
		this.clothingId = clothingId;
		this.slot = slot;
	}

	// Getters
	public Long getId() {
		return id;
	}

	public Long getOutfitId() {
		return outfitId;
	}

	public Integer getClothingId() {
		return clothingId;
	}

	public String getSlot() {
		return slot;
	}

	// Setters
	public void setId(Long id) {
		this.id = id;
	}

	public void setOutfitId(Long outfitId) {
		this.outfitId = outfitId;
	}

	public void setClothingId(Integer clothingId) {
		this.clothingId = clothingId;
	}

	public void setSlot(String slot) {
		this.slot = slot;
	}
}