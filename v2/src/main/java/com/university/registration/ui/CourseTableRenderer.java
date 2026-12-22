package com.university.registration.ui;

import com.university.registration.model.CourseAvailability;
import com.university.registration.model.CourseAvailability.Status;

import javax.swing.JCheckBox;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

/** Selected courses are green, passed courses are muted, locked courses are grayed with an amber status. */
public final class CourseTableRenderer extends DefaultTableCellRenderer {

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                   boolean hasFocus, int row, int column) {
        super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
        CourseTableModel model = (CourseTableModel) table.getModel();
        int modelRow = table.convertRowIndexToModel(row);
        CourseAvailability availability = model.availabilityAt(modelRow);

        setBorder(new EmptyBorder(0, 10, 0, 10));
        boolean centered = column == CourseTableModel.COL_CREDITS || column == CourseTableModel.COL_SEMESTER;
        setHorizontalAlignment(centered ? SwingConstants.CENTER : SwingConstants.LEFT);
        if (column == CourseTableModel.COL_SEMESTER && Integer.valueOf(0).equals(value)) {
            setText("-"); // course without a semester number
        }
        setBackground(background(model, modelRow, isSelected));
        setFont(Theme.font(Font.PLAIN, 13));
        setForeground(switch (availability.status()) {
            case PASSED -> Theme.MUTED;
            case LOCKED -> Theme.DISABLED;
            case ELIGIBLE -> Theme.TEXT;
        });

        if (column == CourseTableModel.COL_STATUS) {
            if (model.isSelected(modelRow)) {
                setForeground(Theme.SUCCESS_TEXT);
                setFont(Theme.font(Font.BOLD, 13));
            } else if (availability.status() == Status.LOCKED) {
                setForeground(Theme.WARNING);
            }
        }
        return this;
    }

    static Color background(CourseTableModel model, int modelRow, boolean rowSelected) {
        if (rowSelected) {
            return Theme.ACCENT_SOFT_HOVER;
        }
        if (model.isSelected(modelRow)) {
            return Theme.SUCCESS_BG;
        }
        return model.availabilityAt(modelRow).status() == Status.PASSED ? Theme.PASSED_BG : Color.WHITE;
    }

    /** Centered check box for the "Passed" column. */
    public static final class BooleanRenderer extends JCheckBox implements TableCellRenderer {

        public BooleanRenderer() {
            setHorizontalAlignment(SwingConstants.CENTER);
            setOpaque(true);
            setBorderPainted(false);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            CourseTableModel model = (CourseTableModel) table.getModel();
            int modelRow = table.convertRowIndexToModel(row);
            setSelected(Boolean.TRUE.equals(value));
            setBackground(background(model, modelRow, isSelected));
            return this;
        }
    }
}
