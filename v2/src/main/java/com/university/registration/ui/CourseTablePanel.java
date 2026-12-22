package com.university.registration.ui;

import com.university.registration.model.Course;
import com.university.registration.ui.components.RoundPanel;

import javax.swing.JLabel;
import javax.swing.RowFilter;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.util.List;

/** Center card: the editable course table and a line that explains what the selected course requires/unlocks. */
public final class CourseTablePanel extends RoundPanel {

    private static final String HINT = "Select a course to see what it requires and what it unlocks.";
    private static final int[] COLUMN_WIDTHS = {45, 65, 210, 60, 110, 60, 90, 190};

    private final CourseTableModel model;
    private final JTable table;
    private final JLabel details = new JLabel(HINT);
    private final TableRowSorter<CourseTableModel> sorter;

    public CourseTablePanel(CourseTableModel model) {
        super(new BorderLayout(0, 10));
        this.model = model;
        this.table = new JTable(model);
        this.sorter = new TableRowSorter<>(model);
        configureTable();

        JLabel title = new JLabel("Course catalog and student record");
        title.setFont(Theme.font(Font.BOLD, 15));
        title.setForeground(Theme.TEXT);
        add(title, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setColumnHeaderView(table.getTableHeader());
        scroll.setBorder(new LineBorder(Theme.BORDER, 1, true));
        scroll.getViewport().setBackground(Color.WHITE);
        add(scroll, BorderLayout.CENTER);

        details.setFont(Theme.font(Font.PLAIN, 12));
        details.setForeground(Theme.MUTED);
        details.setBorder(new EmptyBorder(2, 2, 0, 2));
        add(details, BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(e -> updateDetails());
        model.addTableModelListener(e -> updateDetails());
    }

    public JTable table() {
        return table;
    }

    /** Converts the selected view rows to model rows. */
    public int[] selectedModelRows() {
        int[] rows = table.getSelectedRows();
        for (int i = 0; i < rows.length; i++) {
            rows[i] = table.convertRowIndexToModel(rows[i]);
        }
        return rows;
    }

    /**
     * Shows only the courses of semesters 1..currentSemester (and courses without a semester).
     * 0 or less shows every course. The data is not changed, only what the table displays.
     */
    public void setSemesterFilter(int currentSemester) {
        stopEditing();
        if (currentSemester <= 0) {
            sorter.setRowFilter(null);
            return;
        }
        sorter.setRowFilter(new RowFilter<CourseTableModel, Integer>() {
            @Override
            public boolean include(Entry<? extends CourseTableModel, ? extends Integer> entry) {
                int semester = (Integer) entry.getValue(CourseTableModel.COL_SEMESTER);
                return semester == 0 || semester <= currentSemester;
            }
        });
    }

    public void stopEditing() {
        if (table.isEditing()) {
            table.getCellEditor().stopCellEditing();
        }
    }

    private void updateDetails() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0 || viewRow >= model.getRowCount()) {
            details.setText(HINT);
            return;
        }
        int row = table.convertRowIndexToModel(viewRow);
        Course course = model.courseAt(row);
        List<String> unlocks = model.unlocksOf(row);
        details.setText(course.code() + "  |  requires: "
                + (course.prerequisites().isEmpty() ? "nothing" : course.prerequisitesText())
                + "  |  unlocks: " + (unlocks.isEmpty() ? "nothing" : String.join(", ", unlocks)));
    }

    private void configureTable() {
        for (int i = 0; i < table.getModel().getColumnCount(); i++) {
            sorter.setSortable(i, false); // the sorter is only used for filtering
        }
        table.setRowSorter(sorter);
        table.setRowHeight(27);
        table.setFont(Theme.font(Font.PLAIN, 13));
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(Theme.ACCENT_SOFT_HOVER);
        table.setSelectionForeground(Theme.TEXT);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(Theme.font(Font.BOLD, 12));
        header.setBackground(Theme.TABLE_HEADER);
        header.setForeground(Theme.MUTED);
        header.setPreferredSize(new Dimension(0, 32));
        header.setReorderingAllowed(false);

        CourseTableRenderer renderer = new CourseTableRenderer();
        table.setDefaultRenderer(String.class, renderer);
        table.setDefaultRenderer(Integer.class, renderer);
        table.setDefaultRenderer(Boolean.class, new CourseTableRenderer.BooleanRenderer());

        for (int i = 0; i < COLUMN_WIDTHS.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(COLUMN_WIDTHS[i]);
        }
    }
}
