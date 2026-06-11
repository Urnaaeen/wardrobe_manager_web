package com.wardrobe.app;

import java.util.List;

import com.wardrobe.core.domain.Category;
import com.wardrobe.core.domain.Clothing;
import com.wardrobe.core.domain.ClothingId;
import com.wardrobe.core.domain.Season;
import com.wardrobe.core.domain.Status;
import com.wardrobe.core.ports.IClothingRepository;
import com.wardrobe.infrastructure.ClothingDAO;
import com.wardrobe.infrastructure.UserDAO;

public class ClothingService {

	private final IClothingRepository repository;

	public ClothingService(IClothingRepository repository) {
		this.repository = repository;
		new UserDAO().createTableIfNotExists();
		new ClothingDAO().createTableIfNotExists();
	}

	public List<Clothing> getAllClothing(Long userId) {
		return repository.findAllByUser(userId);
	}

	// ↓ ШИНЭ — id-аар нь хувцас авах
	public Clothing getClothingById(ClothingId id, Long userId) {
		return repository.findByIdAndUser(id, userId);
	}

	// ↓ ШИНЭ — image-ыг шууд авах
	public byte[] getClothingImage(ClothingId id, Long userId) {
		Clothing clothing = repository.findByIdAndUser(id, userId);
		if (clothing == null) {
			return null;
		}
		return clothing.getImage();
	}

	public void updateStatus(int id, Long userId, Status status) {
		repository.updateStatus(new ClothingId(id), userId, status);
	}

	public void deleteClothing(int id, Long userId) {
		repository.delete(new ClothingId(id), userId);
	}

	public List<Clothing> getByCategory(Category category, Long userId) {
		return repository.findByCategoryAndUser(category, userId);
	}

	public List<Clothing> getBySeason(Season season, Long userId) {
		return repository.findBySeasonAndUser(season, userId);
	}

	public void addClothing(Long userId, String name, String color, Category category, Season season, Status status,
			byte[] image) {
		Clothing clothing = new Clothing(userId, name, color, category, season, status);
		clothing.setImage(image);
		repository.save(clothing);
	}

	public void updateClothing(int id, Long userId, String name, String color, Category category, Season season,
			Status status, byte[] image) {
		Clothing clothing = new Clothing(new ClothingId(id), userId, name, color, category, season, status, image);
		repository.update(clothing);
	}

	public List<Clothing> getRecentClothing(Long userId, int limit) {
		return repository.findRecentByUser(userId, limit);
	}
}