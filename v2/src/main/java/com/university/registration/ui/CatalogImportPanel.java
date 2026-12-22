package com.university.registration.ui;

import com.university.registration.io.CatalogParser;
import com.university.registration.io.CatalogParser.ParsedCatalog;
import com.university.registration.ui.components.RoundButton;

import javax.swing.JCheckBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.function.Consumer;

/** Content of the import dialog: paste the catalog (or load a CSV file), choose replace/add, press Import. */
public final class CatalogImportPanel extends JPanel {

    /** @param parsed what was read, @param replace true to replace the catalog, false to add/update */
    public record Result(ParsedCatalog parsed, boolean replace) {
    }

    private static final String HINT = "<html><b>Format</b> (one course per line, or paste straight from Excel):<br>"
            + "<span style='font-family:monospaced'>code, title, credits, prerequisites (use ; between them), slot, passed (yes/no), semester</span><br>"
            + "Only the first three columns are required. Example: "
            + "<span style='font-family:monospaced'>CS201, Data Structures, 3, CS101; MA101, Sun 10:00, no, 3</span></html>";

    private final JTextArea area = new JTextArea(14, 64);
    private final JCheckBox replace = new JCheckBox("Replace the current catalog (untick to add or update only)", true);
    private final JLabel error = new JLabel(" ");

    public CatalogImportPanel(Consumer<Result> onImport, Runnable onCancel) {
        super(new BorderLayout(0, 12));
        setBackground(Theme.CARD);
        setBorder(new EmptyBorder(18, 20, 16, 20));

        JLabel title = new JLabel("Import or paste the course list");
        title.setFont(Theme.font(Font.BOLD, 18));
        title.setForeground(Theme.TEXT);
        JLabel hint = new JLabel(HINT);
        hint.setFont(Theme.font(Font.PLAIN, 12));
        hint.setForeground(Theme.MUTED);
        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);
        top.add(title, BorderLayout.NORTH);
        top.add(hint, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setBorder(new EmptyBorder(8, 10, 8, 10));
        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(new LineBorder(Theme.BORDER, 1, true));
        add(scroll, BorderLayout.CENTER);

        RoundButton open = RoundButton.neutral("Open CSV file...");
        open.addActionListener(e -> openFile());
        replace.setOpaque(false);
        replace.setFont(Theme.font(Font.PLAIN, 13));
        error.setFont(Theme.font(Font.PLAIN, 12));
        error.setForeground(Theme.DANGER);

        RoundButton importButton = RoundButton.primary("Import");
        RoundButton cancel = RoundButton.neutral("Cancel");
        cancel.addActionListener(e -> onCancel.run());
        importButton.addActionListener(e -> {
            ParsedCatalog parsed = CatalogParser.parse(area.getText());
            if (parsed.courses().isEmpty()) {
                showError(parsed.errors().isEmpty() ? "Nothing to import: paste at least one course line."
                        : parsed.errors().get(0));
            } else {
                onImport.accept(new Result(parsed, replace.isSelected()));
            }
        });

        JPanel options = new JPanel(new BorderLayout(10, 0));
        options.setOpaque(false);
        options.add(open, BorderLayout.WEST);
        options.add(replace, BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(cancel);
        buttons.add(importButton);
        JPanel south = new JPanel(new BorderLayout(0, 8));
        south.setOpaque(false);
        south.add(options, BorderLayout.NORTH);
        south.add(error, BorderLayout.CENTER);
        south.add(buttons, BorderLayout.SOUTH);
        add(south, BorderLayout.SOUTH);
    }

    public void setText(String text) {
        area.setText(text);
        area.setCaretPosition(0);
    }

    public void showError(String message) {
        error.setText(message);
    }

    private void openFile() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(SwingUtilities.getWindowAncestor(this)) == JFileChooser.APPROVE_OPTION) {
            try {
                setText(Files.readString(chooser.getSelectedFile().toPath(), StandardCharsets.UTF_8));
                showError(" ");
            } catch (IOException e) {
                showError("Could not read the file (use UTF-8 text or CSV): " + e.getMessage());
            }
        }
    }
}
