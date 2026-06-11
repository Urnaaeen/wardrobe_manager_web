package com.wardrobe.web;

import java.io.IOException;
import java.io.InputStream;

import com.wardrobe.app.ClothingService;
import com.wardrobe.app.ServiceFactory;
import com.wardrobe.core.domain.Category;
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

@WebServlet("/clothing/new")
@MultipartConfig(fileSizeThreshold = 1024 * 1024, // 1 MB
		maxFileSize = 5 * 1024 * 1024, // 5 MB
		maxRequestSize = 10 * 1024 * 1024 // 10 MB
)
public class ClothingFormServlet extends HttpServlet {

	private ClothingService clothingService;

	@Override
	public void init() {
		this.clothingService = ServiceFactory.getInstance().getClothingService();
	}

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		req.getRequestDispatcher("/WEB-INF/views/clothing-form.jsp").forward(req, resp);
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

		HttpSession session = req.getSession(false);
		LoggedInUserDto user = (LoggedInUserDto) session.getAttribute("loggedInUser");

		try {
			// Form-аас унших
			String name = req.getParameter("name");
			String color = req.getParameter("color");
			String categoryStr = req.getParameter("category");
			String seasonStr = req.getParameter("season");
			String statusStr = req.getParameter("status");

			// Validation
			if (name == null || name.isBlank() || color == null || color.isBlank() || categoryStr == null
					|| categoryStr.isBlank() || seasonStr == null || seasonStr.isBlank() || statusStr == null
					|| statusStr.isBlank()) {
				req.setAttribute("error", "Бүх талбарыг бөглөнө үү");
				req.getRequestDispatcher("/WEB-INF/views/clothing-form.jsp").forward(req, resp);
				return;
			}

			// Enum хөрвүүлэх
			Category category = Category.valueOf(categoryStr);
			Season season = Season.valueOf(seasonStr);
			Status status = Status.valueOf(statusStr);

			// Image унших (заавал биш)
			byte[] imageBytes = null;
			Part imagePart = req.getPart("image");
			if (imagePart != null && imagePart.getSize() > 0) {
				try (InputStream is = imagePart.getInputStream()) {
					imageBytes = is.readAllBytes();
				}
			}

			// Service-руу дамжуулах
			clothingService.addClothing(user.getId(), name.trim(), color.trim(), category, season, status, imageBytes);

			// PRG: Success дараа Closet руу redirect
			resp.sendRedirect(req.getContextPath() + "/clothing");

		} catch (IllegalArgumentException e) {
			req.setAttribute("error", "Буруу утга оруулсан байна: " + e.getMessage());
			req.getRequestDispatcher("/WEB-INF/views/clothing-form.jsp").forward(req, resp);
		} catch (Exception e) {
			e.printStackTrace();
			req.setAttribute("error", "Системийн алдаа гарлаа");
			req.getRequestDispatcher("/WEB-INF/views/clothing-form.jsp").forward(req, resp);
		}
	}
}