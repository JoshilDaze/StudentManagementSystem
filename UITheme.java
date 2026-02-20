package com.sias.util;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.ColorUIResource;
import java.awt.*;

/**
 * UITheme – single source of truth for all colours, fonts, and shared UI factories.
 * Edit here to restyle the entire application (DRY principle).
 */
public final class UITheme {

    // ── Colour Palette ────────────────────────────────────────
    public static final Color PRIMARY         = new Color(0x2C3E7A);   // Deep navy
    public static final Color PRIMARY_LIGHT   = new Color(0x3D55A8);
    public static final Color PRIMARY_DARK    = new Color(0x1A2754);
    public static final Color ACCENT          = new Color(0xF0A500);   // Amber
    public static final Color ACCENT_LIGHT    = new Color(0xFFBD33);
    public static final Color SUCCESS         = new Color(0x27AE60);
    public static final Color DANGER          = new Color(0xC0392B);
    public static final Color WARNING         = new Color(0xE67E22);
    public static final Color INFO            = new Color(0x2980B9);

    public static final Color BG_MAIN         = new Color(0xF0F2F5);
    public static final Color BG_CARD         = Color.WHITE;
    public static final Color BG_SIDEBAR      = new Color(0x1E2A52);
    public static final Color BG_TABLE_EVEN   = new Color(0xF7F9FC);
    public static final Color BG_TABLE_ODD    = Color.WHITE;
    public static final Color BG_TABLE_SELECT = new Color(0xD6E4FF);

    public static final Color TEXT_PRIMARY    = new Color(0x1A1A2E);
    public static final Color TEXT_SECONDARY  = new Color(0x6B7280);
    public static final Color TEXT_WHITE      = Color.WHITE;
    public static final Color TEXT_MUTED      = new Color(0x9CA3AF);

    public static final Color BORDER_DEFAULT  = new Color(0xDDE3ED);
    public static final Color BORDER_FOCUS    = PRIMARY_LIGHT;

    // Status badge colours
    public static final Color STATUS_ACTIVE    = new Color(0xD1FAE5);
    public static final Color STATUS_INACTIVE  = new Color(0xFEE2E2);
    public static final Color STATUS_GRAD      = new Color(0xDBEAFE);
    public static final Color STATUS_SUSPENDED = new Color(0xFEF3C7);

    // ── Typography ────────────────────────────────────────────
    public static final Font FONT_TITLE   = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_HEADING = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_SUBHEAD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_BODY    = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL   = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_MONO    = new Font("Consolas", Font.PLAIN, 12);
    public static final Font FONT_TABLE   = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_LABEL   = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font FONT_BTN     = new Font("Segoe UI", Font.BOLD, 12);

    // ── Dimensions ────────────────────────────────────────────
    public static final int SIDEBAR_WIDTH  = 220;
    public static final int TOPBAR_HEIGHT  = 60;
    public static final int CARD_RADIUS    = 12;
    public static final int FIELD_HEIGHT   = 36;
    public static final int BTN_HEIGHT     = 36;

    private UITheme() {}

    // ── Global L&F setup ─────────────────────────────────────

    public static void applyGlobalDefaults() {
        UIManager.put("Panel.background",           BG_MAIN);
        UIManager.put("OptionPane.background",      BG_CARD);
        UIManager.put("OptionPane.messageFont",     FONT_BODY);
        UIManager.put("Button.font",                FONT_BTN);
        UIManager.put("Label.font",                 FONT_BODY);
        UIManager.put("TextField.font",             FONT_BODY);
        UIManager.put("ComboBox.font",              FONT_BODY);
        UIManager.put("TextArea.font",              FONT_BODY);
        UIManager.put("Table.font",                 FONT_TABLE);
        UIManager.put("TableHeader.font",           FONT_SUBHEAD);
        UIManager.put("TableHeader.background",     PRIMARY);
        UIManager.put("TableHeader.foreground",     TEXT_WHITE);
        UIManager.put("Table.selectionBackground",  BG_TABLE_SELECT);
        UIManager.put("Table.selectionForeground",  TEXT_PRIMARY);
        UIManager.put("Table.gridColor",            BORDER_DEFAULT);
        UIManager.put("ScrollBar.width",            8);
        UIManager.put("TabbedPane.selected",        PRIMARY_LIGHT);
        UIManager.put("TabbedPane.selectedForeground", TEXT_WHITE);
        UIManager.put("TabbedPane.font",            FONT_BODY);
        UIManager.put("ToolTip.background",         PRIMARY_DARK);
        UIManager.put("ToolTip.foreground",         TEXT_WHITE);
        UIManager.put("ToolTip.font",               FONT_SMALL);
    }

