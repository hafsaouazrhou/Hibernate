package com.cinema.util;

import javax.swing.*;
import java.awt.*;

public class UIConstants {
    public static final Color PRIMARY       = new Color(20, 30, 60);
    public static final Color PRIMARY_LIGHT = new Color(40, 60, 120);
    public static final Color ACCENT        = new Color(230, 80, 50);
    public static final Color BG_MAIN       = new Color(15, 20, 40);
    public static final Color BG_CARD       = new Color(25, 35, 65);
    public static final Color BG_TABLE      = new Color(20, 28, 55);
    public static final Color TEXT_PRIMARY  = new Color(230, 235, 255);
    public static final Color TEXT_SECONDARY= new Color(150, 165, 200);
    public static final Color SUCCESS       = new Color(50, 180, 100);
    public static final Color WARNING       = new Color(255, 180, 0);
    public static final Color DANGER        = new Color(220, 50, 50);
    public static final Color BORDER        = new Color(60, 80, 140);

    public static final Font FONT_TITLE    = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_BODY     = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL    = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_BUTTON   = new Font("Segoe UI", Font.BOLD, 12);

    public static JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(FONT_BUTTON);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(140, 34));
        return btn;
    }

    public static JTextField createTextField() {
        JTextField tf = new JTextField();
        tf.setBackground(new Color(30, 42, 80));
        tf.setForeground(TEXT_PRIMARY);
        tf.setCaretColor(TEXT_PRIMARY);
        tf.setFont(FONT_BODY);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        return tf;
    }

    public static JTextArea createTextArea() {
        JTextArea ta = new JTextArea();
        ta.setBackground(new Color(30, 42, 80));
        ta.setForeground(TEXT_PRIMARY);
        ta.setCaretColor(TEXT_PRIMARY);
        ta.setFont(FONT_BODY);
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        ta.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        return ta;
    }

    public static JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(TEXT_SECONDARY);
        lbl.setFont(FONT_BODY);
        return lbl;
    }

    public static JPanel createCard() {
        JPanel p = new JPanel();
        p.setBackground(BG_CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)));
        return p;
    }

    public static void styleTable(JTable table) {
        table.setBackground(BG_TABLE);
        table.setForeground(TEXT_PRIMARY);
        table.setGridColor(BORDER);
        table.setFont(FONT_BODY);
        table.setRowHeight(30);
        table.setSelectionBackground(PRIMARY_LIGHT);
        table.setSelectionForeground(Color.WHITE);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.getTableHeader().setBackground(PRIMARY);
        table.getTableHeader().setForeground(TEXT_PRIMARY);
        table.getTableHeader().setFont(FONT_BUTTON);
        table.getTableHeader().setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));
    }

    public static void styleCombo(JComboBox<?> cb) {
        cb.setBackground(new Color(30, 42, 80));
        cb.setForeground(TEXT_PRIMARY);
        cb.setFont(FONT_BODY);
    }
}
