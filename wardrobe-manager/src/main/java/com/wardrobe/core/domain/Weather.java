package com.wardrobe.core.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Weather {

	private LocalDate date; // Тухайн өдөр (2026-05-11)
	private double temperature; // Одоогийн температур (зөвхөн өнөөдөрт утгатай)
	private double temperatureMin; // Тухайн өдрийн min
	private double temperatureMax; // Тухайн өдрийн max
	private int weatherCode; // WMO код (0=цэлмэг, 3=үүлэрхэг, 61=бороо, ...)
	private String condition; // "Цэлмэг", "Үүлэрхэг", "Бороотой" гэх мэт
	private double windSpeed; // Салхины хурд (м/с) — зөвхөн өнөөдөрт
	private int humidity; // Чийгшил (%) — зөвхөн өнөөдөрт
	private String city; // Хотын нэр
	private LocalDateTime fetchedAt; // Хэдэн цагт татсан

	public Weather() {
	}

	public Weather(LocalDate date, double temperature, double temperatureMin, double temperatureMax, int weatherCode,
			String condition, double windSpeed, int humidity, String city, LocalDateTime fetchedAt) {
		this.date = date;
		this.temperature = temperature;
		this.temperatureMin = temperatureMin;
		this.temperatureMax = temperatureMax;
		this.weatherCode = weatherCode;
		this.condition = condition;
		this.windSpeed = windSpeed;
		this.humidity = humidity;
		this.city = city;
		this.fetchedAt = fetchedAt;
	}

	// Getters & Setters
	public LocalDate getDate() {
		return date;
	}

	public void setDate(LocalDate date) {
		this.date = date;
	}

	public double getTemperature() {
		return temperature;
	}

	public void setTemperature(double temperature) {
		this.temperature = temperature;
	}

	public double getTemperatureMin() {
		return temperatureMin;
	}

	public void setTemperatureMin(double temperatureMin) {
		this.temperatureMin = temperatureMin;
	}

	public double getTemperatureMax() {
		return temperatureMax;
	}

	public void setTemperatureMax(double temperatureMax) {
		this.temperatureMax = temperatureMax;
	}

	public int getWeatherCode() {
		return weatherCode;
	}

	public void setWeatherCode(int weatherCode) {
		this.weatherCode = weatherCode;
	}

	public String getCondition() {
		return condition;
	}

	public void setCondition(String condition) {
		this.condition = condition;
	}

	public double getWindSpeed() {
		return windSpeed;
	}

	public void setWindSpeed(double windSpeed) {
		this.windSpeed = windSpeed;
	}

	public int getHumidity() {
		return humidity;
	}

	public void setHumidity(int humidity) {
		this.humidity = humidity;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public LocalDateTime getFetchedAt() {
		return fetchedAt;
	}

	public void setFetchedAt(LocalDateTime fetchedAt) {
		this.fetchedAt = fetchedAt;
	}
}