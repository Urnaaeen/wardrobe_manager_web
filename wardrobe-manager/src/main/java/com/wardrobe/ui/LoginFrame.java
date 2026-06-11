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
import com.wardrobe.core.dto.LoginRequest;
import com.wardrobe.core.service.AuthException;
import com.wardrobe.core.service.AuthService;
import com.wardrobe.infrastructure.JdbcUserRepository;

public class LoginFrame extends JFrame {

	private final ClothingService clothingService;
	private final AuthService authService;

	private JTextField usernameField;
	private JPasswordField passwordField;
	private JLabel errorLabel;

	public LoginFrame(ClothingService clothingService) {
		this.clothingService = clothingService;
		this.authService = new AuthService(new JdbcUserRepository());
		initUI();
	}

	private void initUI() {
		setTitle("Wardrobe Manager — Нэвтрэх");
		setSize(420, 520);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null);
		setLayout(new BorderLayout());
		getContentPane().setBackground(Color.WHITE);

		JPanel main = new JPanel();
		main.setLayout(new BoxLayout(main, BoxLayout.Y_AXIS));
		main.setBackground(Color.WHITE);
		main.setBorder(new EmptyBorder(40, 50, 40, 50));

		// Title
		JLabel title = new JLabel("👗  Wardrobe Manager", SwingConstants.CENTER);
		title.setFont(new Font("Arial", Font.BOLD, 22));
		title.setForeground(new Color(40, 50, 70));
		title.setAlignmentX(Component.CENTER_ALIGNMENT);

		JLabel subtitle = new JLabel("Хувийн хувцас удирдлагын систем", SwingConstants.CENTER);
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
		JLabel userLabel = new JLabel("Нэвтрэх нэр");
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
		JLabel passLabel = new JLabel("Нууц үг");
		passLabel.setFont(new Font("Arial", Font.PLAIN, 12));
		passLabel.setForeground(new Color(80, 80, 80));
		passLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

		passwordField = new JPasswordField();
		passwordField.setFont(new Font("Arial", Font.PLAIN, 13));
		passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
		passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);
		passwordField.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(new Color(210, 210, 210), 1), new EmptyBorder(6, 10, 6, 10)));

		// Enter дарсан үед login хийх
		passwordField.addActionListener(e -> onLogin());

		// Login button
		JButton loginBtn = new JButton("Нэвтрэх");
		loginBtn.setFont(new Font("Arial", Font.BOLD, 13));
		loginBtn.setForeground(Color.WHITE);
		loginBtn.setBackground(new Color(40, 50, 70));
		loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
		loginBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
		loginBtn.setFocusPainted(false);
		loginBtn.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
		loginBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		loginBtn.addActionListener(e -> onLogin());

		// Register link
		JLabel registerLink = new JLabel("Шинэ хэрэглэгч үү? Бүртгүүлэх", SwingConstants.CENTER);
		registerLink.setFont(new Font("Arial", Font.PLAIN, 12));
		registerLink.setForeground(new Color(40, 100, 180));
		registerLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		registerLink.setAlignmentX(Component.CENTER_ALIGNMENT);
		registerLink.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				openRegisterFrame();
			}
		});

		// Layout
		main.add(title);
		main.add(Box.createVerticalStrut(8));
		main.add(subtitle);
		main.add(Box.createVerticalStrut(30));
		main.add(errorLabel);
		main.add(Box.createVerticalStrut(10));
		main.add(userLabel);
		main.add(Box.createVerticalStrut(4));
		main.add(usernameField);
		main.add(Box.createVerticalStrut(14));
		main.add(passLabel);
		main.add(Box.createVerticalStrut(4));
		main.add(passwordField);
		main.add(Box.createVerticalStrut(24));
		main.add(loginBtn);
		main.add(Box.createVerticalStrut(20));
		main.add(registerLink);

		add(main, BorderLayout.CENTER);
	}

	private void onLogin() {
		String username = usernameField.getText().trim();
		String password = new String(passwordField.getPassword());

		try {
			LoginRequest req = new LoginRequest(username, password);
			LoggedInUserDto user = authService.login(req);

			// Амжилттай → ClothingUI нээх
			this.dispose();
			SwingUtilities.invokeLater(() -> {
				ClothingUI ui = new ClothingUI(clothingService, user);
				ui.setVisible(true);
			});

		} catch (AuthException ex) {
			errorLabel.setText("⚠ " + ex.getMessage());
			passwordField.setText("");
		} catch (Exception ex) {
			errorLabel.setText("⚠ Системийн алдаа гарлаа");
			ex.printStackTrace();
		}
	}

	private void openRegisterFrame() {
		this.dispose();
		SwingUtilities.invokeLater(() -> {
			RegisterFrame register = new RegisterFrame(clothingService);
			register.setVisible(true);
		});
	}
}