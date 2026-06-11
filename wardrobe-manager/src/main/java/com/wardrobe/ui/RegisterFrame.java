package com.wardrobe.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import com.wardrobe.app.ClothingService;
import com.wardrobe.core.dto.LoggedInUserDto;
import com.wardrobe.core.dto.RegisterRequest;
import com.wardrobe.core.service.AuthException;
import com.wardrobe.core.service.AuthService;
import com.wardrobe.infrastructure.JdbcUserRepository;

public class RegisterFrame extends JFrame {

	private final ClothingService clothingService;
	private final AuthService authService;

	private JTextField usernameField;
	private JPasswordField passwordField;
	private JPasswordField passwordConfirmField;
	private JLabel errorLabel;

	public RegisterFrame(ClothingService clothingService) {
		this.clothingService = clothingService;
		this.authService = new AuthService(new JdbcUserRepository());
		initUI();
	}

	private void initUI() {
		setTitle("Wardrobe Manager — Бүртгүүлэх");
		setSize(420, 580);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null);
		setLayout(new BorderLayout());
		getContentPane().setBackground(Color.WHITE);

		JPanel main = new JPanel();
		main.setLayout(new BoxLayout(main, BoxLayout.Y_AXIS));
		main.setBackground(Color.WHITE);
		main.setBorder(new EmptyBorder(40, 50, 40, 50));

		// Title
		JLabel title = new JLabel("📝  Бүртгүүлэх", SwingConstants.CENTER);
		title.setFont(new Font("Arial", Font.BOLD, 22));
		title.setForeground(new Color(40, 50, 70));
		title.setAlignmentX(Component.CENTER_ALIGNMENT);

		JLabel subtitle = new JLabel("Шинэ хэрэглэгчийн бүртгэл үүсгэнэ", SwingConstants.CENTER);
		subtitle.setFont(new Font("Arial", Font.PLAIN, 12));
		subtitle.setForeground(new Color(140, 140, 140));
		subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

		// Error label
		errorLabel = new JLabel(" ", SwingConstants.CENTER);
		errorLabel.setFont(new Font("Arial", Font.PLAIN, 12));
		errorLabel.setForeground(new Color(220, 80, 80));
		errorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
		errorLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));

		// Username
		JLabel userLabel = new JLabel("Нэвтрэх нэр (3-50 тэмдэгт)");
		userLabel.setFont(new Font("Arial", Font.PLAIN, 12));
		userLabel.setForeground(new Color(80, 80, 80));
		userLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

		usernameField = new JTextField();
		usernameField.setFont(new Font("Arial", Font.PLAIN, 13));
		usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
		usernameField.setAlignmentX(Component.LEFT_ALIGNMENT);
		usernameField.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(new Color(210, 210, 210), 1), new EmptyBorder(6, 10, 6, 10)));

		// Password
		JLabel passLabel = new JLabel("Нууц үг (хамгийн багадаа 6 тэмдэгт)");
		passLabel.setFont(new Font("Arial", Font.PLAIN, 12));
		passLabel.setForeground(new Color(80, 80, 80));
		passLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

		passwordField = new JPasswordField();
		passwordField.setFont(new Font("Arial", Font.PLAIN, 13));
		passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
		passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);
		passwordField.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(new Color(210, 210, 210), 1), new EmptyBorder(6, 10, 6, 10)));

		// Password confirm
		JLabel confirmLabel = new JLabel("Нууц үгээ давтах");
		confirmLabel.setFont(new Font("Arial", Font.PLAIN, 12));
		confirmLabel.setForeground(new Color(80, 80, 80));
		confirmLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

		passwordConfirmField = new JPasswordField();
		passwordConfirmField.setFont(new Font("Arial", Font.PLAIN, 13));
		passwordConfirmField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
		passwordConfirmField.setAlignmentX(Component.LEFT_ALIGNMENT);
		passwordConfirmField.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(new Color(210, 210, 210), 1), new EmptyBorder(6, 10, 6, 10)));

		// Enter дарсан үед register хийх
		passwordConfirmField.addActionListener(e -> onRegister());

		// Register button
		JButton registerBtn = new JButton("Бүртгүүлэх");
		registerBtn.setFont(new Font("Arial", Font.BOLD, 13));
		registerBtn.setForeground(Color.WHITE);
		registerBtn.setBackground(new Color(40, 130, 80));
		registerBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
		registerBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
		registerBtn.setFocusPainted(false);
		registerBtn.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
		registerBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		registerBtn.addActionListener(e -> onRegister());

		// Login link
		JLabel loginLink = new JLabel("Бүртгэлтэй юу? Нэвтрэх", SwingConstants.CENTER);
		loginLink.setFont(new Font("Arial", Font.PLAIN, 12));
		loginLink.setForeground(new Color(40, 100, 180));
		loginLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		loginLink.setAlignmentX(Component.CENTER_ALIGNMENT);
		loginLink.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				openLoginFrame();
			}
		});

		// Layout
		main.add(title);
		main.add(Box.createVerticalStrut(8));
		main.add(subtitle);
		main.add(Box.createVerticalStrut(20));
		main.add(errorLabel);
		main.add(Box.createVerticalStrut(10));
		main.add(userLabel);
		main.add(Box.createVerticalStrut(4));
		main.add(usernameField);
		main.add(Box.createVerticalStrut(12));
		main.add(passLabel);
		main.add(Box.createVerticalStrut(4));
		main.add(passwordField);
		main.add(Box.createVerticalStrut(12));
		main.add(confirmLabel);
		main.add(Box.createVerticalStrut(4));
		main.add(passwordConfirmField);
		main.add(Box.createVerticalStrut(24));
		main.add(registerBtn);
		main.add(Box.createVerticalStrut(20));
		main.add(loginLink);

		add(main, BorderLayout.CENTER);
	}

	private void onRegister() {
		String username = usernameField.getText().trim();
		String password = new String(passwordField.getPassword());
		String passwordConfirm = new String(passwordConfirmField.getPassword());

		try {
			RegisterRequest req = new RegisterRequest(username, password, passwordConfirm);
			LoggedInUserDto user = authService.register(req);

			// Амжилттай → шууд auto-login → ClothingUI нээх
			this.dispose();
			SwingUtilities.invokeLater(() -> {
				ClothingUI ui = new ClothingUI(clothingService, user);
				ui.setVisible(true);
			});

		} catch (AuthException ex) {
			errorLabel.setText("⚠ " + ex.getMessage());
		} catch (Exception ex) {
			errorLabel.setText("⚠ Системийн алдаа гарлаа");
			ex.printStackTrace();
		}
	}

	private void openLoginFrame() {
		this.dispose();
		SwingUtilities.invokeLater(() -> {
			LoginFrame login = new LoginFrame(clothingService);
			login.setVisible(true);
		});
	}
}