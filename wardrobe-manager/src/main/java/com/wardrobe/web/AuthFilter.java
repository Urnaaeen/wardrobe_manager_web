package com.wardrobe.web;

import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebFilter(urlPatterns = { "/dashboard", "/create", "/clothing", "/clothing/*", "/api/clothing", "/api/clothing/*",
		"/api/outfit", "/api/outfit/*", "/api/avatar", "/api/avatar/*" })
public class AuthFilter implements Filter {

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {

		HttpServletRequest req = (HttpServletRequest) request;
		HttpServletResponse resp = (HttpServletResponse) response;

		HttpSession session = req.getSession(false);
		boolean loggedIn = (session != null && session.getAttribute("loggedInUser") != null);

		if (!loggedIn) {
			if (req.getRequestURI().contains("/api/")) {
				resp.setContentType("application/json");
				resp.setCharacterEncoding("UTF-8");
				resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
				resp.getWriter().write("{\"success\":false,\"error\":\"Login шаардлагатай\"}");
				return;
			}

			resp.sendRedirect(req.getContextPath() + "/login");
			return;
		}

		chain.doFilter(request, response);
	}
}