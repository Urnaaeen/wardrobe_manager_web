package com.wardrobe.web.api;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/api/logout")
public class LogoutApiServlet extends HttpServlet {

	private final ObjectMapper mapper = new ObjectMapper();

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

		resp.setContentType("application/json");
		resp.setCharacterEncoding("UTF-8");

		// Session байгаа бол устгана
		HttpSession session = req.getSession(false);
		if (session != null) {
			session.invalidate(); // ← Session-ыг бүр мөсөн устгана
		}

		// Success response
		Map<String, Object> response = new HashMap<>();
		response.put("success", true);
		response.put("message", "Амжилттай гарлаа");

		resp.setStatus(HttpServletResponse.SC_OK);
		mapper.writeValue(resp.getWriter(), response);
	}
}