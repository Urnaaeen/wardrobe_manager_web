package com.wardrobe.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;

import com.wardrobe.app.ClothingService;
import com.wardrobe.core.domain.Category;
import com.wardrobe.core.domain.Clothing;
import com.wardrobe.core.domain.Season;
import com.wardrobe.core.domain.Status;
import com.wardrobe.core.dto.LoggedInUserDto;

public class ClothingUI extends JFrame {

	private final ClothingService service;
	private final LoggedInUserDto loggedInUser;
	private final Long userId;

	private JTable hiddenTable;
	private DefaultTableModel hiddenTableModel;
	private List<Clothing> allClothingList = new ArrayList<>();

	private JTextField nameField;
	private JTextField colorField;
	private JComboBox<Category> categoryBox;
	private JComboBox<Season> seasonBox;
	private JComboBox<Status> statusBox;
	private JLabel imagePreview;
	private byte[] selectedImageBytes = null;
	private int selectedClothingId = -1;

	private JPanel gridPanel;

	public ClothingUI(ClothingService service, LoggedInUserDto loggedInUser) {
		this.service = service;
		this.loggedInUser = loggedInUser;
		this.userId = loggedInUser.getId();
		initUI();
		loadGrid();
	}

	private void initUI() {
		setTitle("Wardrobe Manager — " + loggedInUser.getUsername());
		setSize(1100, 700);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null);
		setLayout(new BorderLayout());
		getContentPane().setBackground(new Color(245, 245, 245));

		initHiddenTable();

		JPanel topBar = buildTopBar();
		JPanel mannequinPanel = buildMannequinPanel();

		gridPanel = new JPanel();
		gridPanel.setLayout(new BoxLayout(gridPanel, BoxLayout.Y_AXIS));
		gridPanel.setBackground(new Color(245, 245, 245));
		gridPanel.setBorder(new EmptyBorder(12, 12, 12, 12));

		JScrollPane mainScroll = new JScrollPane(gridPanel, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
				JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		mainScroll.setBorder(BorderFactory.createEmptyBorder());
		mainScroll.getVerticalScrollBar().setUnitIncrement(16);

		JPanel detailPanel = buildDetailPanel();

		add(topBar, BorderLayout.NORTH);
		add(mannequinPanel, BorderLayout.WEST);
		add(mainScroll, BorderLayout.CENTER);
		add(detailPanel, BorderLayout.EAST);
	}

	private JPanel buildTopBar() {
		JPanel bar = new JPanel(new BorderLayout());
		bar.setBackground(new Color(40, 50, 70));
		bar.setBorder(new EmptyBorder(10, 16, 10, 16));

		JLabel welcome = new JLabel("👋 Тавтай морил, " + loggedInUser.getUsername() + "!");
		welcome.setFont(new Font("Arial", Font.BOLD, 13));
		welcome.setForeground(Color.WHITE);

		JButton logoutBtn = new JButton("🚪 Гарах");
		logoutBtn.setFocusPainted(false);
		logoutBtn.setBackground(new Color(220, 80, 80));
		logoutBtn.setForeground(Color.WHITE);
		logoutBtn.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
		logoutBtn.setFont(new Font("Arial", Font.PLAIN, 11));
		logoutBtn.addActionListener(e -> onLogout());

		bar.add(welcome, BorderLayout.WEST);
		bar.add(logoutBtn, BorderLayout.EAST);
		return bar;
	}

	private void onLogout() {
		int confirm = JOptionPane.showConfirmDialog(this, "Гарахдаа итгэлтэй байна уу?", "Гарах",
				JOptionPane.YES_NO_OPTION);
		if (confirm == JOptionPane.YES_OPTION) {
			this.dispose();
			SwingUtilities.invokeLater(() -> {
				LoginFrame login = new LoginFrame(service);
				login.setVisible(true);
			});
		}
	}

