package com.wardrobe.infrastructure;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.wardrobe.core.domain.Avatar;
import com.wardrobe.core.ports.IAvatarRepository;

public class JdbcAvatarRepository implements IAvatarRepository {

	@Override
	public void saveOrUpdate(Avatar avatar) {
		// H2 — MERGE INTO нь INSERT эсвэл UPDATE автомат хийнэ
		String sql = "MERGE INTO avatar (user_id, body_type, height, weight, "
				+ "skin_tone, hair_shape, hair_length, hair_color, " + "ai_image_url, ai_image_bytes, updated_at) "
				+ "KEY(user_id) " + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)";

		try (Connection conn = DatabaseConnection.getInstance().getConnection();
				PreparedStatement ps = conn.prepareStatement(sql)) {

			ps.setLong(1, avatar.getUserId());
			ps.setString(2, avatar.getBodyType());
			ps.setString(3, avatar.getHeight());
			ps.setString(4, avatar.getWeight());
			ps.setString(5, avatar.getSkinTone());
			ps.setString(6, avatar.getHairShape());
			ps.setString(7, avatar.getHairLength());
			ps.setString(8, avatar.getHairColor());
			ps.setString(9, avatar.getAiImageUrl());
			ps.setBytes(10, avatar.getAiImageBytes());

			ps.executeUpdate();

		} catch (SQLException e) {
			throw new RuntimeException("Failed to save avatar", e);
		}
	}

	@Override
	public Avatar findByUserId(Long userId) {
		String sql = "SELECT * FROM avatar WHERE user_id = ?";

		try (Connection conn = DatabaseConnection.getInstance().getConnection();
				PreparedStatement ps = conn.prepareStatement(sql)) {

			ps.setLong(1, userId);

			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					Avatar avatar = new Avatar();
					avatar.setUserId(rs.getLong("user_id"));
					avatar.setBodyType(rs.getString("body_type"));
					avatar.setHeight(rs.getString("height"));
					avatar.setWeight(rs.getString("weight"));
					avatar.setSkinTone(rs.getString("skin_tone"));
					avatar.setHairShape(rs.getString("hair_shape"));
					avatar.setHairLength(rs.getString("hair_length"));
					avatar.setHairColor(rs.getString("hair_color"));
					avatar.setAiImageUrl(rs.getString("ai_image_url"));
					avatar.setAiImageBytes(rs.getBytes("ai_image_bytes"));
					return avatar;
				}
				return null;
			}
		} catch (SQLException e) {
			throw new RuntimeException("Failed to find avatar", e);
		}
	}

	@Override
	public void delete(Long userId) {
		String sql = "DELETE FROM avatar WHERE user_id = ?";

		try (Connection conn = DatabaseConnection.getInstance().getConnection();
				PreparedStatement ps = conn.prepareStatement(sql)) {

			ps.setLong(1, userId);
			ps.executeUpdate();

		} catch (SQLException e) {
			throw new RuntimeException("Failed to delete avatar", e);
		}
	}
}