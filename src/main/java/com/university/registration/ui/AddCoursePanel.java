package com.university.registration.ui;

import com.university.registration.model.Course;
import com.university.registration.ui.components.RoundButton;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.function.Consumer;
import java.util.function.Function;

/** Content of the "Add course" dialog: title, {@link CourseForm}, error line and buttons. */
public final class AddCoursePanel extends JPanel {

    private final CourseForm form = new CourseForm();
    private final JLabel error = new JLabel(" ");
    private final RoundButton saveButton = RoundButton.primary("Add course");

    /**
     * @param validator extra checks (e.g. duplicate code): returns an error message, or null if the course is fine
     * @param onSave    called with the new course when the input is valid
     * @param onCancel  called when the user presses Cancel
     */
    public AddCoursePanel(Function<Course, String> validator, Consumer<Course> onSave, Runnable onCancel) {
        super(new BorderLayout(0, 8));
        setBackground(Theme.CARD);
        setBorder(new EmptyBorder(18, 20, 16, 20));

        JLabel title = new JLabel("Add a course");
        title.setFont(Theme.font(Font.BOLD, 18));
        title.setForeground(Theme.TEXT);
        add(title, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);

        error.setFont(Theme.font(Font.PLAIN, 12));
        error.setForeground(Theme.DANGER);
        RoundButton cancel = RoundButton.neutral("Cancel");
        cancel.addActionListener(e -> onCancel.run());
        saveButton.addActionListener(e -> {
            try {
                Course course = form.readCourse();
                String problem = validator.apply(course);
                if (problem != null) {
                    error.setText(problem);
                } else {
                    onSave.accept(course);
                }
            } catch (IllegalArgumentException ex) {
                error.setText(ex.getMessage());
            }
        });

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(cancel);
        buttons.add(saveButton);
        JPanel south = new JPanel(new BorderLayout(0, 8));
        south.setOpaque(false);
        south.add(error, BorderLayout.NORTH);
        south.add(buttons, BorderLayout.SOUTH);
        add(south, BorderLayout.SOUTH);
    }

    public CourseForm form() {
        return form;
    }

    public RoundButton saveButton() {
        return saveButton;
    }
}
