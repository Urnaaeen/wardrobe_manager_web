package com.wardrobe.web.api;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wardrobe.app.ClothingService;
import com.wardrobe.app.ServiceFactory;
import com.wardrobe.core.domain.Category;
import com.wardrobe.core.domain.Clothing;
import com.wardrobe.core.domain.ClothingId;
import com.wardrobe.core.domain.Season;
import com.wardrobe.core.domain.Status;
import com.wardrobe.core.dto.LoggedInUserDto;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

@WebServlet("/api/clothing")
@MultipartConfig(fileSizeThreshold = 1024 * 1024, maxFileSize = 5 * 1024 * 1024, maxRequestSize = 10 * 1024 * 1024)
public class ClothingApiServlet extends HttpServlet {

	private ClothingService clothingService;
	private final ObjectMapper mapper = new ObjectMapper();

	@Override
	public void init() {
		this.clothingService = ServiceFactory.getInstance().getClothingService();
	}

	/**
	 * GET /api/clothing — Жагсаалт GET /api/clothing?id=X — Нэг хувцас
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

		resp.setContentType("application/json");
		resp.setCharacterEncoding("UTF-8");

		try {
			HttpSession session = req.getSession(false);
			LoggedInUserDto user = (LoggedInUserDto) session.getAttribute("loggedInUser");

			String idStr = req.getParameter("id");

			if (idStr != null && !idStr.isBlank()) {
				// ┌─── Single clothing by ID ───┐
				int idValue = Integer.parseInt(idStr);
				Clothing clothing = clothingService.getClothingById(new ClothingId(idValue), user.getId());

				if (clothing == null) {
					resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
					Map<String, Object> err = new HashMap<>();
					err.put("success", false);
					err.put("error", "Хувцас олдсонгүй");
					mapper.writeValue(resp.getWriter(), err);
					return;
				}

				Map<String, Object> item = new HashMap<>();
				item.put("id", clothing.getId().getValue());
				item.put("name", clothing.getName());
				item.put("color", clothing.getColor());
				item.put("category", clothing.getCategory().toString());
				item.put("season", clothing.getSeason().toString());
				item.put("status", clothing.getStatus().toString());
				item.put("hasImage", clothing.getImage() != null && clothing.getImage().length > 0);

				Map<String, Object> response = new HashMap<>();
				response.put("success", true);
				response.put("clothing", item);

				resp.setStatus(HttpServletResponse.SC_OK);
				mapper.writeValue(resp.getWriter(), response);
				return;
			}

			// ┌─── All clothing ───┐
			List<Clothing> clothingList = clothingService.getAllClothing(user.getId());
			List<Map<String, Object>> result = new ArrayList<>();
			for (Clothing c : clothingList) {
				Map<String, Object> item = new HashMap<>();
				item.put("id", c.getId().getValue());
				item.put("name", c.getName());
				item.put("color", c.getColor());
				item.put("category", c.getCategory().toString());
				item.put("season", c.getSeason().toString());
				item.put("status", c.getStatus().toString());
				item.put("hasImage", c.getImage() != null && c.getImage().length > 0);
				result.add(item);
			}

			Map<String, Object> response = new HashMap<>();
			response.put("success", true);
			response.put("clothing", result);
			resp.setStatus(HttpServletResponse.SC_OK);
			mapper.writeValue(resp.getWriter(), response);

		} catch (NumberFormatException e) {
			resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			Map<String, Object> err = new HashMap<>();
			err.put("success", false);
			err.put("error", "ID буруу");
			mapper.writeValue(resp.getWriter(), err);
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
	 * POST /api/clothing — Шинэ хувцас нэмэх POST /api/clothing + _method=PUT —
	 * Хувцас засах
	 */
	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

		// Method override шалгах (PUT-ыг multipart-аар дамжуулах боломжтой)
		String methodOverride = req.getParameter("_method");
		if ("PUT".equalsIgnoreCase(methodOverride)) {
			handleUpdate(req, resp);
			return;
		}

		resp.setContentType("application/json");
		resp.setCharacterEncoding("UTF-8");

