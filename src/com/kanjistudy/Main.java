package com.kanjistudy;

import com.kanjistudy.ui.AppFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // fall back to default look and feel
            }
            AppFrame frame = new AppFrame();
            frame.setVisible(true);
        });
    }
}
