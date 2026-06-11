package com.wardrobe.core.ports;

import java.util.List;

import com.wardrobe.core.domain.Outfit;
import com.wardrobe.core.domain.OutfitItem;

public interface IOutfitRepository {

	// Outfit CRUD
	Long saveOutfit(Outfit outfit); // ID буцаана

	Outfit findOutfitById(Long outfitId, Long userId);

	List<Outfit> findOutfitsByUser(Long userId);

	List<Outfit> findRecentOutfitsByUser(Long userId, int limit);

	void deleteOutfit(Long outfitId, Long userId);

	// Outfit items
	void saveItem(OutfitItem item);

	List<OutfitItem> findItemsByOutfit(Long outfitId);

	void deleteItemsByOutfit(Long outfitId);
}