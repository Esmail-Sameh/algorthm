package com.university.registration.ui.components;

import com.university.registration.ui.Theme;

import javax.swing.JButton;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/** Flat button with rounded corners and a hover color. */
public class RoundButton extends JButton {

    private final Color normal;
    private final Color hover;
    private boolean hovered;

    public RoundButton(String text, Color normal, Color hover, Color foreground) {
        super(text);
        this.normal = normal;
        this.hover = hover;
        setForeground(foreground);
        setFont(Theme.font(java.awt.Font.BOLD, 13));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(new EmptyBorder(9, 14, 9, 14));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                repaint();
            }
        });
    }

    public static RoundButton primary(String text) {
        return new RoundButton(text, Theme.ACCENT, Theme.ACCENT_DARK, Color.WHITE);
    }

    public static RoundButton soft(String text) {
        return new RoundButton(text, Theme.ACCENT_SOFT, Theme.ACCENT_SOFT_HOVER, Theme.ACCENT);
    }

    public static RoundButton neutral(String text) {
        return new RoundButton(text, Theme.NEUTRAL_SOFT, Theme.BORDER, Theme.TEXT);
    }

    public static RoundButton danger(String text) {
        return new RoundButton(text, Theme.DANGER_SOFT, Theme.DANGER_SOFT_HOVER, Theme.DANGER);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(hovered ? hover : normal);
        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
        g2.dispose();
        super.paintComponent(g);
    }
}
