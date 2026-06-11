package com.wardrobe.infrastructure;

import com.wardrobe.core.ports.IClothingRepository;

public class RepositoryFactory {

	public static IClothingRepository createClothingRepository() {
		return new JdbcClothingRepository();
	}
}