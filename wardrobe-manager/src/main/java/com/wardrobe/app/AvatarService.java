package com.wardrobe.app;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Base64;
import java.util.Properties;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wardrobe.core.domain.Avatar;
import com.wardrobe.core.ports.IAvatarRepository;
import com.wardrobe.infrastructure.AvatarDAO;

public class AvatarService {

	private final IAvatarRepository repository;
	private final String apiKey;
	private final String apiUrl;
	private final String model;
	private final ObjectMapper mapper = new ObjectMapper();
	private final HttpClient client = HttpClient.newHttpClient();

	// ⬇⬇⬇ Сүүлийн generation-ийн bytes хадгалах ⬇⬇⬇
	// Учир: gpt-image-1 нь URL биш Base64 буцаадаг учир
	// generate -> save flow-руу bytes-ыг хадгалах хэрэгтэй
	private byte[] lastGeneratedBytes;

	public AvatarService(IAvatarRepository repository) {
		this.repository = repository;
		new AvatarDAO().createTableIfNotExists();

		Properties props = new Properties();
		try (InputStream is = getClass().getClassLoader().getResourceAsStream("application.properties")) {
			if (is != null) {
				props.load(is);
			}
		} catch (IOException e) {
			throw new RuntimeException("Failed to load AI config", e);
		}
		this.apiKey = props.getProperty("ai.api.key");
		this.apiUrl = props.getProperty("ai.api.url");
		this.model = props.getProperty("ai.api.model", "gpt-image-1");
	}

	/**
	 * Хэрэглэгчийн өгөгдлөөс prompt үүсгэж AI API-аар зураг авна. gpt-image-1 нь
	 * Base64 image байт буцаадаг. Frontend-руу data URI болгож буцаана:
	 * "data:image/png;base64,XXXX"
	 */
	public String generateAvatar(AvatarMetadata meta) throws IOException, InterruptedException {

		String prompt = buildPrompt(meta);
		System.out.println("[AvatarService] Prompt:\n" + prompt);

		var requestBody = mapper.createObjectNode();
		requestBody.put("model", model); // gpt-image-1
		requestBody.put("prompt", prompt);
		requestBody.put("n", 1);
		requestBody.put("size", "1024x1536"); // Босоо frame
		// quality param нь gpt-image-1-руу шаардлагагүй

		String body = mapper.writeValueAsString(requestBody);

		System.out.println("[AvatarService] Request body:\n" + body);

		HttpRequest request = HttpRequest.newBuilder().uri(URI.create(apiUrl))
				.header("Authorization", "Bearer " + apiKey).header("Content-Type", "application/json")
				.POST(HttpRequest.BodyPublishers.ofString(body)).build();

		HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

		System.out.println("[AvatarService] Status: " + response.statusCode());

		if (response.statusCode() != 200) {
			System.err.println("[AvatarService] Error: " + response.body());
			throw new RuntimeException("AI API error: " + response.body());
		}

		// gpt-image-1 нь b64_json буцаана (DALL-E нь url буцаадаг байсан)
		JsonNode root = mapper.readTree(response.body());
		String base64Image = root.path("data").get(0).path("b64_json").asText();

		// Base64-аас bytes-руу decode
		this.lastGeneratedBytes = Base64.getDecoder().decode(base64Image);

		System.out.println("[AvatarService] Image bytes length: " + lastGeneratedBytes.length);

		// Frontend-ээс харуулахад data URI хэлбэрээр буцаана
		return "data:image/png;base64," + base64Image;
	}

	/**
	 * Avatar-ыг DB-руу хадгалах gpt-image-1 нь URL биш bytes-аар ажилладаг учир
	 * download хэрэггүй
	 */
	public void saveAvatar(Long userId, AvatarMetadata meta, String dataUri) throws IOException, InterruptedException {

		byte[] imageBytes;

		// Хэрэв data URI хэлбэр бол Base64 хэсгийг decode
		if (dataUri != null && dataUri.startsWith("data:")) {
			int commaIndex = dataUri.indexOf(',');
			if (commaIndex > 0) {
				String base64Part = dataUri.substring(commaIndex + 1);
				imageBytes = Base64.getDecoder().decode(base64Part);
			} else {
				throw new RuntimeException("Invalid data URI format");
			}
		}
		// Урьд нь сэгsen lastGeneratedBytes ашиглах (fallback)
		else if (lastGeneratedBytes != null) {
			imageBytes = lastGeneratedBytes;
		} else {
			throw new RuntimeException("No image bytes available to save");
		}

		// dataUri болон lastGeneratedBytes 2-ыг ч хадгалахгүй учир imageUrl null-аар
		Avatar avatar = new Avatar(userId, meta.bodyTypeEn, meta.height, meta.weight, meta.skinTone, meta.hairShape,
				meta.hairLength, meta.hairColor, null, // imageUrl null (gpt-image-1 нь URL буцаадаггүй)
				imageBytes);

		repository.saveOrUpdate(avatar);

		// Хадгалсны дараа cache арилгах
		this.lastGeneratedBytes = null;

		System.out.println("[AvatarService] Saved avatar for user " + userId);
	}

