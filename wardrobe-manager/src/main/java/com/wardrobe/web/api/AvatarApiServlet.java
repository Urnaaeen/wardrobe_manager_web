package com.wardrobe.web.api;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wardrobe.app.AvatarService;
import com.wardrobe.app.ServiceFactory;
import com.wardrobe.core.domain.Avatar;
import com.wardrobe.core.dto.LoggedInUserDto;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/api/avatar/*") // ← Wildcard
public class AvatarApiServlet extends HttpServlet {

	private AvatarService avatarService;
	private final ObjectMapper mapper = new ObjectMapper();

	@Override
	public void init() {
		this.avatarService = ServiceFactory.getInstance().getAvatarService();
	}

	/**
	 * GET /api/avatar — Хэрэглэгчийн avatar авах
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

		resp.setContentType("application/json");
		resp.setCharacterEncoding("UTF-8");

		try {
			HttpSession session = req.getSession(false);
			LoggedInUserDto user = (LoggedInUserDto) session.getAttribute("loggedInUser");

			Avatar avatar = avatarService.getAvatar(user.getId());

			Map<String, Object> response = new HashMap<>();
			if (avatar == null) {
				response.put("success", true);
				response.put("avatar", null);
			} else {
				Map<String, Object> avatarData = new HashMap<>();
				avatarData.put("bodyType", avatar.getBodyType());
				avatarData.put("height", avatar.getHeight());
				avatarData.put("weight", avatar.getWeight());
				avatarData.put("skinTone", avatar.getSkinTone());
				avatarData.put("hairShape", avatar.getHairShape());
				avatarData.put("hairLength", avatar.getHairLength());
				avatarData.put("hairColor", avatar.getHairColor());
				avatarData.put("hasImage", avatar.getAiImageBytes() != null && avatar.getAiImageBytes().length > 0);

				response.put("success", true);
				response.put("avatar", avatarData);
			}
			resp.setStatus(HttpServletResponse.SC_OK);
			mapper.writeValue(resp.getWriter(), response);

		} catch (Exception e) {
			e.printStackTrace();
			resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			Map<String, Object> err = new HashMap<>();
			err.put("success", false);
			err.put("error", "Системийн алдаа гарлаа");
			mapper.writeValue(resp.getWriter(), err);
		}
	}

	/**
	 * POST /api/avatar/generate — AI-аар үүсгэх POST /api/avatar/save — DB-д
	 * хадгалах
	 */
	@Override
	@SuppressWarnings("unchecked")
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

		resp.setContentType("application/json");
		resp.setCharacterEncoding("UTF-8");

		String path = req.getPathInfo(); // "/generate" эсвэл "/save"

		try {
			HttpSession session = req.getSession(false);
			LoggedInUserDto user = (LoggedInUserDto) session.getAttribute("loggedInUser");

			Map<String, Object> body = mapper.readValue(req.getInputStream(), Map.class);

			AvatarService.AvatarMetadata meta = new AvatarService.AvatarMetadata();
			meta.bodyType = (String) body.get("bodyType");
			meta.bodyTypeEn = (String) body.get("bodyTypeEn");
			meta.height = (String) body.get("height");
			meta.weight = (String) body.get("weight");
			meta.skinTone = (String) body.get("skinTone");
			meta.hairShape = (String) body.get("hairShape");
			meta.hairLength = (String) body.get("hairLength");
			meta.hairColor = (String) body.get("hairColor");

			if ("/generate".equals(path)) {
				// AI-аар зураг үүсгэнэ
				String imageUrl = avatarService.generateAvatar(meta);

				Map<String, Object> response = new HashMap<>();
				response.put("success", true);
				response.put("imageUrl", imageUrl);
				resp.setStatus(HttpServletResponse.SC_OK);
				mapper.writeValue(resp.getWriter(), response);

			} else if ("/save".equals(path)) {
				// DB-д хадгалах
				String imageUrl = (String) body.get("imageUrl");
				if (imageUrl == null || imageUrl.isBlank()) {
					resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
					Map<String, Object> err = new HashMap<>();
					err.put("success", false);
					err.put("error", "Image URL хэрэгтэй");
					mapper.writeValue(resp.getWriter(), err);
					return;
				}

				avatarService.saveAvatar(user.getId(), meta, imageUrl);

				Map<String, Object> response = new HashMap<>();
				response.put("success", true);
				response.put("message", "Model амжилттай хадгалагдлаа");
				resp.setStatus(HttpServletResponse.SC_OK);
				mapper.writeValue(resp.getWriter(), response);

			} else {
				resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
				Map<String, Object> err = new HashMap<>();
				err.put("success", false);
				err.put("error", "Endpoint олдсонгүй");
				mapper.writeValue(resp.getWriter(), err);
			}

		} catch (Exception e) {
			e.printStackTrace();
			resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			Map<String, Object> err = new HashMap<>();
			err.put("success", false);
			err.put("error", "Model үүсгэхэд алдаа гарлаа: " + e.getMessage());
			mapper.writeValue(resp.getWriter(), err);
		}
	}
}