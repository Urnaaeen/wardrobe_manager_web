package com.wardrobe.web;

import java.io.IOException;

import com.wardrobe.app.ServiceFactory;
import com.wardrobe.core.dto.LoggedInUserDto;
import com.wardrobe.core.dto.RegisterRequest;
import com.wardrobe.core.service.AuthException;
import com.wardrobe.core.service.AuthService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

	private AuthService authService;

	@Override
	public void init() {
		this.authService = ServiceFactory.getInstance().getAuthService();
	}

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

		String username = req.getParameter("username");
		String password = req.getParameter("password");
		String passwordConfirm = req.getParameter("passwordConfirm");

		try {
			RegisterRequest registerReq = new RegisterRequest(username, password, passwordConfirm);
			LoggedInUserDto user = authService.register(registerReq);

			// Бүртгэл амжилттай — auto-login (session үүсгэнэ)
			HttpSession session = req.getSession();
			session.setAttribute("loggedInUser", user);
			session.setMaxInactiveInterval(30 * 60);

			// PRG: dashboard руу redirect
			resp.sendRedirect(req.getContextPath() + "/dashboard");

		} catch (AuthException e) {
			req.setAttribute("error", e.getMessage());
			req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
		}
	}
}