package com.wardrobe.core.ports;

import java.util.List;

import com.wardrobe.core.domain.Weather;

public interface IWeatherService {

	List<Weather> getWeeklyWeather() throws Exception;
}