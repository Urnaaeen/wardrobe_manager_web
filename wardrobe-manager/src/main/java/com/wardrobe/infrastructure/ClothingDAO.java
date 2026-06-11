package com.wardrobe.infrastructure;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class ClothingDAO {

	public void createTableIfNotExists() {
		String sql = """
				CREATE TABLE IF NOT EXISTS clothing (
				    id       INT AUTO_INCREMENT PRIMARY KEY,
				    user_id  BIGINT NOT NULL,
				    name     VARCHAR(100) NOT NULL,
				    color    VARCHAR(50)  NOT NULL,
				    category VARCHAR(20)  NOT NULL,
				    season   VARCHAR(20)  NOT NULL,
				    status   VARCHAR(20)  NOT NULL DEFAULT 'AVAILABLE',
				    image    BLOB,
				    FOREIGN KEY (user_id) REFERENCES users(id)
				)
				""";

		try (Connection conn = DatabaseConnection.getInstance().getConnection();
				Statement stmt = conn.createStatement()) {
			stmt.execute(sql);
			System.out.println("✅ Clothing table бэлэн!");
		} catch (SQLException e) {
			throw new RuntimeException("Clothing table үүсгэхэд алдаа: " + e.getMessage());
		}
	}
}