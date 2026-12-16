package com.stockflow.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

final class ViewStyles {

    static final Color BACKGROUND = new Color(244, 247, 251);
    static final Color SURFACE = Color.WHITE;
    static final Color INK = new Color(30, 41, 59);
    static final Color MUTED = new Color(111, 125, 145);
    static final Color BORDER = new Color(228, 233, 241);
    static final Color BLUE = new Color(53, 125, 230);
    static final Color GREEN = new Color(28, 160, 112);
    static final Color RED = new Color(213, 75, 81);

    private ViewStyles() { }

    static JPanel pageHeader(String title, String subtitle, JComponent trailing) {
        JPanel header = new JPanel(new BorderLayout(15, 8));
        header.setOpaque(false);

        JPanel labels = new JPanel();
        labels.setOpaque(false);
        labels.setLayout(new BoxLayout(labels, BoxLayout.Y_AXIS));
        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Arial", Font.BOLD, 24));
        heading.setForeground(INK);
        JLabel description = new JLabel(subtitle);
        description.setFont(new Font("Arial", Font.PLAIN, 12));
        description.setForeground(MUTED);
        description.setBorder(new EmptyBorder(5, 0, 0, 0));
        labels.add(heading);
        labels.add(description);

        header.add(labels, BorderLayout.WEST);
        if (trailing != null) header.add(trailing, BorderLayout.EAST);
        return header;
    }

    static JPanel card() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(SURFACE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(14, 15, 14, 15)));
        return panel;
    }

    static void styleTable(JTable table) {
        table.setRowHeight(34);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.setForeground(INK);
        table.setBackground(SURFACE);
        table.setSelectionBackground(new Color(224, 237, 255));
        table.setSelectionForeground(INK);
        table.setGridColor(new Color(238, 241, 246));
        table.setShowVerticalLines(false);
        table.setFillsViewportHeight(true);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 11));
        table.getTableHeader().setForeground(MUTED);
        table.getTableHeader().setBackground(new Color(248, 249, 252));
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));
        DefaultTableCellRenderer left = new DefaultTableCellRenderer();
        left.setBorder(new EmptyBorder(0, 8, 0, 8));
        for (int column = 0; column < table.getColumnCount(); column++) {
            table.getColumnModel().getColumn(column).setCellRenderer(left);
        }
    }

    static void styleButton(JButton button, Tone tone) {
        Color background;
        Color foreground;
        switch (tone) {
            case PRIMARY -> {
                background = BLUE;
                foreground = Color.WHITE;
            }
            case DANGER -> {
                background = new Color(255, 241, 241);
                foreground = RED;
            }
            default -> {
                background = SURFACE;
                foreground = INK;
            }
        }
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setForeground(foreground);
        button.setBackground(background);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(tone == Tone.PRIMARY ? BLUE : BORDER),
                new EmptyBorder(9, 14, 9, 14)));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);
    }

    static void styleField(JTextField field) {
        field.setFont(new Font("Arial", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(7, 9, 7, 9)));
        field.setPreferredSize(new Dimension(190, 36));
    }

    static void styleCombo(JComboBox<?> combo) {
        combo.setFont(new Font("Arial", Font.PLAIN, 12));
        combo.setBackground(Color.WHITE);
        combo.setPreferredSize(new Dimension(150, 36));
    }

    enum Tone { PRIMARY, SECONDARY, DANGER }
}
