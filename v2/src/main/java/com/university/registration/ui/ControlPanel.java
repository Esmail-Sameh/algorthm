package com.university.registration.ui;

import com.university.registration.service.CreditLimitPolicy;
import com.university.registration.ui.components.FormFactory;
import com.university.registration.ui.components.RoundButton;
import com.university.registration.ui.components.RoundPanel;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;

/**
 * Left-hand card. The student enters the cumulative GPA; the credit-hour limit W is derived from the college
 * bylaw ({@link CreditLimitPolicy}) and can be overridden manually for special cases.
 */
public final class ControlPanel extends RoundPanel {

    /** Callbacks triggered by the buttons. */
    public interface Actions {
        void onAdd();

        void onImport();

        void onExport();

        void onRemove();

        void onLoadSample();

        void onOptimize();

        void onSemesterChanged();
    }

    private final CreditLimitPolicy policy;
    private final JSpinner gpaSpinner = new JSpinner(new SpinnerNumberModel(2.70, 0.0, CreditLimitPolicy.MAX_GPA, 0.01));
    private static final int MAX_SEMESTER = 12;

    private final JComboBox<String> semesterBox = new JComboBox<>(semesterChoices());
    private final JLabel allowedValue = new JLabel("-");
    private final JLabel ruleLabel = new JLabel(" ");
    private final JCheckBox overrideCheck = new JCheckBox("Manual override (special case)");
    private final JSpinner overrideSpinner = new JSpinner(new SpinnerNumberModel(18, 1, 30, 1));

    public ControlPanel(Actions actions, CreditLimitPolicy policy) {
        super(new BorderLayout());
        this.policy = policy;
        setPreferredSize(new Dimension(290, 0));

        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));

        box.add(heading("Student"));
        box.add(FormFactory.caption("CUMULATIVE GPA (0.00 - 4.00)"));
        gpaSpinner.setEditor(new JSpinner.NumberEditor(gpaSpinner, "0.00"));
        gpaSpinner.setFont(Theme.font(Font.PLAIN, 14));
        box.add(FormFactory.fullWidth(gpaSpinner, 34));

        box.add(FormFactory.caption("CURRENT SEMESTER"));
        semesterBox.setFont(Theme.font(Font.PLAIN, 14));
        semesterBox.setToolTipText("Only the courses of semesters 1 to the chosen semester are shown and considered");
        box.add(FormFactory.fullWidth(semesterBox, 34));

        box.add(FormFactory.caption("MAX CREDIT HOURS (W) FROM BYLAW"));
        allowedValue.setFont(Theme.font(Font.BOLD, 30));
        allowedValue.setForeground(Theme.ACCENT);
        allowedValue.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        box.add(allowedValue);
        ruleLabel.setFont(Theme.font(Font.PLAIN, 12));
        ruleLabel.setForeground(Theme.MUTED);
        ruleLabel.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        box.add(ruleLabel);

        box.add(Box.createVerticalStrut(6));
        overrideCheck.setOpaque(false);
        overrideCheck.setFont(Theme.font(Font.PLAIN, 13));
        box.add(FormFactory.fullWidth(overrideCheck, 28));
        overrideSpinner.setFont(Theme.font(Font.PLAIN, 14));
        overrideSpinner.setEnabled(false);
        box.add(FormFactory.fullWidth(overrideSpinner, 34));

        box.add(Box.createVerticalStrut(16));
        box.add(heading("Catalog"));
        box.add(Box.createVerticalStrut(6));
        addButton(box, RoundButton.soft("+  Add course..."), 36, actions::onAdd);
        addButton(box, RoundButton.neutral("Import / paste catalog..."), 36, actions::onImport);
        addButton(box, RoundButton.neutral("Export catalog..."), 36, actions::onExport);
        addButton(box, RoundButton.danger("Remove selected"), 36, actions::onRemove);
        addButton(box, RoundButton.neutral("Load sample data"), 36, actions::onLoadSample);
        box.add(Box.createVerticalGlue());
        addButton(box, RoundButton.primary("Optimize registration"), 44, actions::onOptimize);

        add(box, BorderLayout.CENTER);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        gpaSpinner.addChangeListener(e -> refreshAllowed());
        semesterBox.addActionListener(e -> actions.onSemesterChanged());
        overrideCheck.addActionListener(e -> {
            overrideSpinner.setEnabled(overrideCheck.isSelected());
            if (overrideCheck.isSelected()) {
                overrideSpinner.setValue(policy.maxCredits(gpa()));
            }
            refreshAllowed();
        });
        overrideSpinner.addChangeListener(e -> refreshAllowed());
        refreshAllowed();
    }

    public double gpa() {
        return ((Number) gpaSpinner.getValue()).doubleValue();
    }

    /** 0 means all semesters; otherwise courses of semesters 1..N are shown and considered. */
    public int currentSemester() {
        return semesterBox.getSelectedIndex();
    }

    public void setCurrentSemester(int semester) {
        semesterBox.setSelectedIndex(Math.max(0, Math.min(MAX_SEMESTER, semester)));
    }

    private static String[] semesterChoices() {
        String[] items = new String[MAX_SEMESTER + 1];
        items[0] = "All semesters";
        for (int i = 1; i <= MAX_SEMESTER; i++) {
            items[i] = "Semester " + i;
        }
        return items;
    }

    public void setGpa(double gpa) {
        gpaSpinner.setValue(gpa);
    }

    /** The credit-hour limit W: the manual override if enabled, otherwise the bylaw limit for the GPA. */
    public int maxCredits() {
        return overrideCheck.isSelected() ? (Integer) overrideSpinner.getValue() : policy.maxCredits(gpa());
    }

    private void refreshAllowed() {
        int bylaw = policy.maxCredits(gpa());
        if (overrideCheck.isSelected()) {
            allowedValue.setText(String.valueOf(maxCredits()));
            ruleLabel.setText(html("Manual override in use. The bylaw limit for this GPA is " + bylaw + "."));
        } else {
            allowedValue.setText(String.valueOf(bylaw));
            ruleLabel.setText(html(policy.describe(gpa())));
        }
    }

    private static String html(String text) {
        return "<html><body style='width:230px'>" + text + "</body></html>";
    }

    private static JLabel heading(String text) {
        JLabel heading = new JLabel(text);
        heading.setFont(Theme.font(Font.BOLD, 15));
        heading.setForeground(Theme.TEXT);
        heading.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        return heading;
    }

    private static void addButton(JPanel box, RoundButton button, int height, Runnable action) {
        button.addActionListener(e -> action.run());
        box.add(FormFactory.fullWidth(button, height));
        box.add(Box.createVerticalStrut(7));
    }
}
