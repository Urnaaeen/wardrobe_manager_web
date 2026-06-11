package com.wardrobe.web.api;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wardrobe.app.OutfitService;
import com.wardrobe.app.ServiceFactory;
import com.wardrobe.core.domain.Outfit;
import com.wardrobe.core.domain.OutfitItem;
import com.wardrobe.core.dto.LoggedInUserDto;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/api/outfit")
public class OutfitApiServlet extends HttpServlet {

	private OutfitService outfitService;
	private final ObjectMapper mapper = new ObjectMapper();

	@Override
	public void init() {
		this.outfitService = ServiceFactory.getInstance().getOutfitService();
	}

	/**
	 * GET /api/outfit — Бүх outfit GET /api/outfit?id=X — Нэг outfit (slot-уудтай)
	 * GET /api/outfit?recent=N — Сүүлийн N outfit
	 */
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

		resp.setContentType("application/json");
		resp.setCharacterEncoding("UTF-8");

		try {
			HttpSession session = req.getSession(false);
			LoggedInUserDto user = (LoggedInUserDto) session.getAttribute("loggedInUser");

			String idStr = req.getParameter("id");
			String recentStr = req.getParameter("recent");

			if (idStr != null && !idStr.isBlank()) {
				Long outfitId = Long.parseLong(idStr);
				Outfit outfit = outfitService.getOutfitById(outfitId, user.getId());

				if (outfit == null) {
					resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
					Map<String, Object> err = new HashMap<>();
					err.put("success", false);
					err.put("error", "Outfit олдсонгүй");
					mapper.writeValue(resp.getWriter(), err);
					return;
				}

				Map<String, Object> response = new HashMap<>();
				response.put("success", true);
				response.put("outfit", outfitToMap(outfit));
				mapper.writeValue(resp.getWriter(), response);
				return;
			}

			// Бүх / сүүлийн outfit
			List<Outfit> outfits;
			if (recentStr != null) {
				int limit = Integer.parseInt(recentStr);
				outfits = outfitService.getRecentOutfits(user.getId(), limit);
			} else {
				outfits = outfitService.getAllOutfits(user.getId());
			}

			List<Map<String, Object>> result = new ArrayList<>();
			for (Outfit o : outfits) {
				result.add(outfitToMap(o));
			}

			Map<String, Object> response = new HashMap<>();
			response.put("success", true);
			response.put("outfits", result);
			mapper.writeValue(resp.getWriter(), response);

		} catch (Exception e) {
			e.printStackTrace();
			resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
		}
	}

	/**
	 * POST /api/outfit — Шинэ outfit үүсгэх Body: { name, date, items: [{
	 * clothingId, slot }, ...] }
	 */
	@Override
	@SuppressWarnings("unchecked")
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

		resp.setContentType("application/json");
		resp.setCharacterEncoding("UTF-8");

		try {
			HttpSession session = req.getSession(false);
			LoggedInUserDto user = (LoggedInUserDto) session.getAttribute("loggedInUser");

			Map<String, Object> body = mapper.readValue(req.getInputStream(), Map.class);

			String name = (String) body.get("name");
			String dateStr = (String) body.get("date");
			List<Map<String, Object>> itemsList = (List<Map<String, Object>>) body.get("items");

			LocalDate date = (dateStr != null && !dateStr.isBlank()) ? LocalDate.parse(dateStr) : null;

			// Items үүсгэх
			List<OutfitItem> items = new ArrayList<>();
			if (itemsList != null) {
				for (Map<String, Object> itemData : itemsList) {
					Integer clothingId = (Integer) itemData.get("clothingId");
					String slot = (String) itemData.get("slot");
					if (clothingId != null && slot != null) {
						items.add(new OutfitItem(null, clothingId, slot));
					}
				}
			}

			Long outfitId = outfitService.createOutfit(user.getId(), name, date, items);

			Map<String, Object> response = new HashMap<>();
			response.put("success", true);
			response.put("outfitId", outfitId);
			response.put("message", "Outfit амжилттай хадгалагдлаа");
			mapper.writeValue(resp.getWriter(), response);

		} catch (Exception e) {
			e.printStackTrace();
			resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			Map<String, Object> err = new HashMap<>();
			err.put("success", false);
			err.put("error", e.getMessage());
			mapper.writeValue(resp.getWriter(), err);
		}
	}

	/**
	 * DELETE /api/outfit?id=X — Outfit устгах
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
				return;
			}

			Long outfitId = Long.parseLong(idStr);
			outfitService.deleteOutfit(outfitId, user.getId());

			Map<String, Object> response = new HashMap<>();
			response.put("success", true);
			response.put("message", "Outfit устгагдлаа");
			mapper.writeValue(resp.getWriter(), response);

		} catch (Exception e) {
			e.printStackTrace();
			resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
		}
	}

	/**
	 * Outfit-ыг JSON Map болгох
	 */
	private Map<String, Object> outfitToMap(Outfit outfit) {
		Map<String, Object> map = new HashMap<>();
		map.put("id", outfit.getId());
		map.put("name", outfit.getName());
		map.put("date", outfit.getDate() != null ? outfit.getDate().toString() : null);
		map.put("createdAt", outfit.getCreatedAt() != null ? outfit.getCreatedAt().toString() : null);

		List<Map<String, Object>> itemsList = new ArrayList<>();
		for (OutfitItem item : outfit.getItems()) {
			Map<String, Object> itemMap = new HashMap<>();
			itemMap.put("id", item.getId());
			itemMap.put("clothingId", item.getClothingId());
			itemMap.put("slot", item.getSlot());
			itemsList.add(itemMap);
		}
		map.put("items", itemsList);

		return map;
	}
}