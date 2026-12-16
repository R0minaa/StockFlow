package com.stockflow.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

public class MainFrame extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel mainPanel = new JPanel(cardLayout);
    private final Map<String, JButton> navigationButtons = new LinkedHashMap<>();
    private final DashboardPanel dashboardPanel = new DashboardPanel();
    private final ProductsPanel productsPanel = new ProductsPanel();
    private final CategoriesPanel categoriesPanel = new CategoriesPanel();
    private final SuppliersPanel suppliersPanel = new SuppliersPanel();
    private final StockMovementsPanel stockMovementsPanel = new StockMovementsPanel();
    private final JLabel pageTitle = new JLabel("Dashboard");
    private final Color sidebarColor = new Color(27, 39, 59);
    private final Color activeColor = new Color(59, 130, 246);

    public MainFrame() {
        setTitle("StockFlow | Inventory Management");
        setSize(1320, 840);
        setMinimumSize(new Dimension(1000, 650));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(245, 247, 251));

        add(createSidebar(), BorderLayout.WEST);
        add(createWorkspace(), BorderLayout.CENTER);

        mainPanel.add(dashboardPanel, "Dashboard");
        mainPanel.add(productsPanel, "Products");
        mainPanel.add(categoriesPanel, "Categories");
        mainPanel.add(suppliersPanel, "Suppliers");
        mainPanel.add(stockMovementsPanel, "Stock Movements");

        showPage("Dashboard");
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(sidebarColor);
        sidebar.setPreferredSize(new Dimension(238, 800));
        sidebar.setBorder(new EmptyBorder(24, 15, 18, 15));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JLabel brand = new JLabel("STOCKFLOW");
        brand.setForeground(Color.WHITE);
        brand.setFont(new Font("Arial", Font.BOLD, 23));
        brand.setBorder(new EmptyBorder(10, 12, 4, 0));
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(brand);

        JLabel caption = new JLabel("INVENTORY WORKSPACE");
        caption.setForeground(new Color(155, 169, 190));
        caption.setFont(new Font("Arial", Font.BOLD, 10));
        caption.setBorder(new EmptyBorder(0, 12, 28, 0));
        caption.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(caption);

        String[] pages = {"Dashboard", "Products", "Categories", "Suppliers", "Stock Movements"};
        String[] marks = {"\u2302", "\u25A6", "\u25A4", "\u2659", "\u2195"};
        for (int i = 0; i < pages.length; i++) {
            String page = pages[i];
            JButton button = new JButton(marks[i] + "   " + page);
            button.setHorizontalAlignment(SwingConstants.LEFT);
            button.setFont(new Font("Arial", Font.PLAIN, 14));
            button.setForeground(new Color(220, 228, 240));
            button.setBackground(sidebarColor);
            button.setBorder(new EmptyBorder(13, 13, 13, 10));
            button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            button.setAlignmentX(Component.LEFT_ALIGNMENT);
            button.setFocusPainted(false);
            button.setBorderPainted(false);
            button.setOpaque(true);
            button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            button.addActionListener(e -> showPage(page));
            navigationButtons.put(page, button);
            sidebar.add(button);
            sidebar.add(Box.createVerticalStrut(5));
        }

        sidebar.add(Box.createVerticalGlue());
        JLabel footer = new JLabel("StockFlow  |  Local inventory");
        footer.setForeground(new Color(155, 169, 190));
        footer.setFont(new Font("Arial", Font.PLAIN, 11));
        footer.setBorder(new EmptyBorder(0, 10, 5, 0));
        footer.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(footer);
        return sidebar;
    }

    private JPanel createWorkspace() {
        JPanel workspace = new JPanel(new BorderLayout(0, 0));
        workspace.setBackground(new Color(245, 247, 251));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(230, 234, 240)),
                new EmptyBorder(17, 28, 17, 28)));

        pageTitle.setFont(new Font("Arial", Font.BOLD, 20));
        pageTitle.setForeground(new Color(35, 45, 65));
        topBar.add(pageTitle, BorderLayout.WEST);

        JLabel date = new JLabel(LocalDate.now().format(
                DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy")));
        date.setFont(new Font("Arial", Font.PLAIN, 13));
        date.setForeground(new Color(120, 130, 145));
        topBar.add(date, BorderLayout.EAST);

        mainPanel.setBackground(new Color(245, 247, 251));
        workspace.add(topBar, BorderLayout.NORTH);
        workspace.add(mainPanel, BorderLayout.CENTER);
        return workspace;
    }

    public void showPage(String page) {
        cardLayout.show(mainPanel, page);
        pageTitle.setText(page);

        for (Map.Entry<String, JButton> entry : navigationButtons.entrySet()) {
            boolean active = entry.getKey().equals(page);
            entry.getValue().setBackground(active ? activeColor : sidebarColor);
            entry.getValue().setForeground(active ? Color.WHITE : new Color(220, 228, 240));
        }

        switch (page) {
            case "Dashboard" -> dashboardPanel.refreshDashboard();
            case "Products" -> productsPanel.refreshData();
            case "Categories" -> categoriesPanel.refreshData();
            case "Suppliers" -> suppliersPanel.refreshData();
            case "Stock Movements" -> stockMovementsPanel.refreshData();
            default -> { }
        }
    }
}
