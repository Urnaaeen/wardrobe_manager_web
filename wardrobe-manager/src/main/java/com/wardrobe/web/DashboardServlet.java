package com.wardrobe.web;

import java.io.IOException;
import java.util.List;

import com.wardrobe.app.ClothingService;
import com.wardrobe.app.ServiceFactory;
import com.wardrobe.core.domain.Clothing;
import com.wardrobe.core.dto.LoggedInUserDto;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

	private ClothingService clothingService;

	@Override
	public void init() {
		this.clothingService = ServiceFactory.getInstance().getClothingService();
	}

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

		HttpSession session = req.getSession(false);
		LoggedInUserDto user = (LoggedInUserDto) session.getAttribute("loggedInUser");

		// Trending = сүүлийн 3 хувцас
		List<Clothing> trending = clothingService.getRecentClothing(user.getId(), 3);

		// My Outfits = сүүлийн 6 хувцас
		List<Clothing> myOutfits = clothingService.getRecentClothing(user.getId(), 6);

		req.setAttribute("trending", trending);
		req.setAttribute("myOutfits", myOutfits);

		req.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(req, resp);
	}
}