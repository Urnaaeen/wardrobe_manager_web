package com.wardrobe.web.api;

import java.io.IOException;
import java.io.OutputStream;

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

@WebServlet("/api/avatar/image")
public class AvatarImageApiServlet extends HttpServlet {

	private AvatarService avatarService;

	@Override
	public void init() {
		this.avatarService = ServiceFactory.getInstance().getAvatarService();
	}

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		try {
			HttpSession session = req.getSession(false);
			LoggedInUserDto user = (LoggedInUserDto) session.getAttribute("loggedInUser");

			Avatar avatar = avatarService.getAvatar(user.getId());
			if (avatar == null || avatar.getAiImageBytes() == null) {
				resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
				return;
			}

			resp.setContentType("image/png");
			resp.setContentLength(avatar.getAiImageBytes().length);
			resp.setHeader("Cache-Control", "max-age=3600");

			try (OutputStream out = resp.getOutputStream()) {
				out.write(avatar.getAiImageBytes());
				out.flush();
			}
		} catch (Exception e) {
			e.printStackTrace();
			resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
		}
	}
}