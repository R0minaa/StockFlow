package com.stockflow.view;

import com.stockflow.dao.CategoryDAO;
import com.stockflow.dao.ProductDAO;
import com.stockflow.dao.SupplierDAO;
import com.stockflow.model.Product;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class DashboardPanel extends JPanel {

    private final ProductDAO productDAO = new ProductDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final SupplierDAO supplierDAO = new SupplierDAO();

    private final Color background = new Color(244, 247, 251);
    private final Color ink = new Color(30, 41, 59);
    private final Color muted = new Color(111, 125, 145);
    private final Color border = new Color(228, 233, 241);

    private JPanel metricsPanel;
    private JPanel stockHealthPanel;
    private JPanel topProductsPanel;
    private DefaultTableModel lowStockModel;
    private JLabel valuationValue;
    private JLabel healthSummary;
    private JLabel lastUpdatedLabel;

    public DashboardPanel() {
        setLayout(new BorderLayout());
        setBackground(background);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(background);
        content.setBorder(new EmptyBorder(24, 28, 28, 28));

        content.add(createHeader());
        content.add(Box.createVerticalStrut(20));
        content.add(createMetricsPanel());
        content.add(Box.createVerticalStrut(18));
        content.add(createOverviewRow());
        content.add(Box.createVerticalStrut(18));
        content.add(createDetailsRow());
        content.add(Box.createVerticalStrut(18));
        content.add(createQuickActions());

        JScrollPane scrollPane = new JScrollPane(content);
        scrollPane.setBorder(null);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getViewport().setBackground(background);
        add(scrollPane, BorderLayout.CENTER);

    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout(12, 8));
        header.setOpaque(false);

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));

        JLabel welcome = new JLabel(greeting() + ", here is your inventory");
        welcome.setFont(new Font("Arial", Font.BOLD, 25));
        welcome.setForeground(ink);

        JLabel subtitle = new JLabel("Track stock levels, product value, and items that need attention.");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));
        subtitle.setForeground(muted);
        subtitle.setBorder(new EmptyBorder(5, 0, 0, 0));

        titles.add(welcome);
        titles.add(subtitle);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        right.setOpaque(false);
        lastUpdatedLabel = new JLabel("Ready");
        lastUpdatedLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        lastUpdatedLabel.setForeground(muted);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        refreshButton.addActionListener(e -> refreshDashboard());
        right.add(lastUpdatedLabel);
        right.add(refreshButton);

        header.add(titles, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private String greeting() {
        int hour = LocalTime.now().getHour();
        if (hour < 12) return "Good morning";
        if (hour < 18) return "Good afternoon";
        return "Good evening";
    }

    private JPanel createMetricsPanel() {
        metricsPanel = new JPanel(new GridLayout(1, 4, 14, 0));
        metricsPanel.setOpaque(false);
        metricsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 112));
        metricsPanel.setPreferredSize(new Dimension(900, 112));
        return metricsPanel;
    }

    private JPanel createMetricCard(String title, String value, String note, Color accent) {
        CardPanel card = new CardPanel();
        card.setLayout(new BorderLayout(8, 8));
        card.setBorder(new EmptyBorder(15, 17, 14, 16));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        titleLabel.setForeground(muted);
        JLabel dot = new JLabel("\u25CF");
        dot.setForeground(accent);
        header.add(titleLabel, BorderLayout.WEST);
        header.add(dot, BorderLayout.EAST);

        JLabel number = new JLabel(value);
        number.setFont(new Font("Arial", Font.BOLD, 26));
        number.setForeground(ink);
        JLabel noteLabel = new JLabel(note);
        noteLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        noteLabel.setForeground(muted);

        card.add(header, BorderLayout.NORTH);
        card.add(number, BorderLayout.CENTER);
        card.add(noteLabel, BorderLayout.SOUTH);
        return card;
    }

    private JPanel createOverviewRow() {
        JPanel row = new JPanel(new GridLayout(1, 2, 16, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 205));
        row.setPreferredSize(new Dimension(900, 205));

        CardPanel healthCard = createSectionCard("Stock health", "A live breakdown of products by stock status");
        stockHealthPanel = new JPanel();
        stockHealthPanel.setOpaque(false);
        stockHealthPanel.setLayout(new BoxLayout(stockHealthPanel, BoxLayout.Y_AXIS));
        healthSummary = new JLabel("Loading stock data...");
        healthSummary.setFont(new Font("Arial", Font.PLAIN, 12));
        healthSummary.setForeground(muted);
        healthCard.add(stockHealthPanel, BorderLayout.CENTER);
        healthCard.add(healthSummary, BorderLayout.SOUTH);

        JPanel valuationCard = new JPanel(new BorderLayout(10, 12)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, new Color(52, 143, 245),
                        getWidth(), getHeight(), new Color(41, 96, 214)));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        valuationCard.setOpaque(false);
        valuationCard.setBorder(new EmptyBorder(19, 21, 18, 21));
        JLabel valuationTitle = new JLabel("INVENTORY VALUATION");
        valuationTitle.setFont(new Font("Arial", Font.BOLD, 11));
        valuationTitle.setForeground(new Color(220, 235, 255));
        valuationValue = new JLabel("\u20AC \u2014");
        valuationValue.setFont(new Font("Arial", Font.BOLD, 31));
        valuationValue.setForeground(Color.WHITE);
        JLabel valuationNote = new JLabel("Based on current quantity x purchase price");
        valuationNote.setFont(new Font("Arial", Font.PLAIN, 12));
        valuationNote.setForeground(new Color(225, 238, 255));
        JLabel trendMark = new JLabel("\u20AC");
        trendMark.setHorizontalAlignment(SwingConstants.CENTER);
        trendMark.setFont(new Font("Arial", Font.BOLD, 19));
        trendMark.setForeground(Color.WHITE);
        trendMark.setOpaque(true);
        trendMark.setBackground(new Color(255, 255, 255, 55));
        trendMark.setPreferredSize(new Dimension(42, 42));

        JPanel valuationHeader = new JPanel(new BorderLayout());
        valuationHeader.setOpaque(false);
        valuationHeader.add(valuationTitle, BorderLayout.WEST);
        valuationHeader.add(trendMark, BorderLayout.EAST);
        valuationCard.add(valuationHeader, BorderLayout.NORTH);
        valuationCard.add(valuationValue, BorderLayout.CENTER);
        valuationCard.add(valuationNote, BorderLayout.SOUTH);

        row.add(healthCard);
        row.add(valuationCard);
        return row;
    }

    private JPanel createDetailsRow() {
        JPanel row = new JPanel(new GridLayout(1, 2, 16, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 330));
        row.setPreferredSize(new Dimension(900, 330));

        CardPanel lowStockCard = createSectionCard("Needs attention", "Products at or below their minimum stock");
        lowStockModel = new DefaultTableModel(
                new String[]{"Product", "SKU", "In stock", "Minimum"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable lowStockTable = new JTable(lowStockModel);
        styleTable(lowStockTable);
        JScrollPane tableScroll = new JScrollPane(lowStockTable);
        tableScroll.setBorder(BorderFactory.createLineBorder(border));
        lowStockCard.add(tableScroll, BorderLayout.CENTER);

        CardPanel topCard = createSectionCard("Top stocked products", "Products with the highest quantity on hand");
        topProductsPanel = new JPanel();
        topProductsPanel.setOpaque(false);
        topProductsPanel.setLayout(new BoxLayout(topProductsPanel, BoxLayout.Y_AXIS));
        topCard.add(topProductsPanel, BorderLayout.CENTER);

        row.add(lowStockCard);
        row.add(topCard);
        return row;
    }

    private void styleTable(JTable table) {
        table.setRowHeight(31);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.setForeground(ink);
        table.setGridColor(new Color(238, 241, 246));
        table.setShowVerticalLines(false);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 11));
        table.getTableHeader().setForeground(muted);
        table.getTableHeader().setBackground(new Color(248, 249, 252));
    }

    private JPanel createQuickActions() {
        JPanel section = new JPanel(new BorderLayout(0, 11));
        section.setOpaque(false);
        section.setMaximumSize(new Dimension(Integer.MAX_VALUE, 95));

        JLabel title = new JLabel("Quick actions");
        title.setFont(new Font("Arial", Font.BOLD, 16));
        title.setForeground(ink);

        JPanel actions = new JPanel(new GridLayout(1, 3, 12, 0));
        actions.setOpaque(false);
        actions.add(createActionButton("+  Manage products", "Products"));
        actions.add(createActionButton("+  Manage suppliers", "Suppliers"));
        actions.add(createActionButton("<>  Record stock movement", "Stock Movements"));
        section.add(title, BorderLayout.NORTH);
        section.add(actions, BorderLayout.CENTER);
        return section;
    }

    private JButton createActionButton(String text, String destination) {
        JButton button = new JButton(text);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setForeground(new Color(52, 104, 190));
        button.setBackground(Color.WHITE);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(border), new EmptyBorder(11, 14, 11, 14)));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addActionListener(e -> {
            Window window = SwingUtilities.getWindowAncestor(this);
            if (window instanceof MainFrame frame) frame.showPage(destination);
        });
        return button;
    }

    private CardPanel createSectionCard(String title, String subtitle) {
        CardPanel card = new CardPanel();
        card.setBorder(new EmptyBorder(16, 17, 16, 17));

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 15));
        titleLabel.setForeground(ink);
        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        subtitleLabel.setForeground(muted);
        subtitleLabel.setBorder(new EmptyBorder(4, 0, 0, 0));
        heading.add(titleLabel);
        heading.add(subtitleLabel);
        card.add(heading, BorderLayout.NORTH);
        return card;
    }

    public void refreshDashboard() {
        try {
            List<Product> products = productDAO.getAllProducts();
            int categories = categoryDAO.getAllCategories().size();
            int suppliers = supplierDAO.getAllSuppliers().size();
            int units = products.stream().mapToInt(Product::getQuantity).sum();
            int lowStock = (int) products.stream()
                    .filter(p -> p.getQuantity() <= p.getMinimumStock()).count();

            metricsPanel.removeAll();
            metricsPanel.add(createMetricCard("Total products", String.valueOf(products.size()),
                    "Items in your catalogue", new Color(49, 126, 235)));
            metricsPanel.add(createMetricCard("Units in stock", String.format(Locale.US, "%,d", units),
                    "Across all products", new Color(28, 174, 117)));
            metricsPanel.add(createMetricCard("Low stock", String.valueOf(lowStock),
                    "At or below minimum", new Color(239, 91, 91)));
            metricsPanel.add(createMetricCard("Suppliers", String.valueOf(suppliers),
                    categories + " product categories", new Color(136, 103, 232)));

            BigDecimal value = products.stream()
                    .filter(p -> p.getPurchasePrice() != null)
                    .map(p -> p.getPurchasePrice().multiply(BigDecimal.valueOf(p.getQuantity())))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            valuationValue.setText("\u20AC " + new DecimalFormat("#,##0.00").format(value));

            updateStockHealth(products);
            updateLowStockTable(products);
            updateTopProducts(products);
            lastUpdatedLabel.setText("Updated " + LocalTime.now().withNano(0));
            lastUpdatedLabel.setToolTipText(null);
        } catch (RuntimeException | java.sql.SQLException e) {
            metricsPanel.removeAll();
            metricsPanel.add(createMetricCard("Database status", "Unavailable",
                    "Check your MySQL connection", new Color(220, 65, 65)));
            lowStockModel.setRowCount(0);
            topProductsPanel.removeAll();
            valuationValue.setText("\u20AC \u2014");
            healthSummary.setText("Inventory details are unavailable");
            lastUpdatedLabel.setText("Could not load inventory");
            lastUpdatedLabel.setToolTipText(e.getMessage());
        }

        metricsPanel.revalidate();
        metricsPanel.repaint();
        stockHealthPanel.revalidate();
        stockHealthPanel.repaint();
        topProductsPanel.revalidate();
        topProductsPanel.repaint();
    }

    private void updateStockHealth(List<Product> products) {
        long out = products.stream().filter(p -> p.getQuantity() <= 0).count();
        long low = products.stream().filter(p -> p.getQuantity() > 0
                && p.getQuantity() <= p.getMinimumStock()).count();
        long healthy = products.size() - out - low;
        int total = Math.max(1, products.size());

        stockHealthPanel.removeAll();
        stockHealthPanel.add(createHealthRow("Healthy stock", healthy, products.size(), total,
                new Color(36, 181, 125)));
        stockHealthPanel.add(Box.createVerticalStrut(7));
        stockHealthPanel.add(createHealthRow("Running low", low, products.size(), total,
                new Color(246, 175, 59)));
        stockHealthPanel.add(Box.createVerticalStrut(7));
        stockHealthPanel.add(createHealthRow("Out of stock", out, products.size(), total,
                new Color(235, 91, 91)));
        healthSummary.setText(products.size() + " products tracked across the inventory");
    }

    private JPanel createHealthRow(String name, long value, int max, int total, Color color) {
        JPanel row = new JPanel(new BorderLayout(8, 4));
        row.setOpaque(false);
        JLabel label = new JLabel(name);
        label.setFont(new Font("Arial", Font.PLAIN, 12));
        label.setForeground(ink);
        JLabel count = new JLabel(value + "  \u00B7  " + Math.round(value * 100.0 / total) + "%");
        count.setFont(new Font("Arial", Font.BOLD, 11));
        count.setForeground(muted);
        JPanel labels = new JPanel(new BorderLayout());
        labels.setOpaque(false);
        labels.add(label, BorderLayout.WEST);
        labels.add(count, BorderLayout.EAST);
        JProgressBar bar = new JProgressBar(0, Math.max(1, max));
        bar.setValue((int) value);
        bar.setStringPainted(false);
        bar.setBorderPainted(false);
        bar.setForeground(color);
        bar.setBackground(new Color(238, 241, 246));
        bar.setPreferredSize(new Dimension(100, 8));
        JPanel body = new JPanel(new BorderLayout(0, 5));
        body.setOpaque(false);
        body.add(labels, BorderLayout.NORTH);
        body.add(bar, BorderLayout.SOUTH);
        row.add(body, BorderLayout.CENTER);
        return row;
    }

    private void updateLowStockTable(List<Product> products) {
        lowStockModel.setRowCount(0);
        products.stream()
                .filter(p -> p.getQuantity() <= p.getMinimumStock())
                .sorted(Comparator.comparingInt(Product::getQuantity))
                .limit(8)
                .forEach(p -> lowStockModel.addRow(new Object[]{
                        p.getProductName(), p.getSku(), p.getQuantity(), p.getMinimumStock()
                }));
    }

    private void updateTopProducts(List<Product> products) {
        topProductsPanel.removeAll();
        List<Product> top = new ArrayList<>(products);
        top.sort(Comparator.comparingInt(Product::getQuantity).reversed());
        top = top.stream().limit(5).toList();
        int maxQuantity = top.stream().mapToInt(Product::getQuantity).max().orElse(1);

        if (top.isEmpty()) {
            JLabel empty = new JLabel("Add products to see your stock distribution.");
            empty.setForeground(muted);
            empty.setFont(new Font("Arial", Font.PLAIN, 12));
            topProductsPanel.add(empty);
            return;
        }

        for (Product product : top) {
            JPanel item = new JPanel(new BorderLayout(8, 4));
            item.setOpaque(false);
            item.setBorder(new EmptyBorder(3, 0, 3, 0));
            JLabel name = new JLabel(product.getProductName());
            name.setFont(new Font("Arial", Font.PLAIN, 12));
            name.setForeground(ink);
            JLabel quantity = new JLabel(String.valueOf(product.getQuantity()));
            quantity.setFont(new Font("Arial", Font.BOLD, 11));
            quantity.setForeground(muted);
            JProgressBar bar = new JProgressBar(0, Math.max(1, maxQuantity));
            bar.setValue(product.getQuantity());
            bar.setBorderPainted(false);
            bar.setForeground(new Color(65, 142, 239));
            bar.setBackground(new Color(238, 242, 248));
            bar.setPreferredSize(new Dimension(100, 9));
            JPanel barRow = new JPanel(new BorderLayout(8, 0));
            barRow.setOpaque(false);
            barRow.add(bar, BorderLayout.CENTER);
            barRow.add(quantity, BorderLayout.EAST);
            item.add(name, BorderLayout.NORTH);
            item.add(barRow, BorderLayout.CENTER);
            topProductsPanel.add(item);
        }
    }

    private static class CardPanel extends JPanel {
        private CardPanel() {
            super(new BorderLayout());
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
            g2.setColor(new Color(230, 235, 242));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
