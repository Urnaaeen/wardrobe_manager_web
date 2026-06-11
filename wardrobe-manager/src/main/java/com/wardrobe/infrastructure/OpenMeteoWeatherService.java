package com.wardrobe.infrastructure;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wardrobe.core.domain.Weather;
import com.wardrobe.core.ports.IWeatherService;

/**
 * Open-Meteo API-руу хүсэлт илгээх adapter. Бүртгэлгүй, API key хэрэггүй.
 * https://open-meteo.com/en/docs
 */
public class OpenMeteoWeatherService implements IWeatherService {

	private final String apiUrl;
	private final double cityLat;
	private final double cityLon;
	private final String cityName;

	private final ObjectMapper mapper = new ObjectMapper();
	private final HttpClient client = HttpClient.newHttpClient();

	public OpenMeteoWeatherService() {
		Properties props = new Properties();
		try (InputStream is = getClass().getClassLoader().getResourceAsStream("application.properties")) {
			if (is != null) {
				props.load(is);
			}
		} catch (IOException e) {
			throw new RuntimeException("Failed to load weather config", e);
		}
		this.apiUrl = props.getProperty("weather.api.url", "https://api.open-meteo.com/v1/forecast");
		this.cityLat = Double.parseDouble(props.getProperty("weather.city.lat", "47.9209"));
		this.cityLon = Double.parseDouble(props.getProperty("weather.city.lon", "106.9180"));
		this.cityName = props.getProperty("weather.city.name", "Улаанбаатар");
	}

	@Override
	public List<Weather> getWeeklyWeather() throws Exception {
		String url = buildUrl();
		System.out.println("[OpenMeteoWeatherService] URL: " + url);

		HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();

		HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
		System.out.println("[OpenMeteoWeatherService] Status: " + response.statusCode());

		if (response.statusCode() != 200) {
			throw new RuntimeException("Open-Meteo error: " + response.body());
		}

		JsonNode root = mapper.readTree(response.body());
		LocalDateTime now = LocalDateTime.now();

		// ── Current weather (зөвхөн өнөөдөрт) ──
		JsonNode currentNode = root.path("current");
		double currentTemp = currentNode.path("temperature_2m").asDouble();
		double currentWind = currentNode.path("wind_speed_10m").asDouble();
		int currentHumidity = currentNode.path("relative_humidity_2m").asInt();

		// ── Daily forecast (7 хоног) ──
		JsonNode daily = root.path("daily");
		JsonNode times = daily.path("time");
		JsonNode mins = daily.path("temperature_2m_min");
		JsonNode maxs = daily.path("temperature_2m_max");
		JsonNode codes = daily.path("weather_code");

		List<Weather> weeklyWeather = new ArrayList<>();
		for (int i = 0; i < times.size(); i++) {
			LocalDate date = LocalDate.parse(times.get(i).asText());
			double min = mins.get(i).asDouble();
			double max = maxs.get(i).asDouble();
			int code = codes.get(i).asInt();
			String condition = mapWeatherCodeToMongolian(code);

			Weather w;
			if (i == 0) {
				// Өнөөдөр — current data ашиглана
				w = new Weather(date, currentTemp, min, max, code, condition, currentWind, currentHumidity, cityName,
						now);
			} else {
				// Forecast өдрүүд — current data байхгүй (0 утга)
				w = new Weather(date, 0, min, max, code, condition, 0, 0, cityName, now);
			}
			weeklyWeather.add(w);
		}

		return weeklyWeather;
	}

	/**
	 * Open-Meteo WMO weather code → Mongolian Source:
	 * https://open-meteo.com/en/docs (Weather variable documentation)
	 */
	private String mapWeatherCodeToMongolian(int code) {
		return switch (code) {
		case 0 -> "Цэлмэг";
		case 1 -> "Голдуу цэлмэг";
		case 2 -> "Хагас үүлэрхэг";
		case 3 -> "Үүлэрхэг";

		case 45 -> "Манантай";
		case 48 -> "Хяруутай манан";

		case 51 -> "Сул шиврээ бороо";
		case 53 -> "Шиврээ бороо";
		case 55 -> "Хүчтэй шиврээ бороо";
		case 56 -> "Сул хөлдсөн шиврээ";
		case 57 -> "Хөлдсөн шиврээ";

		case 61 -> "Сул бороо";
		case 63 -> "Бороо";
		case 65 -> "Хүчтэй бороо";
		case 66 -> "Сул хөлдсөн бороо";
		case 67 -> "Хөлдсөн бороо";

		case 71 -> "Сул цас";
		case 73 -> "Цас";
		case 75 -> "Хүчтэй цас";
		case 77 -> "Цасан үр";

		case 80 -> "Сул аадар бороо";
		case 81 -> "Аадар бороо";
		case 82 -> "Хүчтэй аадар бороо";

		case 85 -> "Сул цасан шуурга";
		case 86 -> "Цасан шуурга";

		case 95 -> "Аянга цахилгаан";
		case 96 -> "Сул мөндөр, аянга";
		case 99 -> "Хүчтэй мөндөр, аянга";

		default -> "Тодорхойгүй";
		};
	}

	private String buildUrl() {
		return String
				.format("%s?latitude=%s&longitude=%s" + "&current=temperature_2m,wind_speed_10m,relative_humidity_2m"
						+ "&daily=temperature_2m_max,temperature_2m_min,weather_code" + "&timezone=Asia/Ulaanbaatar"
						+ "&forecast_days=7", apiUrl, cityLat, cityLon);
	}
}