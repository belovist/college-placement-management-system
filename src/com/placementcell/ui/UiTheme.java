package com.placementcell.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.border.Border;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;

public final class UiTheme {
    public static final Color APP_BG = new Color(242, 236, 229);
    public static final Color SIDEBAR_BG = new Color(25, 43, 58);
    public static final Color SIDEBAR_ACCENT = new Color(230, 157, 88);
    public static final Color PANEL_BG = new Color(251, 248, 243);
    public static final Color PANEL_ALT = new Color(244, 231, 217);
    public static final Color CARD_BLUE = new Color(60, 110, 113);
    public static final Color CARD_TERRACOTTA = new Color(196, 109, 70);
    public static final Color CARD_GOLD = new Color(221, 166, 92);
    public static final Color CARD_GREEN = new Color(74, 125, 93);
    public static final Color TEXT_PRIMARY = new Color(33, 42, 52);
    public static final Color TEXT_MUTED = new Color(99, 106, 114);
    public static final Color GRID = new Color(222, 213, 201);
    public static final Color SUCCESS = new Color(63, 133, 99);
    public static final Color DANGER = new Color(171, 82, 77);

    public static final Font TITLE_FONT = new Font("Segoe UI Semibold", Font.PLAIN, 28);
    public static final Font SUBTITLE_FONT = new Font("Segoe UI Semibold", Font.PLAIN, 18);
    public static final Font BODY_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font SMALL_FONT = new Font("Segoe UI", Font.PLAIN, 12);

    private UiTheme() {
    }

    public static void applyLookAndFeel() {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception ignored) {
        }
    }

    public static Border cardBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(235, 227, 216)),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)
        );
    }

    public static Border sectionBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(221, 210, 196)),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)
        );
    }

    public static void styleField(JTextField field) {
        field.setFont(BODY_FONT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(209, 199, 188)),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
    }

    public static void styleArea(JTextArea area) {
        area.setFont(BODY_FONT);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(209, 199, 188)),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
    }

    public static void styleCombo(JComboBox<?> combo) {
        combo.setFont(BODY_FONT);
    }

    public static void stylePrimaryButton(JButton button) {
        button.setFont(BODY_FONT);
        button.setFocusPainted(false);
        button.setBackground(CARD_BLUE);
        button.setForeground(Color.WHITE);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public static void styleSecondaryButton(JButton button) {
        button.setFont(BODY_FONT);
        button.setFocusPainted(false);
        button.setBackground(PANEL_ALT);
        button.setForeground(TEXT_PRIMARY);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public static void styleSurface(JComponent component) {
        component.setBackground(PANEL_BG);
        component.setForeground(TEXT_PRIMARY);
    }
}