	private void initHiddenTable() {
		hiddenTableModel = new DefaultTableModel(new String[] { "id", "name", "color", "category", "season", "status" },
				0);
		hiddenTable = new JTable(hiddenTableModel);

		hiddenTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
			@Override
			public void valueChanged(ListSelectionEvent e) {
				if (!e.getValueIsAdjusting()) {
					int row = hiddenTable.getSelectedRow();
					if (row != -1 && row < allClothingList.size()) {
						showDetail(allClothingList.get(row));
					}
				}
			}
		});
	}

	private void loadGrid() {
		gridPanel.removeAll();
		hiddenTableModel.setRowCount(0);
		allClothingList.clear();

		for (Category cat : Category.values()) {
			List<Clothing> list = service.getByCategory(cat, userId);

			for (Clothing c : list) {
				allClothingList.add(c);
				hiddenTableModel.addRow(new Object[] { c.getId().getValue(), c.getName(), c.getColor(), c.getCategory(),
						c.getSeason(), c.getStatus() });
			}

			JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
			headerPanel.setBackground(new Color(245, 245, 245));
			headerPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 25));
			headerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

			JLabel catLabel = new JLabel(cat.name().toLowerCase() + "  ∨");
			catLabel.setFont(new Font("Arial", Font.BOLD, 13));
			catLabel.setForeground(new Color(60, 60, 60));
			headerPanel.add(catLabel);

			JPanel rowPanel = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 8));
			rowPanel.setBackground(new Color(245, 245, 245));
			rowPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
			rowPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

			rowPanel.add(buildAddCard(cat));
			for (Clothing c : list) {
				rowPanel.add(buildClothingCard(c));
			}

			gridPanel.add(headerPanel);
			gridPanel.add(Box.createVerticalStrut(5));
			gridPanel.add(rowPanel);
			gridPanel.add(Box.createVerticalStrut(15));
		}

		gridPanel.revalidate();
		gridPanel.repaint();
	}

	private JPanel buildClothingCard(Clothing c) {
		JPanel card = new RoundedPanel(12, Color.WHITE);
		card.setLayout(new BorderLayout());
		card.setPreferredSize(new Dimension(80, 90));
		card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		card.setBorder(new EmptyBorder(4, 4, 4, 4));

		JLabel imgLabel = new JLabel("", SwingConstants.CENTER);
		imgLabel.setPreferredSize(new Dimension(72, 65));

		if (c.getImage() != null && c.getImage().length > 0) {
			ImageIcon icon = new ImageIcon(c.getImage());
			Image scaled = icon.getImage().getScaledInstance(70, 63, Image.SCALE_SMOOTH);
			imgLabel.setIcon(new ImageIcon(scaled));
		} else {
			imgLabel.setFont(new Font("Arial", Font.PLAIN, 24));
			imgLabel.setText("👕");
		}

		JLabel nameLabel = new JLabel(c.getName(), SwingConstants.CENTER);
		nameLabel.setFont(new Font("Arial", Font.PLAIN, 9));
		nameLabel.setForeground(new Color(90, 90, 90));

		card.add(imgLabel, BorderLayout.CENTER);
		card.add(nameLabel, BorderLayout.SOUTH);

		card.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				int index = allClothingList.indexOf(c);
				if (index != -1) {
					hiddenTable.setRowSelectionInterval(index, index);
				}
			}

			@Override
			public void mouseEntered(MouseEvent e) {
				card.setBackground(new Color(240, 240, 240));
			}

			@Override
			public void mouseExited(MouseEvent e) {
				card.setBackground(Color.WHITE);
			}
		});

		return card;
	}

	private JPanel buildAddCard(Category defaultCategory) {
		JPanel card = new RoundedPanel(12, Color.WHITE);
		card.setLayout(new BorderLayout());
		card.setPreferredSize(new Dimension(80, 90));
		card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

		JLabel plusLabel = new JLabel("+", SwingConstants.CENTER);
		plusLabel.setFont(new Font("Arial", Font.BOLD, 32));
		plusLabel.setForeground(new Color(180, 180, 180));
		card.add(plusLabel, BorderLayout.CENTER);

		card.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				clearDetail();
				categoryBox.setSelectedItem(defaultCategory);
			}

			@Override
			public void mouseEntered(MouseEvent e) {
				card.setBackground(new Color(240, 240, 240));
			}

			@Override
			public void mouseExited(MouseEvent e) {
				card.setBackground(Color.WHITE);
			}
		});

		return card;
	}

	private JPanel buildMannequinPanel() {
		JPanel panel = new JPanel(new BorderLayout());
		panel.setPreferredSize(new Dimension(260, 0));
		panel.setBackground(new Color(245, 245, 245));
		panel.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(220, 220, 220)),
				new EmptyBorder(20, 10, 20, 10)));

		JLabel imgLabel = new JLabel("", SwingConstants.CENTER);
		try {
			java.io.InputStream is = getClass().getClassLoader().getResourceAsStream("mannequin.png");
			if (is != null) {
				ImageIcon icon = new ImageIcon(is.readAllBytes());
				Image scaled = icon.getImage().getScaledInstance(230, 520, Image.SCALE_SMOOTH);
				imgLabel.setIcon(new ImageIcon(scaled));
			} else {
				imgLabel.setText("👗");
				imgLabel.setFont(new Font("Arial", Font.PLAIN, 60));
				imgLabel.setForeground(new Color(180, 180, 180));
			}
		} catch (Exception e) {
			imgLabel.setText("👗");
			imgLabel.setFont(new Font("Arial", Font.PLAIN, 60));
		}

		panel.add(imgLabel, BorderLayout.CENTER);
		return panel;
	}

	private JPanel buildDetailPanel() {
		JPanel panel = new JPanel();
		panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
		panel.setPreferredSize(new Dimension(220, 0));
		panel.setBackground(Color.WHITE);
		panel.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createMatteBorder(0, 1, 0, 0, new Color(220, 220, 220)),
				new EmptyBorder(12, 12, 12, 12)));

		JLabel title = new JLabel("Дэлгэрэнгүй");
		title.setFont(new Font("Arial", Font.BOLD, 14));
		title.setAlignmentX(Component.LEFT_ALIGNMENT);

		JSeparator sep = new JSeparator();
		sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
		sep.setAlignmentX(Component.LEFT_ALIGNMENT);

		nameField = new RoundedTextField(12);
		colorField = new RoundedTextField(12);
		categoryBox = new JComboBox<>(Category.values());
		seasonBox = new JComboBox<>(Season.values());
		statusBox = new JComboBox<>(Status.values());

		for (JComponent comp : new JComponent[] { nameField, colorField, categoryBox, seasonBox, statusBox }) {
			comp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
			comp.setAlignmentX(Component.LEFT_ALIGNMENT);
		}

		imagePreview = new JLabel("Зураг байхгүй", SwingConstants.CENTER);
		imagePreview.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
		imagePreview.setPreferredSize(new Dimension(196, 110));
		imagePreview.setBorder(new RoundedBorder(10, new Color(210, 210, 210)));
		imagePreview.setAlignmentX(Component.LEFT_ALIGNMENT);
		imagePreview.setFont(new Font("Arial", Font.PLAIN, 11));
		imagePreview.setForeground(new Color(160, 160, 160));

		JButton imageButton = makeButton("🖼  Зураг сонгох");
		imageButton.addActionListener(e -> chooseImage());

		JButton addButton = makeButton("+ Нэмэх");
		JButton updateButton = makeButton("✏️  Засах");
		JButton deleteButton = makeButton("🗑  Устгах");
		JButton statusButton = makeButton("🔄  Төлөв өөрчлөх");

		addButton.addActionListener(e -> onAdd());
		updateButton.addActionListener(e -> onUpdate());
		deleteButton.addActionListener(e -> onDelete());
		statusButton.addActionListener(e -> onUpdateStatus());

		panel.add(title);
		panel.add(Box.createVerticalStrut(6));
		panel.add(sep);
		panel.add(Box.createVerticalStrut(8));
		panel.add(makeLabel("Нэр"));
		panel.add(Box.createVerticalStrut(2));
		panel.add(nameField);
		panel.add(Box.createVerticalStrut(5));
		panel.add(makeLabel("Өнгө"));
		panel.add(Box.createVerticalStrut(2));
		panel.add(colorField);
		panel.add(Box.createVerticalStrut(5));
		panel.add(makeLabel("Төрөл"));
		panel.add(Box.createVerticalStrut(2));
		panel.add(categoryBox);
		panel.add(Box.createVerticalStrut(5));
		panel.add(makeLabel("Улирал"));
		panel.add(Box.createVerticalStrut(2));
		panel.add(seasonBox);
		panel.add(Box.createVerticalStrut(5));
		panel.add(makeLabel("Төлөв"));
		panel.add(Box.createVerticalStrut(2));
		panel.add(statusBox);
		panel.add(Box.createVerticalStrut(8));
		panel.add(imagePreview);
		panel.add(Box.createVerticalStrut(4));
		panel.add(imageButton);
		panel.add(Box.createVerticalStrut(8));
		panel.add(addButton);
		panel.add(Box.createVerticalStrut(4));
		panel.add(updateButton);
		panel.add(Box.createVerticalStrut(4));
		panel.add(deleteButton);
		panel.add(Box.createVerticalStrut(4));
		panel.add(statusButton);

		return panel;
	}

	private void showDetail(Clothing c) {
		selectedClothingId = c.getId().getValue();
		nameField.setText(c.getName());
		colorField.setText(c.getColor());
		categoryBox.setSelectedItem(c.getCategory());
		seasonBox.setSelectedItem(c.getSeason());
		statusBox.setSelectedItem(c.getStatus());

		if (c.getImage() != null && c.getImage().length > 0) {
			selectedImageBytes = c.getImage();
			ImageIcon icon = new ImageIcon(c.getImage());
			Image scaled = icon.getImage().getScaledInstance(196, 110, Image.SCALE_SMOOTH);
			imagePreview.setIcon(new ImageIcon(scaled));
			imagePreview.setText("");
		} else {
			selectedImageBytes = null;
			imagePreview.setIcon(null);
			imagePreview.setText("Зураг байхгүй");
		}
	}

	private void clearDetail() {
		selectedClothingId = -1;
		selectedImageBytes = null;
		nameField.setText("");
		colorField.setText("");
		categoryBox.setSelectedIndex(0);
		seasonBox.setSelectedIndex(0);
		statusBox.setSelectedIndex(0);
		imagePreview.setIcon(null);
		imagePreview.setText("Зураг байхгүй");
	}

	private void chooseImage() {
		JFileChooser fc = new JFileChooser();
		fc.setFileFilter(
				new javax.swing.filechooser.FileNameExtensionFilter("Зургийн файл", "jpg", "jpeg", "png", "gif"));
		if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
			try {
				selectedImageBytes = java.nio.file.Files.readAllBytes(fc.getSelectedFile().toPath());
				ImageIcon icon = new ImageIcon(selectedImageBytes);
				Image scaled = icon.getImage().getScaledInstance(196, 110, Image.SCALE_SMOOTH);
				imagePreview.setIcon(new ImageIcon(scaled));
				imagePreview.setText("");
			} catch (Exception ex) {
				showErrorDialog("Зураг уншихад алдаа: " + ex.getMessage());
			}
		}
	}

	private void onAdd() {
		String name = nameField.getText().trim();
		String color = colorField.getText().trim();
		if (name.isEmpty() || color.isEmpty()) {
			showErrorDialog("Нэр болон өнгө заавал бөглөнө!");
			return;
		}
		try {
			Category category = (Category) categoryBox.getSelectedItem();
			Season season = (Season) seasonBox.getSelectedItem();
			Status status = (Status) statusBox.getSelectedItem();
			service.addClothing(userId, name, color, category, season, status, selectedImageBytes);
			loadGrid();
			clearDetail();
			JOptionPane.showMessageDialog(this, "✅ Хувцас нэмэгдлээ!");
		} catch (IllegalArgumentException ex) {
			showErrorDialog("Оролтын алдаа: " + ex.getMessage());
		} catch (Exception ex) {
			showErrorDialog("Системийн алдаа гарлаа. Дахин оролдоно уу.");
		}
	}

	private void onUpdate() {
		if (selectedClothingId == -1) {
			showErrorDialog("Засах хувцасаа сонгоно уу!");
			return;
		}
		String name = nameField.getText().trim();
		String color = colorField.getText().trim();
		if (name.isEmpty() || color.isEmpty()) {
			showErrorDialog("Нэр болон өнгө заавал бөглөнө!");
			return;
		}
		try {
			Category category = (Category) categoryBox.getSelectedItem();
			Season season = (Season) seasonBox.getSelectedItem();
			Status status = (Status) statusBox.getSelectedItem();
			service.updateClothing(selectedClothingId, userId, name, color, category, season, status,
					selectedImageBytes);
			loadGrid();
			clearDetail();
			JOptionPane.showMessageDialog(this, "✅ Амжилттай засагдлаа!");
		} catch (IllegalArgumentException ex) {
			showErrorDialog("Оролтын алдаа: " + ex.getMessage());
		} catch (Exception ex) {
			showErrorDialog("Системийн алдаа гарлаа. Дахин оролдоно уу.");
		}
	}

	private void onDelete() {
		if (selectedClothingId == -1) {
			showErrorDialog("Устгах хувцасаа сонгоно уу!");
			return;
		}
		int confirm = JOptionPane.showConfirmDialog(this, "Устгахдаа итгэлтэй байна уу?", "Баталгаажуулах",
				JOptionPane.YES_NO_OPTION);
		if (confirm == JOptionPane.YES_OPTION) {
			try {
				service.deleteClothing(selectedClothingId, userId);
				loadGrid();
				clearDetail();
				JOptionPane.showMessageDialog(this, "🗑️ Устгагдлаа!");
			} catch (Exception ex) {
				showErrorDialog("Системийн алдаа гарлаа. Дахин оролдоно уу.");
			}
		}
	}

	private void onUpdateStatus() {
		if (selectedClothingId == -1) {
			showErrorDialog("Хувцасаа сонгоно уу!");
			return;
		}
		Status newStatus = (Status) JOptionPane.showInputDialog(this, "Шинэ төлөв сонгоно уу:", "Төлөв өөрчлөх",
				JOptionPane.QUESTION_MESSAGE, null, Status.values(), Status.AVAILABLE);
		if (newStatus != null) {
			try {
				service.updateStatus(selectedClothingId, userId, newStatus);
				loadGrid();
				JOptionPane.showMessageDialog(this, "✅ Төлөв өөрчлөгдлөө!");
			} catch (Exception ex) {
				showErrorDialog("Системийн алдаа гарлаа. Дахин оролдоно уу.");
			}
		}
	}

	private void showErrorDialog(String message) {
		JOptionPane.showMessageDialog(this, message, "Алдаа", JOptionPane.ERROR_MESSAGE);
	}

	static class WrapLayout extends FlowLayout {
		WrapLayout(int align, int hgap, int vgap) {
			super(align, hgap, vgap);
		}

		@Override
		public Dimension preferredLayoutSize(Container target) {
			return layoutSize(target, true);
		}

		@Override
		public Dimension minimumLayoutSize(Container target) {
			return layoutSize(target, false);
		}

		private Dimension layoutSize(Container target, boolean preferred) {
			synchronized (target.getTreeLock()) {
				int targetWidth = target.getSize().width;
				if (targetWidth == 0)
					targetWidth = Integer.MAX_VALUE;
				int hgap = getHgap(), vgap = getVgap();
				Insets insets = target.getInsets();
				int maxWidth = targetWidth - (insets.left + insets.right + hgap * 2);
				int width = 0, height = 0, rowWidth = 0, rowHeight = 0;
				for (int i = 0; i < target.getComponentCount(); i++) {
					Component m = target.getComponent(i);
					if (m.isVisible()) {
						Dimension d = preferred ? m.getPreferredSize() : m.getMinimumSize();
						if (rowWidth + d.width > maxWidth) {
							height += rowHeight + vgap;
							rowWidth = d.width + hgap;
							rowHeight = d.height;
						} else {
							rowWidth += d.width + hgap;
							rowHeight = Math.max(rowHeight, d.height);
						}
						width = Math.max(width, rowWidth);
					}
				}
				height += rowHeight + vgap * 2 + insets.top + insets.bottom;
				return new Dimension(width, height);
			}
		}
	}

	static class RoundedPanel extends JPanel {
		private final int radius;

		RoundedPanel(int radius, Color bg) {
			this.radius = radius;
			setBackground(bg);
			setOpaque(false);
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setColor(getBackground());
			g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
			g2.dispose();
		}
	}

	static class RoundedBorder implements javax.swing.border.Border {
		private final int radius;
		private final Color color;

		RoundedBorder(int radius, Color color) {
			this.radius = radius;
			this.color = color;
		}

		@Override
		public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setColor(color);
			g2.drawRoundRect(x, y, w - 1, h - 1, radius, radius);
			g2.dispose();
		}

		@Override
		public Insets getBorderInsets(Component c) {
			return new Insets(4, 4, 4, 4);
		}

		@Override
		public boolean isBorderOpaque() {
			return false;
		}
	}

	static class RoundedTextField extends JTextField {
		RoundedTextField(int radius) {
			setOpaque(false);
			setBorder(BorderFactory.createCompoundBorder(new RoundedBorder(radius, new Color(210, 210, 210)),
					new EmptyBorder(3, 8, 3, 8)));
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setColor(Color.WHITE);
			g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
			g2.dispose();
			super.paintComponent(g);
		}
	}

	private JLabel makeLabel(String text) {
		JLabel lbl = new JLabel(text);
		lbl.setFont(new Font("Arial", Font.PLAIN, 11));
		lbl.setForeground(new Color(110, 110, 110));
		lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
		return lbl;
	}

	private JButton makeButton(String text) {
		JButton btn = new JButton(text) {
			@Override
			protected void paintComponent(Graphics g) {
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g2.setColor(getBackground());
				g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
				g2.dispose();
				super.paintComponent(g);
			}
		};
		btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
		btn.setAlignmentX(Component.LEFT_ALIGNMENT);
		btn.setFocusPainted(false);
		btn.setBackground(new Color(245, 245, 245));
		btn.setBorder(new RoundedBorder(10, new Color(210, 210, 210)));
		btn.setFont(new Font("Arial", Font.PLAIN, 11));
		btn.setOpaque(false);
		return btn;
	}
}