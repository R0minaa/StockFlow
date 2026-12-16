
package com.stockflow;

import com.formdev.flatlaf.FlatLightLaf;
import com.stockflow.view.MainFrame;

import javax.swing.*;

public class App {

    public static void main(String[] args) {

        try {
            FlatLightLaf.setup();
            UIManager.put("Component.arc", 10);
            UIManager.put("Button.arc", 10);
            UIManager.put("TextComponent.arc", 8);
        } catch (Exception e) {
            System.err.println("Could not load the application theme: " + e.getMessage());
        }

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
