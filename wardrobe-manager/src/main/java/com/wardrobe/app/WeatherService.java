package com.wardrobe.app;

import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Properties;

import com.wardrobe.core.domain.Weather;
import com.wardrobe.core.ports.IWeatherService;

/**
 * Application layer — Cache + бизнес лагнал. 10 минут дотор давтан хүсэлт ирвэл
 * cache-ээс шууд буцаана.
 */
public class WeatherService {

	private final IWeatherService weatherProvider;
	private final int cacheMinutes;

	// Cache
	private List<Weather> cachedData;
	private LocalDateTime cachedAt;

	public WeatherService(IWeatherService weatherProvider) {
		this.weatherProvider = weatherProvider;

		Properties props = new Properties();
		try (InputStream is = getClass().getClassLoader().getResourceAsStream("application.properties")) {
			if (is != null) {
				props.load(is);
			}
		} catch (IOException e) {
			// fallback
		}
		this.cacheMinutes = Integer.parseInt(props.getProperty("weather.cache.minutes", "10"));
	}

	/**
	 * 7 хоногийн цаг агаар авах (cache-тэй)
	 */
	public synchronized List<Weather> getWeeklyWeather() throws Exception {
		LocalDateTime now = LocalDateTime.now();

		// Cache hit?
		if (cachedData != null && cachedAt != null && Duration.between(cachedAt, now).toMinutes() < cacheMinutes) {
			System.out.println("[WeatherService] CACHE HIT");
			return cachedData;
		}

		// Cache miss → fetch
		System.out.println("[WeatherService] CACHE MISS — fetching from provider");
		List<Weather> fresh = weatherProvider.getWeeklyWeather();
		cachedData = fresh;
		cachedAt = now;
		return fresh;
	}

	/**
	 * Температурт суурилсан хувцасны зөвлөмж
	 */
	public String getClothingAdvice(double temp) {
		if (temp < 0) {
			return "Дулаан гадуурх давхарга, бээлий, малгай шаардлагатай";
		} else if (temp < 10) {
			return "Гадуурх давхарга шаардлагатай";
		} else if (temp < 20) {
			return "Хөнгөн гадуурх давхарга зөвлөж байна";
		} else if (temp < 25) {
			return "Хөнгөн дотуурх давхарга хангалттай";
		} else {
			return "Маш дулаан — хөнгөн зуны хувцас";
		}
	}
}