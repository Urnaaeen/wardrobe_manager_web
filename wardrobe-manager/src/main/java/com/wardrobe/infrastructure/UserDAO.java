package com.wardrobe.infrastructure;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class UserDAO {

	public void createTableIfNotExists() {
		String sql = """
				CREATE TABLE IF NOT EXISTS users (
				    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
				    username      VARCHAR(50)  NOT NULL UNIQUE,
				    password_hash VARCHAR(100) NOT NULL,
				    role          VARCHAR(20)  NOT NULL DEFAULT 'USER',
				    active        BOOLEAN      NOT NULL DEFAULT TRUE,
				    created_at    TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
				)
				""";

		try (Connection conn = DatabaseConnection.getInstance().getConnection();
				Statement stmt = conn.createStatement()) {
			stmt.execute(sql);
			System.out.println("✅ Users table бэлэн!");
		} catch (SQLException e) {
			throw new RuntimeException("Users table үүсгэхэд алдаа: " + e.getMessage());
		}
	}
}