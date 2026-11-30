package edu.birzeit.weatherexplorer;

import edu.birzeit.weatherexplorer.ui.MainFrame;
import edu.birzeit.weatherexplorer.ui.Theme;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Application entry point. Requires Java 17 or newer. */
public final class Main {
    private Main() { }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Use a cross-platform Swing look and feel so the project's dark
                // foreground/background colors remain readable on Windows as well.
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
                UIManager.put("TabbedPane.background", Theme.SURFACE_LIGHT);
                UIManager.put("TabbedPane.foreground", Theme.TEXT);
                UIManager.put("TabbedPane.selected", Theme.SURFACE);
                UIManager.put("Button.background", Theme.SURFACE_LIGHT);
                UIManager.put("Button.foreground", Theme.TEXT);
                UIManager.put("ComboBox.background", Theme.SURFACE_LIGHT);
                UIManager.put("ComboBox.foreground", Theme.TEXT);
            } catch (Exception ignored) {
                // The application has its own colors and component styling.
            }
            new MainFrame().setVisible(true);
        });
    }
}
