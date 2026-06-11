package com.wardrobe.web.api;

import java.io.IOException;
import java.io.OutputStream;

import com.wardrobe.app.ClothingService;
import com.wardrobe.app.ServiceFactory;
import com.wardrobe.core.domain.ClothingId;
import com.wardrobe.core.dto.LoggedInUserDto;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/api/clothing/image")
public class ClothingImageApiServlet extends HttpServlet {

	private ClothingService clothingService;

	@Override
	public void init() {
		this.clothingService = ServiceFactory.getInstance().getClothingService();
	}

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

		try {
			// Session-аас login user
			HttpSession session = req.getSession(false);
			LoggedInUserDto user = (LoggedInUserDto) session.getAttribute("loggedInUser");

			// ?id=X параметр унших
			String idStr = req.getParameter("id");
			if (idStr == null || idStr.isBlank()) {
				resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
				return;
			}

			int clothingIdInt = Integer.parseInt(idStr);
			ClothingId clothingId = new ClothingId(clothingIdInt);

			// DB-аас image (BLOB) унших
			byte[] image = clothingService.getClothingImage(clothingId, user.getId());

			if (image == null || image.length == 0) {
				resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
				return;
			}

			// Image буцаах
			resp.setContentType("image/jpeg");
			resp.setContentLength(image.length);
			resp.setHeader("Cache-Control", "max-age=3600"); // 1 цаг cache

			try (OutputStream out = resp.getOutputStream()) {
				out.write(image);
				out.flush();
			}

		} catch (NumberFormatException e) {
			resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
		} catch (Exception e) {
			e.printStackTrace();
			resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
		}
	}
}