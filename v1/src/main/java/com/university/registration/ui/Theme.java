package com.university.registration.ui;

import java.awt.Color;
import java.awt.Font;

/** Central place for colors and fonts so the whole UI stays consistent. */
public final class Theme {

    public static final Color BACKGROUND = new Color(0xF4F6FA);
    public static final Color CARD = Color.WHITE;
    public static final Color ACCENT = new Color(0x4F46E5);
    public static final Color ACCENT_DARK = new Color(0x4338CA);
    public static final Color ACCENT_SOFT = new Color(0xEEF2FF);
    public static final Color ACCENT_SOFT_HOVER = new Color(0xE0E7FF);
    public static final Color SUCCESS = new Color(0x10B981);
    public static final Color SUCCESS_TEXT = new Color(0x047857);
    public static final Color SUCCESS_BG = new Color(0xE8F8F1);
    public static final Color DANGER = new Color(0xEF4444);
    public static final Color DANGER_SOFT = new Color(0xFEF2F2);
    public static final Color DANGER_SOFT_HOVER = new Color(0xFEE2E2);
    public static final Color WARNING = new Color(0xB45309);
    public static final Color TEXT = new Color(0x1F2937);
    public static final Color MUTED = new Color(0x6B7280);
    public static final Color DISABLED = new Color(0x9CA3AF);
    public static final Color BORDER = new Color(0xE5E7EB);
    public static final Color NEUTRAL_SOFT = new Color(0xF3F4F6);
    public static final Color TABLE_HEADER = new Color(0xF9FAFB);
    public static final Color PASSED_BG = new Color(0xF9FAFB);

    private static final String FAMILY = "Segoe UI";

    private Theme() {
    }

    public static Font font(int style, float size) {
        return new Font(FAMILY, style, 13).deriveFont(style, size);
    }
}
