package com.wardrobe.infrastructure;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DatabaseConnection {

	private static final DatabaseConnection INSTANCE = new DatabaseConnection();

	private final String url;
	private final String user;
	private final String password;

	private DatabaseConnection() {
		try {
			Properties props = new Properties();
			InputStream input = getClass().getClassLoader().getResourceAsStream("database.properties");
			if (input == null) {
				throw new RuntimeException("database.properties файл олдсонгүй!");
			}
			props.load(input);

			String driver = props.getProperty("db.driver");
			this.url = props.getProperty("db.url");
			this.user = props.getProperty("db.user");
			this.password = props.getProperty("db.password");

			Class.forName(driver);

			System.out.println("✅ Database driver loaded!");
		} catch (IOException | ClassNotFoundException e) {
			throw new RuntimeException("Database init алдаа: " + e.getMessage());
		}
	}

	public static DatabaseConnection getInstance() {
		return INSTANCE;
	}

	public Connection getConnection() throws SQLException {
		return DriverManager.getConnection(url, user, password);
	}
}