package com.wardrobe.web;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

import com.wardrobe.app.ClothingService;
import com.wardrobe.app.ServiceFactory;
import com.wardrobe.core.domain.Category;
import com.wardrobe.core.domain.Clothing;
import com.wardrobe.core.domain.Season;
import com.wardrobe.core.domain.Status;
import com.wardrobe.core.dto.LoggedInUserDto;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/clothing")
public class ClothingServlet extends HttpServlet {

	private ClothingService clothingService;

	@Override
	public void init() {
		this.clothingService = ServiceFactory.getInstance().getClothingService();
	}

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

		HttpSession session = req.getSession(false);
		LoggedInUserDto user = (LoggedInUserDto) session.getAttribute("loggedInUser");

		String categoryParam = req.getParameter("category");
		String seasonParam = req.getParameter("season");
		String statusParam = req.getParameter("status");
		String searchParam = req.getParameter("search");

		// Бүх хувцас авах
		List<Clothing> list = clothingService.getAllClothing(user.getId());

		// Category filter
		if (categoryParam != null && !categoryParam.isBlank()) {
			try {
				Category cat = Category.valueOf(categoryParam);
				list = list.stream().filter(c -> c.getCategory() == cat).collect(Collectors.toList());
			} catch (IllegalArgumentException ignored) {
			}
		}

		// Season filter
		if (seasonParam != null && !seasonParam.isBlank()) {
			try {
				Season s = Season.valueOf(seasonParam);
				list = list.stream().filter(c -> c.getSeason() == s).collect(Collectors.toList());
			} catch (IllegalArgumentException ignored) {
			}
		}

		// Status filter
		if (statusParam != null && !statusParam.isBlank()) {
			try {
				Status st = Status.valueOf(statusParam);
				list = list.stream().filter(c -> c.getStatus() == st).collect(Collectors.toList());
			} catch (IllegalArgumentException ignored) {
			}
		}

		// Search filter (in-memory)
		if (searchParam != null && !searchParam.isBlank()) {
			String q = searchParam.toLowerCase().trim();
			list = list.stream()
					.filter(c -> c.getName().toLowerCase().contains(q) || c.getColor().toLowerCase().contains(q))
					.collect(Collectors.toList());
		}

		req.setAttribute("clothingList", list);
		req.getRequestDispatcher("/WEB-INF/views/clothing.jsp").forward(req, resp);
	}
}