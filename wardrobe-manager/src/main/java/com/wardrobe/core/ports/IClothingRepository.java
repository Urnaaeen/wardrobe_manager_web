package com.wardrobe.core.ports;

import java.util.List;

import com.wardrobe.core.domain.Category;
import com.wardrobe.core.domain.Clothing;
import com.wardrobe.core.domain.ClothingId;
import com.wardrobe.core.domain.Season;
import com.wardrobe.core.domain.Status;

public interface IClothingRepository {

	void save(Clothing clothing);

	List<Clothing> findAllByUser(Long userId);

	Clothing findByIdAndUser(ClothingId id, Long userId);

	void updateStatus(ClothingId id, Long userId, Status status);

	void delete(ClothingId id, Long userId);

	List<Clothing> findByCategoryAndUser(Category category, Long userId);

	List<Clothing> findBySeasonAndUser(Season season, Long userId);

	void update(Clothing clothing);

	List<Clothing> findRecentByUser(Long userId, int limit);
}