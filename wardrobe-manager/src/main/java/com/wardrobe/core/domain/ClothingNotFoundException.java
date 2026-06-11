package com.wardrobe.core.domain;

public class ClothingNotFoundException extends RuntimeException {
	public ClothingNotFoundException(ClothingId id) {
		super("Хувцас олдсонгүй. ID: " + id.getValue());
	}
}