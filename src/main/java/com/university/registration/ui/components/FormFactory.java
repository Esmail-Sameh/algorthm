package com.university.registration.ui.components;

import com.university.registration.ui.Theme;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.Dimension;
import java.awt.Font;

/** Small helpers that build consistently styled form widgets. */
public final class FormFactory {

    private FormFactory() {
    }

    public static JTextField textField(String tooltip) {
        JTextField field = new JTextField();
        field.setFont(Theme.font(Font.PLAIN, 13));
        field.setToolTipText(tooltip);
        field.setBorder(new CompoundBorder(new LineBorder(Theme.BORDER, 1, true), new EmptyBorder(7, 10, 7, 10)));
        return field;
    }

    public static JLabel caption(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.font(Font.BOLD, 12));
        label.setForeground(Theme.MUTED);
        label.setBorder(new EmptyBorder(8, 0, 4, 0));
        label.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        return label;
    }

    /** Make a component stretch horizontally inside a vertical BoxLayout. */
    public static <T extends JComponent> T fullWidth(T component, int height) {
        component.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        component.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        return component;
    }
}