		try {
			HttpSession session = req.getSession(false);
			LoggedInUserDto user = (LoggedInUserDto) session.getAttribute("loggedInUser");

			String name = req.getParameter("name");
			String color = req.getParameter("color");
			String categoryStr = req.getParameter("category");
			String seasonStr = req.getParameter("season");
			String statusStr = req.getParameter("status");

			if (name == null || name.isBlank() || color == null || color.isBlank() || categoryStr == null
					|| seasonStr == null || statusStr == null) {

				resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
				Map<String, Object> response = new HashMap<>();
				response.put("success", false);
				response.put("error", "Бүх талбарыг бөглөнө үү");
				mapper.writeValue(resp.getWriter(), response);
				return;
			}

			Category category = Category.valueOf(categoryStr);
			Season season = Season.valueOf(seasonStr);
			Status status = Status.valueOf(statusStr);

			byte[] imageBytes = null;
			Part imagePart = req.getPart("image");
			if (imagePart != null && imagePart.getSize() > 0) {
				try (InputStream is = imagePart.getInputStream()) {
					imageBytes = is.readAllBytes();
				}
			}

			clothingService.addClothing(user.getId(), name.trim(), color.trim(), category, season, status, imageBytes);

			Map<String, Object> response = new HashMap<>();
			response.put("success", true);
			response.put("message", "Хувцас амжилттай нэмэгдлээ");
			resp.setStatus(HttpServletResponse.SC_OK);
			mapper.writeValue(resp.getWriter(), response);

		} catch (IllegalArgumentException e) {
			resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			Map<String, Object> response = new HashMap<>();
			response.put("success", false);
			response.put("error", "Буруу утга оруулсан байна: " + e.getMessage());
			mapper.writeValue(resp.getWriter(), response);

		} catch (Exception e) {
			e.printStackTrace();
			resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			Map<String, Object> response = new HashMap<>();
			response.put("success", false);
			response.put("error", "Системийн алдаа гарлаа");
			mapper.writeValue(resp.getWriter(), response);
		}
	}

	/**
	 * Хувцас засах — POST + _method=PUT хэлбэрээр дуудагдана
	 */
	private void handleUpdate(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

		resp.setContentType("application/json");
		resp.setCharacterEncoding("UTF-8");

		try {
			HttpSession session = req.getSession(false);
			LoggedInUserDto user = (LoggedInUserDto) session.getAttribute("loggedInUser");

			String idStr = req.getParameter("id");
			String name = req.getParameter("name");
			String color = req.getParameter("color");
			String categoryStr = req.getParameter("category");
			String seasonStr = req.getParameter("season");
			String statusStr = req.getParameter("status");

			if (idStr == null || name == null || name.isBlank() || color == null || color.isBlank()
					|| categoryStr == null || seasonStr == null || statusStr == null) {

				resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
				Map<String, Object> err = new HashMap<>();
				err.put("success", false);
				err.put("error", "Бүх талбарыг бөглөнө үү");
				mapper.writeValue(resp.getWriter(), err);
				return;
			}

			int idValue = Integer.parseInt(idStr);
			Category category = Category.valueOf(categoryStr);
			Season season = Season.valueOf(seasonStr);
			Status status = Status.valueOf(statusStr);

			// Image — заавал биш. Шинэ зураг ирээгүй бол хуучин image-ыг хадгалах.
			byte[] imageBytes = null;
			Part imagePart = req.getPart("image");
			if (imagePart != null && imagePart.getSize() > 0) {
				try (InputStream is = imagePart.getInputStream()) {
					imageBytes = is.readAllBytes();
				}
			} else {
				Clothing existing = clothingService.getClothingById(new ClothingId(idValue), user.getId());
				if (existing != null) {
					imageBytes = existing.getImage();
				}
			}

			clothingService.updateClothing(idValue, user.getId(), name.trim(), color.trim(), category, season, status,
					imageBytes);

			Map<String, Object> response = new HashMap<>();
			response.put("success", true);
			response.put("message", "Хувцас амжилттай шинэчлэгдлээ");
			resp.setStatus(HttpServletResponse.SC_OK);
			mapper.writeValue(resp.getWriter(), response);

		} catch (IllegalArgumentException e) {
			resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			Map<String, Object> err = new HashMap<>();
			err.put("success", false);
			err.put("error", "Буруу утга");
			mapper.writeValue(resp.getWriter(), err);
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
	 * DELETE /api/clothing?id=X — Хувцас устгах
	 */
	@Override
	protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

		resp.setContentType("application/json");
		resp.setCharacterEncoding("UTF-8");

		try {
			HttpSession session = req.getSession(false);
			LoggedInUserDto user = (LoggedInUserDto) session.getAttribute("loggedInUser");

			String idStr = req.getParameter("id");
			if (idStr == null || idStr.isBlank()) {
				resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
				Map<String, Object> err = new HashMap<>();
				err.put("success", false);
				err.put("error", "ID байхгүй");
				mapper.writeValue(resp.getWriter(), err);
				return;
			}

			int idValue = Integer.parseInt(idStr);

			clothingService.deleteClothing(idValue, user.getId());

			Map<String, Object> response = new HashMap<>();
			response.put("success", true);
			response.put("message", "Хувцас амжилттай устгагдлаа");
			resp.setStatus(HttpServletResponse.SC_OK);
			mapper.writeValue(resp.getWriter(), response);

		} catch (NumberFormatException e) {
			resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			Map<String, Object> err = new HashMap<>();
			err.put("success", false);
			err.put("error", "ID буруу");
			mapper.writeValue(resp.getWriter(), err);
		} catch (Exception e) {
			e.printStackTrace();
			resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			Map<String, Object> err = new HashMap<>();
			err.put("success", false);
			err.put("error", "Системийн алдаа гарлаа");
			mapper.writeValue(resp.getWriter(), err);
		}
	}
}