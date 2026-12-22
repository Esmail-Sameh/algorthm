package com.university.registration.ui;

import com.university.registration.io.CatalogParser;
import com.university.registration.model.Course;
import com.university.registration.model.OptimizationResult;
import com.university.registration.service.CreditLimitPolicy;
import com.university.registration.service.EligibilityService;
import com.university.registration.service.RegistrationService;
import com.university.registration.util.SampleData;

import javax.swing.BoxLayout;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Font;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/** The whole application screen. Wires the panels to the model and the services. */
public final class MainPanel extends JPanel implements ControlPanel.Actions {

    private static final int MAX_NOTICE_LINES = 12;

    private final CourseTableModel tableModel = new CourseTableModel();
    private final RegistrationService service = new RegistrationService();
    private final EligibilityService eligibility = new EligibilityService();

    private final ControlPanel controls = new ControlPanel(this, CreditLimitPolicy.load());
    private final CourseTablePanel tablePanel = new CourseTablePanel(tableModel);
    private final ResultsPanel results = new ResultsPanel();

    public MainPanel() {
        super(new BorderLayout(16, 16));
        setBackground(Theme.BACKGROUND);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        add(buildHeader(), BorderLayout.NORTH);
        add(controls, BorderLayout.WEST);
        add(buildContentArea(), BorderLayout.CENTER);

        onLoadSample();
    }

    /** Right-hand column: the course table with the results underneath. */
    private JPanel buildContentArea() {
        JPanel area = new JPanel(new BorderLayout(0, 16));
        area.setOpaque(false);
        area.add(tablePanel, BorderLayout.CENTER);
        area.add(results, BorderLayout.SOUTH);
        return area;
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Smart Course Registration");
        title.setFont(Theme.font(Font.BOLD, 26));
        title.setForeground(Theme.TEXT);
        JLabel subtitle = new JLabel("Credit limit from GPA, prerequisite filtering, then 0-1 Knapsack optimization");
        subtitle.setFont(Theme.font(Font.PLAIN, 13));
        subtitle.setForeground(Theme.MUTED);
        header.add(title);
        header.add(subtitle);
        return header;
    }

    // ---------- ControlPanel.Actions ----------

    @Override
    public void onAdd() {
        Course course = AddCourseDialog.show(this, c -> tableModel.hasCode(c.code())
                ? "A course with code \"" + c.code() + "\" already exists." : null);
        if (course != null) {
            tableModel.addCourse(course);
            results.reset();
            showNotice("Catalog warnings", eligibility.validateCatalog(tableModel.courses()));
        }
    }

    @Override
    public void onImport() {
        CatalogImportPanel.Result imported = CatalogImportDialog.show(this);
        if (imported == null) {
            return;
        }
        CatalogParser.ParsedCatalog parsed = imported.parsed();
        if (imported.replace()) {
            tableModel.setData(parsed.courses(), parsed.passed());
        } else {
            tableModel.merge(parsed.courses(), parsed.passed());
        }
        results.reset();

        List<String> notes = new ArrayList<>();
        parsed.errors().forEach(e -> notes.add("Skipped - " + e));
        notes.addAll(eligibility.validateCatalog(tableModel.courses()));
        showNotice("Imported " + parsed.courses().size() + " course(s)", notes);
    }

    @Override
    public void onExport() {
        tablePanel.stopEditing();
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("catalog.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            Files.writeString(chooser.getSelectedFile().toPath(),
                    CatalogParser.format(tableModel.courses(), tableModel.passedCodes()), StandardCharsets.UTF_8);
        } catch (IOException e) {
            showError("Could not save the file: " + e.getMessage());
        }
    }

    @Override
    public void onRemove() {
        tablePanel.stopEditing();
        tableModel.removeRows(tablePanel.selectedModelRows());
        results.reset();
    }

    @Override
    public void onLoadSample() {
        SampleData.Sample sample = SampleData.sample();
        tableModel.setData(sample.courses(), sample.passed());
        controls.setGpa(sample.gpa());
        controls.setCurrentSemester(sample.currentSemester());
        results.reset();
    }

    @Override
    public void onSemesterChanged() {
        tablePanel.setSemesterFilter(controls.currentSemester());
        tableModel.clearResult();
        results.reset();
    }

    @Override
    public void onOptimize() {
        tablePanel.stopEditing();
        try {
            OptimizationResult result = service.optimize(
                    tableModel.courses(), tableModel.passedCodes(), controls.maxCredits(), controls.currentSemester());
            tableModel.applyResult(result);
            results.show(result);
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        }
    }

    // ---------- dialogs ----------

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Invalid input", JOptionPane.WARNING_MESSAGE);
    }

    private void showNotice(String title, List<String> lines) {
        if (lines.isEmpty()) {
            return;
        }
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < Math.min(lines.size(), MAX_NOTICE_LINES); i++) {
            text.append("- ").append(lines.get(i)).append('\n');
        }
        if (lines.size() > MAX_NOTICE_LINES) {
            text.append("... and ").append(lines.size() - MAX_NOTICE_LINES).append(" more");
        }
        JOptionPane.showMessageDialog(this, text.toString().trim(), title, JOptionPane.INFORMATION_MESSAGE);
    }
}
