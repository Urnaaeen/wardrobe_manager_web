package com.wardrobe.app;

import java.time.LocalDate;
import java.util.List;

import com.wardrobe.core.domain.Outfit;
import com.wardrobe.core.domain.OutfitItem;
import com.wardrobe.core.ports.IOutfitRepository;
import com.wardrobe.infrastructure.OutfitDAO;

public class OutfitService {

	private final IOutfitRepository repository;

	public OutfitService(IOutfitRepository repository) {
		this.repository = repository;
		new OutfitDAO().createTableIfNotExists();
	}

	/**
	 * Шинэ outfit үүсгэх + slot-ууд шууд хадгалах
	 */
	public Long createOutfit(Long userId, String name, LocalDate date, List<OutfitItem> items) {
		// 1. Outfit-ыг хадгалах
		Outfit outfit = new Outfit(userId, name, date);
		Long outfitId = repository.saveOutfit(outfit);

		// 2. Slot-уудыг хадгалах
		if (items != null) {
			for (OutfitItem item : items) {
				item.setOutfitId(outfitId);
				repository.saveItem(item);
			}
		}
		return outfitId;
	}

	/**
	 * Хэрэглэгчийн бүх outfit
	 */
	public List<Outfit> getAllOutfits(Long userId) {
		List<Outfit> outfits = repository.findOutfitsByUser(userId);
		// Slot-уудыг ачаалах
		for (Outfit o : outfits) {
			o.setItems(repository.findItemsByOutfit(o.getId()));
		}
		return outfits;
	}

	/**
	 * Сүүлийн N outfit (Dashboard-д ашиглана)
	 */
	public List<Outfit> getRecentOutfits(Long userId, int limit) {
		List<Outfit> outfits = repository.findRecentOutfitsByUser(userId, limit);
		for (Outfit o : outfits) {
			o.setItems(repository.findItemsByOutfit(o.getId()));
		}
		return outfits;
	}

	/**
	 * ID-аар нэг outfit (slot-уудтай нь)
	 */
	public Outfit getOutfitById(Long outfitId, Long userId) {
		Outfit outfit = repository.findOutfitById(outfitId, userId);
		if (outfit != null) {
			outfit.setItems(repository.findItemsByOutfit(outfitId));
		}
		return outfit;
	}

	/**
	 * Outfit устгах (slot-ууд CASCADE-ээр устгагдана)
	 */
	public void deleteOutfit(Long outfitId, Long userId) {
		repository.deleteOutfit(outfitId, userId);
	}
}