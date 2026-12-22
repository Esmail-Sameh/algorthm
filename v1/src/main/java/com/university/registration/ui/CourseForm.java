package com.university.registration.ui;

import com.university.registration.model.Course;
import com.university.registration.ui.components.FormFactory;

import javax.swing.BoxLayout;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

/** The fields needed to describe one course. Used inside {@link AddCourseDialog}. */
public final class CourseForm extends JPanel {

    private final JTextField codeField = FormFactory.textField("e.g. CS301");
    private final JTextField titleField = FormFactory.textField("Course title");
    private final JTextField creditsField = FormFactory.textField("Credit hours (whole number)");
    private final JTextField prereqField = FormFactory.textField(
            "Codes of the courses that must be passed first, separated by commas. Leave empty if none.");
    private final JTextField slotField = FormFactory.textField("e.g. Sun 10:00 (optional)");

    public CourseForm() {
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(new EmptyBorder(4, 4, 4, 4));
        addField("CODE", codeField);
        addField("TITLE", titleField);
        addField("CREDIT HOURS", creditsField);
        addField("PREREQUISITES (COMMA-SEPARATED, OPTIONAL)", prereqField);
        addField("LECTURE SLOT (OPTIONAL)", slotField);
    }

    /** @throws IllegalArgumentException with a user-friendly message if the input is invalid */
    public Course readCourse() {
        int credits;
        try {
            credits = Integer.parseInt(creditsField.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Credit hours must be a whole number.");
        }
        return new Course(codeField.getText(), titleField.getText(), credits,
                Course.parsePrerequisites(prereqField.getText()), slotField.getText());
    }

    public void setValues(String code, String title, String credits, String prerequisites, String slot) {
        codeField.setText(code);
        titleField.setText(title);
        creditsField.setText(credits);
        prereqField.setText(prerequisites);
        slotField.setText(slot);
    }

    private void addField(String caption, JTextField field) {
        add(FormFactory.caption(caption));
        add(FormFactory.fullWidth(field, 36));
    }
}
