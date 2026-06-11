package com.wardrobe.infrastructure;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

import com.wardrobe.core.domain.User;
import com.wardrobe.core.ports.IUserRepository;

public class JdbcUserRepository implements IUserRepository {

	@Override
	public Optional<User> findByUsername(String username) {
		String sql = "SELECT id, username, password_hash, role, active " + "FROM users WHERE username = ?";

		try (Connection conn = DatabaseConnection.getInstance().getConnection();
				PreparedStatement ps = conn.prepareStatement(sql)) {

			ps.setString(1, username);

			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					User user = new User(rs.getLong("id"), rs.getString("username"), rs.getString("password_hash"),
							rs.getString("role"), rs.getBoolean("active"));
					return Optional.of(user);
				}
				return Optional.empty();
			}
		} catch (SQLException e) {
			throw new RuntimeException("User хайхад алдаа: " + e.getMessage());
		}
	}

	@Override
	public boolean existsByUsername(String username) {
		String sql = "SELECT COUNT(*) FROM users WHERE username = ?";

		try (Connection conn = DatabaseConnection.getInstance().getConnection();
				PreparedStatement ps = conn.prepareStatement(sql)) {

			ps.setString(1, username);

			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return rs.getInt(1) > 0;
				}
				return false;
			}
		} catch (SQLException e) {
			throw new RuntimeException("Шалгахад алдаа: " + e.getMessage());
		}
	}

	@Override
	public User save(User user) {
		String sql = "INSERT INTO users (username, password_hash, role, active) " + "VALUES (?, ?, ?, ?)";

		try (Connection conn = DatabaseConnection.getInstance().getConnection();
				PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

			ps.setString(1, user.getUsername());
			ps.setString(2, user.getPasswordHash());
			ps.setString(3, user.getRole());
			ps.setBoolean(4, user.isActive());
			ps.executeUpdate();

			try (ResultSet keys = ps.getGeneratedKeys()) {
				if (keys.next()) {
					user.setId(keys.getLong(1));
				}
			}
			return user;
		} catch (SQLException e) {
			throw new RuntimeException("User хадгалахад алдаа: " + e.getMessage());
		}
	}
}