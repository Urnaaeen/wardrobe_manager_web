package com.wardrobe;

import javax.swing.SwingUtilities;

import com.wardrobe.app.ClothingService;
import com.wardrobe.core.ports.IClothingRepository;
import com.wardrobe.infrastructure.RepositoryFactory;
import com.wardrobe.ui.LoginFrame;

public class Main {

	public static void main(String[] args) {
		IClothingRepository repository = RepositoryFactory.createClothingRepository();
		ClothingService service = new ClothingService(repository);

		SwingUtilities.invokeLater(() -> {
			LoginFrame login = new LoginFrame(service);
			login.setVisible(true);
		});
	}
}