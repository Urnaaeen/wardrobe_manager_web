package com.wardrobe.core.domain;

import java.util.Objects;

public class ClothingId {
	private final int value;

	public ClothingId(int value) {
		if (value <= 0) {
			throw new IllegalArgumentException("ID 0-ээс их байх ёстой");
		}
		this.value = value;
	}

	public int getValue() {
		return value;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (!(o instanceof ClothingId))
			return false;
		ClothingId that = (ClothingId) o;
		return value == that.value;
	}

	@Override
	public int hashCode() {
		return Objects.hash(value);
	}

	@Override
	public String toString() {
		return "ClothingId(" + value + ")";
	}
}