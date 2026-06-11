package com.wardrobe.infrastructure;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class OutfitDAO {

	public void createTableIfNotExists() {
		// outfit table
		String outfitSql = "CREATE TABLE IF NOT EXISTS outfit (" + "id BIGINT AUTO_INCREMENT PRIMARY KEY, "
				+ "user_id BIGINT NOT NULL, " + "name VARCHAR(100), " + "date DATE, "
				+ "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
				+ "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE" + ")";

		// outfit_item table — outfit-ийн дотор юу байгааг хадгална
		String itemSql = "CREATE TABLE IF NOT EXISTS outfit_item (" + "id BIGINT AUTO_INCREMENT PRIMARY KEY, "
				+ "outfit_id BIGINT NOT NULL, " + "clothing_id INT NOT NULL, " + "slot VARCHAR(20) NOT NULL, "
				+ "FOREIGN KEY (outfit_id) REFERENCES outfit(id) ON DELETE CASCADE, "
				+ "FOREIGN KEY (clothing_id) REFERENCES clothing(id) ON DELETE CASCADE" + ")";

		try (Connection conn = DatabaseConnection.getInstance().getConnection();
				Statement stmt = conn.createStatement()) {

			stmt.execute(outfitSql);
			stmt.execute(itemSql);

		} catch (SQLException e) {
			throw new RuntimeException("Failed to create outfit tables", e);
		}
	}
}