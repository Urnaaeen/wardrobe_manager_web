package com.wardrobe.infrastructure;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class AvatarDAO {

	public void createTableIfNotExists() {
		String sql = "CREATE TABLE IF NOT EXISTS avatar (" + "user_id BIGINT PRIMARY KEY, " + // ← Нэг user → нэг avatar
				"body_type VARCHAR(50), " + "height VARCHAR(50), " + "weight VARCHAR(50), " + "skin_tone VARCHAR(50), "
				+ "hair_shape VARCHAR(50), " + "hair_length VARCHAR(50), " + "hair_color VARCHAR(50), "
				+ "ai_image_url VARCHAR(2000), " + "ai_image_bytes BLOB, "
				+ "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
				+ "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE" + ")";

		try (Connection conn = DatabaseConnection.getInstance().getConnection();
				Statement stmt = conn.createStatement()) {
			stmt.execute(sql);
		} catch (SQLException e) {
			throw new RuntimeException("Failed to create avatar table", e);
		}
	}
}