package com.university.registration.ui;

import com.university.registration.model.OptimizationResult;
import com.university.registration.ui.components.RoundPanel;
import com.university.registration.ui.components.StatCard;
import com.university.registration.ui.components.UtilizationBar;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;

/** Bottom area: four statistic cards, the utilization bar and a status message. */
public final class ResultsPanel extends JPanel {

    private final StatCard hoursCard = new StatCard("Credit hours used");
    private final StatCard utilizationCard = new StatCard("Utilization");
    private final StatCard countCard = new StatCard("Courses selected");
    private final StatCard unusedCard = new StatCard("Unused hours");
    private final UtilizationBar bar = new UtilizationBar();
    private final JLabel message = new JLabel(" ");

    public ResultsPanel() {
        super(new BorderLayout(0, 12));
        setOpaque(false);

        JPanel stats = new JPanel(new GridLayout(1, 4, 14, 0));
        stats.setOpaque(false);
        stats.add(hoursCard);
        stats.add(utilizationCard);
        stats.add(countCard);
        stats.add(unusedCard);
        add(stats, BorderLayout.NORTH);

        RoundPanel barCard = new RoundPanel(new BorderLayout(0, 6));
        barCard.setBorder(new EmptyBorder(12, 16, 12, 16));
        message.setFont(Theme.font(Font.PLAIN, 12));
        barCard.add(bar, BorderLayout.CENTER);
        barCard.add(message, BorderLayout.SOUTH);
        add(barCard, BorderLayout.CENTER);

        reset();
    }

    public void show(OptimizationResult result) {
        hoursCard.setValue(result.totalCredits() + " / " + result.maxCredits());
        utilizationCard.setValue(String.format("%.1f%%", result.utilizationPercent()));
        countCard.setValue(String.valueOf(result.courseCount()));
        unusedCard.setValue(String.valueOf(result.unusedCredits()));
        bar.setPercent(result.utilizationPercent());

        if (result.slotConflict().isPresent()) {
            setMessage("Warning: schedule conflict in slot \"" + result.slotConflict().get()
                    + "\" between selected courses.", Theme.WARNING);
        } else if (result.eligibleCount() == 0) {
            setMessage("No course is available: every remaining course is locked by prerequisites or already passed.",
                    Theme.WARNING);
        } else {
            setMessage("Optimal load found among " + result.eligibleCount() + " available course(s) - "
                    + result.lockedCount() + " locked by prerequisites, " + result.passedCount()
                    + " already passed.", Theme.MUTED);
        }
    }

    public void reset() {
        hoursCard.setValue("-");
        utilizationCard.setValue("-");
        countCard.setValue("-");
        unusedCard.setValue("-");
        bar.setPercent(0);
        setMessage(" ", Theme.MUTED);
    }

    private void setMessage(String text, Color color) {
        message.setText(text);
        message.setForeground(color);
    }
}
