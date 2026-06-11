package com.wardrobe.infrastructure;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.wardrobe.core.domain.Category;
import com.wardrobe.core.domain.Clothing;
import com.wardrobe.core.domain.ClothingId;
import com.wardrobe.core.domain.ClothingNotFoundException;
import com.wardrobe.core.domain.Season;
import com.wardrobe.core.domain.Status;
import com.wardrobe.core.ports.IClothingRepository;

public class JdbcClothingRepository implements IClothingRepository {

	@Override
	public void save(Clothing clothing) {
		String sql = "INSERT INTO clothing (user_id, name, color, category, season, status, image) "
				+ "VALUES (?, ?, ?, ?, ?, ?, ?)";

		try (Connection conn = DatabaseConnection.getInstance().getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setLong(1, clothing.getUserId());
			stmt.setString(2, clothing.getName());
			stmt.setString(3, clothing.getColor());
			stmt.setString(4, clothing.getCategory().name());
			stmt.setString(5, clothing.getSeason().name());
			stmt.setString(6, clothing.getStatus().name());
			stmt.setBytes(7, clothing.getImage());
			stmt.executeUpdate();
		} catch (SQLException e) {
			throw new RuntimeException("Хадгалахад алдаа: " + e.getMessage());
		}
	}

	@Override
	public List<Clothing> findAllByUser(Long userId) {
		List<Clothing> list = new ArrayList<>();
		String sql = "SELECT * FROM clothing WHERE user_id = ?";

		try (Connection conn = DatabaseConnection.getInstance().getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setLong(1, userId);

			try (ResultSet rs = stmt.executeQuery()) {
				while (rs.next()) {
					list.add(mapRow(rs));
				}
			}
		} catch (SQLException e) {
			throw new RuntimeException("Уншихад алдаа: " + e.getMessage());
		}
		return list;
	}

	@Override
	public Clothing findByIdAndUser(ClothingId id, Long userId) {
		String sql = "SELECT * FROM clothing WHERE id = ? AND user_id = ?";

		try (Connection conn = DatabaseConnection.getInstance().getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setInt(1, id.getValue());
			stmt.setLong(2, userId);

			try (ResultSet rs = stmt.executeQuery()) {
				if (rs.next()) {
					return mapRow(rs);
				}
				throw new ClothingNotFoundException(id);
			}
		} catch (SQLException e) {
			throw new RuntimeException("Хайхад алдаа: " + e.getMessage());
		}
	}

	@Override
	public void updateStatus(ClothingId id, Long userId, Status status) {
		String sql = "UPDATE clothing SET status = ? WHERE id = ? AND user_id = ?";

		try (Connection conn = DatabaseConnection.getInstance().getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setString(1, status.name());
			stmt.setInt(2, id.getValue());
			stmt.setLong(3, userId);
			stmt.executeUpdate();
		} catch (SQLException e) {
			throw new RuntimeException("Төлөв өөрчлөхөд алдаа: " + e.getMessage());
		}
	}

	@Override
	public void delete(ClothingId id, Long userId) {
		String sql = "DELETE FROM clothing WHERE id = ? AND user_id = ?";

		try (Connection conn = DatabaseConnection.getInstance().getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setInt(1, id.getValue());
			stmt.setLong(2, userId);
			stmt.executeUpdate();
		} catch (SQLException e) {
			throw new RuntimeException("Устгахад алдаа: " + e.getMessage());
		}
	}

	@Override
	public List<Clothing> findByCategoryAndUser(Category category, Long userId) {
		List<Clothing> list = new ArrayList<>();
		String sql = "SELECT * FROM clothing WHERE category = ? AND user_id = ?";

		try (Connection conn = DatabaseConnection.getInstance().getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setString(1, category.name());
			stmt.setLong(2, userId);

			try (ResultSet rs = stmt.executeQuery()) {
				while (rs.next()) {
					list.add(mapRow(rs));
				}
			}
		} catch (SQLException e) {
			throw new RuntimeException("Шүүхэд алдаа: " + e.getMessage());
		}
		return list;
	}

	@Override
	public List<Clothing> findBySeasonAndUser(Season season, Long userId) {
		List<Clothing> list = new ArrayList<>();
		String sql = "SELECT * FROM clothing WHERE season = ? AND user_id = ?";

		try (Connection conn = DatabaseConnection.getInstance().getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setString(1, season.name());
			stmt.setLong(2, userId);

			try (ResultSet rs = stmt.executeQuery()) {
				while (rs.next()) {
					list.add(mapRow(rs));
				}
			}
		} catch (SQLException e) {
			throw new RuntimeException("Шүүхэд алдаа: " + e.getMessage());
		}
		return list;
	}

	@Override
	public void update(Clothing clothing) {
		String sql = "UPDATE clothing SET name=?, color=?, category=?, season=?, status=?, image=? "
				+ "WHERE id=? AND user_id=?";

		try (Connection conn = DatabaseConnection.getInstance().getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setString(1, clothing.getName());
			stmt.setString(2, clothing.getColor());
			stmt.setString(3, clothing.getCategory().name());
			stmt.setString(4, clothing.getSeason().name());
			stmt.setString(5, clothing.getStatus().name());
			stmt.setBytes(6, clothing.getImage());
			stmt.setInt(7, clothing.getId().getValue());
			stmt.setLong(8, clothing.getUserId());
			stmt.executeUpdate();
		} catch (SQLException e) {
			throw new RuntimeException("Засахад алдаа: " + e.getMessage());
		}
	}

	private Clothing mapRow(ResultSet rs) throws SQLException {
		return new Clothing(new ClothingId(rs.getInt("id")), rs.getLong("user_id"), rs.getString("name"),
				rs.getString("color"), Category.valueOf(rs.getString("category")),
				Season.valueOf(rs.getString("season")), Status.valueOf(rs.getString("status")), rs.getBytes("image"));
	}

	@Override
	public List<Clothing> findRecentByUser(Long userId, int limit) {
		List<Clothing> list = new ArrayList<>();
		String sql = "SELECT * FROM clothing WHERE user_id = ? ORDER BY id DESC LIMIT ?";

		try (Connection conn = DatabaseConnection.getInstance().getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setLong(1, userId);
			stmt.setInt(2, limit);

			try (ResultSet rs = stmt.executeQuery()) {
				while (rs.next()) {
					list.add(mapRow(rs));
				}
			}
		} catch (SQLException e) {
			throw new RuntimeException("Сүүлийн хувцас уншихад алдаа: " + e.getMessage());
		}
		return list;
	}
}