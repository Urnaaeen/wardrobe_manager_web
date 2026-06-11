package com.wardrobe.core.ports;

import com.wardrobe.core.domain.Avatar;

public interface IAvatarRepository {
	void saveOrUpdate(Avatar avatar);

	Avatar findByUserId(Long userId);

	void delete(Long userId);
}