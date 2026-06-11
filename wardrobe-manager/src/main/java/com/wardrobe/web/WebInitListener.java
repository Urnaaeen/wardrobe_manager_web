package com.wardrobe.web;

import com.wardrobe.app.ServiceFactory;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class WebInitListener implements ServletContextListener {

	@Override
	public void contextInitialized(ServletContextEvent sce) {
		System.out.println("🚀 Web app starting...");

		// ServiceFactory дуудах нь database table-уудыг үүсгэнэ
		// (ClothingService constructor дотор UserDAO, ClothingDAO дуудаж табл үүсгэдэг)
		ServiceFactory.getInstance();

		System.out.println("✅ Web app ready!");
	}

	@Override
	public void contextDestroyed(ServletContextEvent sce) {
		System.out.println("🛑 Web app stopping...");
	}
}