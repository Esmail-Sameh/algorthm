package com.university.registration.ui.components;

import com.university.registration.ui.Theme;

import javax.swing.JLabel;
import java.awt.BorderLayout;
import java.awt.Font;

/** A small card showing a title and one big value. */
public class StatCard extends RoundPanel {

    private final JLabel valueLabel = new JLabel("-");

    public StatCard(String title) {
        super(new BorderLayout(0, 4));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.font(Font.PLAIN, 12));
        titleLabel.setForeground(Theme.MUTED);
        valueLabel.setFont(Theme.font(Font.BOLD, 26));
        valueLabel.setForeground(Theme.ACCENT);
        add(titleLabel, BorderLayout.NORTH);
        add(valueLabel, BorderLayout.CENTER);
    }

    public void setValue(String value) {
        valueLabel.setText(value);
    }
}