    // ── Reusable component factories ─────────────────────────

    public static JButton makePrimaryButton(String text) {
        return makeButton(text, PRIMARY, TEXT_WHITE, PRIMARY_LIGHT);
    }

    public static JButton makeSuccessButton(String text) {
        return makeButton(text, SUCCESS, TEXT_WHITE, new Color(0x1E8449));
    }

    public static JButton makeDangerButton(String text) {
        return makeButton(text, DANGER, TEXT_WHITE, new Color(0x96281B));
    }

    public static JButton makeSecondaryButton(String text) {
        return makeButton(text, BG_CARD, TEXT_PRIMARY, BORDER_DEFAULT);
    }

    public static JButton makeAccentButton(String text) {
        return makeButton(text, ACCENT, TEXT_PRIMARY, ACCENT_LIGHT);
    }

    private static JButton makeButton(String text, Color bg, Color fg, Color hover) {
        JButton btn = new JButton(text) {
            private boolean hovered = false;
            {
                addMouseListener(new java.awt.event.MouseAdapter() {
                    public void mouseEntered(java.awt.event.MouseEvent e) { hovered = true;  repaint(); }
                    public void mouseExited (java.awt.event.MouseEvent e) { hovered = false; repaint(); }
                });
            }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(hovered ? hover : bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FONT_BTN);
        btn.setForeground(fg);
        btn.setBackground(bg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width + 20, BTN_HEIGHT));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JTextField makeTextField(String placeholder) {
        JTextField tf = new JTextField() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && !hasFocus()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setColor(TEXT_MUTED);
                    g2.setFont(FONT_BODY.deriveFont(Font.ITALIC));
                    g2.drawString(placeholder, 8, getHeight() / 2 + 5);
                    g2.dispose();
                }
            }
        };
        styleTextField(tf);
        return tf;
    }

    public static JPasswordField makePasswordField() {
        JPasswordField pf = new JPasswordField();
        styleTextField(pf);
        return pf;
    }

    private static void styleTextField(JTextField tf) {
        tf.setFont(FONT_BODY);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_DEFAULT, 1, true),
            new EmptyBorder(4, 8, 4, 8)
        ));
        tf.setPreferredSize(new Dimension(tf.getPreferredSize().width, FIELD_HEIGHT));
        tf.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) {
                tf.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER_FOCUS, 2, true),
                    new EmptyBorder(3, 7, 3, 7)));
            }
            public void focusLost(java.awt.event.FocusEvent e) {
                tf.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER_DEFAULT, 1, true),
                    new EmptyBorder(4, 8, 4, 8)));
            }
        });
    }

    public static JComboBox<String> makeComboBox(String... items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setFont(FONT_BODY);
        cb.setBackground(BG_CARD);
        cb.setPreferredSize(new Dimension(cb.getPreferredSize().width, FIELD_HEIGHT));
        return cb;
    }

    public static JLabel makeLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(TEXT_SECONDARY);
        return lbl;
    }

    public static JPanel makeCard(int padding) {
        JPanel card = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_CARD);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, CARD_RADIUS, CARD_RADIUS);
                g2.setColor(BORDER_DEFAULT);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, CARD_RADIUS, CARD_RADIUS);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(padding, padding, padding, padding));
        return card;
    }

    public static Color statusColor(String status) {
        if (status == null) return STATUS_INACTIVE;
        return switch (status) {
            case "Active"    -> STATUS_ACTIVE;
            case "Graduated" -> STATUS_GRAD;
            case "Suspended" -> STATUS_SUSPENDED;
            default          -> STATUS_INACTIVE;
        };
    }

    public static Color statusTextColor(String status) {
        if (status == null) return DANGER;
        return switch (status) {
            case "Active"    -> SUCCESS;
            case "Graduated" -> INFO;
            case "Suspended" -> WARNING;
            default          -> DANGER;
        };
    }
}
