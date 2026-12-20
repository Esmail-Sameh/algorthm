package com.university.registration.ui.components;

import com.university.registration.ui.Theme;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Horizontal progress bar that shows credit utilization (0-100%). */
public class UtilizationBar extends JComponent {

    private double percent;

    public UtilizationBar() {
        setPreferredSize(new Dimension(100, 14));
    }

    public void setPercent(double percent) {
        this.percent = Math.max(0, Math.min(100, percent));
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        g2.setColor(Theme.BORDER);
        g2.fillRoundRect(0, 0, w, h, h, h);
        int filled = (int) (w * percent / 100.0);
        if (filled > 0) {
            g2.setPaint(new GradientPaint(0, 0, Theme.ACCENT, w, 0, Theme.SUCCESS));
            g2.fillRoundRect(0, 0, Math.max(filled, h), h, h, h);
        }
        g2.dispose();
    }
}
