package com.wardrobe.infrastructure;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import com.wardrobe.core.domain.Outfit;
import com.wardrobe.core.domain.OutfitItem;
import com.wardrobe.core.ports.IOutfitRepository;

public class JdbcOutfitRepository implements IOutfitRepository {

	@Override
	public Long saveOutfit(Outfit outfit) {
		String sql = "INSERT INTO outfit (user_id, name, date) VALUES (?, ?, ?)";

		try (Connection conn = DatabaseConnection.getInstance().getConnection();
				PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

			ps.setLong(1, outfit.getUserId());
			ps.setString(2, outfit.getName());
			ps.setDate(3, outfit.getDate() != null ? Date.valueOf(outfit.getDate()) : null);

			ps.executeUpdate();

			try (ResultSet keys = ps.getGeneratedKeys()) {
				if (keys.next()) {
					Long id = keys.getLong(1);
					outfit.setId(id);
					return id;
				}
			}
			throw new SQLException("Failed to get generated outfit id");

		} catch (SQLException e) {
			throw new RuntimeException("Failed to save outfit", e);
		}
	}

	@Override
	public Outfit findOutfitById(Long outfitId, Long userId) {
		String sql = "SELECT * FROM outfit WHERE id = ? AND user_id = ?";

		try (Connection conn = DatabaseConnection.getInstance().getConnection();
				PreparedStatement ps = conn.prepareStatement(sql)) {

			ps.setLong(1, outfitId);
			ps.setLong(2, userId);

			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return mapOutfitRow(rs);
				}
				return null;
			}
		} catch (SQLException e) {
			throw new RuntimeException("Failed to find outfit", e);
		}
	}

	@Override
	public List<Outfit> findOutfitsByUser(Long userId) {
		String sql = "SELECT * FROM outfit WHERE user_id = ? ORDER BY created_at DESC";
		return queryOutfits(sql, userId, null);
	}

	@Override
	public List<Outfit> findRecentOutfitsByUser(Long userId, int limit) {
		String sql = "SELECT * FROM outfit WHERE user_id = ? ORDER BY created_at DESC LIMIT ?";
		return queryOutfits(sql, userId, limit);
	}

	private List<Outfit> queryOutfits(String sql, Long userId, Integer limit) {
		List<Outfit> outfits = new ArrayList<>();

		try (Connection conn = DatabaseConnection.getInstance().getConnection();
				PreparedStatement ps = conn.prepareStatement(sql)) {

			ps.setLong(1, userId);
			if (limit != null) {
				ps.setInt(2, limit);
			}

			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					outfits.add(mapOutfitRow(rs));
				}
			}
		} catch (SQLException e) {
			throw new RuntimeException("Failed to query outfits", e);
		}
		return outfits;
	}

	@Override
	public void deleteOutfit(Long outfitId, Long userId) {
		String sql = "DELETE FROM outfit WHERE id = ? AND user_id = ?";

		try (Connection conn = DatabaseConnection.getInstance().getConnection();
				PreparedStatement ps = conn.prepareStatement(sql)) {

			ps.setLong(1, outfitId);
			ps.setLong(2, userId);
			ps.executeUpdate();

		} catch (SQLException e) {
			throw new RuntimeException("Failed to delete outfit", e);
		}
	}

	@Override
	public void saveItem(OutfitItem item) {
		String sql = "INSERT INTO outfit_item (outfit_id, clothing_id, slot) VALUES (?, ?, ?)";

		try (Connection conn = DatabaseConnection.getInstance().getConnection();
				PreparedStatement ps = conn.prepareStatement(sql)) {

			ps.setLong(1, item.getOutfitId());
			ps.setInt(2, item.getClothingId());
			ps.setString(3, item.getSlot());
			ps.executeUpdate();

		} catch (SQLException e) {
			throw new RuntimeException("Failed to save outfit item", e);
		}
	}

	@Override
	public List<OutfitItem> findItemsByOutfit(Long outfitId) {
		List<OutfitItem> items = new ArrayList<>();
		String sql = "SELECT * FROM outfit_item WHERE outfit_id = ?";

		try (Connection conn = DatabaseConnection.getInstance().getConnection();
				PreparedStatement ps = conn.prepareStatement(sql)) {

			ps.setLong(1, outfitId);

			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					items.add(new OutfitItem(rs.getLong("id"), rs.getLong("outfit_id"), rs.getInt("clothing_id"),
							rs.getString("slot")));
				}
			}
		} catch (SQLException e) {
			throw new RuntimeException("Failed to find outfit items", e);
		}
		return items;
	}

	@Override
	public void deleteItemsByOutfit(Long outfitId) {
		String sql = "DELETE FROM outfit_item WHERE outfit_id = ?";

		try (Connection conn = DatabaseConnection.getInstance().getConnection();
				PreparedStatement ps = conn.prepareStatement(sql)) {

			ps.setLong(1, outfitId);
			ps.executeUpdate();

		} catch (SQLException e) {
			throw new RuntimeException("Failed to delete outfit items", e);
		}
	}

	private Outfit mapOutfitRow(ResultSet rs) throws SQLException {
		Date dbDate = rs.getDate("date");
		Timestamp createdAt = rs.getTimestamp("created_at");

		Outfit outfit = new Outfit(rs.getLong("id"), rs.getLong("user_id"), rs.getString("name"),
				dbDate != null ? dbDate.toLocalDate() : null, createdAt != null ? createdAt.toLocalDateTime() : null);
		return outfit;
	}
}