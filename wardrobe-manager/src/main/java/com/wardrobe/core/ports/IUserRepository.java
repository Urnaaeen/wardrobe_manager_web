package com.wardrobe.core.ports;

import java.util.Optional;

import com.wardrobe.core.domain.User;

public interface IUserRepository {

	Optional<User> findByUsername(String username);

	boolean existsByUsername(String username);

	User save(User user);
}