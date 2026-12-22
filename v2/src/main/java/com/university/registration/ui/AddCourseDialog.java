package com.university.registration.ui;

import com.university.registration.model.Course;

import javax.swing.JDialog;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Window;
import java.util.function.Function;

/** Modal dialog that collects one course. */
public final class AddCourseDialog extends JDialog {

    private Course result;

    private AddCourseDialog(Window owner, Function<Course, String> validator) {
        super(owner, "Add course", Dialog.ModalityType.APPLICATION_MODAL);
        AddCoursePanel panel = new AddCoursePanel(validator, course -> {
            result = course;
            dispose();
        }, this::dispose);
        setContentPane(panel);
        getRootPane().setDefaultButton(panel.saveButton());
        setResizable(false);
        setSize(400, 540);
        setLocationRelativeTo(owner);
    }

    /**
     * @param validator extra checks (e.g. duplicate code); returns an error message or null if OK
     * @return the new course, or null if the user cancelled
     */
    public static Course show(Component parent, Function<Course, String> validator) {
        AddCourseDialog dialog = new AddCourseDialog(SwingUtilities.getWindowAncestor(parent), validator);
        dialog.setVisible(true);
        return dialog.result;
    }
}
