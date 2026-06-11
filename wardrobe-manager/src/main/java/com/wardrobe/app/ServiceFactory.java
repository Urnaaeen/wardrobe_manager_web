package com.wardrobe.app;

import com.wardrobe.core.ports.IAvatarRepository;
import com.wardrobe.core.ports.IClothingRepository;
import com.wardrobe.core.ports.IOutfitRepository;
import com.wardrobe.core.ports.IUserRepository;
import com.wardrobe.core.ports.IWeatherService;
import com.wardrobe.core.service.AuthService;
import com.wardrobe.infrastructure.JdbcAvatarRepository;
import com.wardrobe.infrastructure.JdbcOutfitRepository;
import com.wardrobe.infrastructure.JdbcUserRepository;
import com.wardrobe.infrastructure.OpenMeteoWeatherService;
import com.wardrobe.infrastructure.RepositoryFactory;

public final class ServiceFactory {

	private static ServiceFactory instance;

	private final AuthService authService;
	private final ClothingService clothingService;
	private final OutfitService outfitService;
	private final AvatarService avatarService;
	private final WeatherService weatherService; // ⬅ НЭМЭГДСЭН

	private ServiceFactory() {
		IUserRepository userRepository = new JdbcUserRepository();
		IClothingRepository clothingRepository = RepositoryFactory.createClothingRepository();
		IOutfitRepository outfitRepository = new JdbcOutfitRepository();
		IAvatarRepository avatarRepository = new JdbcAvatarRepository();
		IWeatherService weatherProvider = new OpenMeteoWeatherService();

		this.authService = new AuthService(userRepository);
		this.clothingService = new ClothingService(clothingRepository);
		this.outfitService = new OutfitService(outfitRepository);
		this.avatarService = new AvatarService(avatarRepository);
		this.weatherService = new WeatherService(weatherProvider); // ⬅ ЗАССАН
	}

	public static synchronized ServiceFactory getInstance() {
		if (instance == null) {
			instance = new ServiceFactory();
		}
		return instance;
	}

	public AuthService getAuthService() {
		return authService;
	}

	public ClothingService getClothingService() {
		return clothingService;
	}

	public OutfitService getOutfitService() {
		return outfitService;
	}

	public AvatarService getAvatarService() {
		return avatarService;
	}

	public WeatherService getWeatherService() {
		return weatherService; // ⬅ ЗАССАН
	}
}