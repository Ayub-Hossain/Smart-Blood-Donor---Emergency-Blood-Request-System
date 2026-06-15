package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * UIComponents – tiny shared Swing helpers to keep panels consistent.
 */
public final class UIComponents {

    private UIComponents() {}

    public static JButton makeAccentButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(UIConstants.FONT_BUTTON);
        btn.setForeground(UIConstants.TEXT_PRIMARY);
        btn.setBackground(UIConstants.ACCENT_RED);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIConstants.ACCENT_HOVER, 1),
            new EmptyBorder(8, 14, 8, 14)
        ));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JButton makeOutlineButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(UIConstants.FONT_BUTTON);
        btn.setForeground(UIConstants.TEXT_SECONDARY);
        btn.setBackground(UIConstants.BG_CARD);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIConstants.BORDER, 1),
            new EmptyBorder(8, 14, 8, 14)
        ));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JButton makeSmallIconButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(UIConstants.FONT_SMALL);
        btn.setForeground(UIConstants.TEXT_SECONDARY);
        btn.setBackground(UIConstants.BG_CARD);
        btn.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }
}