	/**
	 * Хэрэглэгчийн avatar-ыг авах
	 */
	public Avatar getAvatar(Long userId) {
		return repository.findByUserId(userId);
	}

	/**
	 * Хэрэглэгчийн өгөгдлөөс англи prompt үүсгэх gpt-image-1 нь instruction-ыг сайн
	 * дагадаг — энгийн prompt хангалттай
	 */
	private String buildPrompt(AvatarMetadata meta) {
		String bodyGuide = getBodyShapeGuide(meta.bodyTypeEn);
		String skinGuide = getSkinToneGuide(meta.skinTone);
		String hairGuide = buildHairGuide(meta);

		return String.format("""
				A vertical full-body fashion photograph of a single solo female model.

				FRAMING:
				- Full body visible from head to feet.
				- Top of head fully visible with small margin above.
				- Feet fully visible with small margin below.
				- Vertical 9:16 fashion catalog framing.
				- Camera at chest level, front-facing.

				SUBJECT:
				A single young Asian woman, age 22-28, calm neutral expression, looking straight at camera.
				Only one person in the image. No second figure, no twins, no comparison.

				POSE:
				Standing upright, arms relaxed at sides, feet hip-width apart, symmetrical posture.

				CLOTHING:
				Plain black short-sleeve t-shirt and plain black knee-length athletic shorts.
				Barefoot. No accessories, no jewelry, no logos, no patterns.

				BODY: %s
				Approximate height: %s. Approximate weight: %s.

				SKIN: %s

				HAIR: %s. Hair neat, does not cover face.

				BACKGROUND:
				Plain seamless light gray studio background.
				Soft natural shadow under feet only.
				No measurement chart, no ruler, no markings, no text.

				STYLE:
				High quality photorealistic e-commerce fitting model.
				Sharp focus on entire body.
				No watermark, no UI elements.
				""", bodyGuide, safe(meta.height), safe(meta.weight), skinGuide, hairGuide).trim();
	}

	private String getBodyShapeGuide(String bodyTypeEn) {
		if (bodyTypeEn == null)
			return "Natural realistic body proportions";

		return switch (bodyTypeEn.trim().toLowerCase()) {
		case "apple" -> "Apple body shape — rounder fuller midsection, softer waistline, slimmer arms and legs";
		case "pear" -> "Pear body shape — narrower shoulders, defined waist, fuller hips and thighs";
		case "hourglass" ->
			"Hourglass body shape — balanced shoulders and hips, clearly defined narrow waist, curvy silhouette";
		case "rectangle" ->
			"Rectangle body shape — shoulders waist and hips of similar width, athletic straight body line";
		case "triangle" -> "Triangle body shape — narrower shoulders, broader hips, pear-like silhouette";
		case "inverted triangle" ->
			"Inverted triangle body shape — broader shoulders, narrower hips, V-shaped silhouette";
		default -> "Natural realistic body proportions";
		};
	}

	private String getSkinToneGuide(String skinTone) {
		if (skinTone == null)
			return "Natural medium skin tone";

		return switch (skinTone.trim().toUpperCase()) {
		case "FAIR" -> "Very fair warm beige skin tone";
		case "LIGHT" -> "Fair light beige skin tone";
		case "MEDIUM" -> "Light medium neutral beige skin tone";
		case "TAN" -> "Medium warm tan skin tone";
		case "OLIVE" -> "Olive skin tone";
		case "BROWN" -> "Warm brown skin tone";
		case "DARK" -> "Deep warm brown skin tone";
		case "DEEP" -> "Very deep dark skin tone";
		default -> "Natural medium skin tone";
		};
	}

	private String buildHairGuide(AvatarMetadata meta) {
		String hairShape = safe(meta.hairShape);
		String hairLength = safe(meta.hairLength);
		String hairColor = safe(meta.hairColor);
		return String.format("%s %s %s hair", hairLength, hairShape, hairColor).replaceAll("\\s+", " ").trim();
	}

	private String safe(Object value) {
		return value == null ? "not specified" : value.toString().trim();
	}

	public static class AvatarMetadata {
		public String bodyType;
		public String bodyTypeEn;
		public String height;
		public String weight;
		public String skinTone;
		public String hairShape;
		public String hairLength;
		public String hairColor;
	}
}