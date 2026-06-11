package com.wardrobe.web.api;

import java.io.IOException;
import java.util.List;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.wardrobe.app.ServiceFactory;
import com.wardrobe.app.WeatherService;
import com.wardrobe.core.domain.Weather;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/api/weather")
public class WeatherApiServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;
	private final ObjectMapper mapper = new ObjectMapper();
	private final WeatherService weatherService = ServiceFactory.getInstance().getWeatherService();

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		req.setCharacterEncoding("UTF-8");
		resp.setCharacterEncoding("UTF-8");
		resp.setContentType("application/json; charset=UTF-8");

		try {
			List<Weather> weeklyWeather = weatherService.getWeeklyWeather();

			ObjectNode root = mapper.createObjectNode();
			root.put("success", true);

			ArrayNode arr = root.putArray("weeklyWeather");
			for (Weather w : weeklyWeather) {
				ObjectNode item = arr.addObject();
				item.put("date", w.getDate().toString());
				item.put("temperature", w.getTemperature());
				item.put("temperatureMin", w.getTemperatureMin());
				item.put("temperatureMax", w.getTemperatureMax());
				item.put("weatherCode", w.getWeatherCode());
				item.put("condition", w.getCondition());
				item.put("windSpeed", w.getWindSpeed());
				item.put("humidity", w.getHumidity());
				item.put("city", w.getCity());

				// Зөвхөн өнөөдөрт зөвлөмж нэмнэ
				if (w.getTemperature() != 0) {
					item.put("advice", weatherService.getClothingAdvice(w.getTemperature()));
				}
			}

			resp.getWriter().write(mapper.writeValueAsString(root));

		} catch (Exception e) {
			e.printStackTrace();
			ObjectNode error = mapper.createObjectNode();
			error.put("success", false);
			error.put("error", "Weather data fetch failed: " + e.getMessage());
			resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			resp.getWriter().write(mapper.writeValueAsString(error));
		}
	}
}