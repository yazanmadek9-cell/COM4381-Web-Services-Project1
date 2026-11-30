package edu.birzeit.weatherexplorer.ui;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.JTableHeader;
import java.awt.Color;
import java.awt.Font;

public final class Theme {
    public static final Color BACKGROUND = new Color(12, 18, 32);
    public static final Color SURFACE = new Color(22, 31, 49);
    public static final Color SURFACE_LIGHT = new Color(30, 43, 65);
    public static final Color ACCENT = new Color(78, 174, 255);
    public static final Color ACCENT_DARK = new Color(31, 116, 190);
    public static final Color TEXT = new Color(239, 244, 250);
    public static final Color MUTED = new Color(160, 174, 195);
    public static final Color GREEN = new Color(93, 205, 155);
    public static final Color ORANGE = new Color(255, 190, 92);
    public static final Color RED = new Color(255, 116, 116);
    public static final Font BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font BODY_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font SMALL = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font TITLE = new Font("Segoe UI", Font.BOLD, 25);
    public static final Font BIG = new Font("Segoe UI", Font.BOLD, 48);

    private Theme() { }

    public static void styleField(JTextField field) {
        field.setFont(BODY);
        field.setForeground(TEXT);
        field.setCaretColor(TEXT);
        field.setBackground(SURFACE_LIGHT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(57, 75, 103)),
                BorderFactory.createEmptyBorder(9, 12, 9, 12)));
        field.setSelectionColor(ACCENT_DARK);
    }

    public static void styleTable(JTable table) {
        table.setFont(BODY);
        table.setForeground(TEXT);
        table.setBackground(SURFACE);
        table.setGridColor(new Color(45, 59, 82));
        table.setSelectionBackground(new Color(40, 78, 112));
        table.setSelectionForeground(TEXT);
        table.setRowHeight(31);
        table.setFillsViewportHeight(true);
        JTableHeader header = table.getTableHeader();
        header.setFont(BODY_BOLD);
        header.setForeground(TEXT);
        header.setBackground(SURFACE_LIGHT);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(57, 75, 103)));
    }

    public static void styleComponent(JComponent component) {
        component.setFont(BODY);
        component.setForeground(TEXT);
        component.setBackground(SURFACE);
    }
}
