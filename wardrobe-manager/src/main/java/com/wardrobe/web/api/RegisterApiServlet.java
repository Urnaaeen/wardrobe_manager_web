package com.wardrobe.web.api;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;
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

@WebServlet("/api/register")
public class RegisterApiServlet extends HttpServlet {

	private AuthService authService;
	private final ObjectMapper mapper = new ObjectMapper();

	@Override
	public void init() {
		this.authService = ServiceFactory.getInstance().getAuthService();
	}

	@Override
	@SuppressWarnings("unchecked")
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

		resp.setContentType("application/json");
		resp.setCharacterEncoding("UTF-8");

		try {
			// JSON body уншина
			Map<String, String> body = mapper.readValue(req.getInputStream(), Map.class);

			String username = body.get("username");
			String password = body.get("password");
			String passwordConfirm = body.get("passwordConfirm");

			// AuthService-руу дамжуулна
			RegisterRequest registerReq = new RegisterRequest(username, password, passwordConfirm);
			LoggedInUserDto user = authService.register(registerReq);

			// Auto-login: session үүсгэнэ
			HttpSession session = req.getSession();
			session.setAttribute("loggedInUser", user);
			session.setMaxInactiveInterval(30 * 60);

			// Success response
			Map<String, Object> response = new HashMap<>();
			response.put("success", true);

			Map<String, Object> userMap = new HashMap<>();
			userMap.put("id", user.getId());
			userMap.put("username", user.getUsername());
			userMap.put("role", user.getRole());
			response.put("user", userMap);

			resp.setStatus(HttpServletResponse.SC_OK);
			mapper.writeValue(resp.getWriter(), response);

		} catch (AuthException e) {
			// Validation алдаа
			Map<String, Object> response = new HashMap<>();
			response.put("success", false);
			response.put("error", e.getMessage());

			resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			mapper.writeValue(resp.getWriter(), response);

		} catch (Exception e) {
			// Системийн алдаа
			e.printStackTrace();
			Map<String, Object> response = new HashMap<>();
			response.put("success", false);
			response.put("error", "Системийн алдаа гарлаа");

			resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			mapper.writeValue(resp.getWriter(), response);
		}
	}
}