package com.wardrobe.core.service;

import org.mindrot.jbcrypt.BCrypt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.wardrobe.core.domain.User;
import com.wardrobe.core.dto.LoggedInUserDto;
import com.wardrobe.core.dto.LoginRequest;
import com.wardrobe.core.dto.RegisterRequest;
import com.wardrobe.core.ports.IUserRepository;

public class AuthService {

	private static final Logger log = LoggerFactory.getLogger(AuthService.class);

	private final IUserRepository userRepository;

	public AuthService(IUserRepository userRepository) {
		this.userRepository = userRepository;
	}

	public LoggedInUserDto login(LoginRequest req) {
		if (req == null || req.getUsername() == null || req.getUsername().isBlank() || req.getPassword() == null
				|| req.getPassword().isBlank()) {
			throw new AuthException("Нэвтрэх нэр эсвэл нууц үг буруу");
		}

		String username = req.getUsername().trim();
		log.info("Login attempt: user={}", username);

		User user = userRepository.findByUsername(username).orElseThrow(() -> {
			log.warn("Login failed (user not found): {}", username);
			return new AuthException("Нэвтрэх нэр эсвэл нууц үг буруу");
		});

		if (!user.isActive()) {
			log.warn("Login failed (inactive): {}", username);
			throw new AuthException("Нэвтрэх нэр эсвэл нууц үг буруу");
		}

		if (!BCrypt.checkpw(req.getPassword(), user.getPasswordHash())) {
			log.warn("Login failed (wrong password): {}", username);
			throw new AuthException("Нэвтрэх нэр эсвэл нууц үг буруу");
		}

		log.info("Login success: {}", username);
		return new LoggedInUserDto(user.getId(), user.getUsername(), user.getRole());
	}

	public LoggedInUserDto register(RegisterRequest req) {
		// 1. Validation
		if (req == null || req.getUsername() == null || req.getUsername().isBlank() || req.getPassword() == null
				|| req.getPassword().isBlank()) {
			throw new AuthException("Нэвтрэх нэр болон нууц үг шаардлагатай");
		}

		String username = req.getUsername().trim();

		if (username.length() < 3 || username.length() > 50) {
			throw new AuthException("Нэвтрэх нэр 3-50 тэмдэгт байна");
		}

		if (req.getPassword().length() < 6) {
			throw new AuthException("Нууц үг хамгийн багадаа 6 тэмдэгт байна");
		}

		if (!req.getPassword().equals(req.getPasswordConfirm())) {
			throw new AuthException("Нууц үг таарахгүй байна");
		}

		// 2. Duplicate шалгах
		if (userRepository.existsByUsername(username)) {
			log.warn("Register failed (username taken): {}", username);
			throw new AuthException("Энэ нэвтрэх нэр аль хэдийн байна");
		}

		// 3. Password hash хийх
		String hash = BCrypt.hashpw(req.getPassword(), BCrypt.gensalt(10));

		// 4. User үүсгэх
		User newUser = new User();
		newUser.setUsername(username);
		newUser.setPasswordHash(hash);
		newUser.setRole("USER");
		newUser.setActive(true);

		// 5. DB-д хадгалах
		User saved = userRepository.save(newUser);

		log.info("Register success: {} (id={})", username, saved.getId());

		// 6. Safe DTO буцаах (auto-login хийнэ)
		return new LoggedInUserDto(saved.getId(), saved.getUsername(), saved.getRole());
	}
}